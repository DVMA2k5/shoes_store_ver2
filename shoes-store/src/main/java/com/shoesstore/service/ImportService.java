package com.shoesstore.service;

import java.util.List;

import com.shoesstore.dao.DatabaseConnection;

/**
 * Nghiệp vụ nhập hàng: tạo phiếu nhập và cộng tồn kho trong cùng một transaction.
 */
public final class ImportService {

  private ImportService() {
  }

  public static class ImportLine {
    public final int productId;
    public final String productName;
    public final int sizeId;
    public final String sizeName;
    public int quantity;
    public double price;

    public ImportLine(int productId, String productName, int sizeId, String sizeName, int quantity, double price) {
      this.productId = productId;
      this.productName = productName;
      this.sizeId = sizeId;
      this.sizeName = sizeName;
      this.quantity = quantity;
      this.price = price;
    }

    public double amount() {
      return price * quantity;
    }
  }

  public static double total(List<ImportLine> lines) {
    return lines.stream().mapToDouble(ImportLine::amount).sum();
  }

  /** Tạo phiếu nhập, trả về mã phiếu. */
  public static int createImport(int userId, Integer supplierId, String note, List<ImportLine> lines) {
    if (lines == null || lines.isEmpty()) {
      throw new IllegalArgumentException("Phiếu nhập chưa có sản phẩm nào.");
    }
    for (ImportLine l : lines) {
      if (l.quantity <= 0) {
        throw new IllegalArgumentException("Số lượng nhập của \"" + l.productName + "\" phải lớn hơn 0.");
      }
      if (l.price <= 0) {
        throw new IllegalArgumentException("Giá nhập của \"" + l.productName + "\" phải lớn hơn 0.");
      }
    }
    double total = total(lines);
    return DatabaseConnection.inTransaction(() -> {
      int importId = DatabaseConnection.executeInsert(
          "INSERT INTO imports (user_id, import_date, total_price, supplier_id, note) VALUES (?, GETDATE(), ?, ?, ?)",
          userId, total, supplierId, note == null || note.isBlank() ? null : note.trim());
      for (ImportLine l : lines) {
        DatabaseConnection.executeInsert(
            "INSERT INTO import_items (import_id, product_id, size_id, quantity, price) VALUES (?, ?, ?, ?, ?)",
            importId, l.productId, l.sizeId, l.quantity, l.price);
        int updated = DatabaseConnection.executeUpdate(
            "UPDATE size_items SET quantity = quantity + ? WHERE product_id = ? AND size_id = ?",
            l.quantity, l.productId, l.sizeId);
        if (updated == 0) {
          DatabaseConnection.executeInsert(
              "INSERT INTO size_items (product_id, size_id, quantity) VALUES (?, ?, ?)",
              l.productId, l.sizeId, l.quantity);
        }
      }
      return importId;
    });
  }
}
