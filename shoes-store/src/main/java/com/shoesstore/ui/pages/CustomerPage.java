package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.shoesstore.models.CustomerModel;
import com.shoesstore.service.CatalogService;
import com.shoesstore.service.ReportService;
import com.shoesstore.service.ReportService.CustomerRow;
import com.shoesstore.service.ReportService.OrderRow;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;

import services.Authentication;
import services.Formatter;

/** Quản lý khách hàng thân thiết. */
public class CustomerPage extends Page {

  private final JTextField txtSearch = UI.searchField("Tìm theo tên, SĐT, email...");
  private final JLabel lblCount = UI.muted("");
  private final RowTableModel<CustomerRow> model;
  private final JTable table;
  private final Timer debounce = new Timer(300, e -> reload());

  public CustomerPage() {
    model = RowTableModel.<CustomerRow>builder()
        .col("Mã", Integer.class, CustomerRow::id)
        .col("Họ tên", CustomerRow::name)
        .col("Số điện thoại", CustomerRow::phone)
        .col("Email", r -> r.email() == null || "null".equals(r.email()) ? "" : r.email())
        .col("Điểm", Integer.class, CustomerRow::points)
        .col("Số đơn", Integer.class, CustomerRow::orders)
        .col("Tổng chi tiêu", Double.class, CustomerRow::spent)
        .build();
    table = UI.table(model);
    UI.setColumnWidths(table, 60, 220, 120, 220, 70, 70, 130);
    table.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
          showHistory();
        }
      }
    });
    debounce.setRepeats(false);
    txtSearch.getDocument().addDocumentListener(new DocumentListener() {
      public void insertUpdate(DocumentEvent e) {
        debounce.restart();
      }

      public void removeUpdate(DocumentEvent e) {
        debounce.restart();
      }

      public void changedUpdate(DocumentEvent e) {
        debounce.restart();
      }
    });

    JButton btnHistory = UI.button("Lịch sử mua hàng");
    btnHistory.addActionListener(e -> showHistory());
    JButton btnEdit = UI.button("Sửa");
    btnEdit.addActionListener(e -> edit());
    JButton btnAdd = UI.primaryButton("+ Thêm khách hàng");
    btnAdd.addActionListener(e -> {
      if (new CustomerDialog(this, null, null).showDialog()) {
        reload();
      }
    });
    JButton btnExcel = UI.button("Xuất Excel");
    btnExcel.addActionListener(e -> UI.exportTableToExcel(this, table, "KhachHang", "danh-sach-khach-hang"));
    JPanel actions = UI.row(FlowLayout.RIGHT, btnExcel, btnHistory, btnEdit, btnAdd);
    if (Authentication.isManagerOrAbove()) {
      JButton btnDelete = UI.dangerButton("Xóa");
      btnDelete.addActionListener(e -> delete());
      actions.add(btnDelete, 0);
    }
    add(UI.toolbar(UI.row(FlowLayout.LEFT, txtSearch, lblCount), actions), BorderLayout.NORTH);
    add(UI.scroll(table), BorderLayout.CENTER);
  }

  @Override
  public String getTitle() {
    return "Khách hàng";
  }

  @Override
  public void reload() {
    model.setRows(ReportService.customers(txtSearch.getText()));
    lblCount.setText(model.getRowCount() + " khách hàng");
  }

  private CustomerRow selected() {
    CustomerRow r = model.getRow(UI.selectedModelRow(table));
    if (r == null) {
      UI.info(this, "Hãy chọn một khách hàng.");
    }
    return r;
  }

  private void edit() {
    CustomerRow r = selected();
    if (r != null && new CustomerDialog(this, new CustomerModel(r.id(), r.name(), r.phone(), r.email()), null)
        .showDialog()) {
      reload();
    }
  }

  private void delete() {
    CustomerRow r = selected();
    if (r != null && UI.confirm(this, "Xóa khách hàng \"" + r.name() + "\"?")
        && UI.tryRun(this, () -> CatalogService.deleteCustomer(r.id()))) {
      reload();
    }
  }

  private void showHistory() {
    CustomerRow r = selected();
    if (r == null) {
      return;
    }
    JDialog d = new JDialog(UI.windowOf(this), "Lịch sử mua hàng - " + r.name(), JDialog.ModalityType.APPLICATION_MODAL);
    RowTableModel<OrderRow> m = RowTableModel.<OrderRow>builder()
        .col("Mã HĐ", Integer.class, OrderRow::id)
        .col("Ngày", o -> Formatter.dateTime(o.date()))
        .col("Nhân viên", OrderRow::employeeName)
        .col("Điểm dùng", Integer.class, OrderRow::pointsUsed)
        .col("Tổng tiền", Double.class, OrderRow::total)
        .col("Trạng thái", o -> "cancelled".equalsIgnoreCase(o.status()) ? "Đã hủy" : "Hoàn thành")
        .build();
    m.setRows(ReportService.findOrders(null, null, null, r.id(), null));
    JTable t = UI.table(m);
    t.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        OrderRow o = m.getRow(UI.selectedModelRow(t));
        if (e.getClickCount() == 2 && o != null) {
          new OrderDetailDialog(d, o.id()).setVisible(true);
        }
      }
    });
    JPanel root = new JPanel(new BorderLayout(0, 10));
    root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
    root.add(new JLabel("<html><b>" + r.name() + "</b> · " + r.phone() + " · Điểm hiện có: <b style='color:#d97706'>"
        + r.points() + "</b> · Tổng chi tiêu: <b>" + Formatter.money(r.spent()) + "</b></html>"), BorderLayout.NORTH);
    javax.swing.JScrollPane sp = UI.scroll(t);
    sp.setPreferredSize(new Dimension(680, 320));
    root.add(sp, BorderLayout.CENTER);
    root.add(UI.muted("Nhấn đúp vào hóa đơn để xem chi tiết."), BorderLayout.SOUTH);
    d.setContentPane(root);
    d.pack();
    d.setLocationRelativeTo(this);
    d.setVisible(true);
  }
}
