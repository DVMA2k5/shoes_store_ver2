package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import com.shoesstore.bus.SupplierBUS;
import com.shoesstore.models.ProductModel;
import com.shoesstore.models.SizeModel;
import com.shoesstore.models.SupplierModel;
import com.shoesstore.service.CatalogService;
import com.shoesstore.service.ImportService;
import com.shoesstore.service.ImportService.ImportLine;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;

import services.Authentication;
import services.Formatter;
import services.Validation;

/** Tạo phiếu nhập hàng mới. */
public class ImportCreateDialog extends JDialog {

  private final JComboBox<Object> cbSupplier = new JComboBox<>();
  private final JTextField txtNote = UI.textField("Ghi chú (không bắt buộc)");
  private final JComboBox<ProductItem> cbProduct = new JComboBox<>();
  private final JComboBox<SizeModel> cbSize = new JComboBox<>();
  private final SpinnerNumberModel qtyModel = new SpinnerNumberModel(10, 1, 10000, 1);
  private final JTextField txtPrice = UI.textField("Giá nhập / đôi");
  private final List<ImportLine> lines = new ArrayList<>();
  private final RowTableModel<ImportLine> model;
  private final JLabel lblTotal = new JLabel();
  private int importId;

  private record ProductItem(ProductModel p) {
    @Override
    public String toString() {
      return "#" + p.getId() + " - " + p.getName() + (p.getStatus() == 1 ? "" : " (ngừng bán)");
    }
  }

  public ImportCreateDialog(Component parent) {
    super(UI.windowOf(parent), "Tạo phiếu nhập hàng", ModalityType.APPLICATION_MODAL);
    SupplierBUS.getInstance().refreshData();
    cbSupplier.addItem("-- Chọn nhà cung cấp --");
    for (SupplierModel s : SupplierBUS.getInstance().getAllModels()) {
      if (s.getStatus() == 1) {
        cbSupplier.addItem(s);
      }
    }
    for (ProductModel p : CatalogService.products().stream()
        .sorted((a, b) -> a.getName().compareToIgnoreCase(b.getName())).collect(Collectors.toList())) {
      cbProduct.addItem(new ProductItem(p));
    }
    for (SizeModel s : CatalogService.sizes()) {
      cbSize.addItem(s);
    }
    cbSize.setRenderer(new javax.swing.DefaultListCellRenderer() {
      @Override
      public Component getListCellRendererComponent(javax.swing.JList<?> l, Object v, int i, boolean s, boolean f) {
        return super.getListCellRendererComponent(l, v instanceof SizeModel sm ? "Size " + sm.getSize() : v, i, s, f);
      }
    });
    cbProduct.addActionListener(e -> suggestPrice());

    JPanel root = new JPanel(new BorderLayout(0, 10));
    root.setBackground(UI.SURFACE);
    root.setBorder(BorderFactory.createEmptyBorder(16, 16, 12, 16));

    JPanel head = new JPanel(new BorderLayout(10, 8));
    head.setOpaque(false);
    JPanel info = UI.row(FlowLayout.LEFT, UI.label("Nhà cung cấp:"), cbSupplier, UI.label("Ghi chú:"), txtNote);
    cbSupplier.setPreferredSize(new Dimension(240, 32));
    txtNote.setPreferredSize(new Dimension(300, 32));
    head.add(info, BorderLayout.NORTH);

    JPanel adder = UI.card();
    adder.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
    cbProduct.setPreferredSize(new Dimension(320, 32));
    cbProduct.setMaximumRowCount(16);
    cbSize.setPreferredSize(new Dimension(100, 32));
    JSpinner spQty = new JSpinner(qtyModel);
    spQty.setPreferredSize(new Dimension(80, 32));
    txtPrice.setPreferredSize(new Dimension(130, 32));
    JButton btnAdd = UI.primaryButton("Thêm dòng");
    btnAdd.addActionListener(e -> {
      try {
        spQty.commitEdit();
      } catch (java.text.ParseException ignored) {
        // giữ giá trị cũ
      }
      addLine();
    });
    adder.add(UI.label("Sản phẩm"));
    adder.add(cbProduct);
    adder.add(cbSize);
    adder.add(UI.label("SL"));
    adder.add(spQty);
    adder.add(txtPrice);
    adder.add(btnAdd);
    head.add(adder, BorderLayout.CENTER);
    root.add(head, BorderLayout.NORTH);

    model = RowTableModel.<ImportLine>builder()
        .col("Mã SP", Integer.class, l -> l.productId)
        .col("Sản phẩm", l -> l.productName)
        .col("Size", l -> l.sizeName)
        .col("SL", Integer.class, l -> l.quantity)
        .col("Giá nhập", Double.class, l -> l.price)
        .col("Thành tiền", Double.class, ImportLine::amount)
        .col("", l -> "✕ Xóa")
        .build();
    JTable table = UI.table(model);
    UI.setColumnWidths(table, 60, 300, 60, 60, 110, 120, 60);
    table.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        int row = table.rowAtPoint(e.getPoint());
        if (row >= 0 && table.columnAtPoint(e.getPoint()) == 6) {
          lines.remove(table.convertRowIndexToModel(row));
          refresh();
        }
      }
    });
    javax.swing.JScrollPane sp = UI.scroll(table);
    sp.setPreferredSize(new Dimension(860, 320));
    root.add(sp, BorderLayout.CENTER);

    JPanel south = new JPanel(new BorderLayout());
    south.setOpaque(false);
    lblTotal.setFont(UI.font(Font.BOLD, 15));
    south.add(lblTotal, BorderLayout.WEST);
    JButton cancel = UI.button("Hủy");
    cancel.addActionListener(e -> {
      if (lines.isEmpty() || UI.confirm(this, "Bỏ phiếu nhập đang soạn?")) {
        dispose();
      }
    });
    JButton save = UI.successButton("Lưu phiếu nhập");
    save.addActionListener(e -> save());
    south.add(UI.row(FlowLayout.RIGHT, cancel, save), BorderLayout.EAST);
    root.add(south, BorderLayout.SOUTH);

    setContentPane(root);
    suggestPrice();
    refresh();
    pack();
    setLocationRelativeTo(parent);
  }

  /** Gợi ý giá nhập = 60% giá bán (có thể sửa). */
  private void suggestPrice() {
    ProductItem it = (ProductItem) cbProduct.getSelectedItem();
    if (it != null) {
      txtPrice.setText(Formatter.number(Math.round(it.p().getPrice() * 0.6 / 1000.0) * 1000));
    }
  }

  private void addLine() {
    ProductItem it = (ProductItem) cbProduct.getSelectedItem();
    SizeModel size = (SizeModel) cbSize.getSelectedItem();
    Double price = Validation.parseMoney(txtPrice.getText());
    if (it == null || size == null) {
      UI.warn(this, "Hãy chọn sản phẩm và size.");
      return;
    }
    if (price == null || price <= 0) {
      UI.warn(this, "Giá nhập không hợp lệ.");
      return;
    }
    int qty = (int) qtyModel.getValue();
    for (ImportLine l : lines) {
      if (l.productId == it.p().getId() && l.sizeId == size.getId()) {
        l.quantity += qty;
        l.price = price;
        refresh();
        return;
      }
    }
    lines.add(new ImportLine(it.p().getId(), it.p().getName(), size.getId(), size.getSize(), qty, price));
    refresh();
  }

  private void refresh() {
    model.setRows(lines);
    lblTotal.setText(lines.size() + " dòng · " + lines.stream().mapToInt(l -> l.quantity).sum() + " đôi · Tổng: "
        + Formatter.money(ImportService.total(lines)));
  }

  private void save() {
    Object sup = cbSupplier.getSelectedItem();
    Integer supplierId = sup instanceof SupplierModel s ? s.getId() : null;
    if (supplierId == null && !UI.confirm(this, "Chưa chọn nhà cung cấp. Vẫn lưu phiếu nhập?")) {
      return;
    }
    UI.tryRun(this, () -> {
      importId = ImportService.createImport(Authentication.getCurrentUser().getId(), supplierId, txtNote.getText(),
          lines);
      dispose();
    });
  }

  public int getImportId() {
    return importId;
  }
}
