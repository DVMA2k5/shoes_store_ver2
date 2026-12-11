package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.shoesstore.bus.UserBUS;
import com.shoesstore.enums.UserStatus;
import com.shoesstore.models.UserModel;
import com.shoesstore.service.UserService;
import com.shoesstore.ui.FormPanel;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;

import services.Authentication;

/** Quản lý nhân viên. */
public class EmployeePage extends Page {

  private final JTextField txtSearch = UI.searchField("Tìm theo tên, tài khoản, SĐT...");
  private final JComboBox<String> cbRole = new JComboBox<>(
      new String[] { "Tất cả chức vụ", "Quản trị viên", "Quản lý", "Nhân viên" });
  private final RowTableModel<UserModel> model;
  private final JTable table;
  private List<UserModel> all = List.of();

  public EmployeePage() {
    model = RowTableModel.<UserModel>builder()
        .col("Mã", Integer.class, UserModel::getId)
        .col("Họ tên", UserModel::getName)
        .col("Tài khoản", UserModel::getUsername)
        .col("Chức vụ", u -> Authentication.roleDisplayName(u.getRoleId()))
        .col("Giới tính", u -> u.getGender() == 1 ? "Nam" : "Nữ")
        .col("Điện thoại", UserModel::getPhone)
        .col("Email", UserModel::getEmail)
        .col("Địa chỉ", UserModel::getAddress)
        .col("Trạng thái", u -> switch (u.getUserStatus()) {
          case ACTIVE -> "Đang làm việc";
          case BANNED -> "Đã khóa";
          default -> "Chưa kích hoạt";
        })
        .build();
    table = UI.table(model);
    UI.setColumnWidths(table, 50, 160, 120, 110, 70, 110, 190, 200, 110);
    table.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
          edit();
        }
      }
    });
    txtSearch.getDocument().addDocumentListener(new DocumentListener() {
      public void insertUpdate(DocumentEvent e) {
        filter();
      }

      public void removeUpdate(DocumentEvent e) {
        filter();
      }

      public void changedUpdate(DocumentEvent e) {
        filter();
      }
    });
    cbRole.addActionListener(e -> filter());

    JButton add = UI.primaryButton("+ Thêm nhân viên");
    add.addActionListener(e -> openDialog(null));
    JButton edit = UI.button("Sửa");
    edit.addActionListener(e -> edit());
    JButton lock = UI.button("Khóa / Mở khóa");
    lock.addActionListener(e -> toggleLock());
    JButton reset = UI.button("Đặt lại mật khẩu");
    reset.addActionListener(e -> resetPassword());
    JButton excel = UI.button("Xuất Excel");
    excel.addActionListener(e -> UI.exportTableToExcel(this, table, "NhanVien", "danh-sach-nhan-vien"));
    add(UI.toolbar(UI.row(FlowLayout.LEFT, txtSearch, cbRole), UI.row(FlowLayout.RIGHT, excel, reset, lock, edit, add)),
        BorderLayout.NORTH);
    add(UI.scroll(table), BorderLayout.CENTER);
  }

  @Override
  public String getTitle() {
    return "Nhân viên";
  }

  @Override
  public void reload() {
    UserBUS.getInstance().refreshData();
    all = UserBUS.getInstance().getAllModels();
    filter();
  }

  private void filter() {
    String kw = txtSearch.getText().trim().toLowerCase();
    int role = cbRole.getSelectedIndex();
    model.setRows(all.stream()
        .filter(u -> kw.isEmpty() || u.getName().toLowerCase().contains(kw) || u.getUsername().toLowerCase().contains(kw)
            || u.getPhone().contains(kw) || u.getEmail().toLowerCase().contains(kw))
        .filter(u -> role == 0 || u.getRoleId() == role)
        .collect(Collectors.toList()));
  }

  private UserModel selected() {
    UserModel u = model.getRow(UI.selectedModelRow(table));
    if (u == null) {
      UI.info(this, "Hãy chọn một nhân viên.");
    }
    return u;
  }

  private boolean canManage(UserModel u) {
    if (u.getRoleId() == Authentication.ROLE_ADMIN && !Authentication.isAdmin()) {
      UI.warn(this, "Chỉ quản trị viên mới được thay đổi tài khoản quản trị viên.");
      return false;
    }
    return true;
  }

  private void edit() {
    UserModel u = selected();
    if (u != null && canManage(u)) {
      openDialog(u);
    }
  }

  private void toggleLock() {
    UserModel u = selected();
    if (u == null || !canManage(u)) {
      return;
    }
    if (u.getId() == Authentication.getCurrentUser().getId()) {
      UI.warn(this, "Bạn không thể tự khóa tài khoản của mình.");
      return;
    }
    boolean locked = u.getUserStatus() == UserStatus.BANNED;
    String msg = locked ? "Mở khóa tài khoản \"" + u.getUsername() + "\"?"
        : "Khóa tài khoản \"" + u.getUsername() + "\"? Nhân viên sẽ không đăng nhập được nữa.";
    if (UI.confirm(this, msg)
        && UI.tryRun(this, () -> UserService.setStatus(u.getId(), locked ? UserStatus.ACTIVE : UserStatus.BANNED))) {
      reload();
    }
  }

  private void resetPassword() {
    UserModel u = selected();
    if (u == null || !canManage(u)) {
      return;
    }
    JPasswordField p1 = new JPasswordField();
    JPasswordField p2 = new JPasswordField();
    FormPanel f = new FormPanel();
    f.add("Mật khẩu mới", p1).add("Nhập lại", p2);
    int r = javax.swing.JOptionPane.showConfirmDialog(this, f, "Đặt lại mật khẩu cho " + u.getUsername(),
        javax.swing.JOptionPane.OK_CANCEL_OPTION, javax.swing.JOptionPane.PLAIN_MESSAGE);
    if (r != javax.swing.JOptionPane.OK_OPTION) {
      return;
    }
    String a = new String(p1.getPassword());
    if (!a.equals(new String(p2.getPassword()))) {
      UI.warn(this, "Hai mật khẩu không khớp.");
      return;
    }
    if (UI.tryRun(this, () -> UserService.resetPassword(u.getId(), a))) {
      UI.info(this, "Đã đặt lại mật khẩu cho " + u.getUsername() + ".");
    }
  }

  private void openDialog(UserModel u) {
    boolean isNew = u == null;
    JDialog d = new JDialog(UI.windowOf(this), isNew ? "Thêm nhân viên" : "Sửa nhân viên",
        JDialog.ModalityType.APPLICATION_MODAL);
    JTextField name = UI.textField("Họ và tên");
    JTextField username = UI.textField("4-50 ký tự, không dấu");
    JPasswordField password = new JPasswordField();
    JTextField phone = UI.textField("VD: 0901234567");
    JTextField email = UI.textField("VD: nhanvien@gmail.com");
    JTextField address = UI.textField("Địa chỉ");
    JComboBox<String> gender = new JComboBox<>(new String[] { "Nữ", "Nam" });
    JComboBox<String> role = new JComboBox<>(new String[] { "Quản trị viên", "Quản lý", "Nhân viên" });
    role.setSelectedIndex(2);
    gender.setSelectedIndex(1);
    if (!Authentication.isAdmin()) {
      role.removeItemAt(0); // quản lý không được tạo quản trị viên
    }
    FormPanel form = new FormPanel();
    form.addRequired("Họ tên", name).addRequired("Tên đăng nhập", username);
    if (isNew) {
      form.addRequired("Mật khẩu", password);
    }
    form.add("Giới tính", gender).addRequired("Điện thoại", phone).addRequired("Email", email)
        .addRequired("Địa chỉ", address).addRequired("Chức vụ", role);
    if (!isNew) {
      name.setText(u.getName());
      username.setText(u.getUsername());
      phone.setText(u.getPhone());
      email.setText(u.getEmail());
      address.setText(u.getAddress());
      gender.setSelectedIndex(u.getGender() == 1 ? 1 : 0);
      String roleName = Authentication.roleDisplayName(u.getRoleId());
      role.setSelectedItem(roleName);
      form.addFull(UI.muted("Đổi chức vụ sẽ đặt lại quyền của nhân viên theo chức vụ mới."));
    } else {
      form.addFull(UI.muted("Quyền truy cập được gán tự động theo chức vụ (có thể chỉnh ở mục Phân quyền)."));
    }
    JButton ok = UI.primaryButton("Lưu");
    JButton cancel = UI.button("Hủy");
    cancel.addActionListener(e -> d.dispose());
    ok.addActionListener(e -> {
      UserModel m = isNew ? new UserModel()
          : new UserModel(u.getId(), u.getUsername(), u.getPassword(), u.getEmail(), u.getName(), u.getPhone(),
              u.getAddress(), u.getGender(), u.getImage(), u.getRoleId(), u.getUserStatus());
      m.setName(name.getText());
      m.setUsername(username.getText());
      m.setPhone(phone.getText());
      m.setEmail(email.getText());
      m.setAddress(address.getText());
      m.setGender(gender.getSelectedIndex());
      String sel = (String) role.getSelectedItem();
      m.setRoleId("Quản trị viên".equals(sel) ? 1 : "Quản lý".equals(sel) ? 2 : 3);
      if (!isNew && m.getId() == Authentication.getCurrentUser().getId()
          && m.getRoleId() != Authentication.getCurrentUser().getRoleId()) {
        UI.warn(d, "Bạn không thể tự thay đổi chức vụ của mình.");
        m.setRoleId(Authentication.getCurrentUser().getRoleId());
        return;
      }
      if (UI.tryRun(d, () -> {
        if (isNew) {
          UserService.create(m, new String(password.getPassword()));
        } else {
          UserService.update(m);
        }
      })) {
        d.dispose();
        reload();
      }
    });
    JPanel root = new JPanel(new BorderLayout(0, 10));
    root.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
    root.add(form, BorderLayout.CENTER);
    root.add(UI.row(FlowLayout.RIGHT, cancel, ok), BorderLayout.SOUTH);
    d.getRootPane().setDefaultButton(ok);
    d.setContentPane(root);
    d.pack();
    d.setLocationRelativeTo(this);
    d.setVisible(true);
  }
}
