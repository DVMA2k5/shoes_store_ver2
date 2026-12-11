package com.shoesstore.service;

import java.sql.SQLException;

import com.shoesstore.dao.DatabaseConnection;

/**
 * Kiểm tra và bổ sung dữ liệu danh mục bắt buộc khi khởi động (SQL Server).
 * Cấu trúc bảng được tạo bởi database/shoesstore_sqlserver.sql; lớp này chỉ THÊM dữ liệu còn thiếu,
 * không xóa hay sửa dữ liệu nghiệp vụ.
 */
public final class SchemaUpdater {

  public static final int PERMISSION_DISCOUNT = 8;

  private SchemaUpdater() {
  }

  public static void run() throws SQLException {
    if (DatabaseConnection.queryScalar("SELECT CASE WHEN OBJECT_ID(N'dbo.users', N'U') IS NULL THEN 0 ELSE 1 END") == 0) {
      throw new IllegalStateException("CSDL chưa có bảng dữ liệu. Hãy chạy script database/shoesstore_sqlserver.sql "
          + "trong SQL Server Management Studio trước.");
    }

    // --- Quyền quản lý khuyến mãi
    if (DatabaseConnection.queryScalar("SELECT COUNT(*) FROM permissions WHERE id = ?", PERMISSION_DISCOUNT) == 0) {
      exec("INSERT INTO permissions (id, name) VALUES (?, ?)", PERMISSION_DISCOUNT, "Quản Lý Khuyến Mãi");
      for (int roleId : new int[] { 1, 2 }) {
        exec("INSERT INTO role_permissions (role_id, permission_id) VALUES (?, ?)", roleId, PERMISSION_DISCOUNT);
      }
    }
    // Mỗi người dùng phải có đủ dòng user_permissions cho mọi quyền (mặc định theo chức vụ)
    exec("INSERT INTO user_permissions (user_id, permission_id, status) "
        + "SELECT u.id, p.id, CASE WHEN rp.id IS NULL THEN 'inactive' ELSE 'active' END "
        + "FROM users u CROSS JOIN permissions p "
        + "LEFT JOIN role_permissions rp ON rp.role_id = u.role_id AND rp.permission_id = p.id "
        + "WHERE NOT EXISTS (SELECT 1 FROM user_permissions up WHERE up.user_id = u.id AND up.permission_id = p.id)");

    // --- Phương thức thanh toán mặc định
    if (DatabaseConnection.queryScalar("SELECT COUNT(*) FROM payment_methods") == 0) {
      exec("INSERT INTO payment_methods (id, method_name) VALUES (1, N'Thanh toán tiền mặt'), "
          + "(2, N'Thanh toán chuyển khoản')");
    }
    // --- Khách vãng lai (id = 1) luôn phải tồn tại
    if (DatabaseConnection.queryScalar("SELECT COUNT(*) FROM customers WHERE id = 1") == 0) {
      exec("SET IDENTITY_INSERT customers ON; "
          + "INSERT INTO customers (id, name, phone, email) VALUES (1, N'Khách vãng lai', '0000000000', NULL); "
          + "SET IDENTITY_INSERT customers OFF;");
    }
  }

  private static void exec(String sql, Object... args) throws SQLException {
    DatabaseConnection.executeUpdate(sql, args);
  }
}
