package services;

import java.util.regex.Pattern;

/** Các hàm kiểm tra dữ liệu đầu vào dùng chung. */
public final class Validation {

  private static final Pattern NAME = Pattern.compile("^[\\p{L}0-9\\s.,'&()\\-/]+$");
  private static final Pattern USERNAME = Pattern.compile("^[a-zA-Z0-9_.]{4,50}$");
  private static final Pattern PHONE = Pattern.compile("^0(3|5|7|8|9)\\d{8}$");
  private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9+_.\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$");

  private Validation() {
  }

  public static boolean isBlank(String s) {
    return s == null || s.trim().isEmpty();
  }

  public static boolean isValidName(String name) {
    return !isBlank(name) && NAME.matcher(name.trim()).matches();
  }

  /** Tên đăng nhập: 4-50 ký tự, gồm chữ không dấu, số, dấu chấm hoặc gạch dưới. */
  public static boolean isValidUsername(String username) {
    return username != null && USERNAME.matcher(username).matches();
  }

  /** Mật khẩu: tối thiểu 6 ký tự, có ít nhất 1 chữ cái và 1 chữ số. */
  public static boolean isValidPassword(String password) {
    return password != null && password.length() >= 6
        && password.chars().anyMatch(Character::isLetter)
        && password.chars().anyMatch(Character::isDigit);
  }

  /** Số điện thoại di động Việt Nam 10 số: 03x, 05x, 07x, 08x, 09x. */
  public static boolean isValidPhoneNumber(String phone) {
    return phone != null && PHONE.matcher(phone.trim()).matches();
  }

  public static boolean isValidEmail(String email) {
    return email != null && EMAIL.matcher(email.trim()).matches();
  }

  public static boolean isValidPrice(String input) {
    Double v = parseMoney(input);
    return v != null && v > 0;
  }

  public static boolean isValidAddress(String address) {
    return !isBlank(address) && address.trim().length() <= 100;
  }

  public static boolean isValidProductQuantity(String quantity) {
    try {
      return Integer.parseInt(quantity.trim()) >= 0;
    } catch (Exception e) {
      return false;
    }
  }

  /** Đọc số tiền người dùng nhập, chấp nhận dấu phân cách hàng nghìn "1.200.000" hoặc "1,200,000". */
  public static Double parseMoney(String input) {
    if (isBlank(input)) {
      return null;
    }
    String cleaned = input.trim().replace(".", "").replace(",", "").replace(" ", "").replace("đ", "");
    try {
      return Double.parseDouble(cleaned);
    } catch (NumberFormatException e) {
      return null;
    }
  }

  public static Integer parseInt(String input) {
    if (isBlank(input)) {
      return null;
    }
    try {
      return Integer.parseInt(input.trim());
    } catch (NumberFormatException e) {
      return null;
    }
  }
}
