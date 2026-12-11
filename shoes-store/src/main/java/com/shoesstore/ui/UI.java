package com.shoesstore.ui;

import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;
import java.awt.LayoutManager;
import java.awt.Window;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.FlatLightLaf;

import services.ExcelUtils.ExcelUtil;
import services.Formatter;

/**
 * Giao diện dùng chung: màu sắc, font, nút, bảng, hộp thoại thông báo.
 */
public final class UI {

  public static final Color PRIMARY = new Color(37, 99, 235);
  public static final Color PRIMARY_DARK = new Color(29, 78, 216);
  public static final Color PRIMARY_LIGHT = new Color(219, 234, 254);
  public static final Color SUCCESS = new Color(22, 163, 74);
  public static final Color WARNING = new Color(217, 119, 6);
  public static final Color DANGER = new Color(220, 38, 38);
  public static final Color TEXT = new Color(15, 23, 42);
  public static final Color MUTED = new Color(100, 116, 139);
  public static final Color BORDER = new Color(226, 232, 240);
  public static final Color BG = new Color(243, 246, 250);
  public static final Color SURFACE = Color.WHITE;

  public static final String FONT_FAMILY = "Segoe UI";

  private UI() {
  }

  /** Cài đặt giao diện FlatLaf cho toàn ứng dụng. */
  public static void setupTheme() {
    UIManager.put("defaultFont", new Font(FONT_FAMILY, Font.PLAIN, 13));
    FlatLightLaf.setup();
    UIManager.put("Button.arc", 10);
    UIManager.put("Component.arc", 10);
    UIManager.put("TextComponent.arc", 10);
    UIManager.put("ProgressBar.arc", 10);
    UIManager.put("Component.focusWidth", 1);
    UIManager.put("Component.accentColor", PRIMARY);
    UIManager.put("Component.focusColor", PRIMARY);
    UIManager.put("ScrollBar.thumbArc", 999);
    UIManager.put("ScrollBar.thumbInsets", new java.awt.Insets(2, 2, 2, 2));
    UIManager.put("ScrollBar.width", 12);
    UIManager.put("Table.rowHeight", 32);
    UIManager.put("Table.showHorizontalLines", true);
    UIManager.put("Table.showVerticalLines", false);
    UIManager.put("Table.gridColor", BORDER);
    UIManager.put("Table.selectionBackground", PRIMARY_LIGHT);
    UIManager.put("Table.selectionForeground", TEXT);
    UIManager.put("Table.intercellSpacing", new Dimension(0, 1));
    UIManager.put("TableHeader.height", 34);
    UIManager.put("TableHeader.background", new Color(248, 250, 252));
    UIManager.put("TabbedPane.selectedBackground", Color.WHITE);
    UIManager.put("TabbedPane.underlineColor", PRIMARY);
    UIManager.put("TabbedPane.tabHeight", 36);
    UIManager.put("OptionPane.messageFont", new Font(FONT_FAMILY, Font.PLAIN, 13));
    UIManager.put("Panel.background", BG);
  }

  // ------------------------------------------------------------------ font & label

  public static Font font(int style, float size) {
    return new Font(FONT_FAMILY, style, Math.round(size));
  }

  public static JLabel title(String text) {
    JLabel l = new JLabel(text);
    l.setFont(font(Font.BOLD, 18));
    l.setForeground(TEXT);
    return l;
  }

  public static JLabel label(String text) {
    JLabel l = new JLabel(text);
    l.setForeground(TEXT);
    return l;
  }

  public static JLabel muted(String text) {
    JLabel l = new JLabel(text);
    l.setForeground(MUTED);
    return l;
  }

  // ------------------------------------------------------------------ icon

  public static ImageIcon icon(String resource, int size) {
    URL url = UI.class.getResource(resource);
    if (url == null) {
      return null;
    }
    ImageIcon raw = new ImageIcon(url);
    if (size <= 0) {
      return raw;
    }
    return new ImageIcon(raw.getImage().getScaledInstance(size, size, java.awt.Image.SCALE_SMOOTH));
  }

  // ------------------------------------------------------------------ nút

  public static JButton primaryButton(String text) {
    JButton b = new JButton(text);
    b.setBackground(PRIMARY);
    b.setForeground(Color.WHITE);
    b.setFont(font(Font.BOLD, 13));
    b.putClientProperty(FlatClientProperties.STYLE, "borderWidth:0; focusWidth:0; hoverBackground:#1d4ed8");
    b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    return b;
  }

  public static JButton button(String text) {
    JButton b = new JButton(text);
    b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    return b;
  }

  public static JButton dangerButton(String text) {
    JButton b = new JButton(text);
    b.setForeground(DANGER);
    b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    return b;
  }

  public static JButton successButton(String text) {
    JButton b = new JButton(text);
    b.setBackground(SUCCESS);
    b.setForeground(Color.WHITE);
    b.setFont(font(Font.BOLD, 13));
    b.putClientProperty(FlatClientProperties.STYLE, "borderWidth:0; focusWidth:0; hoverBackground:#15803d");
    b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    return b;
  }

  // ------------------------------------------------------------------ ô nhập

  public static JTextField textField(String placeholder) {
    JTextField f = new JTextField();
    if (placeholder != null) {
      f.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
    }
    return f;
  }

  public static JTextField searchField(String placeholder) {
    JTextField f = textField(placeholder);
    f.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
    Icon search = icon("/resources/icons/search.png", 16);
    if (search != null) {
      f.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, search);
    }
    f.setPreferredSize(new Dimension(260, 34));
    return f;
  }

  // ------------------------------------------------------------------ panel

  /** Panel nền trắng bo góc, có viền mảnh. */
  public static JPanel card() {
    JPanel p = new JPanel();
    p.setBackground(SURFACE);
    p.putClientProperty(FlatClientProperties.STYLE, "arc:14");
    p.setBorder(BorderFactory.createCompoundBorder(
        new com.formdev.flatlaf.ui.FlatLineBorder(new java.awt.Insets(1, 1, 1, 1), BORDER, 1, 14),
        BorderFactory.createEmptyBorder(12, 14, 12, 14)));
    return p;
  }

  public static JPanel row(int align, Component... comps) {
    JPanel p = new JPanel(new FlowLayout(align, 8, 0));
    p.setOpaque(false);
    for (Component c : comps) {
      p.add(c);
    }
    return p;
  }

  /**
   * Thanh công cụ: bên trái là tiêu đề/bộ lọc, bên phải là các nút.
   * Khi cửa sổ hẹp không đủ chỗ cho cả hai, phần nút tự xuống dòng thay vì đè lên bộ lọc.
   */
  public static JPanel toolbar(JComponent left, JComponent right) {
    JPanel p = new JPanel(new ToolbarLayout());
    p.setOpaque(false);
    p.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
    p.add(left != null ? left : new JPanel(null) {
      { setOpaque(false); }
    });
    p.add(right != null ? right : new JPanel(null) {
      { setOpaque(false); }
    });
    // Chiều cao thay đổi theo chiều rộng: báo lại cho container cha khi đổi kiểu xếp
    p.addComponentListener(new java.awt.event.ComponentAdapter() {
      private Boolean last;

      @Override
      public void componentResized(java.awt.event.ComponentEvent e) {
        boolean now = ToolbarLayout.stacked(p);
        if (last != null && last != now) {
          p.revalidate();
        } else if (last == null && now) {
          p.revalidate();
        }
        last = now;
      }
    });
    return p;
  }

  /** Bố cục 2 phần (trái/phải) cho thanh công cụ, tự xếp thành 2 dòng khi hẹp. */
  private static final class ToolbarLayout implements LayoutManager {
    private static final int GAP = 10;

    private static int availableWidth(Container c) {
      int w = c.getWidth();
      if (w <= 0 && c.getParent() != null) {
        w = c.getParent().getWidth();
      }
      Insets in = c.getInsets();
      return w <= 0 ? Integer.MAX_VALUE : w - in.left - in.right;
    }

    private static boolean stacked(Container c) {
      Dimension l = c.getComponent(0).getPreferredSize();
      Dimension r = c.getComponent(1).getPreferredSize();
      return l.width + GAP + r.width > availableWidth(c);
    }

    @Override
    public Dimension preferredLayoutSize(Container c) {
      Dimension l = c.getComponent(0).getPreferredSize();
      Dimension r = c.getComponent(1).getPreferredSize();
      Insets in = c.getInsets();
      Dimension d = stacked(c)
          ? new Dimension(Math.max(l.width, r.width), l.height + 6 + r.height)
          : new Dimension(l.width + GAP + r.width, Math.max(l.height, r.height));
      d.width += in.left + in.right;
      d.height += in.top + in.bottom;
      return d;
    }

    @Override
    public Dimension minimumLayoutSize(Container c) {
      return preferredLayoutSize(c);
    }

    @Override
    public void layoutContainer(Container c) {
      Component left = c.getComponent(0);
      Component right = c.getComponent(1);
      Dimension l = left.getPreferredSize();
      Dimension r = right.getPreferredSize();
      Insets in = c.getInsets();
      int w = c.getWidth() - in.left - in.right;
      if (stacked(c)) {
        left.setBounds(in.left, in.top, Math.min(l.width, w), l.height);
        int rw = Math.min(r.width, w);
        right.setBounds(in.left + w - rw, in.top + l.height + 6, rw, r.height);
      } else {
        int h = Math.max(l.height, r.height);
        left.setBounds(in.left, in.top + (h - l.height) / 2, l.width, l.height);
        right.setBounds(in.left + w - r.width, in.top + (h - r.height) / 2, r.width, r.height);
      }
    }

    @Override
    public void addLayoutComponent(String name, Component comp) {
    }

    @Override
    public void removeLayoutComponent(Component comp) {
    }
  }

  // ------------------------------------------------------------------ bảng

  public static JTable table(javax.swing.table.TableModel model) {
    JTable t = new JTable(model);
    t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
    t.setAutoCreateRowSorter(true);
    t.setFillsViewportHeight(true);
    t.setShowVerticalLines(false);
    t.getTableHeader().setReorderingAllowed(false);
    JTableHeader h = t.getTableHeader();
    h.setFont(font(Font.BOLD, 13));
    DefaultTableCellRenderer money = new DefaultTableCellRenderer() {
      @Override
      protected void setValue(Object value) {
        setText(value instanceof Number n ? Formatter.number(n.doubleValue()) : value == null ? "" : value.toString());
      }
    };
    money.setHorizontalAlignment(SwingConstants.RIGHT);
    t.setDefaultRenderer(Double.class, money);
    DefaultTableCellRenderer center = new DefaultTableCellRenderer();
    center.setHorizontalAlignment(SwingConstants.CENTER);
    t.setDefaultRenderer(Integer.class, center);
    return t;
  }

  public static JScrollPane scroll(Component c) {
    JScrollPane s = new JScrollPane(c);
    s.setBorder(BorderFactory.createLineBorder(BORDER));
    s.getVerticalScrollBar().setUnitIncrement(24);
    return s;
  }

  public static void setColumnWidths(JTable t, int... widths) {
    for (int i = 0; i < widths.length && i < t.getColumnCount(); i++) {
      if (widths[i] > 0) {
        t.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        if (widths[i] <= 80) {
          t.getColumnModel().getColumn(i).setMaxWidth(widths[i] + 40);
        }
      }
    }
  }

  /** Dòng đang chọn (đã quy đổi qua bộ sắp xếp) hoặc -1. */
  public static int selectedModelRow(JTable t) {
    int view = t.getSelectedRow();
    return view < 0 ? -1 : t.convertRowIndexToModel(view);
  }

  // ------------------------------------------------------------------ thông báo

  public static void info(Component parent, String message) {
    JOptionPane.showMessageDialog(parent, message, "Thông báo", JOptionPane.INFORMATION_MESSAGE);
  }

  public static void warn(Component parent, String message) {
    JOptionPane.showMessageDialog(parent, message, "Chú ý", JOptionPane.WARNING_MESSAGE);
  }

  public static void error(Component parent, String message) {
    JOptionPane.showMessageDialog(parent, message, "Lỗi", JOptionPane.ERROR_MESSAGE);
  }

  public static boolean confirm(Component parent, String message) {
    return JOptionPane.showConfirmDialog(parent, message, "Xác nhận", JOptionPane.YES_NO_OPTION,
        JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
  }

  @FunctionalInterface
  public interface Action {
    void run() throws Exception;
  }

  /**
   * Chạy một thao tác, nếu có lỗi thì hiển thị thông báo thân thiện thay vì làm treo ứng dụng.
   *
   * @return true nếu thành công
   */
  public static boolean tryRun(Component parent, Action action) {
    try {
      action.run();
      return true;
    } catch (IllegalArgumentException e) {
      warn(parent, e.getMessage());
    } catch (Exception e) {
      e.printStackTrace();
      error(parent, e.getMessage() == null ? e.toString() : e.getMessage());
    }
    return false;
  }

  public static Window windowOf(Component c) {
    return c == null ? null : SwingUtilities.getWindowAncestor(c);
  }

  // ------------------------------------------------------------------ file

  private static File lastDir;

  /** Hộp thoại chọn nơi lưu file, tự thêm phần mở rộng. */
  public static File chooseSaveFile(Component parent, String suggestedName, String description, String ext) {
    JFileChooser chooser = new JFileChooser(lastDir);
    chooser.setDialogTitle("Lưu file");
    chooser.setFileFilter(new FileNameExtensionFilter(description, ext));
    chooser.setSelectedFile(new File(lastDir, suggestedName));
    if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
      return null;
    }
    File f = chooser.getSelectedFile();
    if (!f.getName().toLowerCase().endsWith("." + ext)) {
      f = new File(f.getParentFile(), f.getName() + "." + ext);
    }
    lastDir = f.getParentFile();
    if (f.exists() && !confirm(parent, "File \"" + f.getName() + "\" đã tồn tại. Ghi đè?")) {
      return null;
    }
    return f;
  }

  /** Mở file bằng ứng dụng mặc định của hệ điều hành (nếu được hỗ trợ). */
  public static void openFile(File f) {
    try {
      if (java.awt.Desktop.isDesktopSupported()) {
        java.awt.Desktop.getDesktop().open(f);
      }
    } catch (Exception ignored) {
      // không mở được cũng không sao
    }
  }

  /** Xuất nội dung JTable (theo thứ tự đang hiển thị) ra file Excel. */
  public static void exportTableToExcel(Component parent, JTable table, String sheetName, String fileName) {
    File f = chooseSaveFile(parent, fileName + ".xlsx", "Excel (*.xlsx)", "xlsx");
    if (f == null) {
      return;
    }
    tryRun(parent, () -> {
      List<List<String>> data = new ArrayList<>();
      List<String> header = new ArrayList<>();
      for (int c = 0; c < table.getColumnCount(); c++) {
        header.add(table.getColumnName(c));
      }
      data.add(header);
      for (int r = 0; r < table.getRowCount(); r++) {
        List<String> row = new ArrayList<>();
        for (int c = 0; c < table.getColumnCount(); c++) {
          Object v = table.getValueAt(r, c);
          if (v instanceof Double d) {
            row.add(String.valueOf(Math.round(d)));
          } else {
            row.add(v == null ? "" : v.toString());
          }
        }
        data.add(row);
      }
      ExcelUtil.writeExcel(data, f.getAbsolutePath(), sheetName);
      if (confirm(parent, "Đã xuất " + table.getRowCount() + " dòng ra file:\n" + f.getAbsolutePath()
          + "\n\nMở file ngay?")) {
        openFile(f);
      }
    });
  }
}
