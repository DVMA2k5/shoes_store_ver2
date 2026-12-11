package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import com.shoesstore.models.ProductModel;
import com.shoesstore.service.CatalogService;
import com.shoesstore.ui.ImageLoader;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;

import services.Authentication;

/** Quản lý sản phẩm. Nhân viên chỉ được xem; quản lý/quản trị được thêm, sửa, ngừng bán. */
public class ProductPage extends Page {

  private final boolean canEdit = Authentication.isManagerOrAbove();
  private final JTextField txtSearch = UI.searchField("Tìm theo mã hoặc tên sản phẩm...");
  private final JComboBox<Item> cbCategory = new JComboBox<>();
  private final JComboBox<String> cbStatus = new JComboBox<>(new String[] { "Tất cả trạng thái", "Đang bán", "Ngừng bán" });
  private final JLabel lblCount = UI.muted("");
  private Map<Integer, String> categories = Map.of();
  private Map<Integer, Integer> stock = Map.of();
  private List<ProductModel> all = List.of();

  private final RowTableModel<ProductModel> model;
  private final JTable table;

  /** Phần tử combobox có id. */
  public record Item(int id, String name) {
    @Override
    public String toString() {
      return name;
    }
  }

  public ProductPage() {
    model = RowTableModel.<ProductModel>builder()
        .col("Ảnh", Icon.class, p -> ImageLoader.load(p.getImage(), 44, 44))
        .col("Mã", Integer.class, ProductModel::getId)
        .col("Tên sản phẩm", ProductModel::getName)
        .col("Thương hiệu", p -> categories.getOrDefault(p.getCategoryId(), ""))
        .col("Giới tính", p -> CatalogService.genderName(p.getGender()))
        .col("Giá bán", Double.class, ProductModel::getPrice)
        .col("Tồn kho", Integer.class, p -> stock.getOrDefault(p.getId(), 0))
        .col("Trạng thái", p -> p.getStatus() == 1 ? "Đang bán" : "Ngừng bán")
        .build();
    table = UI.table(model);
    table.setRowHeight(52);
    UI.setColumnWidths(table, 60, 60, 300, 130, 80, 120, 80, 100);
    table.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (e.getClickCount() == 2) {
          openSelected();
        }
      }
    });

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
    cbCategory.addActionListener(e -> applyFilter());
    cbStatus.addActionListener(e -> applyFilter());

    JPanel filters = UI.row(FlowLayout.LEFT, txtSearch, cbCategory, cbStatus, lblCount);
    JPanel actions = UI.row(FlowLayout.RIGHT);
    JButton btnExcel = UI.button("Xuất Excel");
    btnExcel.addActionListener(e -> UI.exportTableToExcel(this, table, "SanPham", "danh-sach-san-pham"));
    actions.add(btnExcel);
    if (canEdit) {
      JButton btnToggle = UI.button("Ngừng / Mở bán");
      btnToggle.addActionListener(e -> toggleStatus());
      JButton btnDelete = UI.dangerButton("Xóa");
      btnDelete.addActionListener(e -> deleteSelected());
      JButton btnEdit = UI.button("Sửa");
      btnEdit.addActionListener(e -> openSelected());
      JButton btnAdd = UI.primaryButton("+ Thêm sản phẩm");
      btnAdd.addActionListener(e -> {
        if (new ProductDialog(this, null).showDialog()) {
          reload();
        }
      });
      actions.add(btnDelete);
      actions.add(btnToggle);
      actions.add(btnEdit);
      actions.add(btnAdd);
    } else {
      JButton btnView = UI.button("Xem chi tiết");
      btnView.addActionListener(e -> openSelected());
      actions.add(btnView);
    }
    add(UI.toolbar(filters, actions), BorderLayout.NORTH);
    add(UI.scroll(table), BorderLayout.CENTER);
  }

  @Override
  public String getTitle() {
    return "Sản phẩm";
  }

  @Override
  public void reload() {
    categories = CatalogService.categoryNames();
    stock = CatalogService.totalStock();
    all = CatalogService.products();
    Item selected = (Item) cbCategory.getSelectedItem();
    cbCategory.removeAllItems();
    cbCategory.addItem(new Item(0, "Tất cả thương hiệu"));
    categories.forEach((id, name) -> cbCategory.addItem(new Item(id, name)));
    if (selected != null) {
      for (int i = 0; i < cbCategory.getItemCount(); i++) {
        if (cbCategory.getItemAt(i).id() == selected.id()) {
          cbCategory.setSelectedIndex(i);
        }
      }
    }
    applyFilter();
  }

  private void applyFilter() {
    String kw = txtSearch.getText().trim().toLowerCase();
    Item cat = (Item) cbCategory.getSelectedItem();
    int status = cbStatus.getSelectedIndex();
    List<ProductModel> rows = all.stream()
        .filter(p -> kw.isEmpty() || p.getName().toLowerCase().contains(kw) || String.valueOf(p.getId()).equals(kw))
        .filter(p -> cat == null || cat.id() == 0 || p.getCategoryId() == cat.id())
        .filter(p -> status == 0 || (status == 1 && p.getStatus() == 1) || (status == 2 && p.getStatus() != 1))
        .sorted((a, b) -> Integer.compare(b.getId(), a.getId()))
        .collect(Collectors.toList());
    model.setRows(rows);
    lblCount.setText(rows.size() + " sản phẩm");
  }

  private ProductModel selected() {
    ProductModel p = model.getRow(UI.selectedModelRow(table));
    if (p == null) {
      UI.info(this, "Hãy chọn một sản phẩm trong danh sách.");
    }
    return p;
  }

  private void openSelected() {
    ProductModel p = selected();
    if (p != null && new ProductDialog(this, p).showDialog()) {
      reload();
    }
  }

  private void toggleStatus() {
    ProductModel p = selected();
    if (p == null) {
      return;
    }
    boolean selling = p.getStatus() == 1;
    String msg = selling ? "Ngừng bán sản phẩm \"" + p.getName() + "\"?\nSản phẩm sẽ không hiển thị ở màn hình bán hàng."
        : "Mở bán lại sản phẩm \"" + p.getName() + "\"?";
    if (UI.confirm(this, msg) && UI.tryRun(this, () -> CatalogService.setProductStatus(p.getId(), selling ? 0 : 1))) {
      reload();
    }
  }

  private void deleteSelected() {
    ProductModel p = selected();
    if (p == null || !UI.confirm(this, "Xóa sản phẩm \"" + p.getName() + "\"?")) {
      return;
    }
    UI.tryRun(this, () -> {
      boolean deleted = CatalogService.deleteOrDisableProduct(p.getId());
      UI.info(this, deleted ? "Đã xóa sản phẩm."
          : "Sản phẩm đã có giao dịch nên không thể xóa hẳn.\nĐã chuyển sang trạng thái \"Ngừng bán\".");
      reload();
    });
  }
}
