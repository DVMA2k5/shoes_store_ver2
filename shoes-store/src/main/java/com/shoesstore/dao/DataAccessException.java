package com.shoesstore.dao;

import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;

/**
 * Lỗi truy cập CSDL. Được ném ra thay vì nuốt lỗi để transaction có thể rollback
 * và giao diện có thể hiển thị thông báo rõ ràng cho người dùng.
 */
public class DataAccessException extends RuntimeException {

  public DataAccessException(SQLException cause) {
    super(friendlyMessage(cause), cause);
  }

  public DataAccessException(String message) {
    super(message);
  }

  private static String friendlyMessage(SQLException e) {
    if (e instanceof SQLIntegrityConstraintViolationException || "23000".equals(e.getSQLState())) {
      String msg = String.valueOf(e.getMessage());
      if (msg.contains("foreign key constraint")) {
        return "Dữ liệu đang được sử dụng ở nơi khác nên không thể xóa/sửa.";
      }
      if (msg.contains("Duplicate")) {
        return "Dữ liệu bị trùng lặp: " + msg;
      }
    }
    return "Lỗi CSDL: " + e.getMessage();
  }
}
