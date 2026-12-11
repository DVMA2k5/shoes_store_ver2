package com.shoesstore.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import com.shoesstore.bus.UserBUS;
import com.shoesstore.dao.DataAccessException;
import com.shoesstore.dao.DatabaseConnection;
import com.shoesstore.enums.UserStatus;
import com.shoesstore.models.UserModel;

import services.PasswordUtils;
import services.Validation;

/** Nghiệp vụ quản lý nhân viên và phân quyền. */
public final class UserService {

  public static final String DEFAULT_AVATAR = "./src/main/java/config/image/roleImage/employeeIcon.png";

  private UserService() {
  }

  private static void validate(UserModel u, boolean isNew) throws SQLException {
    if (!Validation.isValidUsername(u.getUsername())) {
      throw new IllegalArgumentException("Tên đăng nhập 4-50 ký tự, chỉ gồm chữ không dấu, số, dấu chấm hoặc gạch dưới.");
    }
    if (!Validation.isValidName(u.getName())) {
      throw new IllegalArgumentException("Họ tên không hợp lệ.");
    }
    if (!Validation.isValidEmail(u.getEmail())) {
      throw new IllegalArgumentException("Email không hợp lệ.");
    }
    if (!Validation.isValidPhoneNumber(u.getPhone())) {
      throw new IllegalArgumentException("Số điện thoại không hợp lệ (10 số, bắt đầu bằng 03/05/07/08/09).");
    }
    if (!Validation.isValidAddress(u.getAddress())) {
      throw new IllegalArgumentException("Địa chỉ không được để trống (tối đa 100 ký tự).");
    }
    if (u.getRoleId() < 1) {
      throw new IllegalArgumentException("Hãy chọn chức vụ.");
    }
    int id = isNew ? 0 : u.getId();
    if (exists("username", u.getUsername().trim(), id)) {
      throw new IllegalArgumentException("Tên đăng nhập đã tồn tại.");
    }
    if (exists("email", u.getEmail().trim(), id)) {
      throw new IllegalArgumentException("Email đã được sử dụng.");
    }
    if (exists("phone", u.getPhone().trim(), id)) {
      throw new IllegalArgumentException("Số điện thoại đã được sử dụng.");
    }
  }

  private static boolean exists(String column, String value, int exceptId) throws SQLException {
    return DatabaseConnection.queryScalar(
        "SELECT COUNT(*) FROM users WHERE " + column + " = ? AND id <> ?", value, exceptId) > 0;
  }

  /** Tạo nhân viên mới, quyền được gán mặc định theo chức vụ. */
  public static int create(UserModel u, String rawPassword) {
    if (!Validation.isValidPassword(rawPassword)) {
      throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự, gồm cả chữ và số.");
    }
    int id = DatabaseConnection.inTransaction(() -> {
      validate(u, true);
      int newId = DatabaseConnection.executeInsert(
          "INSERT INTO users (username, password, email, name, phone, gender, image, role_id, address, status) "
              + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
          u.getUsername().trim(), PasswordUtils.hashPassword(rawPassword), u.getEmail().trim(), u.getName().trim(),
          u.getPhone().trim(), u.getGender(), u.getImage() == null ? DEFAULT_AVATAR : u.getImage(), u.getRoleId(),
          u.getAddress().trim(), UserStatus.ACTIVE);
      resetPermissionsToRole(newId, u.getRoleId());
      return newId;
    });
    UserBUS.getInstance().refreshData();
    return id;
  }

  /** Cập nhật thông tin (không đổi mật khẩu). Nếu đổi chức vụ thì quyền được đặt lại theo chức vụ mới. */
  public static void update(UserModel u) {
    DatabaseConnection.inTransaction(() -> {
      validate(u, false);
      int oldRole = (int) DatabaseConnection.queryScalar("SELECT role_id FROM users WHERE id = ?", u.getId());
      DatabaseConnection.executeUpdate(
          "UPDATE users SET username = ?, email = ?, name = ?, phone = ?, gender = ?, role_id = ?, address = ? WHERE id = ?",
          u.getUsername().trim(), u.getEmail().trim(), u.getName().trim(), u.getPhone().trim(), u.getGender(),
          u.getRoleId(), u.getAddress().trim(), u.getId());
      if (oldRole != u.getRoleId()) {
        resetPermissionsToRole(u.getId(), u.getRoleId());
      }
      return null;
    });
    UserBUS.getInstance().refreshData();
  }

  /** Người dùng tự cập nhật thông tin cá nhân. */
  public static void updateProfile(UserModel u) {
    update(u);
  }

  public static void setStatus(int userId, UserStatus status) {
    try {
      DatabaseConnection.executeUpdate("UPDATE users SET status = ? WHERE id = ?", status, userId);
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    UserBUS.getInstance().refreshData();
  }

  public static void resetPassword(int userId, String newPassword) {
    if (!Validation.isValidPassword(newPassword)) {
      throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự, gồm cả chữ và số.");
    }
    try {
      DatabaseConnection.executeUpdate("UPDATE users SET password = ? WHERE id = ?",
          PasswordUtils.hashPassword(newPassword), userId);
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  // ------------------------------------------------------------------ phân quyền

  /** Danh sách quyền: id -> tên. */
  public static Map<Integer, String> allPermissions() {
    Map<Integer, String> map = new LinkedHashMap<>();
    try (ResultSet rs = DatabaseConnection.executeQuery("SELECT id, name FROM permissions ORDER BY id")) {
      while (rs.next()) {
        map.put(rs.getInt(1), rs.getString(2).trim());
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return map;
  }

  public static Set<Integer> rolePermissions(int roleId) {
    return idSet("SELECT permission_id FROM role_permissions WHERE role_id = ?", roleId);
  }

  public static Set<Integer> userPermissions(int userId) {
    return idSet("SELECT permission_id FROM user_permissions WHERE user_id = ? AND status = 'active'", userId);
  }

  private static Set<Integer> idSet(String sql, Object arg) {
    Set<Integer> set = new java.util.TreeSet<>();
    try (ResultSet rs = DatabaseConnection.executeQuery(sql, arg)) {
      while (rs.next()) {
        set.add(rs.getInt(1));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return set;
  }

  /** Lưu quyền mặc định của một chức vụ. Có thể áp dụng lại cho toàn bộ nhân viên thuộc chức vụ đó. */
  public static void saveRolePermissions(int roleId, Set<Integer> permissionIds, boolean applyToUsers) {
    DatabaseConnection.inTransaction(() -> {
      DatabaseConnection.executeUpdate("DELETE FROM role_permissions WHERE role_id = ?", roleId);
      for (int pid : permissionIds) {
        DatabaseConnection.executeInsert("INSERT INTO role_permissions (role_id, permission_id) VALUES (?, ?)", roleId,
            pid);
      }
      if (applyToUsers) {
        try (ResultSet rs = DatabaseConnection.executeQuery("SELECT id FROM users WHERE role_id = ?", roleId)) {
          java.util.List<Integer> ids = new java.util.ArrayList<>();
          while (rs.next()) {
            ids.add(rs.getInt(1));
          }
          for (int uid : ids) {
            saveUserPermissions(uid, permissionIds);
          }
        }
      }
      return null;
    });
  }

  /** Lưu quyền riêng của một người dùng. */
  public static void saveUserPermissions(int userId, Set<Integer> permissionIds) {
    DatabaseConnection.inTransaction(() -> {
      for (int pid : allPermissions().keySet()) {
        String status = permissionIds.contains(pid) ? "active" : "inactive";
        int updated = DatabaseConnection.executeUpdate(
            "UPDATE user_permissions SET status = ? WHERE user_id = ? AND permission_id = ?", status, userId, pid);
        if (updated == 0) {
          DatabaseConnection.executeInsert(
              "INSERT INTO user_permissions (user_id, permission_id, status) VALUES (?, ?, ?)", userId, pid, status);
        }
      }
      return null;
    });
  }

  private static void resetPermissionsToRole(int userId, int roleId) {
    saveUserPermissions(userId, rolePermissions(roleId));
  }
}
