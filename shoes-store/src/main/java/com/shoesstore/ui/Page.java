package com.shoesstore.ui;

import java.awt.BorderLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

/**
 * Một màn hình chức năng hiển thị trong vùng nội dung của cửa sổ chính.
 */
public abstract class Page extends JPanel {

  protected Page() {
    super(new BorderLayout());
    setBackground(UI.BG);
    setBorder(BorderFactory.createEmptyBorder(16, 18, 16, 18));
  }

  /** Tiêu đề hiển thị trên thanh header. */
  public abstract String getTitle();

  /** Được gọi mỗi khi người dùng mở màn hình: nạp lại dữ liệu mới nhất. */
  public abstract void reload();
}
