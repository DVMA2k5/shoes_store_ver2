package com.shoesstore;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import com.shoesstore.dao.DatabaseConnection;
import com.shoesstore.service.SchemaUpdater;
import com.shoesstore.ui.LoginFrame;
import com.shoesstore.ui.UI;

public class Application {

  public static void main(String[] args) {
    // Apache POI dùng log4j-api nhưng không kèm bộ ghi log: dùng bộ ghi đơn giản để tránh cảnh báo khi xuất Excel
    System.setProperty("log4j2.loggerContextFactory", "org.apache.logging.log4j.simple.SimpleLoggerContextFactory");
    UI.setupTheme();
    Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
      e.printStackTrace();
      SwingUtilities.invokeLater(() -> UI.error(null, "Đã xảy ra lỗi: " + e.getMessage()));
    });
    SwingUtilities.invokeLater(() -> {
      try {
        DatabaseConnection.getInstance().getConnection();
        SchemaUpdater.run();
      } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(null,
            "Không thể khởi động ứng dụng.\n\n" + e.getMessage()
                + "\n\nHướng dẫn: bật MySQL (XAMPP), import file database/init/shoestore.sql\n"
                + "và kiểm tra thông tin kết nối trong database.properties.",
            "Lỗi kết nối CSDL", JOptionPane.ERROR_MESSAGE);
        System.exit(1);
        return;
      }
      new LoginFrame().setVisible(true);
    });
  }
}
