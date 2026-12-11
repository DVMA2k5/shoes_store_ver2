package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.IntConsumer;

import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;

import com.shoesstore.dao.DatabaseConnection;
import com.shoesstore.service.CatalogService;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.UI;

/** Quản lý thương hiệu (danh mục) và kích cỡ giày. */
public class CatalogPage extends Page {

  /** Một dòng danh mục: id, tên, số sản phẩm/tồn kho liên quan. */
  public record Entry(int id, String name, int count) {
  }

  private final RowTableModel<Entry> brandModel = RowTableModel.<Entry>builder()
      .col("Mã", Integer.class, Entry::id)
      .col("Thương hiệu", Entry::name)
      .col("Số sản phẩm", Integer.class, Entry::count)
      .build();
  private final RowTableModel<Entry> sizeModel = RowTableModel.<Entry>builder()
      .col("Mã", Integer.class, Entry::id)
      .col("Size", Entry::name)
      .col("Tồn kho (đôi)", Integer.class, Entry::count)
      .build();

  public CatalogPage() {
    JPanel grid = new JPanel(new GridLayout(1, 2, 16, 0));
    grid.setOpaque(false);
    grid.add(section("Thương hiệu", brandModel, "thương hiệu", CatalogService::saveCategory,
        CatalogService::deleteCategory));
    grid.add(section("Kích cỡ (size)", sizeModel, "size", CatalogService::saveSize, CatalogService::deleteSize));
    add(grid, BorderLayout.CENTER);
  }

  private JPanel section(String title, RowTableModel<Entry> model, String noun, BiConsumer<Integer, String> save,
      IntConsumer delete) {
    JPanel card = UI.card();
    card.setLayout(new BorderLayout(0, 8));
    JTable table = UI.table(model);
    UI.setColumnWidths(table, 60, 220, 110);

    JButton add = UI.primaryButton("+ Thêm");
    add.addActionListener(e -> {
      String name = JOptionPane.showInputDialog(this, "Tên " + noun + " mới:", "Thêm " + noun,
          JOptionPane.PLAIN_MESSAGE);
      if (name != null && UI.tryRun(this, () -> save.accept(0, name))) {
        reload();
      }
    });
    JButton edit = UI.button("Đổi tên");
    edit.addActionListener(e -> {
      Entry en = model.getRow(UI.selectedModelRow(table));
      if (en == null) {
        UI.info(this, "Hãy chọn " + noun + " cần đổi tên.");
        return;
      }
      Object name = JOptionPane.showInputDialog(this, "Tên mới:", "Đổi tên " + noun, JOptionPane.PLAIN_MESSAGE, null,
          null, en.name());
      if (name != null && UI.tryRun(this, () -> save.accept(en.id(), name.toString()))) {
        reload();
      }
    });
    JButton del = UI.dangerButton("Xóa");
    del.addActionListener(e -> {
      Entry en = model.getRow(UI.selectedModelRow(table));
      if (en == null) {
        UI.info(this, "Hãy chọn " + noun + " cần xóa.");
        return;
      }
      if (UI.confirm(this, "Xóa " + noun + " \"" + en.name() + "\"?")
          && UI.tryRun(this, () -> delete.accept(en.id()))) {
        reload();
      }
    });
    card.add(UI.toolbar(SalesPage.sectionTitle(title), UI.row(FlowLayout.RIGHT, del, edit, add)), BorderLayout.NORTH);
    card.add(UI.scroll(table), BorderLayout.CENTER);
    return card;
  }

  @Override
  public String getTitle() {
    return "Thương hiệu & Size";
  }

  @Override
  public void reload() {
    brandModel.setRows(query("SELECT c.id, c.name, (SELECT COUNT(*) FROM products p WHERE p.category_id = c.id) "
        + "FROM categories c ORDER BY c.name"));
    sizeModel.setRows(query("SELECT s.id, s.name, (SELECT COALESCE(SUM(quantity),0) FROM size_items si WHERE si.size_id = s.id) "
        + "FROM sizes s ORDER BY TRY_CAST(s.name AS INT), s.name"));
  }

  private List<Entry> query(String sql) {
    List<Entry> list = new ArrayList<>();
    try (ResultSet rs = DatabaseConnection.executeQuery(sql)) {
      while (rs.next()) {
        list.add(new Entry(rs.getInt(1), rs.getString(2), rs.getInt(3)));
      }
    } catch (java.sql.SQLException e) {
      throw new com.shoesstore.dao.DataAccessException(e);
    }
    return list;
  }
}
