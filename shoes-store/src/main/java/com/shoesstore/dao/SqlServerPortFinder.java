package com.shoesstore.dao;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Tìm cổng TCP của một instance SQL Server cài trên máy này (ví dụ SQLEXPRESS).
 *
 * SQL Server Express mặc định dùng cổng động (thay đổi sau mỗi lần khởi động lại) và tắt dịch vụ
 * SQL Server Browser, nên JDBC không tự tìm được instance. Lớp này đọc cổng trong registry Windows
 * (giống thông tin trong SQL Server Configuration Manager → TCP/IP → IPAll).
 */
final class SqlServerPortFinder {

  private static final String ROOT = "HKLM\\SOFTWARE\\Microsoft\\Microsoft SQL Server";

  private SqlServerPortFinder() {
  }

  /** Trả về cổng (chuỗi số) hoặc chuỗi rỗng nếu không tìm được. */
  static String find(String server, String instanceName) {
    if (!isLocal(server) || !System.getProperty("os.name", "").toLowerCase().contains("win")) {
      return "";
    }
    try {
      String instanceId = regValue(ROOT + "\\Instance Names\\SQL", instanceName);
      if (instanceId.isEmpty()) {
        return "";
      }
      String key = ROOT + "\\" + instanceId + "\\MSSQLServer\\SuperSocketNetLib\\Tcp\\IPAll";
      String port = firstPort(regValue(key, "TcpPort"));
      if (port.isEmpty()) {
        port = firstPort(regValue(key, "TcpDynamicPorts"));
      }
      return port;
    } catch (Exception e) {
      return "";
    }
  }

  private static boolean isLocal(String server) {
    String s = server.trim().toLowerCase();
    return s.equals("localhost") || s.equals(".") || s.equals("127.0.0.1") || s.equals("(local)")
        || s.equalsIgnoreCase(System.getenv().getOrDefault("COMPUTERNAME", "#"));
  }

  private static String firstPort(String value) {
    String v = value.split(",")[0].trim();
    return v.matches("\\d+") && !v.equals("0") ? v : "";
  }

  /** Đọc một giá trị REG_SZ bằng lệnh reg.exe có sẵn trên Windows. */
  private static String regValue(String key, String name) throws Exception {
    Process p = new ProcessBuilder(List.of("reg", "query", key, "/v", name)).redirectErrorStream(true).start();
    StringBuilder out = new StringBuilder();
    try (BufferedReader r = new BufferedReader(new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8))) {
      String line;
      while ((line = r.readLine()) != null) {
        out.append(line).append('\n');
      }
    }
    p.waitFor(5, TimeUnit.SECONDS);
    for (String line : out.toString().split("\n")) {
      String t = line.trim();
      if (t.regionMatches(true, 0, name, 0, name.length()) && t.contains("REG_SZ")) {
        return t.substring(t.indexOf("REG_SZ") + 6).trim();
      }
    }
    return "";
  }
}
