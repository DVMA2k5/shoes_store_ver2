package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.List;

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

import com.shoesstore.service.ReportService;
import com.shoesstore.service.ReportService.ImportRow;
import com.shoesstore.service.ReportService.LineRow;
import com.shoesstore.ui.DateRangeBar;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;

import services.Formatter;
import services.PDFWriter;

/** Danh sách phiếu nhập hàng. */
public class ImportPage extends Page {

  private final DateRangeBar range = new DateRangeBar(0);
  private final JTextField txtSearch = UI.searchField("Mã phiếu, người lập, nhà cung cấp...");
  private final JLabel lblSummary = UI.muted("");
  private final RowTableModel<ImportRow> model;
  private final JTable table;
  private final Timer debounce = new Timer(300, e -> reload());

  public ImportPage() {
    model = RowTableModel.<ImportRow>builder()
        .col("Mã phiếu", Integer.class, ImportRow::id)
        .col("Ngày nhập", r -> Formatter.dateTime(r.date()))
        .col("Nhà cung cấp", r -> r.supplierName() == null ? "" : r.supplierName())
        .col("Người lập", ImportRow::employeeName)
        .col("Số lượng", Integer.class, ImportRow::totalQuantity)
        .col("Tổng tiền", Double.class, ImportRow::total)
        .col("Ghi chú", r -> r.note() == null ? "" : r.note())
        .build();
    table = UI.table(model);
    UI.setColumnWidths(table, 80, 130, 200, 150, 80, 130, 200);
    table.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
          showDetail();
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

    JButton btnNew = UI.primaryButton("+ Tạo phiếu nhập");
    btnNew.addActionListener(e -> {
      ImportCreateDialog d = new ImportCreateDialog(this);
      d.setVisible(true);
      if (d.getImportId() > 0) {
        reload();
        if (UI.confirm(this, "Đã tạo phiếu nhập #" + d.getImportId() + ". In phiếu nhập (PDF)?")) {
          print(d.getImportId());
        }
      }
    });
    JButton btnDetail = UI.button("Xem chi tiết");
    btnDetail.addActionListener(e -> showDetail());
    JButton btnPrint = UI.button("In phiếu");
    btnPrint.addActionListener(e -> {
      ImportRow r = selected();
      if (r != null) {
        print(r.id());
      }
    });
    JButton btnExcel = UI.button("Xuất Excel");
    btnExcel.addActionListener(e -> UI.exportTableToExcel(this, table, "PhieuNhap", "danh-sach-phieu-nhap"));
    add(UI.toolbar(UI.row(FlowLayout.LEFT, txtSearch, range),
        UI.row(FlowLayout.RIGHT, btnExcel, btnPrint, btnDetail, btnNew)), BorderLayout.NORTH);
    add(UI.scroll(table), BorderLayout.CENTER);
    add(UI.row(FlowLayout.LEFT, lblSummary), BorderLayout.SOUTH);
  }

  @Override
  public String getTitle() {
    return "Nhập hàng";
  }

  @Override
  public void reload() {
    UI.tryRun(this, () -> {
      range.validateRange();
      List<ImportRow> rows = ReportService.findImports(range.getFrom(), range.getTo(), txtSearch.getText());
      model.setRows(rows);
      lblSummary.setText(rows.size() + " phiếu · " + rows.stream().mapToInt(ImportRow::totalQuantity).sum()
          + " đôi · Tổng chi: " + Formatter.money(rows.stream().mapToDouble(ImportRow::total).sum()));
    });
  }

  private ImportRow selected() {
    ImportRow r = model.getRow(UI.selectedModelRow(table));
    if (r == null) {
      UI.info(this, "Hãy chọn một phiếu nhập.");
    }
    return r;
  }

  private void print(int importId) {
    File f = UI.chooseSaveFile(this, "phieu-nhap-" + importId + ".pdf", "PDF (*.pdf)", "pdf");
    if (f != null && UI.tryRun(this, () -> PDFWriter.getInstance().exportImport(importId, f.getAbsolutePath()))) {
      UI.openFile(f);
    }
  }

  private void showDetail() {
    ImportRow r = selected();
    if (r == null) {
      return;
    }
    JDialog d = new JDialog(UI.windowOf(this), "Phiếu nhập #" + r.id(), JDialog.ModalityType.APPLICATION_MODAL);
    RowTableModel<LineRow> m = RowTableModel.<LineRow>builder()
        .col("Mã SP", Integer.class, LineRow::productId)
        .col("Sản phẩm", LineRow::productName)
        .col("Size", LineRow::sizeName)
        .col("SL", Integer.class, LineRow::quantity)
        .col("Giá nhập", Double.class, LineRow::price)
        .col("Thành tiền", Double.class, LineRow::amount)
        .build();
    m.setRows(ReportService.getImportLines(r.id()));
    JTable t = UI.table(m);
    UI.setColumnWidths(t, 60, 260, 60, 50, 110, 120);
    JPanel root = new JPanel(new BorderLayout(0, 10));
    root.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));
    root.add(new JLabel("<html>Ngày nhập: <b>" + Formatter.dateTime(r.date()) + "</b> · Nhà cung cấp: <b>"
        + (r.supplierName() == null ? "-" : r.supplierName()) + "</b> · Người lập: <b>" + r.employeeName()
        + "</b>" + (r.note() == null ? "" : "<br>Ghi chú: " + r.note()) + "</html>"), BorderLayout.NORTH);
    javax.swing.JScrollPane sp = UI.scroll(t);
    sp.setPreferredSize(new Dimension(680, 300));
    root.add(sp, BorderLayout.CENTER);
    JButton print = UI.button("In phiếu (PDF)");
    print.addActionListener(e -> print(r.id()));
    JPanel south = new JPanel(new BorderLayout());
    south.setOpaque(false);
    south.add(print, BorderLayout.WEST);
    south.add(new JLabel("<html>Tổng: <b>" + r.totalQuantity() + "</b> đôi · <b style='color:#dc2626'>"
        + Formatter.money(r.total()) + "</b></html>"), BorderLayout.EAST);
    root.add(south, BorderLayout.SOUTH);
    d.setContentPane(root);
    d.pack();
    d.setLocationRelativeTo(this);
    d.setVisible(true);
  }
}
