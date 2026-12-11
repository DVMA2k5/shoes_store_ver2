package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;

import com.shoesstore.service.ReportService;
import com.shoesstore.service.ReportService.LineRow;
import com.shoesstore.service.ReportService.OrderRow;
import com.shoesstore.service.SalesService;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;

import services.Formatter;

/** Chi tiết một hóa đơn. */
public class OrderDetailDialog extends JDialog {

  public OrderDetailDialog(Component parent, int orderId) {
    super(UI.windowOf(parent), "Hóa đơn #" + orderId, ModalityType.APPLICATION_MODAL);
    OrderRow o = ReportService.getOrder(orderId);
    JPanel root = new JPanel(new BorderLayout(0, 12));
    root.setBackground(UI.SURFACE);
    root.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));

    JPanel info = new JPanel(new GridLayout(0, 2, 20, 4));
    info.setOpaque(false);
    info.add(new JLabel("<html><b>Mã hóa đơn:</b> #" + o.id() + "</html>"));
    info.add(new JLabel("<html><b>Ngày bán:</b> " + Formatter.dateTime(o.date()) + "</html>"));
    String cust = o.customerId() == SalesService.WALK_IN_CUSTOMER_ID ? "Khách vãng lai"
        : o.customerName() + " - " + o.customerPhone();
    info.add(new JLabel("<html><b>Khách hàng:</b> " + cust + "</html>"));
    info.add(new JLabel("<html><b>Nhân viên:</b> " + o.employeeName() + "</html>"));
    info.add(new JLabel("<html><b>Thanh toán:</b> " + (o.paymentMethod() == null ? "" : o.paymentMethod()) + "</html>"));
    boolean cancelled = "cancelled".equalsIgnoreCase(o.status());
    info.add(new JLabel("<html><b>Trạng thái:</b> " + (cancelled ? "<font color='#dc2626'>Đã hủy</font>"
        : "<font color='#16a34a'>Hoàn thành</font>") + "</html>"));
    root.add(info, BorderLayout.NORTH);

    RowTableModel<LineRow> m = RowTableModel.<LineRow>builder()
        .col("Mã SP", Integer.class, LineRow::productId)
        .col("Sản phẩm", LineRow::productName)
        .col("Size", LineRow::sizeName)
        .col("SL", Integer.class, LineRow::quantity)
        .col("Đơn giá", Double.class, LineRow::price)
        .col("Thành tiền", Double.class, LineRow::amount)
        .build();
    m.setRows(ReportService.getOrderLines(orderId));
    JTable t = UI.table(m);
    UI.setColumnWidths(t, 60, 260, 60, 50, 110, 120);
    javax.swing.JScrollPane sp = UI.scroll(t);
    sp.setPreferredSize(new Dimension(680, 260));
    root.add(sp, BorderLayout.CENTER);

    double subtotal = m.getRows().stream().mapToDouble(LineRow::amount).sum();
    StringBuilder sb = new StringBuilder("<html><div style='text-align:right'>");
    sb.append("Tiền hàng: <b>").append(Formatter.money(subtotal)).append("</b><br>");
    if (o.discount() > 0) {
      sb.append("Đã giảm khuyến mãi: ").append(Formatter.money(o.discount())).append("<br>");
    }
    if (o.pointsUsed() > 0) {
      sb.append("Dùng ").append(o.pointsUsed()).append(" điểm: -")
          .append(Formatter.money((double) o.pointsUsed() * SalesService.POINT_VALUE)).append("<br>");
    }
    sb.append("<span style='font-size:14px'>Tổng thanh toán: <b style='color:#dc2626'>")
        .append(Formatter.money(o.total())).append("</b></span></div></html>");
    JLabel totals = new JLabel(sb.toString());

    JPanel bottom = new JPanel(new BorderLayout());
    bottom.setOpaque(false);
    bottom.add(totals, BorderLayout.EAST);
    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
    buttons.setOpaque(false);
    JButton print = UI.button("In hóa đơn (PDF)");
    print.addActionListener(e -> CheckoutDialog.printReceipt(this, orderId));
    JButton close = UI.primaryButton("Đóng");
    close.addActionListener(e -> dispose());
    buttons.add(print);
    buttons.add(close);
    bottom.add(buttons, BorderLayout.WEST);
    root.add(bottom, BorderLayout.SOUTH);

    setContentPane(root);
    pack();
    setLocationRelativeTo(parent);
  }
}
