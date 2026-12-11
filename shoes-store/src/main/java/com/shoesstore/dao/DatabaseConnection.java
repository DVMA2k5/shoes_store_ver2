package com.shoesstore.dao;

import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * Quản lý kết nối tới Microsoft SQL Server dùng chung cho toàn ứng dụng.
 *
 * Cấu hình đọc theo thứ tự ưu tiên:
 * 1. System property (db.url hoặc db.server, db.instance, db.port, db.name, db.user, db.password) – dùng khi kiểm thử
 * 2. File {@code database.properties} đặt cạnh nơi chạy ứng dụng (dễ sửa khi đã đóng gói jar)
 * 3. File {@code config/database.properties} trong classpath
 *
 * Để trống {@code user} sẽ đăng nhập bằng tài khoản Windows (giống SSMS, "Windows Authentication").
 * Để trống {@code port} sẽ tự dò cổng TCP của instance (ví dụ SQLEXPRESS) trong registry Windows.
 */
public class DatabaseConnection {

  /** Tên file DLL xác thực Windows của mssql-jdbc (phải khớp phiên bản driver trong pom.xml). */
  private static final String AUTH_DLL = "mssql-jdbc_auth-12.8.1.x64.dll";

  private static DatabaseConnection instance;

  private Connection connection;
  private final String url;
  private final String user;
  private final String password;
  private final boolean integratedSecurity;
  private int transactionDepth = 0;

  private DatabaseConnection() {
    Properties props = loadProperties();
    this.user = setting(props, "user", "").trim();
    this.password = setting(props, "password", "");
    String explicitUrl = setting(props, "url", "").trim();
    this.url = explicitUrl.isEmpty() ? buildUrl(props, user.isEmpty()) : explicitUrl;
    this.integratedSecurity = url.toLowerCase().contains("integratedsecurity=true");
  }

  public static synchronized DatabaseConnection getInstance() {
    if (instance == null) {
      instance = new DatabaseConnection();
    }
    return instance;
  }

  private static String setting(Properties props, String key, String def) {
    String v = System.getProperty("db." + key);
    if (v == null) {
      v = props.getProperty(key);
    }
    return v == null ? def : v;
  }

  private static Properties loadProperties() {
    Properties props = new Properties();
    Path external = Paths.get("database.properties");
    try {
      if (Files.isRegularFile(external)) {
        try (Reader reader = Files.newBufferedReader(external, StandardCharsets.UTF_8)) {
          props.load(reader);
          return props;
        }
      }
      try (InputStream in = DatabaseConnection.class.getResourceAsStream("/config/database.properties")) {
        if (in != null) {
          props.load(new java.io.InputStreamReader(in, StandardCharsets.UTF_8));
        }
      }
    } catch (Exception e) {
      e.printStackTrace();
    }
    return props;
  }

  /** Ghép chuỗi kết nối JDBC cho SQL Server từ các khóa server / instance / port / database. */
  private static String buildUrl(Properties props, boolean windowsAuth) {
    String server = setting(props, "server", "localhost").trim();
    String inst = setting(props, "instance", "").trim();
    String port = setting(props, "port", "").trim();
    String database = setting(props, "name", setting(props, "database", "ShoesStore")).trim();
    // Cho phép ghi server=localhost\SQLEXPRESS
    int slash = server.indexOf('\\');
    if (slash > 0) {
      if (inst.isEmpty()) {
        inst = server.substring(slash + 1);
      }
      server = server.substring(0, slash);
    }
    if (port.isEmpty() && !inst.isEmpty()) {
      port = SqlServerPortFinder.find(server, inst);
    }
    StringBuilder sb = new StringBuilder("jdbc:sqlserver://").append(server);
    if (!port.isEmpty()) {
      sb.append(':').append(port);
    } else if (!inst.isEmpty()) {
      sb.append(";instanceName=").append(inst); // cần dịch vụ SQL Server Browser
    }
    sb.append(";databaseName=").append(database)
        .append(";encrypt=false;trustServerCertificate=true;loginTimeout=10");
    if (windowsAuth) {
      sb.append(";integratedSecurity=true");
    }
    return sb.toString();
  }

  /** Chép DLL xác thực Windows ra thư mục chạy (nằm trong java.library.path mặc định trên Windows). */
  private static void ensureAuthDll() {
    Path target = Paths.get(System.getProperty("user.dir"), AUTH_DLL);
    if (Files.isRegularFile(target)) {
      return;
    }
    try (InputStream in = DatabaseConnection.class.getResourceAsStream("/native/" + AUTH_DLL)) {
      if (in != null) {
        Files.copy(in, target);
      }
    } catch (Exception e) {
      System.err.println("Không chép được " + AUTH_DLL + ": " + e.getMessage());
    }
  }

  public String getUrl() {
    return url;
  }

  /**
   * Trả về kết nối đang mở, tự mở lại nếu đã bị đóng.
   *
   * @throws IllegalStateException nếu không kết nối được tới CSDL
   */
  public synchronized Connection getConnection() {
    try {
      if (connection == null || connection.isClosed() || !connection.isValid(2)) {
        if (integratedSecurity) {
          ensureAuthDll();
          connection = DriverManager.getConnection(url);
        } else {
          connection = DriverManager.getConnection(url, user, password);
        }
        transactionDepth = 0;
      }
      return connection;
    } catch (SQLException e) {
      throw new IllegalStateException(
          "Không thể kết nối SQL Server (" + url + ").\n"
              + "Hãy kiểm tra SQL Server đang chạy, đã tạo CSDL bằng database/shoesstore_sqlserver.sql "
              + "và cấu hình trong database.properties.\n\nChi tiết: " + e.getMessage(),
          e);
    }
  }

  public static PreparedStatement getPreparedStatement(String sql, Object... args) throws SQLException {
    PreparedStatement ps = getInstance().getConnection().prepareStatement(sql);
    bind(ps, args);
    return ps;
  }

  private static void bind(PreparedStatement ps, Object... args) throws SQLException {
    if (args == null) {
      return;
    }
    for (int i = 0; i < args.length; i++) {
      Object arg = args[i];
      if (arg instanceof Enum<?> e) {
        ps.setObject(i + 1, e.name().toLowerCase());
      } else {
        ps.setObject(i + 1, arg);
      }
    }
  }

  /**
   * Thực thi câu truy vấn SELECT. Statement sẽ tự đóng khi ResultSet được đóng.
   */
  public static ResultSet executeQuery(String sql, Object... args) throws SQLException {
    PreparedStatement ps = getPreparedStatement(sql, args);
    ps.closeOnCompletion();
    return ps.executeQuery();
  }

  /** Thực thi UPDATE/DELETE, trả về số dòng bị ảnh hưởng. */
  public static int executeUpdate(String sql, Object... args) throws SQLException {
    try (PreparedStatement ps = getPreparedStatement(sql, args)) {
      return ps.executeUpdate();
    }
  }

  /** Thực thi INSERT và trả về khóa chính tự tăng vừa sinh ra (hoặc -1 nếu không có). */
  public static int executeInsert(String sql, Object... args) throws SQLException {
    try (PreparedStatement ps = getInstance().getConnection().prepareStatement(sql,
        Statement.RETURN_GENERATED_KEYS)) {
      bind(ps, args);
      ps.executeUpdate();
      try (ResultSet keys = ps.getGeneratedKeys()) {
        return keys.next() ? keys.getInt(1) : -1;
      }
    }
  }

  /** Lấy một giá trị số duy nhất (COUNT, SUM...). */
  public static double queryScalar(String sql, Object... args) throws SQLException {
    try (ResultSet rs = executeQuery(sql, args)) {
      return rs.next() ? rs.getDouble(1) : 0;
    }
  }

  public static void closeConnection() {
    DatabaseConnection db = getInstance();
    try {
      if (db.connection != null && !db.connection.isClosed()) {
        db.connection.close();
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
  }

  public boolean checkConnection() {
    try {
      return getConnection() != null;
    } catch (IllegalStateException e) {
      return false;
    }
  }

  // ------------------------------------------------------------------ transaction

  @FunctionalInterface
  public interface SqlWork<T> {
    T run() throws Exception;
  }

  /**
   * Chạy một khối lệnh trong transaction: commit nếu thành công, rollback nếu có lỗi.
   * Hỗ trợ lồng nhau (chỉ transaction ngoài cùng mới commit).
   */
  public static <T> T inTransaction(SqlWork<T> work) {
    DatabaseConnection db = getInstance();
    Connection conn = db.getConnection();
    boolean outermost = db.transactionDepth == 0;
    try {
      if (outermost) {
        conn.setAutoCommit(false);
      }
      db.transactionDepth++;
      T result = work.run();
      db.transactionDepth--;
      if (outermost) {
        conn.commit();
      }
      return result;
    } catch (Exception e) {
      db.transactionDepth = Math.max(0, db.transactionDepth - 1);
      if (outermost) {
        try {
          conn.rollback();
        } catch (SQLException ex) {
          e.addSuppressed(ex);
        }
      }
      if (e instanceof RuntimeException re) {
        throw re;
      }
      throw new IllegalStateException(e.getMessage(), e);
    } finally {
      if (outermost) {
        try {
          conn.setAutoCommit(true);
        } catch (SQLException ignored) {
          // kết nối đã hỏng, lần gọi sau sẽ tự mở lại
        }
        db.transactionDepth = 0;
      }
    }
  }

  public void beginTransaction() {
    try {
      getConnection().setAutoCommit(false);
    } catch (SQLException e) {
      throw new IllegalStateException(e);
    }
  }

  public void endTransaction() {
    try {
      getConnection().commit();
      getConnection().setAutoCommit(true);
    } catch (SQLException e) {
      throw new IllegalStateException(e);
    }
  }

  public void rollbackTransaction() {
    try {
      getConnection().rollback();
      getConnection().setAutoCommit(true);
    } catch (SQLException e) {
      throw new IllegalStateException(e);
    }
  }
}
