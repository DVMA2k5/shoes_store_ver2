package services;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.Date;
import java.util.Locale;

/** Định dạng tiền và ngày giờ theo kiểu Việt Nam. */
public final class Formatter {

  private static final DecimalFormatSymbols VN = new DecimalFormatSymbols(Locale.forLanguageTag("vi-VN"));
  private static final ThreadLocal<DecimalFormat> NUMBER = ThreadLocal
      .withInitial(() -> new DecimalFormat("#,##0", VN));

  public static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
  public static final DateTimeFormatter DATE_TIME = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

  private Formatter() {
  }

  /** 1250000 -> "1.250.000 đ" */
  public static String money(double value) {
    return NUMBER.get().format(Math.round(value)) + " đ";
  }

  /** 1250000 -> "1.250.000" */
  public static String number(double value) {
    return NUMBER.get().format(Math.round(value));
  }

  /** Rút gọn số tiền lớn: 1.250.000 -> "1,25 tr", 2.000.000.000 -> "2 tỷ". */
  public static String shortMoney(double value) {
    double abs = Math.abs(value);
    DecimalFormat f = new DecimalFormat("#,##0.##", VN);
    if (abs >= 1_000_000_000) {
      return f.format(value / 1_000_000_000) + " tỷ";
    }
    if (abs >= 1_000_000) {
      return f.format(value / 1_000_000) + " tr";
    }
    if (abs >= 1_000) {
      return f.format(value / 1_000) + "k";
    }
    return f.format(value);
  }

  public static String dateTime(Date date) {
    if (date == null) {
      return "";
    }
    return new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(date);
  }

  public static String date(Date date) {
    if (date == null) {
      return "";
    }
    return new java.text.SimpleDateFormat("dd/MM/yyyy").format(date);
  }
}
