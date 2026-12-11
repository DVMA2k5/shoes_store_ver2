package com.shoesstore.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import javax.swing.table.AbstractTableModel;

/**
 * Table model gắn với danh sách đối tượng: mỗi cột là một hàm lấy giá trị từ đối tượng.
 */
public class RowTableModel<T> extends AbstractTableModel {

  private final String[] columns;
  private final Class<?>[] types;
  private final List<Function<T, Object>> getters;
  private List<T> rows = new ArrayList<>();

  private RowTableModel(String[] columns, Class<?>[] types, List<Function<T, Object>> getters) {
    this.columns = columns;
    this.types = types;
    this.getters = getters;
  }

  public static <T> Builder<T> builder() {
    return new Builder<>();
  }

  public static class Builder<T> {
    private final List<String> names = new ArrayList<>();
    private final List<Class<?>> types = new ArrayList<>();
    private final List<Function<T, Object>> getters = new ArrayList<>();

    public Builder<T> col(String name, Class<?> type, Function<T, Object> getter) {
      names.add(name);
      types.add(type);
      getters.add(getter);
      return this;
    }

    public Builder<T> col(String name, Function<T, Object> getter) {
      return col(name, String.class, getter);
    }

    public RowTableModel<T> build() {
      return new RowTableModel<>(names.toArray(new String[0]), types.toArray(new Class<?>[0]), getters);
    }
  }

  public void setRows(List<T> rows) {
    this.rows = new ArrayList<>(rows);
    fireTableDataChanged();
  }

  public List<T> getRows() {
    return rows;
  }

  public T getRow(int modelIndex) {
    return modelIndex < 0 || modelIndex >= rows.size() ? null : rows.get(modelIndex);
  }

  @Override
  public int getRowCount() {
    return rows.size();
  }

  @Override
  public int getColumnCount() {
    return columns.length;
  }

  @Override
  public String getColumnName(int column) {
    return columns[column];
  }

  @Override
  public Class<?> getColumnClass(int columnIndex) {
    return types[columnIndex];
  }

  @Override
  public Object getValueAt(int rowIndex, int columnIndex) {
    return getters.get(columnIndex).apply(rows.get(rowIndex));
  }
}
