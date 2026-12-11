package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;

import com.shoesstore.models.UserModel;
import com.shoesstore.service.UserService;
import com.shoesstore.ui.FormPanel;
import com.shoesstore.ui.UI;

import services.Authentication;

/** Thông tin tài khoản của người đang đăng nhập và đổi mật khẩu. */
public class AccountDialog extends JDialog {

  public AccountDialog(Component parent) {
    super(UI.windowOf(parent), "Tài khoản của tôi", ModalityType.APPLICATION_MODAL);
    JTabbedPane tabs = new JTabbedPane();
    tabs.addTab("Thông tin cá nhân", profileTab());
    tabs.addTab("Đổi mật khẩu", passwordTab());
    JPanel root = new JPanel(new BorderLayout());
    root.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    root.add(tabs);
    setContentPane(root);
    pack();
    setLocationRelativeTo(parent);
  }

  private JPanel profileTab() {
    UserModel u = Authentication.getCurrentUser();
    JTextField name = UI.textField(null);
    JTextField phone = UI.textField(null);
    JTextField email = UI.textField(null);
    JTextField address = UI.textField(null);
    JComboBox<String> gender = new JComboBox<>(new String[] { "Nữ", "Nam" });
    JTextField username = UI.textField(null);
    JTextField role = UI.textField(null);
    username.setText(u.getUsername());
    username.setEditable(false);
    role.setText(Authentication.roleDisplayName(u.getRoleId()));
    role.setEditable(false);
    name.setText(u.getName());
    phone.setText(u.getPhone());
    email.setText(u.getEmail());
    address.setText(u.getAddress());
    gender.setSelectedIndex(u.getGender() == 1 ? 1 : 0);
    FormPanel f = new FormPanel();
    f.add("Tên đăng nhập", username).add("Chức vụ", role).addRequired("Họ tên", name).add("Giới tính", gender)
        .addRequired("Điện thoại", phone).addRequired("Email", email).addRequired("Địa chỉ", address);
    JButton save = UI.primaryButton("Lưu thông tin");
    save.addActionListener(e -> {
      UserModel m = new UserModel(u.getId(), u.getUsername(), u.getPassword(), email.getText(), name.getText(),
          phone.getText(), address.getText(), gender.getSelectedIndex(), u.getImage(), u.getRoleId(),
          u.getUserStatus());
      if (UI.tryRun(this, () -> UserService.updateProfile(m))) {
        u.setName(m.getName());
        u.setPhone(m.getPhone());
        u.setEmail(m.getEmail());
        u.setAddress(m.getAddress());
        u.setGender(m.getGender());
        UI.info(this, "Đã cập nhật thông tin. Tên hiển thị sẽ đổi ở lần đăng nhập sau.");
      }
    });
    return wrap(f, save);
  }

  private JPanel passwordTab() {
    JPasswordField oldP = new JPasswordField();
    JPasswordField newP = new JPasswordField();
    JPasswordField again = new JPasswordField();
    FormPanel f = new FormPanel();
    f.addRequired("Mật khẩu hiện tại", oldP).addRequired("Mật khẩu mới", newP).addRequired("Nhập lại mật khẩu mới",
        again);
    f.addFull(UI.muted("Mật khẩu tối thiểu 6 ký tự, gồm cả chữ và số."));
    JButton save = UI.primaryButton("Đổi mật khẩu");
    save.addActionListener(e -> {
      String n = new String(newP.getPassword());
      if (!n.equals(new String(again.getPassword()))) {
        UI.warn(this, "Mật khẩu nhập lại không khớp.");
        return;
      }
      if (UI.tryRun(this, () -> Authentication.changePassword(new String(oldP.getPassword()), n))) {
        UI.info(this, "Đổi mật khẩu thành công.");
        oldP.setText("");
        newP.setText("");
        again.setText("");
      }
    });
    return wrap(f, save);
  }

  private JPanel wrap(FormPanel form, JButton action) {
    JPanel p = new JPanel(new BorderLayout(0, 10));
    p.setBorder(BorderFactory.createEmptyBorder(14, 14, 10, 14));
    p.add(form, BorderLayout.CENTER);
    JButton close = UI.button("Đóng");
    close.addActionListener(e -> dispose());
    p.add(UI.row(FlowLayout.RIGHT, close, action), BorderLayout.SOUTH);
    return p;
  }
}
