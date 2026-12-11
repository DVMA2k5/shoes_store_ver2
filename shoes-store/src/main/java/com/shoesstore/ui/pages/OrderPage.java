package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.shoesstore.service.ReportService;
import com.shoesstore.service.ReportService.OrderRow;
import com.shoesstore.service.SalesService;
import com.shoesstore.ui.DateRangeBar;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;

import services.Authentication;
import services.Formatter;

/** Lịch sử hóa đơn bán hàng. */
public class OrderPage extends Page {

  private final DateRangeBar range = new DateRangeBar(0);
  private final JTextField txtSearch = UI.searchField("Mã HĐ, tên/SĐT khách, nhân viên...");
  private final JLabel lblSummary = UI.muted("");
  private final RowTableModel<OrderRow> model;
  private final JTable table;
  private final Timer debounce = new Timer(350, e -> reload());

  public OrderPage() {
    model = RowTableModel.<OrderRow>builder()
        .col("Mã HĐ", Integer.class, OrderRow::id)
        .col("Ngày bán", r -> Formatter.dateTime(r.date()))
        .col("Khách hàng", r -> r.customerId() == SalesService.WALK_IN_CUSTOMER_ID ? "Khách vãng lai"
            : r.customerName() + " (" + r.customerPhone() + ")")
        .col("Nhân viên", OrderRow::employeeName)
        .col("Thanh toán", r -> r.paymentMethod() == null ? "" : r.paymentMethod().replace("Thanh toán ", ""))
        .col("Tổng tiền", Double.class, OrderRow::total)
        .col("Trạng thái", r -> "cancelled".equalsIgnoreCase(r.status()) ? "Đã hủy" : "Hoàn thành")
        .build();
    table = UI.table(model);
    UI.setColumnWidths(table, 70, 130, 240, 140, 110, 120, 100);
    table.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
          openDetail();
        }
      }
    });
    debounce.setRepeats(false);
    range.setOnChange(this::reload);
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

    JButton btnDetail = UI.button("Xem chi tiết");
    btnDetail.addActionListener(e -> openDetail());
    JButton btnPrint = UI.button("In hóa đơn");
    btnPrint.addActionListener(e -> {
      OrderRow r = selected();
      if (r != null) {
        CheckoutDialog.printReceipt(this, r.id());
      }
    });
    JButton btnExcel = UI.button("Xuất Excel");
    btnExcel.addActionListener(e -> UI.exportTableToExcel(this, table, "HoaDon", "danh-sach-hoa-don"));
    JPanel actions = UI.row(FlowLayout.RIGHT, btnExcel, btnPrint, btnDetail);
    if (Authentication.isManagerOrAbove()) {
      JButton btnCancel = UI.dangerButton("Hủy hóa đơn");
      btnCancel.addActionListener(e -> cancelSelected());
      actions.add(btnCancel, 0);
    }

    JPanel top = new JPanel(new BorderLayout(0, 8));
    top.setOpaque(false);
    top.add(UI.toolbar(UI.row(FlowLayout.LEFT, txtSearch, range), actions), BorderLayout.NORTH);
    add(top, BorderLayout.NORTH);
    add(UI.scroll(table), BorderLayout.CENTER);
    JPanel foot = new JPanel(new FlowLayout(FlowLayout.LEFT));
    foot.setOpaque(false);
    foot.add(lblSummary);
    add(foot, BorderLayout.SOUTH);
  }

  @Override
  public String getTitle() {
    return "Hóa đơn bán hàng";
  }

  @Override
  public void reload() {
    UI.tryRun(this, () -> {
      range.validateRange();
      List<OrderRow> rows = ReportService.findOrders(range.getFrom(), range.getTo(), txtSearch.getText(), null, null);
      model.setRows(rows);
      double sum = rows.stream().filter(r -> !"cancelled".equalsIgnoreCase(r.status())).mapToDouble(OrderRow::total)
          .sum();
      long cancelled = rows.stream().filter(r -> "cancelled".equalsIgnoreCase(r.status())).count();
      lblSummary.setText(rows.size() + " hóa đơn" + (cancelled > 0 ? " (" + cancelled + " đã hủy)" : "")
          + "   ·   Doanh thu: " + Formatter.money(sum));
    });
  }

  private OrderRow selected() {
    OrderRow r = model.getRow(UI.selectedModelRow(table));
    if (r == null) {
      UI.info(this, "Hãy chọn một hóa đơn.");
    }
    return r;
  }

  private void openDetail() {
    OrderRow r = selected();
    if (r != null) {
      new OrderDetailDialog(this, r.id()).setVisible(true);
      reload();
    }
  }

  private void cancelSelected() {
    OrderRow r = selected();
    if (r == null) {
      return;
    }
    if ("cancelled".equalsIgnoreCase(r.status())) {
      UI.info(this, "Hóa đơn này đã được hủy.");
      return;
    }
    if (UI.confirm(this, "Hủy hóa đơn #" + r.id() + " (" + Formatter.money(r.total()) + ")?\n"
        + "Hàng sẽ được hoàn lại kho và điểm tích lũy của khách được hoàn tác.")
        && UI.tryRun(this, () -> SalesService.cancelOrder(r.id()))) {
      UI.info(this, "Đã hủy hóa đơn #" + r.id() + ".");
      reload();
    }
  }
}
