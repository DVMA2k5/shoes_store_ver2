package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingConstants;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.AbstractTableModel;

import com.shoesstore.models.CustomerModel;
import com.shoesstore.models.ProductModel;
import com.shoesstore.service.CatalogService;
import com.shoesstore.service.DiscountService;
import com.shoesstore.service.SalesService;
import com.shoesstore.service.SalesService.CartLine;
import com.shoesstore.service.SalesService.Totals;
import com.shoesstore.ui.ImageLoader;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.UI;
import com.shoesstore.ui.WrapLayout;
import com.shoesstore.ui.pages.ProductPage.Item;

import services.Authentication;
import services.Formatter;
import services.Validation;

/** Màn hình bán hàng tại quầy (POS). */
public class SalesPage extends Page {

  private final JTextField txtSearch = UI.searchField("Tìm sản phẩm theo tên hoặc mã...");
  private final JComboBox<Item> cbCategory = new JComboBox<>();
  private final JPanel grid = new JPanel(new WrapLayout(FlowLayout.LEFT, 12, 12));

  private final List<CartLine> cart = new ArrayList<>();
  private final CartModel cartModel = new CartModel();
  private final JTable cartTable = UI.table(cartModel);

  private final JTextField txtPhone = UI.textField("SĐT khách hàng (để trống = khách lẻ)");
  private final JLabel lblCustomer = UI.muted("Khách vãng lai");
  private final JLabel lblGross = new JLabel();
  private final JLabel lblPromo = new JLabel();
  private final JLabel lblTotal = new JLabel();
  private CustomerModel customer;

  private List<ProductModel> products = List.of();
  private Map<Integer, Integer> stock = Map.of();
  private Map<Integer, Integer> promo = Map.of();
  private Map<Integer, String> categories = Map.of();

  public SalesPage() {
    setLayout(new BorderLayout(14, 0));
    add(buildCatalog(), BorderLayout.CENTER);
    add(buildCart(), BorderLayout.EAST);
  }

  @Override
  public String getTitle() {
    return "Bán hàng";
  }

  // ------------------------------------------------------------------ danh sách sản phẩm

  private JPanel buildCatalog() {
    JPanel p = new JPanel(new BorderLayout());
    p.setOpaque(false);
    cbCategory.addActionListener(e -> renderGrid());
    txtSearch.getDocument().addDocumentListener(new DocumentListener() {
      public void insertUpdate(DocumentEvent e) {
        renderGrid();
      }

      public void removeUpdate(DocumentEvent e) {
        renderGrid();
      }

      public void changedUpdate(DocumentEvent e) {
        renderGrid();
      }
    });
    JButton btnRefresh = UI.button("Làm mới");
    btnRefresh.addActionListener(e -> reload());
    p.add(UI.toolbar(UI.row(FlowLayout.LEFT, txtSearch, cbCategory), UI.row(FlowLayout.RIGHT, btnRefresh)),
        BorderLayout.NORTH);
    grid.setBackground(UI.BG);
    JScrollPane sp = new JScrollPane(grid);
    sp.setBorder(null);
    sp.getVerticalScrollBar().setUnitIncrement(30);
    sp.getViewport().setBackground(UI.BG);
    p.add(sp, BorderLayout.CENTER);
    return p;
  }

  @Override
  public void reload() {
    categories = CatalogService.categoryNames();
    stock = CatalogService.totalStock();
    promo = DiscountService.activeDiscountByCategory();
    products = CatalogService.products().stream().filter(p -> p.getStatus() == 1).collect(Collectors.toList());
    Item sel = (Item) cbCategory.getSelectedItem();
    cbCategory.removeAllItems();
    cbCategory.addItem(new Item(0, "Tất cả thương hiệu"));
    categories.forEach((id, n) -> cbCategory.addItem(new Item(id, n)));
    if (sel != null) {
      for (int i = 0; i < cbCategory.getItemCount(); i++) {
        if (cbCategory.getItemAt(i).id() == sel.id()) {
          cbCategory.setSelectedIndex(i);
        }
      }
    }
    // cập nhật khuyến mãi cho giỏ hàng hiện tại
    for (CartLine l : cart) {
      l.discountPercent = promo.getOrDefault(l.categoryId, 0);
    }
    refreshCart();
    renderGrid();
  }

  private void renderGrid() {
    String kw = txtSearch.getText().trim().toLowerCase();
    Item cat = (Item) cbCategory.getSelectedItem();
    grid.removeAll();
    List<ProductModel> list = products.stream()
        .filter(p -> kw.isEmpty() || p.getName().toLowerCase().contains(kw) || String.valueOf(p.getId()).equals(kw))
        .filter(p -> cat == null || cat.id() == 0 || p.getCategoryId() == cat.id())
        .sorted((a, b) -> {
          int sa = stock.getOrDefault(a.getId(), 0) > 0 ? 0 : 1;
          int sb = stock.getOrDefault(b.getId(), 0) > 0 ? 0 : 1;
          return sa != sb ? Integer.compare(sa, sb) : Integer.compare(b.getId(), a.getId());
        })
        .collect(Collectors.toList());
    for (ProductModel p : list) {
      grid.add(productCard(p));
    }
    if (list.isEmpty()) {
      grid.add(UI.muted("Không có sản phẩm phù hợp."));
    }
    grid.revalidate();
    grid.repaint();
  }

  private JPanel productCard(ProductModel p) {
    int qty = stock.getOrDefault(p.getId(), 0);
    int pct = promo.getOrDefault(p.getCategoryId(), 0);
    JPanel card = UI.card();
    card.setLayout(new BorderLayout(0, 6));
    card.setPreferredSize(new Dimension(186, 250));
    JLabel img = new JLabel(ImageLoader.load(p.getImage(), 150, 130));
    img.setHorizontalAlignment(SwingConstants.CENTER);
    card.add(img, BorderLayout.NORTH);

    JPanel info = new JPanel();
    info.setOpaque(false);
    info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
    JLabel name = new JLabel("<html><div style='width:150px'>" + p.getName() + "</div></html>");
    name.setFont(UI.font(Font.BOLD, 13));
    JLabel brand = UI.muted(categories.getOrDefault(p.getCategoryId(), "") + " · #" + p.getId());
    brand.setFont(UI.font(Font.PLAIN, 12));
    JLabel price;
    if (pct > 0) {
      double after = Math.round(p.getPrice() * (100 - pct) / 100.0);
      price = new JLabel("<html><b style='color:#dc2626'>" + Formatter.money(after) + "</b> <s style='color:#94a3b8'>"
          + Formatter.number(p.getPrice()) + "</s> <span style='color:#16a34a'>-" + pct + "%</span></html>");
    } else {
      price = new JLabel("<html><b style='color:#dc2626'>" + Formatter.money(p.getPrice()) + "</b></html>");
    }
    JLabel st = new JLabel(qty > 0 ? "Còn " + qty + " đôi" : "Hết hàng");
    st.setFont(UI.font(Font.PLAIN, 12));
    st.setForeground(qty > 0 ? UI.SUCCESS : UI.DANGER);
    info.add(name);
    info.add(brand);
    info.add(price);
    info.add(st);
    card.add(info, BorderLayout.CENTER);

    card.setCursor(Cursor.getPredefinedCursor(qty > 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
    card.setToolTipText(qty > 0 ? "Nhấn để chọn size và thêm vào giỏ" : "Sản phẩm đã hết hàng");
    card.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        if (qty <= 0) {
          UI.info(SalesPage.this, "Sản phẩm \"" + p.getName() + "\" đã hết hàng.");
          return;
        }
        pickSize(p, pct);
      }

      @Override
      public void mouseEntered(MouseEvent e) {
        card.setBackground(new Color(248, 250, 252));
      }

      @Override
      public void mouseExited(MouseEvent e) {
        card.setBackground(UI.SURFACE);
      }
    });
    return card;
  }

  private void pickSize(ProductModel p, int pct) {
    Map<Integer, Integer> inCart = new java.util.HashMap<>();
    for (CartLine l : cart) {
      if (l.productId == p.getId()) {
        inCart.merge(l.sizeId, l.quantity, Integer::sum);
      }
    }
    SizePickerDialog dlg = new SizePickerDialog(this, p, inCart);
    dlg.setVisible(true);
    if (dlg.getSelectedSize() == null) {
      return;
    }
    int sizeId = dlg.getSelectedSize().getId();
    for (CartLine l : cart) {
      if (l.productId == p.getId() && l.sizeId == sizeId) {
        l.quantity += dlg.getQuantity();
        refreshCart();
        return;
      }
    }
    cart.add(new CartLine(p.getId(), p.getName(), p.getCategoryId(), sizeId, dlg.getSelectedSize().getSize(),
        p.getPrice(), dlg.getQuantity(), pct));
    refreshCart();
  }

  // ------------------------------------------------------------------ giỏ hàng

  private JPanel buildCart() {
    JPanel p = UI.card();
    p.setLayout(new BorderLayout(0, 10));
    p.setPreferredSize(new Dimension(470, 0));

    JLabel title = new JLabel("Giỏ hàng");
    title.setFont(UI.font(Font.BOLD, 16));
    JButton btnClear = UI.dangerButton("Xóa giỏ");
    btnClear.addActionListener(e -> {
      if (!cart.isEmpty() && UI.confirm(this, "Xóa toàn bộ sản phẩm trong giỏ hàng?")) {
        clearCart();
      }
    });
    JPanel head = new JPanel(new BorderLayout());
    head.setOpaque(false);
    head.add(title, BorderLayout.WEST);
    head.add(btnClear, BorderLayout.EAST);
    p.add(head, BorderLayout.NORTH);

    UI.setColumnWidths(cartTable, 170, 50, 60, 95, 30);
    cartTable.setAutoCreateRowSorter(false);
    cartTable.getColumnModel().getColumn(2).setCellEditor(new SpinnerEditor());
    cartTable.addMouseListener(new MouseAdapter() {
      @Override
      public void mouseClicked(MouseEvent e) {
        int row = cartTable.rowAtPoint(e.getPoint());
        int col = cartTable.columnAtPoint(e.getPoint());
        if (row >= 0 && col == 4) {
          cart.remove(row);
          refreshCart();
        }
      }
    });
    JScrollPane sp = UI.scroll(cartTable);
    p.add(sp, BorderLayout.CENTER);

    JPanel bottom = new JPanel();
    bottom.setOpaque(false);
    bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

    JPanel cust = new JPanel(new BorderLayout(6, 4));
    cust.setOpaque(false);
    JButton btnFind = UI.button("Tìm");
    btnFind.addActionListener(e -> findCustomer());
    txtPhone.addActionListener(e -> findCustomer());
    cust.add(txtPhone, BorderLayout.CENTER);
    cust.add(btnFind, BorderLayout.EAST);
    cust.add(lblCustomer, BorderLayout.SOUTH);
    cust.setAlignmentX(LEFT_ALIGNMENT);
    bottom.add(cust);
    bottom.add(javax.swing.Box.createVerticalStrut(10));

    JPanel sums = new JPanel(new GridLayout(0, 2, 4, 4));
    sums.setOpaque(false);
    sums.add(UI.muted("Tiền hàng"));
    lblGross.setHorizontalAlignment(SwingConstants.RIGHT);
    sums.add(lblGross);
    sums.add(UI.muted("Khuyến mãi"));
    lblPromo.setHorizontalAlignment(SwingConstants.RIGHT);
    lblPromo.setForeground(UI.SUCCESS);
    sums.add(lblPromo);
    JLabel t = new JLabel("Tạm tính");
    t.setFont(UI.font(Font.BOLD, 15));
    sums.add(t);
    lblTotal.setFont(UI.font(Font.BOLD, 20));
    lblTotal.setForeground(UI.DANGER);
    lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);
    sums.add(lblTotal);
    sums.setAlignmentX(LEFT_ALIGNMENT);
    bottom.add(sums);
    bottom.add(javax.swing.Box.createVerticalStrut(10));

    JButton btnPay = UI.successButton("THANH TOÁN");
    btnPay.setFont(UI.font(Font.BOLD, 15));
    btnPay.setPreferredSize(new Dimension(100, 46));
    btnPay.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
    btnPay.setAlignmentX(LEFT_ALIGNMENT);
    btnPay.addActionListener(e -> checkout());
    bottom.add(btnPay);
    p.add(bottom, BorderLayout.SOUTH);
    return p;
  }

  private void refreshCart() {
    cartModel.fireTableDataChanged();
    Totals t = SalesService.calculate(cart, 0);
    lblGross.setText(Formatter.money(t.gross));
    lblPromo.setText(t.promotion > 0 ? "-" + Formatter.money(t.promotion) : "0 đ");
    lblTotal.setText(Formatter.money(t.subtotal));
  }

  private void clearCart() {
    cart.clear();
    customer = null;
    txtPhone.setText("");
    lblCustomer.setText("Khách vãng lai");
    lblCustomer.setForeground(UI.MUTED);
    refreshCart();
  }

  private void findCustomer() {
    String phone = txtPhone.getText().trim();
    if (phone.isEmpty()) {
      customer = null;
      lblCustomer.setText("Khách vãng lai");
      lblCustomer.setForeground(UI.MUTED);
      return;
    }
    if (!Validation.isValidPhoneNumber(phone)) {
      UI.warn(this, "Số điện thoại không hợp lệ (10 số, bắt đầu bằng 03/05/07/08/09).");
      return;
    }
    UI.tryRun(this, () -> {
      CustomerModel c = CatalogService.findCustomerByPhone(phone);
      if (c == null) {
        if (!UI.confirm(this, "Chưa có khách hàng với SĐT " + phone + ".\nThêm khách hàng mới?")) {
          return;
        }
        CustomerDialog dlg = new CustomerDialog(this, null, phone);
        if (!dlg.showDialog()) {
          return;
        }
        c = CatalogService.findCustomerByPhone(phone);
        if (c == null) {
          return;
        }
      }
      customer = c;
      int pts = SalesService.getPointBalance(c.getId());
      lblCustomer.setText("<html><b>" + c.getCustomerName() + "</b> · " + c.getPhone() + " · <span style='color:#d97706'>"
          + pts + " điểm</span></html>");
      lblCustomer.setForeground(UI.TEXT);
    });
  }

  private void checkout() {
    if (cart.isEmpty()) {
      UI.info(this, "Giỏ hàng đang trống. Hãy chọn sản phẩm trước khi thanh toán.");
      return;
    }
    if (cartTable.isEditing()) {
      cartTable.getCellEditor().stopCellEditing();
    }
    CheckoutDialog dlg = new CheckoutDialog(this, cart, customer);
    dlg.setVisible(true);
    if (dlg.getOrderId() > 0) {
      clearCart();
      reload();
    }
  }

  /** Nhân viên đang đăng nhập. */
  static int currentUserId() {
    return Authentication.getCurrentUser().getId();
  }

  // ------------------------------------------------------------------ table model giỏ hàng

  private class CartModel extends AbstractTableModel {
    private final String[] cols = { "Sản phẩm", "Size", "SL", "Thành tiền", "" };

    @Override
    public int getRowCount() {
      return cart.size();
    }

    @Override
    public int getColumnCount() {
      return cols.length;
    }

    @Override
    public String getColumnName(int c) {
      return cols[c];
    }

    @Override
    public Class<?> getColumnClass(int c) {
      return switch (c) {
        case 2 -> Integer.class;
        case 3 -> Double.class;
        default -> String.class;
      };
    }

    @Override
    public boolean isCellEditable(int r, int c) {
      return c == 2;
    }

    @Override
    public Object getValueAt(int r, int c) {
      CartLine l = cart.get(r);
      return switch (c) {
        case 0 -> l.discountPercent > 0
            ? "<html>" + l.productName + " <span style='color:#16a34a'>-" + l.discountPercent + "%</span></html>"
            : l.productName;
        case 1 -> l.sizeName;
        case 2 -> l.quantity;
        case 3 -> l.amount();
        default -> "✕";
      };
    }

    @Override
    public void setValueAt(Object v, int r, int c) {
      if (c != 2 || r >= cart.size()) {
        return;
      }
      CartLine l = cart.get(r);
      int q = v instanceof Number n ? n.intValue() : l.quantity;
      int available = CatalogService.stockBySize(l.productId).getOrDefault(l.sizeId, 0);
      if (q > available) {
        UI.warn(SalesPage.this, "Size " + l.sizeName + " chỉ còn " + available + " đôi.");
        q = available;
      }
      l.quantity = Math.max(1, q);
      refreshCart();
    }
  }

  private static class SpinnerEditor extends DefaultCellEditor {
    private final JSpinner spinner = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));

    SpinnerEditor() {
      super(new JTextField());
      setClickCountToStart(1);
    }

    @Override
    public java.awt.Component getTableCellEditorComponent(JTable t, Object value, boolean sel, int row, int col) {
      spinner.setValue(value);
      return spinner;
    }

    @Override
    public Object getCellEditorValue() {
      try {
        spinner.commitEdit();
      } catch (java.text.ParseException ignored) {
        // giữ giá trị cũ
      }
      return spinner.getValue();
    }
  }

  /** Tiện ích cho các màn hình khác: tạo panel tiêu đề nhỏ. */
  static JLabel sectionTitle(String text) {
    JLabel l = new JLabel(text);
    l.setFont(UI.font(Font.BOLD, 14));
    l.setBorder(BorderFactory.createEmptyBorder(0, 0, 6, 0));
    return l;
  }
}
