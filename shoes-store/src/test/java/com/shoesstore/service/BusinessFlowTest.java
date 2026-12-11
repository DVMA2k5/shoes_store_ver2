package com.shoesstore.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.sql.ResultSet;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;

import com.shoesstore.dao.DatabaseConnection;

import services.Authentication;
import services.PasswordUtils;

/**
 * Kiểm thử tích hợp các nghiệp vụ chính trên một CSDL THỬ NGHIỆM.
 *
 * Chạy: mvn test   (mặc định dùng CSDL ShoesStore_Test trên localhost\SQLEXPRESS, đăng nhập Windows)
 * Tạo CSDL thử nghiệm: chạy database/shoesstore_sqlserver.sql sau khi đổi tên ShoesStore thành ShoesStore_Test.
 * Có thể đổi bằng -Ddb.name=... hoặc -Ddb.url=...
 * Để an toàn, test chỉ chạy khi tên CSDL có chứa "test" và tự bỏ qua nếu không kết nối được.
 */
class BusinessFlowTest {

  @BeforeAll
  static void connect() throws Exception {
    if (System.getProperty("db.url") == null && System.getProperty("db.name") == null) {
      System.setProperty("db.name", "ShoesStore_Test");
    }
    String url = DatabaseConnection.getInstance().getUrl();
    System.out.println("=== Kiểm thử nghiệp vụ trên: " + url);
    if (!url.toLowerCase().contains("test")) {
      System.out.println("BỎ QUA: chỉ chạy kiểm thử trên CSDL thử nghiệm (tên chứa 'test')");
      Assumptions.abort("Chỉ chạy kiểm thử trên CSDL thử nghiệm (tên chứa 'test')");
    }
    try {
      DatabaseConnection.getInstance().getConnection();
    } catch (Exception e) {
      System.out.println("BỎ QUA: không kết nối được CSDL thử nghiệm.\n" + e.getMessage());
      Assumptions.abort("Không kết nối được CSDL thử nghiệm - " + e.getMessage());
    }
    SchemaUpdater.run();
    System.out.println("Đã kết nối. Bắt đầu chạy các test...");
  }

  @AfterEach
  void report(TestInfo info) {
    System.out.println("  [OK] " + info.getDisplayName());
  }

  private static int scalar(String sql, Object... args) throws Exception {
    return (int) DatabaseConnection.queryScalar(sql, args);
  }

  /** Lấy một dòng tồn kho còn ít nhất minQty: {productId, sizeId, categoryId, price}. */
  private static double[] stockRow(int minQty) throws Exception {
    try (ResultSet rs = DatabaseConnection.executeQuery(
        "SELECT TOP 1 si.product_id, si.size_id, p.category_id, p.price FROM size_items si "
            + "JOIN products p ON p.id = si.product_id WHERE si.quantity >= ? ORDER BY si.product_id",
        minQty)) {
      assertTrue(rs.next(), "Không có sản phẩm nào đủ tồn kho để kiểm thử");
      return new double[] { rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getDouble(4) };
    }
  }

  private static int stockOf(int productId, int sizeId) throws Exception {
    return scalar("SELECT COALESCE(SUM(quantity),0) FROM size_items WHERE product_id = ? AND size_id = ?",
        productId, sizeId);
  }

  private static int anyCustomer() throws Exception {
    return scalar("SELECT MIN(id) FROM customers WHERE id <> 1");
  }

  @Test
  void loginWithSampleAccountAndRejectWrongPassword() throws Exception {
    assertNotNull(Authentication.login("admin12345", "Admin12345"));
    assertTrue(Authentication.isAdmin());
    Authentication.logout();
    assertThrows(Exception.class, () -> Authentication.login("admin12345", "sai-mat-khau"));
  }

  @Test
  void legacyPlainPasswordIsUpgradedToBcrypt() throws Exception {
    int id = scalar("SELECT id FROM users WHERE username = 'thang12345'");
    DatabaseConnection.executeUpdate("UPDATE users SET password = 'Thang12345' WHERE id = ?", id);
    Authentication.login("thang12345", "Thang12345");
    Authentication.logout();
    try (ResultSet rs = DatabaseConnection.executeQuery("SELECT password FROM users WHERE id = ?", id)) {
      rs.next();
      assertTrue(PasswordUtils.isHashed(rs.getString(1)));
    }
  }

  @Test
  void checkoutDecreasesStockAndCancelRestoresIt() throws Exception {
    double[] row = stockRow(3);
    int productId = (int) row[0], sizeId = (int) row[1];
    int customerId = anyCustomer();
    int stockBefore = stockOf(productId, sizeId);
    int pointsBefore = SalesService.getPointBalance(customerId);

    SalesService.CartLine line = new SalesService.CartLine(productId, "SP test", (int) row[2], sizeId, "?",
        row[3], 2, 0);
    int orderId = SalesService.checkout(List.of(line), customerId, 1, 0, SalesService.PAYMENT_CASH);

    assertEquals(stockBefore - 2, stockOf(productId, sizeId));
    double total = DatabaseConnection.queryScalar("SELECT total_amount FROM orders WHERE id = ?", orderId);
    assertEquals(line.finalUnitPrice() * 2, total, 0.5);
    assertEquals(1, scalar("SELECT COUNT(*) FROM order_items WHERE order_id = ?", orderId));
    assertEquals(1, scalar("SELECT COUNT(*) FROM payments WHERE order_id = ?", orderId));
    int earned = (int) Math.floor(total / SalesService.POINT_EARN_UNIT);
    assertEquals(pointsBefore + earned, SalesService.getPointBalance(customerId));

    SalesService.cancelOrder(orderId);
    assertEquals(stockBefore, stockOf(productId, sizeId));
    assertEquals(pointsBefore, SalesService.getPointBalance(customerId));
    assertThrows(IllegalArgumentException.class, () -> SalesService.cancelOrder(orderId));
  }

  @Test
  void checkoutFailsAtomicallyWhenStockIsInsufficient() throws Exception {
    double[] ok = stockRow(1);
    int okProduct = (int) ok[0], okSize = (int) ok[1];
    int okStock = stockOf(okProduct, okSize);
    int ordersBefore = scalar("SELECT COUNT(*) FROM orders");

    SalesService.CartLine fine = new SalesService.CartLine(okProduct, "Đủ hàng", (int) ok[2], okSize, "?", ok[3], 1, 0);
    SalesService.CartLine tooMany = new SalesService.CartLine(okProduct, "Thiếu hàng", (int) ok[2], okSize, "?", ok[3],
        okStock + 1000, 0);

    assertThrows(IllegalArgumentException.class,
        () -> SalesService.checkout(List.of(fine, tooMany), 1, 1, 0, SalesService.PAYMENT_CASH));
    assertEquals(okStock, stockOf(okProduct, okSize), "Tồn kho phải được rollback");
    assertEquals(ordersBefore, scalar("SELECT COUNT(*) FROM orders"), "Không được tạo hóa đơn");
  }

  @Test
  void usingPointsReducesTotalAndBalance() throws Exception {
    double[] row = stockRow(1);
    int customerId = anyCustomer();
    DatabaseConnection.executeUpdate("DELETE FROM points WHERE customer_id = ?", customerId);
    DatabaseConnection.executeInsert(
        "INSERT INTO points (customer_id, points_earned, points_used) VALUES (?, 50, 0)", customerId);

    SalesService.CartLine line = new SalesService.CartLine((int) row[0], "SP", (int) row[2], (int) row[1], "?",
        row[3], 1, 0);
    int orderId = SalesService.checkout(List.of(line), customerId, 1, 30, SalesService.PAYMENT_TRANSFER);
    double total = DatabaseConnection.queryScalar("SELECT total_amount FROM orders WHERE id = ?", orderId);
    assertEquals(line.finalUnitPrice() - 30 * SalesService.POINT_VALUE, total, 0.5);
    int earned = (int) Math.floor(total / SalesService.POINT_EARN_UNIT);
    assertEquals(50 - 30 + earned, SalesService.getPointBalance(customerId));

    assertThrows(IllegalArgumentException.class, () -> SalesService.checkout(List.of(
        new SalesService.CartLine((int) row[0], "SP", (int) row[2], (int) row[1], "?", row[3], 1, 0)),
        customerId, 1, 100_000, SalesService.PAYMENT_CASH));
    SalesService.cancelOrder(orderId);
    assertEquals(50, SalesService.getPointBalance(customerId));
  }

  @Test
  void importIncreasesStockAndCreatesNewSizeRow() throws Exception {
    double[] row = stockRow(0);
    int productId = (int) row[0], sizeId = (int) row[1];
    int before = stockOf(productId, sizeId);
    int newSize = scalar("SELECT MAX(id) FROM sizes");
    DatabaseConnection.executeUpdate("DELETE FROM size_items WHERE product_id = ? AND size_id = ?", productId, newSize);

    int importId = ImportService.createImport(1, null, "kiểm thử", List.of(
        new ImportService.ImportLine(productId, "SP", sizeId, "?", 5, 100_000),
        new ImportService.ImportLine(productId, "SP", newSize, "?", 3, 100_000)));

    assertEquals(before + 5, stockOf(productId, sizeId));
    assertEquals(3, stockOf(productId, newSize));
    assertEquals(800_000, DatabaseConnection.queryScalar("SELECT total_price FROM imports WHERE id = ?", importId), 0.5);
    assertThrows(IllegalArgumentException.class, () -> ImportService.createImport(1, null, null, List.of(
        new ImportService.ImportLine(productId, "SP", sizeId, "?", 0, 1000))));
  }

  @Test
  void reportsRunWithoutErrors() {
    assertNotNull(ReportService.findOrders(null, null, "", null, null));
    assertNotNull(ReportService.stock(null));
    assertNotNull(ReportService.revenueByMonth(java.time.LocalDate.now().getYear()));
    assertNotNull(ReportService.topProducts(null, null, 5));
    assertNotNull(ReportService.revenueByCategory(null, null));
  }

  @Test
  void exportsOrderAndImportPdf(@org.junit.jupiter.api.io.TempDir java.nio.file.Path dir) throws Exception {
    int orderId = scalar("SELECT MAX(id) FROM orders");
    int importId = scalar("SELECT MAX(id) FROM imports");
    java.nio.file.Path order = dir.resolve("order.pdf");
    java.nio.file.Path imp = dir.resolve("import.pdf");
    services.PDFWriter.getInstance().exportOrder(orderId, order.toString());
    services.PDFWriter.getInstance().exportImport(importId, imp.toString());
    assertTrue(java.nio.file.Files.size(order) > 1000, "PDF hóa đơn rỗng");
    assertTrue(java.nio.file.Files.size(imp) > 1000, "PDF phiếu nhập rỗng");
  }
}
