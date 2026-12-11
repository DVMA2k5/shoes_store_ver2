package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.JTable;

import com.shoesstore.bus.UserBUS;
import com.shoesstore.models.UserModel;
import com.shoesstore.service.UserService;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;

import services.Authentication;

/** Phân quyền theo chức vụ và theo từng người dùng. */
public class PermissionPage extends Page {

  private Map<Integer, String> permissions = new LinkedHashMap<>();

  // Theo chức vụ
  private final JComboBox<String> cbRole = new JComboBox<>(new String[] { "Quản trị viên", "Quản lý", "Nhân viên" });
  private final JPanel roleBoxes = new JPanel(new GridLayout(0, 2, 10, 8));
  private final JCheckBox chkApply = new JCheckBox("Áp dụng lại cho tất cả nhân viên thuộc chức vụ này", true);

  // Theo người dùng
  private final RowTableModel<UserModel> userModel = RowTableModel.<UserModel>builder()
      .col("Mã", Integer.class, UserModel::getId)
      .col("Họ tên", UserModel::getName)
      .col("Tài khoản", UserModel::getUsername)
      .col("Chức vụ", u -> Authentication.roleDisplayName(u.getRoleId()))
      .build();
  private final JTable userTable = UI.table(userModel);
  private final JPanel userBoxes = new JPanel(new GridLayout(0, 1, 6, 6));
  private final JLabel lblUser = UI.muted("Chọn một người dùng ở danh sách bên trái.");

  public PermissionPage() {
    JTabbedPane tabs = new JTabbedPane();
    tabs.addTab("Theo chức vụ", buildRoleTab());
    tabs.addTab("Theo người dùng", buildUserTab());
    add(tabs, BorderLayout.CENTER);
  }

  @Override
  public String getTitle() {
    return "Phân quyền";
  }

  @Override
  public void reload() {
    permissions = UserService.allPermissions();
    loadRole();
    UserBUS.getInstance().refreshData();
    userModel.setRows(UserBUS.getInstance().getAllModels());
    userBoxes.removeAll();
    lblUser.setText("Chọn một người dùng ở danh sách bên trái.");
    userBoxes.revalidate();
    userBoxes.repaint();
  }

  private JPanel buildRoleTab() {
    JPanel card = UI.card();
    card.setLayout(new BorderLayout(0, 12));
    cbRole.addActionListener(e -> loadRole());
    card.add(UI.row(FlowLayout.LEFT, UI.label("Chức vụ:"), cbRole), BorderLayout.NORTH);
    roleBoxes.setOpaque(false);
    JPanel holder = new JPanel(new BorderLayout());
    holder.setOpaque(false);
    holder.add(roleBoxes, BorderLayout.NORTH);
    card.add(holder, BorderLayout.CENTER);
    JButton save = UI.primaryButton("Lưu quyền chức vụ");
    save.addActionListener(e -> {
      int roleId = cbRole.getSelectedIndex() + 1;
      Set<Integer> ids = checked(roleBoxes);
      if (UI.tryRun(this, () -> UserService.saveRolePermissions(roleId, ids, chkApply.isSelected()))) {
        Authentication.reloadPermissions();
        UI.info(this, "Đã lưu quyền cho chức vụ " + cbRole.getSelectedItem() + "."
            + (chkApply.isSelected() ? "\nNhân viên cần đăng nhập lại để thấy menu mới." : ""));
      }
    });
    chkApply.setOpaque(false);
    card.add(UI.toolbar(chkApply, save), BorderLayout.SOUTH);
    JPanel wrap = new JPanel(new BorderLayout());
    wrap.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
    wrap.add(card, BorderLayout.CENTER);
    return wrap;
  }

  private void loadRole() {
    int roleId = cbRole.getSelectedIndex() + 1;
    fillBoxes(roleBoxes, UserService.rolePermissions(roleId), roleId == Authentication.ROLE_ADMIN);
  }

  private JPanel buildUserTab() {
    JPanel root = new JPanel(new BorderLayout(14, 0));
    root.setBorder(BorderFactory.createEmptyBorder(12, 0, 0, 0));
    UI.setColumnWidths(userTable, 50, 180, 130, 110);
    userTable.getSelectionModel().addListSelectionListener(e -> {
      if (!e.getValueIsAdjusting()) {
        loadUser();
      }
    });
    root.add(UI.scroll(userTable), BorderLayout.CENTER);

    JPanel right = UI.card();
    right.setLayout(new BorderLayout(0, 10));
    right.setPreferredSize(new java.awt.Dimension(380, 0));
    right.add(lblUser, BorderLayout.NORTH);
    userBoxes.setOpaque(false);
    JPanel holder = new JPanel();
    holder.setOpaque(false);
    holder.setLayout(new BoxLayout(holder, BoxLayout.Y_AXIS));
    holder.add(userBoxes);
    right.add(holder, BorderLayout.CENTER);
    JButton reset = UI.button("Theo chức vụ");
    reset.setToolTipText("Đặt lại quyền giống quyền mặc định của chức vụ");
    reset.addActionListener(e -> {
      UserModel u = userModel.getRow(UI.selectedModelRow(userTable));
      if (u != null) {
        fillBoxes(userBoxes, UserService.rolePermissions(u.getRoleId()), u.getRoleId() == Authentication.ROLE_ADMIN);
      }
    });
    JButton save = UI.primaryButton("Lưu quyền");
    save.addActionListener(e -> {
      UserModel u = userModel.getRow(UI.selectedModelRow(userTable));
      if (u == null) {
        UI.info(this, "Hãy chọn người dùng.");
        return;
      }
      Set<Integer> ids = checked(userBoxes);
      if (UI.tryRun(this, () -> UserService.saveUserPermissions(u.getId(), ids))) {
        if (u.getId() == Authentication.getCurrentUser().getId()) {
          Authentication.reloadPermissions();
        }
        UI.info(this, "Đã lưu quyền cho " + u.getName() + ".\nNgười dùng cần đăng nhập lại để thấy thay đổi.");
      }
    });
    right.add(UI.row(FlowLayout.RIGHT, reset, save), BorderLayout.SOUTH);
    root.add(right, BorderLayout.EAST);
    return root;
  }

  private void loadUser() {
    UserModel u = userModel.getRow(UI.selectedModelRow(userTable));
    if (u == null) {
      return;
    }
    lblUser.setText("<html>Quyền của <b>" + u.getName() + "</b> (" + Authentication.roleDisplayName(u.getRoleId())
        + ")</html>");
    fillBoxes(userBoxes, UserService.userPermissions(u.getId()), u.getRoleId() == Authentication.ROLE_ADMIN);
  }

  private void fillBoxes(JPanel panel, Set<Integer> active, boolean lockedAll) {
    panel.removeAll();
    permissions.forEach((id, name) -> {
      JCheckBox cb = new JCheckBox(name, lockedAll || active.contains(id));
      cb.setOpaque(false);
      cb.putClientProperty("id", id);
      if (lockedAll) {
        cb.setEnabled(false);
        cb.setToolTipText("Quản trị viên luôn có toàn quyền");
      }
      panel.add(cb);
    });
    panel.revalidate();
    panel.repaint();
  }

  private static Set<Integer> checked(JPanel panel) {
    return java.util.Arrays.stream(panel.getComponents())
        .filter(c -> c instanceof JCheckBox cb && cb.isSelected())
        .map(c -> (Integer) ((JCheckBox) c).getClientProperty("id"))
        .collect(Collectors.toCollection(TreeSet::new));
  }
}
