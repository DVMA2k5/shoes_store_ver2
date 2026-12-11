package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;

import com.shoesstore.models.DiscountModel;
import com.shoesstore.service.CatalogService;
import com.shoesstore.service.DiscountService;
import com.shoesstore.ui.FormPanel;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;
import com.toedter.calendar.JDateChooser;

import services.Formatter;

/** Quản lý chương trình khuyến mãi theo thương hiệu. */
public class DiscountPage extends Page {

  private final RowTableModel<DiscountModel> model;
  private final JTable table;
  private Map<Integer, String> categories = Map.of();
  private final Map<Integer, String> appliesTo = new java.util.HashMap<>();

  public DiscountPage() {
    model = RowTableModel.<DiscountModel>builder()
        .col("Mã", Integer.class, DiscountModel::getId)
        .col("Tên chương trình", DiscountModel::getDiscountName)
        .col("Giảm", d -> d.getDiscountPercentage() + "%")
        .col("Bắt đầu", d -> Formatter.dateTime(d.getStartDay()))
        .col("Kết thúc", d -> Formatter.dateTime(d.getEndDay()))
        .col("Áp dụng cho", d -> appliesTo.getOrDefault(d.getId(), "(chưa chọn)"))
        .col("Trạng thái", DiscountPage::status)
        .build();
    table = UI.table(model);
    UI.setColumnWidths(table, 50, 260, 60, 130, 130, 260, 110);
    table.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
          edit();
        }
      }
    });
    JButton add = UI.primaryButton("+ Tạo khuyến mãi");
    add.addActionListener(e -> openDialog(null));
    JButton edit = UI.button("Sửa");
    edit.addActionListener(e -> edit());
    JButton end = UI.button("Kết thúc ngay");
    end.addActionListener(e -> {
      DiscountModel d = selected();
      if (d != null && UI.confirm(this, "Kết thúc chương trình \"" + d.getDiscountName() + "\" ngay bây giờ?")
          && UI.tryRun(this, () -> DiscountService.endNow(d.getId()))) {
        reload();
      }
    });
    JButton del = UI.dangerButton("Xóa");
    del.addActionListener(e -> {
      DiscountModel d = selected();
      if (d != null && UI.confirm(this, "Xóa chương trình \"" + d.getDiscountName() + "\"?")
          && UI.tryRun(this, () -> DiscountService.delete(d.getId()))) {
        reload();
      }
    });
    add(UI.toolbar(UI.muted("Khuyến mãi được tự động áp dụng khi bán hàng cho sản phẩm thuộc thương hiệu đã chọn."),
        UI.row(FlowLayout.RIGHT, del, end, edit, add)), BorderLayout.NORTH);
    add(UI.scroll(table), BorderLayout.CENTER);
  }

  private static String status(DiscountModel d) {
    long now = System.currentTimeMillis();
    if (d.getEndDay() != null && d.getEndDay().getTime() < now) {
      return "Đã kết thúc";
    }
    if (d.getStartDay() != null && d.getStartDay().getTime() > now) {
      return "Sắp diễn ra";
    }
    return "Đang áp dụng";
  }

  @Override
  public String getTitle() {
    return "Khuyến mãi";
  }

  @Override
  public void reload() {
    categories = CatalogService.categoryNames();
    List<DiscountModel> list = DiscountService.getAll();
    appliesTo.clear();
    for (DiscountModel d : list) {
      List<String> names = new ArrayList<>();
      for (int id : DiscountService.getCategoryIds(d.getId())) {
        names.add(categories.getOrDefault(id, "#" + id));
      }
      if (!names.isEmpty()) {
        appliesTo.put(d.getId(), names.size() == categories.size() ? "Tất cả thương hiệu" : String.join(", ", names));
      }
    }
    model.setRows(list);
  }

  private DiscountModel selected() {
    DiscountModel d = model.getRow(UI.selectedModelRow(table));
    if (d == null) {
      UI.info(this, "Hãy chọn một chương trình khuyến mãi.");
    }
    return d;
  }

  private void edit() {
    DiscountModel d = selected();
    if (d != null) {
      openDialog(d);
    }
  }

  private void openDialog(DiscountModel d) {
    JDialog dlg = new JDialog(UI.windowOf(this), d == null ? "Tạo khuyến mãi" : "Sửa khuyến mãi",
        JDialog.ModalityType.APPLICATION_MODAL);
    JTextField name = UI.textField("VD: Sale cuối năm");
    SpinnerNumberModel pct = new SpinnerNumberModel(10, 1, 90, 1);
    JDateChooser from = new JDateChooser();
    JDateChooser to = new JDateChooser();
    from.setDateFormatString("dd/MM/yyyy");
    to.setDateFormatString("dd/MM/yyyy");
    LocalDate today = LocalDate.now();
    from.setDate(Date.from(today.atStartOfDay(ZoneId.systemDefault()).toInstant()));
    to.setDate(Date.from(today.plusDays(7).atStartOfDay(ZoneId.systemDefault()).toInstant()));
    List<JCheckBox> boxes = new ArrayList<>();
    JPanel cats = new JPanel(new GridLayout(0, 3, 6, 4));
    cats.setOpaque(false);
    List<Integer> selectedCats = d == null ? List.of() : DiscountService.getCategoryIds(d.getId());
    categories.forEach((id, n) -> {
      JCheckBox cb = new JCheckBox(n, selectedCats.contains(id));
      cb.putClientProperty("id", id);
      cb.setOpaque(false);
      boxes.add(cb);
      cats.add(cb);
    });
    JCheckBox all = new JCheckBox("Chọn tất cả thương hiệu");
    all.setOpaque(false);
    all.addActionListener(e -> boxes.forEach(b -> b.setSelected(all.isSelected())));
    if (d != null) {
      name.setText(d.getDiscountName());
      pct.setValue(d.getDiscountPercentage());
      from.setDate(d.getStartDay());
      to.setDate(d.getEndDay());
    }
    FormPanel form = new FormPanel();
    form.addRequired("Tên chương trình", name);
    form.addRequired("Mức giảm (%)", new JSpinner(pct));
    form.addRequired("Từ ngày", from);
    form.addRequired("Đến hết ngày", to);
    form.addFull(UI.label("Áp dụng cho thương hiệu:"));
    form.addFull(all);
    JScrollPane sp = new JScrollPane(cats);
    sp.setBorder(BorderFactory.createLineBorder(UI.BORDER));
    sp.setPreferredSize(new Dimension(460, 120));
    form.addFull(sp);

    JButton ok = UI.primaryButton("Lưu");
    JButton cancel = UI.button("Hủy");
    cancel.addActionListener(e -> dlg.dispose());
    ok.addActionListener(e -> {
      List<Integer> ids = new ArrayList<>();
      for (JCheckBox b : boxes) {
        if (b.isSelected()) {
          ids.add((Integer) b.getClientProperty("id"));
        }
      }
      Date f = from.getDate();
      Date t = to.getDate();
      DiscountModel m = new DiscountModel(d == null ? 0 : d.getId(), name.getText(), (int) pct.getValue(),
          f == null ? null : Timestamp.valueOf(toLocal(f).atStartOfDay()),
          t == null ? null : Timestamp.valueOf(toLocal(t).atTime(23, 59, 59)));
      if (UI.tryRun(dlg, () -> DiscountService.save(m, ids))) {
        dlg.dispose();
        reload();
      }
    });
    JPanel root = new JPanel(new BorderLayout(0, 10));
    root.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
    root.add(form, BorderLayout.CENTER);
    root.add(UI.row(FlowLayout.RIGHT, cancel, ok), BorderLayout.SOUTH);
    dlg.setContentPane(root);
    dlg.pack();
    dlg.setLocationRelativeTo(this);
    dlg.setVisible(true);
  }

  private static LocalDate toLocal(Date d) {
    return d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
  }
}
