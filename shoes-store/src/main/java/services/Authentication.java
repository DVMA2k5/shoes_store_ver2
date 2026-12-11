package services;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import javax.security.auth.login.LoginException;

import com.shoesstore.bus.RoleBUS;
import com.shoesstore.bus.UserBUS;
import com.shoesstore.dao.DataAccessException;
import com.shoesstore.dao.DatabaseConnection;
import com.shoesstore.dao.UserDAO;
import com.shoesstore.enums.UserStatus;
import com.shoesstore.models.RoleModel;
import com.shoesstore.models.UserModel;

/**
 * Quản lý phiên đăng nhập và quyền của người dùng hiện tại.
 */
public final class Authentication {

  public static final int ROLE_ADMIN = 1;
  public static final int ROLE_MANAGER = 2;
  public static final int ROLE_EMPLOYEE = 3;

  // Mã quyền trong bảng permissions
  public static final int PERM_PRODUCT = 1;
  public static final int PERM_WAREHOUSE = 2;
  public static final int PERM_ORDER = 3;
  public static final int PERM_EMPLOYEE = 4;
  public static final int PERM_CUSTOMER = 5;
  public static final int PERM_STATISTIC = 6;
  public static final int PERM_PERMISSION = 7;
  public static final int PERM_DISCOUNT = 8;

  private static UserModel currentUser;
  private static Set<Integer> permissions = Collections.emptySet();

  private Authentication() {
  }

  /**
   * Kiểm tra thông tin đăng nhập, trả về người dùng nếu hợp lệ.
   */
  public static UserModel login(String username, String password) throws LoginException {
    if (Validation.isBlank(username) || Validation.isBlank(password)) {
      throw new LoginException("Vui lòng nhập tên đăng nhập và mật khẩu.");
    }
    UserModel user = UserDAO.getInstance().getUserByUsername(username.trim());
    if (user == null || !PasswordUtils.checkPassword(password, user.getPassword())) {
      throw new LoginException("Tên đăng nhập hoặc mật khẩu không đúng.");
    }
    if (user.getUserStatus() == UserStatus.BANNED) {
      throw new LoginException("Tài khoản đã bị khóa. Vui lòng liên hệ quản trị viên.");
    }
    if (user.getUserStatus() == UserStatus.INACTIVE) {
      throw new LoginException("Tài khoản chưa được kích hoạt.");
    }
    // Nâng cấp mật khẩu lưu dạng thô (dữ liệu cũ) lên BCrypt
    if (!PasswordUtils.isHashed(user.getPassword())) {
      String hashed = PasswordUtils.hashPassword(password);
      try {
        DatabaseConnection.executeUpdate("UPDATE users SET password = ? WHERE id = ?", hashed, user.getId());
        user.setPassword(hashed);
      } catch (SQLException e) {
        e.printStackTrace();
      }
    }
    setCurrentUser(user);
    return user;
  }

  public static UserModel getCurrentUser() {
    return currentUser;
  }

  public static void setCurrentUser(UserModel user) {
    if (user == null) {
      throw new IllegalArgumentException("User is null");
    }
    if (user.getUserStatus() != UserStatus.ACTIVE) {
      throw new IllegalStateException("Tài khoản không hoạt động");
    }
    currentUser = user;
    reloadPermissions();
  }

  /** Đọc lại quyền đang được bật của người dùng hiện tại. */
  public static void reloadPermissions() {
    if (currentUser == null) {
      permissions = Collections.emptySet();
      return;
    }
    Set<Integer> set = new HashSet<>();
    try (ResultSet rs = DatabaseConnection.executeQuery(
        "SELECT permission_id FROM user_permissions WHERE user_id = ? AND status = 'active'", currentUser.getId())) {
      while (rs.next()) {
        set.add(rs.getInt(1));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    // Quản trị viên luôn có toàn quyền
    if (currentUser.getRoleId() == ROLE_ADMIN) {
      for (int i = PERM_PRODUCT; i <= PERM_DISCOUNT; i++) {
        set.add(i);
      }
    }
    permissions = Collections.unmodifiableSet(set);
  }

  public static void logout() {
    currentUser = null;
    permissions = Collections.emptySet();
    UserBUS.getInstance().refreshData();
  }

  public static boolean isLoggedIn() {
    return currentUser != null;
  }

  public static boolean hasPermission(int permissionId) {
    return permissions.contains(permissionId);
  }

  public static boolean isAdmin() {
    return currentUser != null && currentUser.getRoleId() == ROLE_ADMIN;
  }

  /** Quản trị viên hoặc quản lý: được thêm/sửa/xóa dữ liệu danh mục, hủy hóa đơn... */
  public static boolean isManagerOrAbove() {
    return currentUser != null
        && (currentUser.getRoleId() == ROLE_ADMIN || currentUser.getRoleId() == ROLE_MANAGER);
  }

  public static boolean isRole(String role) {
    if (currentUser == null) {
      return false;
    }
    RoleModel roleModel = RoleBUS.getInstance().getModelById(currentUser.getRoleId());
    return roleModel != null && roleModel.getName().equalsIgnoreCase(role);
  }

  public static String roleDisplayName(int roleId) {
    return switch (roleId) {
      case ROLE_ADMIN -> "Quản trị viên";
      case ROLE_MANAGER -> "Quản lý";
      case ROLE_EMPLOYEE -> "Nhân viên";
      default -> "Khác";
    };
  }

  /** Đổi mật khẩu của người dùng hiện tại. */
  public static void changePassword(String oldPassword, String newPassword) {
    if (currentUser == null) {
      throw new IllegalStateException("Chưa đăng nhập");
    }
    UserModel fresh = UserDAO.getInstance().getUserById(currentUser.getId());
    if (fresh == null || !PasswordUtils.checkPassword(oldPassword, fresh.getPassword())) {
      throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
    }
    if (!Validation.isValidPassword(newPassword)) {
      throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự, gồm cả chữ và số.");
    }
    String hashed = PasswordUtils.hashPassword(newPassword);
    try {
      DatabaseConnection.executeUpdate("UPDATE users SET password = ? WHERE id = ?", hashed, currentUser.getId());
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    currentUser.setPassword(hashed);
  }
}
