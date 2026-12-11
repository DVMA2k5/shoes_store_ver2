package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JToggleButton;
import javax.swing.SpinnerNumberModel;

import com.shoesstore.models.ProductModel;
import com.shoesstore.models.SizeModel;
import com.shoesstore.service.CatalogService;
import com.shoesstore.ui.ImageLoader;
import com.shoesstore.ui.UI;

import services.Formatter;

/** Chọn size và số lượng khi thêm sản phẩm vào giỏ hàng. */
public class SizePickerDialog extends JDialog {

  private SizeModel selectedSize;
  private int quantity;
  private final SpinnerNumberModel qtyModel = new SpinnerNumberModel(1, 1, 1, 1);
  private final JLabel lblAvail = UI.muted("Hãy chọn size");

  /**
   * @param inCart số lượng đã có trong giỏ theo sizeId (để không bán vượt tồn kho)
   */
  public SizePickerDialog(Component parent, ProductModel p, Map<Integer, Integer> inCart) {
    super(UI.windowOf(parent), "Chọn size", ModalityType.APPLICATION_MODAL);
    JPanel root = new JPanel(new BorderLayout(16, 12));
    root.setBackground(UI.SURFACE);
    root.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));

    root.add(new JLabel(ImageLoader.load(p.getImage(), 140, 140)), BorderLayout.WEST);

    JPanel right = new JPanel(new BorderLayout(0, 10));
    right.setOpaque(false);
    JLabel name = new JLabel("<html><div style='width:280px'><b style='font-size:13px'>" + p.getName()
        + "</b><br><span style='color:#dc2626'>" + Formatter.money(p.getPrice()) + "</span></div></html>");
    right.add(name, BorderLayout.NORTH);

    Map<Integer, Integer> stock = CatalogService.stockBySize(p.getId());
    List<SizeModel> sizes = CatalogService.sizes();
    JPanel sizePanel = new JPanel(new GridLayout(0, 5, 6, 6));
    sizePanel.setOpaque(false);
    ButtonGroup group = new ButtonGroup();
    JToggleButton first = null;
    for (SizeModel s : sizes) {
      int available = stock.getOrDefault(s.getId(), 0) - inCart.getOrDefault(s.getId(), 0);
      JToggleButton b = new JToggleButton("<html><center><b>" + s.getSize() + "</b><br><span style='font-size:9px'>"
          + Math.max(0, available) + " đôi</span></center></html>");
      b.setPreferredSize(new Dimension(62, 48));
      b.setEnabled(available > 0);
      b.addActionListener(e -> {
        selectedSize = s;
        qtyModel.setMaximum(available);
        if ((int) qtyModel.getValue() > available) {
          qtyModel.setValue(available);
        }
        lblAvail.setText("Còn " + available + " đôi size " + s.getSize());
      });
      group.add(b);
      sizePanel.add(b);
      if (first == null && available > 0) {
        first = b;
      }
    }
    JPanel center = new JPanel(new BorderLayout(0, 6));
    center.setOpaque(false);
    JLabel lb = new JLabel("Size");
    lb.setFont(UI.font(Font.BOLD, 13));
    center.add(lb, BorderLayout.NORTH);
    center.add(sizePanel, BorderLayout.CENTER);

    JPanel qty = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
    qty.setOpaque(false);
    JSpinner spinner = new JSpinner(qtyModel);
    spinner.setPreferredSize(new Dimension(80, 32));
    qty.add(UI.label("Số lượng:"));
    qty.add(spinner);
    qty.add(lblAvail);
    center.add(qty, BorderLayout.SOUTH);
    right.add(center, BorderLayout.CENTER);
    root.add(right, BorderLayout.CENTER);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    buttons.setOpaque(false);
    JButton cancel = UI.button("Hủy");
    cancel.addActionListener(e -> {
      selectedSize = null;
      dispose();
    });
    JButton ok = UI.primaryButton("Thêm vào giỏ");
    ok.addActionListener(e -> {
      if (selectedSize == null) {
        UI.info(this, "Hãy chọn size.");
        return;
      }
      try {
        spinner.commitEdit();
      } catch (java.text.ParseException ignored) {
        // giữ giá trị cũ
      }
      quantity = (int) qtyModel.getValue();
      dispose();
    });
    buttons.add(cancel);
    buttons.add(ok);
    root.add(buttons, BorderLayout.SOUTH);
    getRootPane().setDefaultButton(ok);
    setContentPane(root);

    if (first != null) {
      first.doClick();
    } else {
      lblAvail.setText("Sản phẩm đã hết hàng (hoặc đã nằm hết trong giỏ).");
      ok.setEnabled(false);
    }
    pack();
    setLocationRelativeTo(parent);
  }

  public SizeModel getSelectedSize() {
    return selectedSize;
  }

  public int getQuantity() {
    return quantity;
  }
}
