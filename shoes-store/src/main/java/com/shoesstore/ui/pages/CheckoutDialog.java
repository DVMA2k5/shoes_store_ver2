package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.File;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.shoesstore.models.CustomerModel;
import com.shoesstore.service.SalesService;
import com.shoesstore.service.SalesService.CartLine;
import com.shoesstore.service.SalesService.Totals;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;

import services.Formatter;
import services.PDFWriter;
import services.Validation;

/** Hộp thoại thanh toán. */
public class CheckoutDialog extends JDialog {

  private final List<CartLine> cart;
  private final CustomerModel customer;
  private final int pointBalance;
  private int orderId = 0;

  private final JRadioButton rbCash = new JRadioButton("Tiền mặt", true);
  private final JRadioButton rbTransfer = new JRadioButton("Chuyển khoản");
  private final JCheckBox chkPoints = new JCheckBox();
  private final SpinnerNumberModel pointsModel;
  private final JTextField txtGiven = UI.textField("Số tiền khách đưa");
  private final JLabel lblPointsValue = new JLabel();
  private final JLabel lblTotal = new JLabel();
  private final JLabel lblChange = new JLabel();
  private final JLabel lblEarn = UI.muted("");
  private final JCheckBox chkPrint = new JCheckBox("In hóa đơn (PDF) sau khi thanh toán", true);
  private Totals totals;

  public CheckoutDialog(Component parent, List<CartLine> cart, CustomerModel customer) {
    super(UI.windowOf(parent), "Thanh toán", ModalityType.APPLICATION_MODAL);
    this.cart = cart;
    this.customer = customer;
    this.pointBalance = customer == null ? 0 : SalesService.getPointBalance(customer.getId());
    Totals base = SalesService.calculate(cart, 0);
    int maxPoints = Math.min(pointBalance, (int) Math.floor(base.subtotal / SalesService.POINT_VALUE));
    pointsModel = new SpinnerNumberModel(0, 0, Math.max(0, maxPoints), 1);

    JPanel root = new JPanel(new BorderLayout(16, 12));
    root.setBackground(UI.SURFACE);
    root.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));

    // Danh sách hàng
    RowTableModel<CartLine> m = RowTableModel.<CartLine>builder()
        .col("Sản phẩm", l -> l.productName)
        .col("Size", l -> l.sizeName)
        .col("SL", Integer.class, l -> l.quantity)
        .col("Đơn giá", Double.class, CartLine::finalUnitPrice)
        .col("Thành tiền", Double.class, CartLine::amount)
        .build();
    m.setRows(cart);
    JTable t = UI.table(m);
    UI.setColumnWidths(t, 220, 50, 40, 100, 110);
    javax.swing.JScrollPane sp = UI.scroll(t);
    sp.setPreferredSize(new Dimension(520, 300));
    JPanel left = new JPanel(new BorderLayout(0, 8));
    left.setOpaque(false);
    String who = customer == null ? "Khách vãng lai"
        : customer.getCustomerName() + " · " + customer.getPhone() + " · " + pointBalance + " điểm";
    JLabel lblWho = new JLabel("Khách hàng: " + who);
    lblWho.setFont(UI.font(Font.BOLD, 13));
    left.add(lblWho, BorderLayout.NORTH);
    left.add(sp, BorderLayout.CENTER);
    root.add(left, BorderLayout.CENTER);

    // Thanh toán
    JPanel right = new JPanel(new GridLayout(0, 1, 0, 6));
    right.setOpaque(false);
    right.setPreferredSize(new Dimension(310, 0));
    right.add(line("Tiền hàng", Formatter.money(base.gross)));
    right.add(line("Khuyến mãi", base.promotion > 0 ? "-" + Formatter.money(base.promotion) : "0 đ"));

    JPanel pts = new JPanel(new BorderLayout(6, 0));
    pts.setOpaque(false);
    chkPoints.setText("Dùng điểm (1 điểm = " + SalesService.POINT_VALUE + "đ)");
    chkPoints.setEnabled(customer != null && maxPoints > 0);
    JSpinner spPoints = new JSpinner(pointsModel);
    spPoints.setPreferredSize(new Dimension(80, 30));
    spPoints.setEnabled(false);
    chkPoints.addActionListener(e -> {
      spPoints.setEnabled(chkPoints.isSelected());
      if (chkPoints.isSelected()) {
        pointsModel.setValue(pointsModel.getMaximum());
      } else {
        pointsModel.setValue(0);
      }
      recalc();
    });
    pointsModel.addChangeListener(e -> recalc());
    pts.add(chkPoints, BorderLayout.CENTER);
    pts.add(spPoints, BorderLayout.EAST);
    right.add(pts);
    lblPointsValue.setHorizontalAlignment(SwingConstants.RIGHT);
    right.add(lblPointsValue);

    JPanel tot = new JPanel(new BorderLayout());
    tot.setOpaque(false);
    JLabel tl = new JLabel("KHÁCH CẦN TRẢ");
    tl.setFont(UI.font(Font.BOLD, 14));
    lblTotal.setFont(UI.font(Font.BOLD, 22));
    lblTotal.setForeground(UI.DANGER);
    tot.add(tl, BorderLayout.WEST);
    tot.add(lblTotal, BorderLayout.EAST);
    right.add(tot);

    JPanel method = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    method.setOpaque(false);
    ButtonGroup g = new ButtonGroup();
    g.add(rbCash);
    g.add(rbTransfer);
    method.add(UI.label("Hình thức:"));
    method.add(rbCash);
    method.add(rbTransfer);
    right.add(method);
    rbCash.addActionListener(e -> recalc());
    rbTransfer.addActionListener(e -> recalc());

    JPanel given = new JPanel(new BorderLayout(6, 0));
    given.setOpaque(false);
    given.add(UI.label("Khách đưa:"), BorderLayout.WEST);
    given.add(txtGiven, BorderLayout.CENTER);
    right.add(given);
    txtGiven.getDocument().addDocumentListener(new DocumentListener() {
      public void insertUpdate(DocumentEvent e) {
        recalc();
      }

      public void removeUpdate(DocumentEvent e) {
        recalc();
      }

      public void changedUpdate(DocumentEvent e) {
        recalc();
      }
    });
    lblChange.setHorizontalAlignment(SwingConstants.RIGHT);
    lblChange.setFont(UI.font(Font.BOLD, 14));
    right.add(lblChange);
    right.add(lblEarn);
    chkPrint.setOpaque(false);
    right.add(chkPrint);
    root.add(right, BorderLayout.EAST);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    buttons.setOpaque(false);
    JButton cancel = UI.button("Quay lại");
    cancel.addActionListener(e -> dispose());
    JButton ok = UI.successButton("Xác nhận thanh toán");
    ok.setPreferredSize(new Dimension(200, 40));
    ok.addActionListener(e -> confirm());
    buttons.add(cancel);
    buttons.add(ok);
    root.add(buttons, BorderLayout.SOUTH);
    getRootPane().setDefaultButton(ok);

    setContentPane(root);
    recalc();
    pack();
    setLocationRelativeTo(parent);
  }

  private JPanel line(String label, String value) {
    JPanel p = new JPanel(new BorderLayout());
    p.setOpaque(false);
    p.add(UI.muted(label), BorderLayout.WEST);
    p.add(new JLabel(value), BorderLayout.EAST);
    return p;
  }

  private void recalc() {
    int pts = chkPoints.isSelected() ? (int) pointsModel.getValue() : 0;
    totals = SalesService.calculate(cart, pts);
    lblPointsValue.setText(totals.pointsUsed > 0 ? "Trừ điểm: -" + Formatter.money(totals.pointsValue) : " ");
    lblTotal.setText(Formatter.money(totals.total));
    boolean cash = rbCash.isSelected();
    txtGiven.setEnabled(cash);
    if (!cash) {
      lblChange.setText("Chuyển khoản: " + Formatter.money(totals.total));
      lblChange.setForeground(UI.TEXT);
    } else {
      Double given = Validation.parseMoney(txtGiven.getText());
      if (given == null) {
        lblChange.setText("Nhập số tiền khách đưa");
        lblChange.setForeground(UI.MUTED);
      } else if (given < totals.total) {
        lblChange.setText("Còn thiếu: " + Formatter.money(totals.total - given));
        lblChange.setForeground(UI.DANGER);
      } else {
        lblChange.setText("Tiền thối lại: " + Formatter.money(given - totals.total));
        lblChange.setForeground(UI.SUCCESS);
      }
    }
    lblEarn.setText(customer == null ? "Khách vãng lai không được tích điểm."
        : "Khách sẽ được cộng " + totals.pointsEarned + " điểm.");
  }

  private void confirm() {
    recalc();
    if (rbCash.isSelected()) {
      Double given = Validation.parseMoney(txtGiven.getText());
      if (given == null || given < totals.total) {
        UI.warn(this, "Số tiền khách đưa chưa đủ.");
        txtGiven.requestFocusInWindow();
        return;
      }
    }
    int customerId = customer == null ? SalesService.WALK_IN_CUSTOMER_ID : customer.getId();
    int method = rbCash.isSelected() ? SalesService.PAYMENT_CASH : SalesService.PAYMENT_TRANSFER;
    int pts = chkPoints.isSelected() ? (int) pointsModel.getValue() : 0;
    boolean ok = UI.tryRun(this, () -> orderId = SalesService.checkout(cart, customerId, SalesPage.currentUserId(), pts,
        method));
    if (!ok) {
      return;
    }
    String msg = "Thanh toán thành công hóa đơn #" + orderId + ".";
    if (rbCash.isSelected()) {
      Double given = Validation.parseMoney(txtGiven.getText());
      msg += "\nTiền thối lại: " + Formatter.money(given - totals.total);
    }
    UI.info(this, msg);
    if (chkPrint.isSelected()) {
      printReceipt(this, orderId);
    }
    dispose();
  }

  /** Xuất hóa đơn ra PDF và mở file. Dùng chung cho màn hình hóa đơn. */
  public static void printReceipt(Component parent, int orderId) {
    File f = UI.chooseSaveFile(parent, "hoa-don-" + orderId + ".pdf", "PDF (*.pdf)", "pdf");
    if (f == null) {
      return;
    }
    if (UI.tryRun(parent, () -> PDFWriter.getInstance().exportOrder(orderId, f.getAbsolutePath()))) {
      UI.openFile(f);
    }
  }

  public int getOrderId() {
    return orderId;
  }
}
