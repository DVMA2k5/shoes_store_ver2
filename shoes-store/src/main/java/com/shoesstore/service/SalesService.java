package com.shoesstore.service;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.shoesstore.dao.DatabaseConnection;
import com.shoesstore.models.OrderModel;

/**
 * Nghiệp vụ bán hàng: tính tiền giỏ hàng, thanh toán và hủy hóa đơn.
 * Mọi thao tác ghi đều chạy trong một transaction.
 */
public final class SalesService {

  /** Mã khách vãng lai. */
  public static final int WALK_IN_CUSTOMER_ID = 1;
  public static final int PAYMENT_CASH = 1;
  public static final int PAYMENT_TRANSFER = 2;

  /** Cứ mỗi POINT_EARN_UNIT đồng thanh toán được tích 1 điểm. */
  public static final int POINT_EARN_UNIT = 10_000;
  /** Giá trị quy đổi của 1 điểm khi sử dụng (đồng). */
  public static final int POINT_VALUE = 100;

  private SalesService() {
  }

  /** Một dòng trong giỏ hàng. */
  public static class CartLine {
    public final int productId;
    public final String productName;
    public final int categoryId;
    public final int sizeId;
    public final String sizeName;
    public final double unitPrice;
    public int quantity;
    /** % khuyến mãi đang áp dụng cho sản phẩm (theo thương hiệu). */
    public int discountPercent;

    public CartLine(int productId, String productName, int categoryId, int sizeId, String sizeName,
        double unitPrice, int quantity, int discountPercent) {
      this.productId = productId;
      this.productName = productName;
      this.categoryId = categoryId;
      this.sizeId = sizeId;
      this.sizeName = sizeName;
      this.unitPrice = unitPrice;
      this.quantity = quantity;
      this.discountPercent = discountPercent;
    }

    /** Đơn giá sau khuyến mãi (làm tròn tới đồng). */
    public double finalUnitPrice() {
      return Math.round(unitPrice * (100 - discountPercent) / 100.0);
    }

    public double grossAmount() {
      return unitPrice * quantity;
    }

    public double amount() {
      return finalUnitPrice() * quantity;
    }
  }

  /** Kết quả tính tiền. */
  public static class Totals {
    public double gross;
    public double promotion;
    public double subtotal;
    public int pointsUsed;
    public double pointsValue;
    public double total;
    public int pointsEarned;
  }

  public static Totals calculate(List<CartLine> lines, int pointsToUse) {
    Totals t = new Totals();
    for (CartLine l : lines) {
      t.gross += l.grossAmount();
      t.subtotal += l.amount();
    }
    t.promotion = t.gross - t.subtotal;
    int maxPoints = (int) Math.floor(t.subtotal / POINT_VALUE);
    t.pointsUsed = Math.max(0, Math.min(pointsToUse, maxPoints));
    t.pointsValue = (double) t.pointsUsed * POINT_VALUE;
    t.total = Math.max(0, t.subtotal - t.pointsValue);
    t.pointsEarned = (int) Math.floor(t.total / POINT_EARN_UNIT);
    return t;
  }

  /** Số điểm hiện có của khách hàng. */
  public static int getPointBalance(int customerId) {
    if (customerId == WALK_IN_CUSTOMER_ID) {
      return 0;
    }
    try {
      return (int) DatabaseConnection.queryScalar(
          "SELECT COALESCE(SUM(points_earned - points_used), 0) FROM points WHERE customer_id = ?", customerId);
    } catch (Exception e) {
      throw new IllegalStateException(e.getMessage(), e);
    }
  }

  /**
   * Thanh toán giỏ hàng. Trả về mã hóa đơn vừa tạo.
   *
   * @throws IllegalArgumentException nếu dữ liệu không hợp lệ hoặc không đủ hàng
   */
  public static int checkout(List<CartLine> lines, int customerId, int userId, int pointsToUse, int paymentMethodId) {
    if (lines == null || lines.isEmpty()) {
      throw new IllegalArgumentException("Giỏ hàng đang trống.");
    }
    for (CartLine l : lines) {
      if (l.quantity <= 0) {
        throw new IllegalArgumentException("Số lượng của \"" + l.productName + "\" không hợp lệ.");
      }
    }
    return DatabaseConnection.inTransaction(() -> {
      // Áp dụng lại khuyến mãi hiện hành (phòng trường hợp chương trình vừa kết thúc)
      Map<Integer, Integer> promo = DiscountService.activeDiscountByCategory();
      for (CartLine l : lines) {
        l.discountPercent = promo.getOrDefault(l.categoryId, 0);
      }

      // 1. Kiểm tra và trừ tồn kho (khóa dòng để tránh bán vượt)
      for (CartLine l : lines) {
        int stock;
        try (ResultSet rs = DatabaseConnection.executeQuery(
            "SELECT quantity FROM size_items WITH (UPDLOCK, ROWLOCK) WHERE product_id = ? AND size_id = ?",
            l.productId, l.sizeId)) {
          stock = rs.next() ? rs.getInt(1) : 0;
        }
        if (stock < l.quantity) {
          throw new IllegalArgumentException("Sản phẩm \"" + l.productName + "\" size " + l.sizeName
              + " chỉ còn " + stock + " đôi trong kho.");
        }
        DatabaseConnection.executeUpdate(
            "UPDATE size_items SET quantity = quantity - ? WHERE product_id = ? AND size_id = ?",
            l.quantity, l.productId, l.sizeId);
      }

      // 2. Điểm tích lũy
      int usable = customerId == WALK_IN_CUSTOMER_ID ? 0 : Math.max(0, pointsToUse);
      if (usable > 0) {
        int balance = getPointBalance(customerId);
        if (usable > balance) {
          throw new IllegalArgumentException("Khách hàng chỉ có " + balance + " điểm.");
        }
      }
      Totals t = calculate(lines, usable);

      // 3. Hóa đơn + chi tiết + thanh toán
      Timestamp now = new Timestamp(System.currentTimeMillis());
      int orderId = DatabaseConnection.executeInsert(
          "INSERT INTO orders (customer_id, user_id, order_date, total_amount, status, discount_amount, points_used) "
              + "VALUES (?, ?, ?, ?, ?, ?, ?)",
          customerId, userId, now, t.total, OrderModel.STATUS_COMPLETED, t.promotion, t.pointsUsed);
      for (CartLine l : lines) {
        DatabaseConnection.executeInsert(
            "INSERT INTO order_items (order_id, product_id, size_id, quantity, price) VALUES (?, ?, ?, ?, ?)",
            orderId, l.productId, l.sizeId, l.quantity, l.finalUnitPrice());
      }
      DatabaseConnection.executeInsert(
          "INSERT INTO payments (order_id, method_id, payment_date, total_price) VALUES (?, ?, ?, ?)",
          orderId, paymentMethodId, now, t.total);

      // 4. Cập nhật điểm cho khách thân thiết
      if (customerId != WALK_IN_CUSTOMER_ID && (t.pointsEarned > 0 || t.pointsUsed > 0)) {
        ensurePointRow(customerId);
        DatabaseConnection.executeUpdate(
            "UPDATE points SET points_earned = points_earned + ?, points_used = points_used + ? WHERE customer_id = ?",
            t.pointsEarned, t.pointsUsed, customerId);
        DatabaseConnection.executeInsert(
            "INSERT INTO point_transactions (customer_id, transaction_date, points_earned, points_used) VALUES (?, ?, ?, ?)",
            customerId, now, t.pointsEarned, t.pointsUsed);
      }
      return orderId;
    });
  }

  private static void ensurePointRow(int customerId) throws Exception {
    if (DatabaseConnection.queryScalar("SELECT COUNT(*) FROM points WHERE customer_id = ?", customerId) == 0) {
      DatabaseConnection.executeInsert(
          "INSERT INTO points (customer_id, points_earned, points_used) VALUES (?, 0, 0)", customerId);
    }
  }

  /**
   * Hủy hóa đơn: hoàn lại tồn kho và điểm tích lũy, đánh dấu hóa đơn đã hủy.
   */
  public static void cancelOrder(int orderId) {
    DatabaseConnection.inTransaction(() -> {
      int customerId;
      double total;
      int pointsUsed;
      String status;
      try (ResultSet rs = DatabaseConnection.executeQuery(
          "SELECT customer_id, total_amount, points_used, status FROM orders WITH (UPDLOCK, ROWLOCK) WHERE id = ?", orderId)) {
        if (!rs.next()) {
          throw new IllegalArgumentException("Không tìm thấy hóa đơn #" + orderId);
        }
        customerId = rs.getInt(1);
        total = rs.getDouble(2);
        pointsUsed = rs.getInt(3);
        status = rs.getString(4);
      }
      if (OrderModel.STATUS_CANCELLED.equalsIgnoreCase(status)) {
        throw new IllegalArgumentException("Hóa đơn #" + orderId + " đã bị hủy trước đó.");
      }

      List<int[]> items = new ArrayList<>();
      try (ResultSet rs = DatabaseConnection.executeQuery(
          "SELECT product_id, size_id, quantity FROM order_items WHERE order_id = ?", orderId)) {
        while (rs.next()) {
          items.add(new int[] { rs.getInt(1), rs.getInt(2), rs.getInt(3) });
        }
      }
      for (int[] it : items) {
        int updated = DatabaseConnection.executeUpdate(
            "UPDATE size_items SET quantity = quantity + ? WHERE product_id = ? AND size_id = ?", it[2], it[0], it[1]);
        if (updated == 0) {
          DatabaseConnection.executeInsert(
              "INSERT INTO size_items (product_id, size_id, quantity) VALUES (?, ?, ?)", it[0], it[1], it[2]);
        }
      }

      if (customerId != WALK_IN_CUSTOMER_ID) {
        int earned = (int) Math.floor(total / POINT_EARN_UNIT);
        if (earned > 0 || pointsUsed > 0) {
          ensurePointRow(customerId);
          DatabaseConnection.executeUpdate(
              "UPDATE points SET points_earned = CASE WHEN points_earned > ? THEN points_earned - ? ELSE 0 END, "
                  + "points_used = CASE WHEN points_used > ? THEN points_used - ? ELSE 0 END WHERE customer_id = ?",
              earned, earned, pointsUsed, pointsUsed, customerId);
          DatabaseConnection.executeInsert(
              "INSERT INTO point_transactions (customer_id, transaction_date, points_earned, points_used) VALUES (?, ?, ?, ?)",
              customerId, new Timestamp(System.currentTimeMillis()), -earned, -pointsUsed);
        }
      }
      DatabaseConnection.executeUpdate("UPDATE orders SET status = ? WHERE id = ?", OrderModel.STATUS_CANCELLED,
          orderId);
      return null;
    });
  }
}
