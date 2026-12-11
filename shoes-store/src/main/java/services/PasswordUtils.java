package services;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordUtils {

  private static final int BCRYPT_WORKLOAD = 10;

  private PasswordUtils() {
  }

  public static String hashPassword(String plainTextPassword) {
    return BCrypt.hashpw(plainTextPassword, BCrypt.gensalt(BCRYPT_WORKLOAD));
  }

  /** Mật khẩu đã được băm bằng BCrypt hay chưa (dữ liệu cũ có thể còn lưu dạng thô). */
  public static boolean isHashed(String stored) {
    return stored != null && stored.matches("^\\$2[aby]?\\$\\d{2}\\$.{53}$");
  }

  /**
   * So khớp mật khẩu. Hỗ trợ cả dữ liệu cũ lưu mật khẩu thô (sẽ được nâng cấp lên BCrypt
   * ngay sau lần đăng nhập thành công đầu tiên).
   */
  public static boolean checkPassword(String plainTextPassword, String stored) {
    if (plainTextPassword == null || stored == null) {
      return false;
    }
    if (isHashed(stored)) {
      try {
        return BCrypt.checkpw(plainTextPassword, stored);
      } catch (IllegalArgumentException e) {
        return false;
      }
    }
    return stored.equals(plainTextPassword);
  }
}
