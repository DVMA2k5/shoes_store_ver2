package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.List;
import java.util.stream.Collectors;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;

import com.shoesstore.service.ReportService;
import com.shoesstore.service.ReportService.StockRow;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;

/** Tồn kho chi tiết theo từng size. */
public class InventoryPage extends Page {

  private final JTextField txtSearch = UI.searchField("Tìm sản phẩm, thương hiệu...");
  private final JCheckBox chkLow = new JCheckBox("Chỉ hiện size còn tối đa");
  private final SpinnerNumberModel lowModel = new SpinnerNumberModel(5, 0, 1000, 1);
  private final JCheckBox chkHideZero = new JCheckBox("Ẩn size đã hết", false);
  private final JLabel lblSummary = UI.muted("");
  private final RowTableModel<StockRow> model;
  private final JTable table;
  private List<StockRow> all = List.of();

  public InventoryPage() {
    model = RowTableModel.<StockRow>builder()
        .col("Mã SP", Integer.class, StockRow::productId)
        .col("Sản phẩm", StockRow::productName)
        .col("Thương hiệu", StockRow::category)
        .col("Size", StockRow::sizeName)
        .col("Tồn kho", Integer.class, StockRow::quantity)
        .col("Trạng thái SP", r -> r.productStatus() == 1 ? "Đang bán" : "Ngừng bán")
        .build();
    table = UI.table(model);
    UI.setColumnWidths(table, 70, 320, 140, 70, 90, 110);
    DefaultTableCellRenderer qtyRenderer = new DefaultTableCellRenderer() {
      @Override
      public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean focus, int r, int c) {
        Component comp = super.getTableCellRendererComponent(t, v, sel, focus, r, c);
        setHorizontalAlignment(CENTER);
        int q = v instanceof Integer i ? i : 0;
        comp.setForeground(q == 0 ? UI.DANGER : q <= (int) lowModel.getValue() ? UI.WARNING : UI.TEXT);
        setFont(getFont().deriveFont(q <= (int) lowModel.getValue() ? java.awt.Font.BOLD : java.awt.Font.PLAIN));
        if (!sel) {
          comp.setBackground(Color.WHITE);
        }
        return comp;
      }
    };
    table.getColumnModel().getColumn(4).setCellRenderer(qtyRenderer);

    txtSearch.getDocument().addDocumentListener(new DocumentListener() {
      public void insertUpdate(DocumentEvent e) {
        applyFilter();
      }

      public void removeUpdate(DocumentEvent e) {
        applyFilter();
      }

      public void changedUpdate(DocumentEvent e) {
        applyFilter();
      }
    });
    chkLow.setOpaque(false);
    chkHideZero.setOpaque(false);
    chkLow.addActionListener(e -> applyFilter());
    chkHideZero.addActionListener(e -> applyFilter());
    lowModel.addChangeListener(e -> applyFilter());
    JSpinner spLow = new JSpinner(lowModel);
    spLow.setPreferredSize(new java.awt.Dimension(60, 30));

    JButton btnExcel = UI.button("Xuất Excel");
    btnExcel.addActionListener(e -> UI.exportTableToExcel(this, table, "TonKho", "ton-kho"));
    JButton btnRefresh = UI.button("Làm mới");
    btnRefresh.addActionListener(e -> reload());
    add(UI.toolbar(UI.row(FlowLayout.LEFT, txtSearch, chkLow, spLow, new JLabel("đôi"), chkHideZero),
        UI.row(FlowLayout.RIGHT, btnRefresh, btnExcel)), BorderLayout.NORTH);
    add(UI.scroll(table), BorderLayout.CENTER);
    JLabel hint = lblSummary;
    add(UI.row(FlowLayout.LEFT, hint), BorderLayout.SOUTH);
  }

  @Override
  public String getTitle() {
    return "Tồn kho";
  }

  @Override
  public void reload() {
    all = ReportService.stock(null);
    applyFilter();
  }

  private void applyFilter() {
    String kw = txtSearch.getText().trim().toLowerCase();
    int low = (int) lowModel.getValue();
    List<StockRow> rows = all.stream()
        .filter(r -> kw.isEmpty() || r.productName().toLowerCase().contains(kw)
            || (r.category() != null && r.category().toLowerCase().contains(kw))
            || String.valueOf(r.productId()).equals(kw))
        .filter(r -> !chkLow.isSelected() || (r.quantity() <= low && r.productStatus() == 1))
        .filter(r -> !chkHideZero.isSelected() || r.quantity() > 0)
        .collect(Collectors.toList());
    model.setRows(rows);
    int total = rows.stream().mapToInt(StockRow::quantity).sum();
    long lowCount = all.stream().filter(r -> r.quantity() <= low && r.productStatus() == 1).count();
    lblSummary.setText(rows.size() + " dòng · Tổng " + total + " đôi · " + lowCount + " size đang bán còn tối đa " + low + " đôi");
  }
}
