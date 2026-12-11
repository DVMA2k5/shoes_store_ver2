package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;

import com.shoesstore.service.ReportService;
import com.shoesstore.service.ReportService.OrderRow;
import com.shoesstore.service.ReportService.StockRow;
import com.shoesstore.service.SalesService;
import com.shoesstore.ui.BarChart;
import com.shoesstore.ui.MainFrame;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.StatCard;
import com.shoesstore.ui.UI;

import services.Formatter;

/** Trang tổng quan: chỉ số chính, doanh thu 14 ngày, hàng sắp hết, hóa đơn gần đây. */
public class DashboardPage extends Page {

  private static final int LOW_STOCK = 5;

  private final MainFrame main;
  private final StatCard today = new StatCard("Doanh thu hôm nay", UI.PRIMARY);
  private final StatCard month = new StatCard("Doanh thu tháng này", UI.SUCCESS);
  private final StatCard customers = new StatCard("Khách hàng thân thiết", new java.awt.Color(147, 51, 234));
  private final StatCard products = new StatCard("Sản phẩm đang bán", UI.WARNING);
  private final BarChart chart = new BarChart();
  private final RowTableModel<OrderRow> recentModel = RowTableModel.<OrderRow>builder()
      .col("Mã HĐ", Integer.class, OrderRow::id)
      .col("Thời gian", r -> Formatter.dateTime(r.date()))
      .col("Khách hàng", r -> (r.customerId() == SalesService.WALK_IN_CUSTOMER_ID ? "Khách vãng lai" : r.customerName())
          + ("cancelled".equalsIgnoreCase(r.status()) ? "  (đã hủy)" : ""))
      .col("Tổng tiền", Double.class, OrderRow::total)
      .build();
  private final RowTableModel<StockRow> lowModel = RowTableModel.<StockRow>builder()
      .col("Sản phẩm", StockRow::productName)
      .col("Size", StockRow::sizeName)
      .col("Còn", Integer.class, StockRow::quantity)
      .build();

  public DashboardPage(MainFrame main) {
    this.main = main;
    setLayout(new BorderLayout(0, 14));

    JPanel tiles = new JPanel(new GridLayout(1, 4, 14, 0));
    tiles.setOpaque(false);
    tiles.add(today);
    tiles.add(month);
    tiles.add(customers);
    tiles.add(products);
    add(tiles, BorderLayout.NORTH);

    JPanel center = new JPanel(new GridLayout(2, 1, 0, 14));
    center.setOpaque(false);

    JPanel chartCard = UI.card();
    chartCard.setLayout(new BorderLayout(0, 6));
    JPanel quick = UI.row(FlowLayout.RIGHT);
    if (main.canNavigate("sales")) {
      JButton b = UI.primaryButton("Bán hàng");
      b.addActionListener(e -> main.navigate("sales"));
      quick.add(b);
    }
    if (main.canNavigate("statistics")) {
      JButton b = UI.button("Xem thống kê");
      b.addActionListener(e -> main.navigate("statistics"));
      quick.add(b);
    }
    chartCard.add(UI.toolbar(SalesPage.sectionTitle("Doanh thu 14 ngày gần nhất"), quick), BorderLayout.NORTH);
    chartCard.add(chart, BorderLayout.CENTER);
    center.add(chartCard);

    JPanel bottom = new JPanel(new GridLayout(1, 2, 14, 0));
    bottom.setOpaque(false);
    bottom.add(tableCard("Hóa đơn gần đây", UI.table(recentModel), new int[] { 60, 120, 160, 110 }, "orders"));
    bottom.add(tableCard("Hàng sắp hết (≤ " + LOW_STOCK + " đôi)", UI.table(lowModel), new int[] { 220, 60, 60 },
        "inventory"));
    center.add(bottom);
    add(center, BorderLayout.CENTER);
  }

  private JPanel tableCard(String title, JTable table, int[] widths, String navKey) {
    JPanel card = UI.card();
    card.setLayout(new BorderLayout(0, 6));
    UI.setColumnWidths(table, widths);
    JPanel right = UI.row(FlowLayout.RIGHT);
    if (main.canNavigate(navKey)) {
      JButton more = UI.button("Xem tất cả");
      more.addActionListener(e -> main.navigate(navKey));
      right.add(more);
    }
    card.add(UI.toolbar(SalesPage.sectionTitle(title), right), BorderLayout.NORTH);
    javax.swing.JScrollPane sp = UI.scroll(table);
    sp.setPreferredSize(new Dimension(300, 150));
    card.add(sp, BorderLayout.CENTER);
    return card;
  }

  @Override
  public String getTitle() {
    return "Tổng quan";
  }

  @Override
  public void reload() {
    LocalDate now = LocalDate.now();
    today.set(Formatter.money(ReportService.revenue(now, now)), ReportService.orderCount(now, now) + " hóa đơn · "
        + ReportService.itemsSold(now, now) + " đôi đã bán");
    LocalDate first = now.withDayOfMonth(1);
    month.set(Formatter.money(ReportService.revenue(first, now)),
        ReportService.orderCount(first, now) + " hóa đơn trong tháng " + now.getMonthValue());
    customers.set(String.valueOf(ReportService.newCustomers()), "đã đăng ký tích điểm");
    List<StockRow> low = ReportService.stock(LOW_STOCK);
    products.set(String.valueOf(ReportService.activeProducts()), low.size() + " size sắp hết hàng");

    Map<LocalDate, Double> days = ReportService.revenueByDay(now.minusDays(13), now);
    List<String> labels = new ArrayList<>();
    List<Double> values = new ArrayList<>();
    days.forEach((d, v) -> {
      labels.add(d.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM")));
      values.add(v);
    });
    chart.setData(labels, values, null);

    List<OrderRow> orders = ReportService.findOrders(null, null, null, null, null);
    recentModel.setRows(orders.subList(0, Math.min(10, orders.size())));
    lowModel.setRows(low);
  }
}
