package com.shoesstore.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import com.shoesstore.models.UserModel;
import com.shoesstore.ui.pages.AccountDialog;
import com.shoesstore.ui.pages.CatalogPage;
import com.shoesstore.ui.pages.CustomerPage;
import com.shoesstore.ui.pages.DashboardPage;
import com.shoesstore.ui.pages.DiscountPage;
import com.shoesstore.ui.pages.EmployeePage;
import com.shoesstore.ui.pages.ImportPage;
import com.shoesstore.ui.pages.InventoryPage;
import com.shoesstore.ui.pages.OrderPage;
import com.shoesstore.ui.pages.PermissionPage;
import com.shoesstore.ui.pages.ProductPage;
import com.shoesstore.ui.pages.SalesPage;
import com.shoesstore.ui.pages.StatisticPage;
import com.shoesstore.ui.pages.SupplierPage;

import services.Authentication;

/**
 * Cửa sổ chính sau khi đăng nhập: thanh menu bên trái (theo quyền), header và vùng nội dung.
 * Mỗi lần đăng nhập tạo một MainFrame mới nên không còn dữ liệu của phiên trước.
 */
public class MainFrame extends JFrame {

  private final LoginFrame loginFrame;
  private final CardLayout cards = new CardLayout();
  private final JPanel content = new JPanel(cards);
  private final JLabel lblTitle = UI.title("");
  private final Map<String, Page> pages = new HashMap<>();
  private final Map<String, Supplier<Page>> factories = new HashMap<>();
  private final List<NavButton> navButtons = new ArrayList<>();

  public MainFrame(LoginFrame loginFrame) {
    super("Shoes Store - Quản lý cửa hàng giày");
    this.loginFrame = loginFrame;
    setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
    addWindowListener(new WindowAdapter() {
      @Override
      public void windowClosing(WindowEvent e) {
        if (UI.confirm(MainFrame.this, "Thoát chương trình?")) {
          System.exit(0);
        }
      }
    });
    setSize(1320, 800);
    setMinimumSize(new Dimension(1100, 650));
    setLocationRelativeTo(null);
    setExtendedState(getExtendedState() | MAXIMIZED_BOTH);

    content.setBackground(UI.BG);
    JPanel right = new JPanel(new BorderLayout());
    right.add(buildHeader(), BorderLayout.NORTH);
    right.add(content, BorderLayout.CENTER);

    setLayout(new BorderLayout());
    add(buildSidebar(), BorderLayout.WEST);
    add(right, BorderLayout.CENTER);

    if (!navButtons.isEmpty()) {
      navigate(navButtons.get(0).key);
    }
  }

  // ------------------------------------------------------------------ sidebar

  private JPanel buildSidebar() {
    JPanel side = new JPanel(new BorderLayout());
    side.setBackground(Color.WHITE);
    side.setPreferredSize(new Dimension(230, 0));
    side.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, UI.BORDER));

    JPanel brand = new JPanel(new BorderLayout());
    brand.setOpaque(false);
    brand.setBorder(BorderFactory.createEmptyBorder(18, 20, 18, 16));
    JLabel name = new JLabel("SHOES STORE");
    name.setFont(UI.font(Font.BOLD, 19));
    name.setForeground(UI.PRIMARY);
    JLabel sub = UI.muted("Quản lý cửa hàng giày");
    sub.setFont(UI.font(Font.PLAIN, 12));
    brand.add(name, BorderLayout.NORTH);
    brand.add(sub, BorderLayout.SOUTH);
    side.add(brand, BorderLayout.NORTH);

    JPanel menu = new JPanel();
    menu.setOpaque(false);
    menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
    menu.setBorder(BorderFactory.createEmptyBorder(4, 10, 10, 10));

    boolean manager = Authentication.isManagerOrAbove();
    if (Authentication.hasPermission(Authentication.PERM_STATISTIC) || Authentication.isAdmin()) {
      register(menu, "dashboard", "Tổng quan", "/resources/icons/menu/dashboard.png", () -> new DashboardPage(this));
    }
    if (Authentication.hasPermission(Authentication.PERM_ORDER)) {
      section(menu, "BÁN HÀNG");
      register(menu, "sales", "Bán hàng", "/resources/icons/cart.png", SalesPage::new);
      register(menu, "orders", "Hóa đơn", "/resources/icons/menu/invoice.png", OrderPage::new);
    }
    if (Authentication.hasPermission(Authentication.PERM_CUSTOMER)) {
      if (!Authentication.hasPermission(Authentication.PERM_ORDER)) {
        section(menu, "BÁN HÀNG");
      }
      register(menu, "customers", "Khách hàng", "/resources/icons/menu/customer.png", CustomerPage::new);
    }
    if (Authentication.hasPermission(Authentication.PERM_DISCOUNT)) {
      register(menu, "discounts", "Khuyến mãi", "/resources/icons/coin.png", DiscountPage::new);
    }
    boolean hasProduct = Authentication.hasPermission(Authentication.PERM_PRODUCT);
    boolean hasWarehouse = Authentication.hasPermission(Authentication.PERM_WAREHOUSE);
    if (hasProduct || hasWarehouse) {
      section(menu, "HÀNG HÓA");
    }
    if (hasProduct) {
      register(menu, "products", "Sản phẩm", "/resources/icons/menu/products.png", ProductPage::new);
      if (manager) {
        register(menu, "catalog", "Thương hiệu & Size", "/resources/icons/brand.png", CatalogPage::new);
      }
    }
    if (hasWarehouse) {
      register(menu, "inventory", "Tồn kho", "/resources/icons/menu/import.png", InventoryPage::new);
      register(menu, "imports", "Nhập hàng", "/resources/icons/printer.png", ImportPage::new);
      register(menu, "suppliers", "Nhà cung cấp", "/resources/icons/menu/user.png", SupplierPage::new);
    }
    boolean hasEmp = Authentication.hasPermission(Authentication.PERM_EMPLOYEE);
    boolean hasStat = Authentication.hasPermission(Authentication.PERM_STATISTIC);
    boolean hasPerm = Authentication.hasPermission(Authentication.PERM_PERMISSION);
    if (hasEmp || hasStat || hasPerm) {
      section(menu, "QUẢN TRỊ");
    }
    if (hasEmp) {
      register(menu, "employees", "Nhân viên", "/resources/icons/menu/employee.png", EmployeePage::new);
    }
    if (hasStat) {
      register(menu, "statistics", "Thống kê", "/resources/icons/menu/revenue.png", StatisticPage::new);
    }
    if (hasPerm) {
      register(menu, "permissions", "Phân quyền", "/resources/icons/menu/role.png", PermissionPage::new);
    }
    menu.add(Box.createVerticalGlue());

    JScrollPane sp = new JScrollPane(menu);
    sp.setBorder(null);
    sp.setOpaque(false);
    sp.getViewport().setOpaque(false);
    sp.getVerticalScrollBar().setUnitIncrement(20);
    side.add(sp, BorderLayout.CENTER);

    JPanel bottom = new JPanel();
    bottom.setOpaque(false);
    bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));
    bottom.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UI.BORDER),
        BorderFactory.createEmptyBorder(8, 10, 10, 10)));
    NavButton account = new NavButton("account", "Tài khoản của tôi", "/resources/icons/menu/setting.png");
    account.addActionListener(e -> new AccountDialog(this).setVisible(true));
    NavButton logout = new NavButton("logout", "Đăng xuất", "/resources/icons/menu/logout.png");
    logout.addActionListener(e -> logout());
    bottom.add(account);
    bottom.add(Box.createVerticalStrut(2));
    bottom.add(logout);
    side.add(bottom, BorderLayout.SOUTH);
    return side;
  }

  private void section(JPanel menu, String text) {
    JLabel l = new JLabel(text);
    l.setFont(UI.font(Font.BOLD, 11));
    l.setForeground(new Color(148, 163, 184));
    l.setBorder(BorderFactory.createEmptyBorder(14, 12, 6, 0));
    l.setAlignmentX(LEFT_ALIGNMENT);
    menu.add(l);
  }

  private void register(JPanel menu, String key, String text, String icon, Supplier<Page> factory) {
    factories.put(key, factory);
    NavButton b = new NavButton(key, text, icon);
    b.addActionListener(e -> navigate(key));
    navButtons.add(b);
    menu.add(b);
    menu.add(Box.createVerticalStrut(2));
  }

  /** Chuyển tới màn hình theo khóa (tạo mới nếu chưa có), luôn nạp lại dữ liệu. */
  public void navigate(String key) {
    Supplier<Page> factory = factories.get(key);
    if (factory == null) {
      return;
    }
    setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
    try {
      Page page = pages.get(key);
      if (page == null) {
        page = factory.get();
        pages.put(key, page);
        content.add(page, key);
      }
      Page p = page;
      UI.tryRun(this, p::reload);
      lblTitle.setText(page.getTitle());
      cards.show(content, key);
      for (NavButton b : navButtons) {
        b.setSelected(b.key.equals(key));
      }
    } catch (Exception ex) {
      ex.printStackTrace();
      UI.error(this, "Không mở được màn hình: " + ex.getMessage());
    } finally {
      setCursor(Cursor.getDefaultCursor());
    }
  }

  public boolean canNavigate(String key) {
    return factories.containsKey(key);
  }

  // ------------------------------------------------------------------ header

  private JPanel buildHeader() {
    JPanel header = new JPanel(new BorderLayout());
    header.setBackground(Color.WHITE);
    header.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UI.BORDER),
        BorderFactory.createEmptyBorder(12, 20, 12, 20)));
    header.add(lblTitle, BorderLayout.WEST);

    UserModel u = Authentication.getCurrentUser();
    JLabel who = new JLabel("<html><div style='text-align:right'><b>" + escape(u.getName()) + "</b><br>"
        + "<span style='color:#64748b'>" + Authentication.roleDisplayName(u.getRoleId()) + " · "
        + escape(u.getUsername()) + "</span></div></html>");
    who.setHorizontalAlignment(SwingConstants.RIGHT);
    who.setIcon(UI.icon("/resources/icons/menu/user.png", 30));
    who.setHorizontalTextPosition(SwingConstants.LEFT);
    who.setIconTextGap(10);
    header.add(who, BorderLayout.EAST);
    return header;
  }

  private static String escape(String s) {
    return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
  }

  private void logout() {
    if (!UI.confirm(this, "Bạn có muốn đăng xuất không?")) {
      return;
    }
    Authentication.logout();
    dispose();
    loginFrame.showAgain();
  }

  // ------------------------------------------------------------------ nút menu

  private static class NavButton extends JButton {
    final String key;

    NavButton(String key, String text, String iconPath) {
      super(text);
      this.key = key;
      setIcon(UI.icon(iconPath, 20));
      setIconTextGap(12);
      setHorizontalAlignment(SwingConstants.LEFT);
      setFont(UI.font(Font.PLAIN, 14));
      setForeground(UI.TEXT);
      setFocusPainted(false);
      setBorderPainted(false);
      setContentAreaFilled(false);
      setOpaque(true);
      setBackground(Color.WHITE);
      setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
      setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
      setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
      setAlignmentX(LEFT_ALIGNMENT);
      putClientProperty("JButton.buttonType", "borderless");
      getModel().addChangeListener(e -> repaintState());
    }

    @Override
    public void setSelected(boolean b) {
      super.setSelected(b);
      repaintState();
    }

    private void repaintState() {
      if (isSelected()) {
        setBackground(UI.PRIMARY_LIGHT);
        setForeground(UI.PRIMARY_DARK);
        setFont(UI.font(Font.BOLD, 14));
      } else if (getModel().isRollover()) {
        setBackground(new Color(241, 245, 249));
        setForeground(UI.TEXT);
        setFont(UI.font(Font.PLAIN, 14));
      } else {
        setBackground(Color.WHITE);
        setForeground(UI.TEXT);
        setFont(UI.font(Font.PLAIN, 14));
      }
    }
  }
}
