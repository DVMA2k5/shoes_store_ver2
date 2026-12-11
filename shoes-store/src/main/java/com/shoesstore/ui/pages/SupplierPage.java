package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.shoesstore.bus.SupplierBUS;
import com.shoesstore.models.SupplierModel;
import com.shoesstore.ui.FormPanel;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;

/** Quản lý nhà cung cấp. */
public class SupplierPage extends Page {

  private final JTextField txtSearch = UI.searchField("Tìm nhà cung cấp...");
  private final RowTableModel<SupplierModel> model;
  private final JTable table;

  public SupplierPage() {
    model = RowTableModel.<SupplierModel>builder()
        .col("Mã", Integer.class, SupplierModel::getId)
        .col("Tên nhà cung cấp", SupplierModel::getName)
        .col("Điện thoại", s -> nvl(s.getPhone()))
        .col("Email", s -> nvl(s.getEmail()))
        .col("Địa chỉ", s -> nvl(s.getAddress()))
        .col("Trạng thái", s -> s.getStatus() == 1 ? "Đang hợp tác" : "Ngừng hợp tác")
        .build();
    table = UI.table(model);
    UI.setColumnWidths(table, 60, 240, 120, 200, 260, 120);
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
    JButton add = UI.primaryButton("+ Thêm nhà cung cấp");
    add.addActionListener(e -> openDialog(null));
    JButton edit = UI.button("Sửa");
    edit.addActionListener(e -> edit());
    JButton del = UI.dangerButton("Xóa");
    del.addActionListener(e -> {
      SupplierModel s = selected();
      if (s != null && UI.confirm(this, "Xóa nhà cung cấp \"" + s.getName() + "\"?\n"
          + "(Nếu đã có phiếu nhập, hãy chuyển sang trạng thái Ngừng hợp tác thay vì xóa.)")) {
        UI.tryRun(this, () -> {
          if (com.shoesstore.dao.DatabaseConnection.queryScalar("SELECT COUNT(*) FROM imports WHERE supplier_id = ?",
              s.getId()) > 0) {
            throw new IllegalArgumentException("Nhà cung cấp đã có phiếu nhập, không thể xóa.");
          }
          SupplierBUS.getInstance().deleteModel(s.getId());
          reload();
        });
      }
    });
    add(UI.toolbar(UI.row(FlowLayout.LEFT, txtSearch), UI.row(FlowLayout.RIGHT, del, edit, add)), BorderLayout.NORTH);
    add(UI.scroll(table), BorderLayout.CENTER);
  }

  private static String nvl(String s) {
    return s == null ? "" : s;
  }

  @Override
  public String getTitle() {
    return "Nhà cung cấp";
  }

  @Override
  public void reload() {
    SupplierBUS.getInstance().refreshData();
    filter();
  }

  private void filter() {
    String kw = txtSearch.getText().trim().toLowerCase();
    model.setRows(SupplierBUS.getInstance().getAllModels().stream()
        .filter(s -> kw.isEmpty() || s.getName().toLowerCase().contains(kw) || nvl(s.getPhone()).contains(kw)
            || nvl(s.getEmail()).toLowerCase().contains(kw))
        .collect(Collectors.toList()));
  }

  private SupplierModel selected() {
    SupplierModel s = model.getRow(UI.selectedModelRow(table));
    if (s == null) {
      UI.info(this, "Hãy chọn một nhà cung cấp.");
    }
    return s;
  }

  private void edit() {
    SupplierModel s = selected();
    if (s != null) {
      openDialog(s);
    }
  }

  private void openDialog(SupplierModel s) {
    JDialog d = new JDialog(UI.windowOf(this), s == null ? "Thêm nhà cung cấp" : "Sửa nhà cung cấp",
        JDialog.ModalityType.APPLICATION_MODAL);
    JTextField name = UI.textField("Tên công ty / cửa hàng");
    JTextField phone = UI.textField("Số điện thoại");
    JTextField email = UI.textField("Email");
    JTextField addr = UI.textField("Địa chỉ");
    JComboBox<String> status = new JComboBox<>(new String[] { "Ngừng hợp tác", "Đang hợp tác" });
    status.setSelectedIndex(1);
    if (s != null) {
      name.setText(s.getName());
      phone.setText(nvl(s.getPhone()));
      email.setText(nvl(s.getEmail()));
      addr.setText(nvl(s.getAddress()));
      status.setSelectedIndex(s.getStatus() == 1 ? 1 : 0);
    }
    FormPanel form = new FormPanel();
    form.addRequired("Tên", name).add("Điện thoại", phone).add("Email", email).add("Địa chỉ", addr).add("Trạng thái",
        status);
    JButton ok = UI.primaryButton("Lưu");
    JButton cancel = UI.button("Hủy");
    cancel.addActionListener(e -> d.dispose());
    ok.addActionListener(e -> {
      SupplierModel m = new SupplierModel(s == null ? 0 : s.getId(), name.getText().trim(), blankToNull(phone),
          blankToNull(email), blankToNull(addr), status.getSelectedIndex());
      if (UI.tryRun(d, () -> {
        if (m.getId() == 0) {
          SupplierBUS.getInstance().addModel(m);
        } else {
          SupplierBUS.getInstance().updateModel(m);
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

  private static String blankToNull(JTextField f) {
    String s = f.getText().trim();
    return s.isEmpty() ? null : s;
  }
}
