package com.shoesstore.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;

import com.formdev.flatlaf.FlatClientProperties;

import services.Authentication;

/** Màn hình đăng nhập. */
public class LoginFrame extends JFrame {

  private final JTextField txtUsername = UI.textField("Tên đăng nhập");
  private final JPasswordField txtPassword = new JPasswordField();
  private final JLabel lblError = new JLabel(" ");

  public LoginFrame() {
    super("Đăng nhập - Shoes Store");
    setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
    setSize(900, 540);
    setMinimumSize(new Dimension(780, 480));
    setLocationRelativeTo(null);
    setLayout(new BorderLayout());
    add(new BrandPanel(), BorderLayout.WEST);
    add(buildForm(), BorderLayout.CENTER);
  }

  private JPanel buildForm() {
    JPanel wrap = new JPanel(new GridBagLayout());
    wrap.setBackground(Color.WHITE);

    JPanel form = new JPanel(new GridBagLayout());
    form.setOpaque(false);
    GridBagConstraints c = new GridBagConstraints();
    c.gridx = 0;
    c.fill = GridBagConstraints.HORIZONTAL;
    c.weightx = 1;

    JLabel title = new JLabel("Đăng nhập");
    title.setFont(UI.font(Font.BOLD, 26));
    title.setForeground(UI.TEXT);
    c.gridy = 0;
    c.insets = new Insets(0, 0, 4, 0);
    form.add(title, c);

    JLabel sub = UI.muted("Chào mừng trở lại! Vui lòng đăng nhập để tiếp tục.");
    c.gridy = 1;
    c.insets = new Insets(0, 0, 24, 0);
    form.add(sub, c);

    c.gridy = 2;
    c.insets = new Insets(0, 0, 6, 0);
    form.add(UI.label("Tên đăng nhập"), c);
    txtUsername.setPreferredSize(new Dimension(320, 40));
    c.gridy = 3;
    c.insets = new Insets(0, 0, 14, 0);
    form.add(txtUsername, c);

    c.gridy = 4;
    c.insets = new Insets(0, 0, 6, 0);
    form.add(UI.label("Mật khẩu"), c);
    txtPassword.setPreferredSize(new Dimension(320, 40));
    txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Mật khẩu");
    txtPassword.putClientProperty(FlatClientProperties.STYLE, "showRevealButton:true");
    c.gridy = 5;
    c.insets = new Insets(0, 0, 8, 0);
    form.add(txtPassword, c);

    lblError.setForeground(UI.DANGER);
    c.gridy = 6;
    c.insets = new Insets(0, 0, 12, 0);
    form.add(lblError, c);

    JButton btnLogin = UI.primaryButton("Đăng nhập");
    btnLogin.setPreferredSize(new Dimension(320, 42));
    btnLogin.addActionListener(e -> doLogin());
    c.gridy = 7;
    c.insets = new Insets(0, 0, 0, 0);
    form.add(btnLogin, c);

    getRootPane().setDefaultButton(btnLogin);
    wrap.add(form);
    return wrap;
  }

  private void doLogin() {
    lblError.setText(" ");
    try {
      Authentication.login(txtUsername.getText(), new String(txtPassword.getPassword()));
    } catch (Exception ex) {
      lblError.setText(ex.getMessage());
      txtPassword.setText("");
      txtPassword.requestFocusInWindow();
      return;
    }
    txtPassword.setText("");
    setVisible(false);
    MainFrame main = new MainFrame(this);
    main.setVisible(true);
  }

  /** Được gọi khi đăng xuất. */
  public void showAgain() {
    lblError.setText(" ");
    setVisible(true);
    SwingUtilities.invokeLater(txtPassword::requestFocusInWindow);
  }

  /** Khối thương hiệu bên trái (vẽ bằng code). */
  private static class BrandPanel extends JPanel {
    BrandPanel() {
      setPreferredSize(new Dimension(380, 0));
      setLayout(new GridBagLayout());
      setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
      JPanel box = new JPanel();
      box.setOpaque(false);
      box.setLayout(new javax.swing.BoxLayout(box, javax.swing.BoxLayout.Y_AXIS));
      JLabel name = new JLabel("SHOES STORE");
      name.setFont(UI.font(Font.BOLD, 30));
      name.setForeground(Color.WHITE);
      JLabel slogan = new JLabel("Hệ thống quản lý cửa hàng giày");
      slogan.setFont(UI.font(Font.PLAIN, 15));
      slogan.setForeground(new Color(219, 234, 254));
      JLabel feats = new JLabel("<html><div style='width:250px;color:#dbeafe;line-height:1.6'>"
          + "• Bán hàng nhanh, tích điểm khách hàng<br>"
          + "• Quản lý kho theo từng size<br>"
          + "• Khuyến mãi theo thương hiệu<br>"
          + "• Thống kê doanh thu trực quan</div></html>");
      feats.setFont(UI.font(Font.PLAIN, 13));
      name.setAlignmentX(LEFT_ALIGNMENT);
      slogan.setAlignmentX(LEFT_ALIGNMENT);
      feats.setAlignmentX(LEFT_ALIGNMENT);
      box.add(javax.swing.Box.createVerticalStrut(90));
      box.add(name);
      box.add(javax.swing.Box.createVerticalStrut(6));
      box.add(slogan);
      box.add(javax.swing.Box.createVerticalStrut(26));
      box.add(feats);
      add(box);
    }

    @Override
    protected void paintComponent(Graphics g) {
      Graphics2D g2 = (Graphics2D) g.create();
      g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g2.setPaint(new GradientPaint(0, 0, new Color(30, 64, 175), getWidth(), getHeight(), new Color(37, 99, 235)));
      g2.fillRect(0, 0, getWidth(), getHeight());
      g2.setColor(new Color(255, 255, 255, 25));
      g2.fillOval(-80, getHeight() - 220, 300, 300);
      g2.fillOval(getWidth() - 140, -60, 220, 220);
      // biểu tượng chiếc giày
      int x = 30;
      int y = 50;
      g2.setColor(Color.WHITE);
      g2.fillRoundRect(x, y, 46, 34, 20, 20);
      g2.fillRoundRect(x, y + 14, 82, 22, 20, 20);
      g2.setColor(new Color(191, 219, 254));
      g2.fillRoundRect(x - 2, y + 32, 86, 8, 8, 8);
      g2.dispose();
    }
  }
}
