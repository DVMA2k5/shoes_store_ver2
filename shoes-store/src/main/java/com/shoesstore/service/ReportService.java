package com.shoesstore.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.shoesstore.dao.DataAccessException;
import com.shoesstore.dao.DatabaseConnection;

/**
 * Các truy vấn tổng hợp phục vụ hiển thị danh sách, tổng quan và thống kê.
 */
public final class ReportService {

  private ReportService() {
  }

  // ------------------------------------------------------------------ hóa đơn

  public record OrderRow(int id, Timestamp date, int customerId, String customerName, String customerPhone,
      String employeeName, String paymentMethod, double total, double discount, int pointsUsed, String status) {
  }

  public record LineRow(int productId, String productName, String sizeName, int quantity, double price) {
    public double amount() {
      return price * quantity;
    }
  }

  private static final String ORDER_SELECT = "SELECT o.id, o.order_date, o.customer_id, c.name AS cname, c.phone, "
      + "u.name AS uname, pm.method_name, o.total_amount, o.discount_amount, o.points_used, o.status "
      + "FROM orders o LEFT JOIN customers c ON c.id = o.customer_id "
      + "LEFT JOIN users u ON u.id = o.user_id "
      + "LEFT JOIN payments p ON p.id = (SELECT MIN(p2.id) FROM payments p2 WHERE p2.order_id = o.id) "
      + "LEFT JOIN payment_methods pm ON pm.id = p.method_id ";

  private static OrderRow mapOrder(ResultSet rs) throws SQLException {
    return new OrderRow(rs.getInt(1), rs.getTimestamp(2), rs.getInt(3), rs.getString(4), rs.getString(5),
        rs.getString(6), rs.getString(7), rs.getDouble(8), rs.getDouble(9), rs.getInt(10), rs.getString(11));
  }

  /**
   * Tìm hóa đơn. Các tham số null sẽ bị bỏ qua.
   *
   * @param keyword mã hóa đơn, tên hoặc SĐT khách hàng, tên nhân viên
   */
  public static List<OrderRow> findOrders(LocalDate from, LocalDate to, String keyword, Integer customerId,
      Integer userId) {
    StringBuilder sql = new StringBuilder(ORDER_SELECT).append("WHERE 1=1 ");
    List<Object> args = new ArrayList<>();
    if (from != null) {
      sql.append("AND o.order_date >= ? ");
      args.add(Timestamp.valueOf(from.atStartOfDay()));
    }
    if (to != null) {
      sql.append("AND o.order_date < ? ");
      args.add(Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
    }
    if (customerId != null) {
      sql.append("AND o.customer_id = ? ");
      args.add(customerId);
    }
    if (userId != null) {
      sql.append("AND o.user_id = ? ");
      args.add(userId);
    }
    if (keyword != null && !keyword.isBlank()) {
      String k = keyword.trim();
      sql.append("AND (CAST(o.id AS NVARCHAR(20)) = ? OR c.name LIKE ? OR c.phone LIKE ? OR u.name LIKE ?) ");
      args.add(k.startsWith("#") ? k.substring(1) : k);
      args.add("%" + k + "%");
      args.add("%" + k + "%");
      args.add("%" + k + "%");
    }
    sql.append("ORDER BY o.order_date DESC, o.id DESC");
    List<OrderRow> list = new ArrayList<>();
    try (ResultSet rs = DatabaseConnection.executeQuery(sql.toString(), args.toArray())) {
      while (rs.next()) {
        list.add(mapOrder(rs));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return list;
  }

  public static OrderRow getOrder(int orderId) {
    try (ResultSet rs = DatabaseConnection.executeQuery(ORDER_SELECT + "WHERE o.id = ?", orderId)) {
      return rs.next() ? mapOrder(rs) : null;
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  public static List<LineRow> getOrderLines(int orderId) {
    return lines("SELECT oi.product_id, p.name, s.name, oi.quantity, oi.price FROM order_items oi "
        + "LEFT JOIN products p ON p.id = oi.product_id LEFT JOIN sizes s ON s.id = oi.size_id "
        + "WHERE oi.order_id = ? ORDER BY oi.id", orderId);
  }

  private static List<LineRow> lines(String sql, int id) {
    List<LineRow> list = new ArrayList<>();
    try (ResultSet rs = DatabaseConnection.executeQuery(sql, id)) {
      while (rs.next()) {
        list.add(new LineRow(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getInt(4), rs.getDouble(5)));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return list;
  }

  // ------------------------------------------------------------------ phiếu nhập

  public record ImportRow(int id, Timestamp date, String employeeName, String supplierName, int totalQuantity,
      double total, String note) {
  }

  private static final String IMPORT_SELECT = "SELECT i.id, i.import_date, u.name, s.name, "
      + "(SELECT COALESCE(SUM(quantity),0) FROM import_items ii WHERE ii.import_id = i.id), i.total_price, i.note "
      + "FROM imports i LEFT JOIN users u ON u.id = i.user_id LEFT JOIN suppliers s ON s.id = i.supplier_id ";

  public static List<ImportRow> findImports(LocalDate from, LocalDate to, String keyword) {
    StringBuilder sql = new StringBuilder(IMPORT_SELECT).append("WHERE 1=1 ");
    List<Object> args = new ArrayList<>();
    if (from != null) {
      sql.append("AND i.import_date >= ? ");
      args.add(Timestamp.valueOf(from.atStartOfDay()));
    }
    if (to != null) {
      sql.append("AND i.import_date < ? ");
      args.add(Timestamp.valueOf(to.plusDays(1).atStartOfDay()));
    }
    if (keyword != null && !keyword.isBlank()) {
      String k = keyword.trim();
      sql.append("AND (CAST(i.id AS NVARCHAR(20)) = ? OR u.name LIKE ? OR s.name LIKE ?) ");
      args.add(k.startsWith("#") ? k.substring(1) : k);
      args.add("%" + k + "%");
      args.add("%" + k + "%");
    }
    sql.append("ORDER BY i.import_date DESC, i.id DESC");
    List<ImportRow> list = new ArrayList<>();
    try (ResultSet rs = DatabaseConnection.executeQuery(sql.toString(), args.toArray())) {
      while (rs.next()) {
        list.add(mapImport(rs));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return list;
  }

  private static ImportRow mapImport(ResultSet rs) throws SQLException {
    return new ImportRow(rs.getInt(1), rs.getTimestamp(2), rs.getString(3), rs.getString(4), rs.getInt(5),
        rs.getDouble(6), rs.getString(7));
  }

  public static ImportRow getImport(int importId) {
    try (ResultSet rs = DatabaseConnection.executeQuery(IMPORT_SELECT + "WHERE i.id = ?", importId)) {
      return rs.next() ? mapImport(rs) : null;
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  public static List<LineRow> getImportLines(int importId) {
    return lines("SELECT ii.product_id, p.name, s.name, ii.quantity, ii.price FROM import_items ii "
        + "LEFT JOIN products p ON p.id = ii.product_id LEFT JOIN sizes s ON s.id = ii.size_id "
        + "WHERE ii.import_id = ? ORDER BY ii.id", importId);
  }

  // ------------------------------------------------------------------ tồn kho

  public record StockRow(int productId, String productName, String category, String sizeName, int quantity,
      int productStatus) {
  }

  /** Tồn kho chi tiết theo size. Nếu maxQuantity != null chỉ lấy các dòng có số lượng <= maxQuantity. */
  public static List<StockRow> stock(Integer maxQuantity) {
    String sql = "SELECT p.id, p.name, c.name, s.name, si.quantity, p.status FROM size_items si "
        + "JOIN products p ON p.id = si.product_id LEFT JOIN categories c ON c.id = p.category_id "
        + "JOIN sizes s ON s.id = si.size_id "
        + (maxQuantity != null ? "WHERE si.quantity <= ? AND p.status = 1 " : "")
        + "ORDER BY p.name, p.id, TRY_CAST(s.name AS INT), s.name";
    List<StockRow> list = new ArrayList<>();
    try (ResultSet rs = maxQuantity != null ? DatabaseConnection.executeQuery(sql, maxQuantity)
        : DatabaseConnection.executeQuery(sql)) {
      while (rs.next()) {
        list.add(new StockRow(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5),
            rs.getInt(6)));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return list;
  }

  // ------------------------------------------------------------------ tổng quan

  private static final String COMPLETED = " o.status <> 'cancelled' ";

  public static double revenue(LocalDate from, LocalDate to) {
    return scalar("SELECT COALESCE(SUM(o.total_amount),0) FROM orders o WHERE" + COMPLETED
        + "AND o.order_date >= ? AND o.order_date < ?", from, to);
  }

  public static int orderCount(LocalDate from, LocalDate to) {
    return (int) scalar("SELECT COUNT(*) FROM orders o WHERE" + COMPLETED
        + "AND o.order_date >= ? AND o.order_date < ?", from, to);
  }

  public static int itemsSold(LocalDate from, LocalDate to) {
    return (int) scalar("SELECT COALESCE(SUM(oi.quantity),0) FROM order_items oi JOIN orders o ON o.id = oi.order_id "
        + "WHERE" + COMPLETED + "AND o.order_date >= ? AND o.order_date < ?", from, to);
  }

  public static double importCost(LocalDate from, LocalDate to) {
    return scalar("SELECT COALESCE(SUM(total_price),0) FROM imports WHERE import_date >= ? AND import_date < ?", from,
        to);
  }

  public static int newCustomers() {
    try {
      return (int) DatabaseConnection.queryScalar("SELECT COUNT(*) FROM customers WHERE id <> 1");
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  public static int activeProducts() {
    try {
      return (int) DatabaseConnection.queryScalar("SELECT COUNT(*) FROM products WHERE status = 1");
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  private static double scalar(String sql, LocalDate from, LocalDate to) {
    try {
      return DatabaseConnection.queryScalar(sql, startOf(from), endOf(to));
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  // ------------------------------------------------------------------ thống kê

  /** Doanh thu theo từng ngày trong khoảng (kể cả ngày không có doanh thu). */
  public static Map<LocalDate, Double> revenueByDay(LocalDate from, LocalDate to) {
    Map<LocalDate, Double> map = new LinkedHashMap<>();
    if (from == null || to == null) {
      LocalDate[] r = orderDateBounds();
      from = from == null ? r[0] : from;
      to = to == null ? r[1] : to;
    }
    for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
      map.put(d, 0.0);
    }
    String sql = "SELECT CAST(o.order_date AS DATE), SUM(o.total_amount) FROM orders o WHERE" + COMPLETED
        + "AND o.order_date >= ? AND o.order_date < ? GROUP BY CAST(o.order_date AS DATE)";
    try (ResultSet rs = DatabaseConnection.executeQuery(sql, startOf(from), endOf(to))) {
      while (rs.next()) {
        map.put(rs.getDate(1).toLocalDate(), rs.getDouble(2));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return map;
  }

  /** Doanh thu 12 tháng của một năm. Key = tháng (1..12). */
  public static Map<Integer, Double> revenueByMonth(int year) {
    Map<Integer, Double> map = new LinkedHashMap<>();
    for (int m = 1; m <= 12; m++) {
      map.put(m, 0.0);
    }
    String sql = "SELECT MONTH(o.order_date), SUM(o.total_amount) FROM orders o WHERE" + COMPLETED
        + "AND YEAR(o.order_date) = ? GROUP BY MONTH(o.order_date)";
    try (ResultSet rs = DatabaseConnection.executeQuery(sql, year)) {
      while (rs.next()) {
        map.put(rs.getInt(1), rs.getDouble(2));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return map;
  }

  public record RankRow(String name, int quantity, double amount, int orders) {
  }

  public static List<RankRow> topProducts(LocalDate from, LocalDate to, int limit) {
    return rank("SELECT TOP " + limit + " p.name, SUM(oi.quantity), SUM(oi.quantity * oi.price), COUNT(DISTINCT o.id) "
        + "FROM order_items oi JOIN orders o ON o.id = oi.order_id JOIN products p ON p.id = oi.product_id "
        + "WHERE" + COMPLETED + "AND o.order_date >= ? AND o.order_date < ? "
        + "GROUP BY p.id, p.name ORDER BY 2 DESC, 3 DESC", from, to);
  }

  public static List<RankRow> revenueByCategory(LocalDate from, LocalDate to) {
    return rank("SELECT COALESCE(c.name, N'(Khác)'), SUM(oi.quantity), SUM(oi.quantity * oi.price), COUNT(DISTINCT o.id) "
        + "FROM order_items oi JOIN orders o ON o.id = oi.order_id JOIN products p ON p.id = oi.product_id "
        + "LEFT JOIN categories c ON c.id = p.category_id "
        + "WHERE" + COMPLETED + "AND o.order_date >= ? AND o.order_date < ? "
        + "GROUP BY c.id, c.name ORDER BY 3 DESC", from, to);
  }

  public static List<RankRow> revenueByEmployee(LocalDate from, LocalDate to) {
    return rank("SELECT u.name, "
        + "(SELECT COALESCE(SUM(oi.quantity),0) FROM order_items oi JOIN orders o2 ON o2.id = oi.order_id "
        + "  WHERE o2.user_id = u.id AND o2.status <> 'cancelled' AND o2.order_date >= ? AND o2.order_date < ?), "
        + "SUM(o.total_amount), COUNT(o.id) "
        + "FROM orders o JOIN users u ON u.id = o.user_id "
        + "WHERE" + COMPLETED + "AND o.order_date >= ? AND o.order_date < ? "
        + "GROUP BY u.id, u.name ORDER BY 3 DESC", from, to, from, to);
  }

  public static List<RankRow> topCustomers(LocalDate from, LocalDate to, int limit) {
    return rank("SELECT TOP " + limit + " CONCAT(c.name, N' - ', c.phone), "
        + "(SELECT COALESCE(SUM(oi.quantity),0) FROM order_items oi JOIN orders o2 ON o2.id = oi.order_id "
        + "  WHERE o2.customer_id = c.id AND o2.status <> 'cancelled' AND o2.order_date >= ? AND o2.order_date < ?), "
        + "SUM(o.total_amount), COUNT(o.id) "
        + "FROM orders o JOIN customers c ON c.id = o.customer_id "
        + "WHERE" + COMPLETED + "AND c.id <> 1 AND o.order_date >= ? AND o.order_date < ? "
        + "GROUP BY c.id, c.name, c.phone ORDER BY 3 DESC", from, to, from, to);
  }

  /** Mốc bắt đầu (bao gồm); null = không giới hạn. */
  private static Timestamp startOf(LocalDate from) {
    return Timestamp.valueOf((from == null ? LocalDate.of(1970, 1, 1) : from).atStartOfDay());
  }

  /** Mốc kết thúc (không bao gồm) = đầu ngày hôm sau; null = không giới hạn. */
  private static Timestamp endOf(LocalDate to) {
    return Timestamp.valueOf((to == null ? LocalDate.of(9999, 1, 1) : to.plusDays(1)).atStartOfDay());
  }

  /** Ngày hóa đơn sớm nhất và muộn nhất (mặc định hôm nay nếu chưa có hóa đơn). */
  private static LocalDate[] orderDateBounds() {
    LocalDate today = LocalDate.now();
    try (ResultSet rs = DatabaseConnection.executeQuery("SELECT MIN(CAST(order_date AS DATE)), MAX(CAST(order_date AS DATE)) FROM orders")) {
      if (rs.next() && rs.getDate(1) != null) {
        LocalDate max = rs.getDate(2).toLocalDate();
        return new LocalDate[] { rs.getDate(1).toLocalDate(), max.isAfter(today) ? max : today };
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return new LocalDate[] { today, today };
  }

  private static List<RankRow> rank(String sql, LocalDate... dates) {
    Object[] args = new Object[dates.length];
    for (int i = 0; i < dates.length; i += 2) {
      args[i] = startOf(dates[i]);
      args[i + 1] = endOf(dates[i + 1]);
    }
    List<RankRow> list = new ArrayList<>();
    try (ResultSet rs = DatabaseConnection.executeQuery(sql, args)) {
      while (rs.next()) {
        list.add(new RankRow(rs.getString(1), rs.getInt(2), rs.getDouble(3), rs.getInt(4)));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return list;
  }

  // ------------------------------------------------------------------ khách hàng

  public record CustomerRow(int id, String name, String phone, String email, int points, int orders,
      double spent) {
  }

  public static List<CustomerRow> customers(String keyword) {
    String sql = "SELECT c.id, c.name, c.phone, c.email, "
        + "COALESCE((SELECT SUM(points_earned - points_used) FROM points pt WHERE pt.customer_id = c.id),0), "
        + "(SELECT COUNT(*) FROM orders o WHERE o.customer_id = c.id AND o.status <> 'cancelled'), "
        + "COALESCE((SELECT SUM(total_amount) FROM orders o WHERE o.customer_id = c.id AND o.status <> 'cancelled'),0) "
        + "FROM customers c WHERE c.id <> 1 "
        + (keyword != null && !keyword.isBlank() ? "AND (c.name LIKE ? OR c.phone LIKE ? OR c.email LIKE ?) " : "")
        + "ORDER BY c.id DESC";
    List<CustomerRow> list = new ArrayList<>();
    try (ResultSet rs = keyword != null && !keyword.isBlank()
        ? DatabaseConnection.executeQuery(sql, "%" + keyword.trim() + "%", "%" + keyword.trim() + "%",
            "%" + keyword.trim() + "%")
        : DatabaseConnection.executeQuery(sql)) {
      while (rs.next()) {
        list.add(new CustomerRow(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4), rs.getInt(5),
            rs.getInt(6), rs.getDouble(7)));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return list;
  }
}
