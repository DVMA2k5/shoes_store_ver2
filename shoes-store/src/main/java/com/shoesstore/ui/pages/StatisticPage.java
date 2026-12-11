package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;

import com.shoesstore.service.ReportService;
import com.shoesstore.service.ReportService.RankRow;
import com.shoesstore.ui.BarChart;
import com.shoesstore.ui.DateRangeBar;
import com.shoesstore.ui.Page;
import com.shoesstore.ui.RowTableModel;
import com.shoesstore.ui.StatCard;
import com.shoesstore.ui.UI;

import services.Formatter;

/** Thống kê doanh thu, sản phẩm bán chạy, theo thương hiệu, nhân viên, khách hàng. */
public class StatisticPage extends Page {

  private final DateRangeBar range = new DateRangeBar(4);
  private final StatCard cRevenue = new StatCard("Doanh thu", UI.PRIMARY);
  private final StatCard cOrders = new StatCard("Số hóa đơn", UI.SUCCESS);
  private final StatCard cItems = new StatCard("Số đôi đã bán", new java.awt.Color(147, 51, 234));
  private final StatCard cImport = new StatCard("Chi phí nhập hàng", UI.WARNING);

  private final BarChart dayChart = new BarChart();
  private final RowTableModel<Object[]> dayModel = RowTableModel.<Object[]>builder()
      .col("Ngày", r -> r[0])
      .col("Doanh thu", Double.class, r -> r[1])
      .build();
  private final BarChart monthChart = new BarChart();
  private final SpinnerNumberModel yearModel = new SpinnerNumberModel(LocalDate.now().getYear(), 2000, 2100, 1);
  private final RowTableModel<Object[]> monthModel = RowTableModel.<Object[]>builder()
      .col("Tháng", r -> r[0])
      .col("Doanh thu", Double.class, r -> r[1])
      .build();

  private final RowTableModel<RankRow> productModel = rankModel("Sản phẩm", "Số đôi bán");
  private final RowTableModel<RankRow> categoryModel = rankModel("Thương hiệu", "Số đôi bán");
  private final RowTableModel<RankRow> employeeModel = rankModel("Nhân viên", "Số đôi bán");
  private final RowTableModel<RankRow> customerModel = rankModel("Khách hàng", "Số đôi mua");
  private final JTabbedPane tabs = new JTabbedPane();
  private final List<JTable> tabTables = new ArrayList<>();

  public StatisticPage() {
    setLayout(new BorderLayout(0, 12));
    range.setOnChange(this::reload);
    JButton btnExcel = UI.button("Xuất Excel (tab đang xem)");
    btnExcel.addActionListener(e -> {
      int i = tabs.getSelectedIndex();
      if (i >= 0 && i < tabTables.size()) {
        UI.exportTableToExcel(this, tabTables.get(i), "ThongKe", "thong-ke-" + i);
      }
    });
    JPanel top = new JPanel(new BorderLayout(0, 10));
    top.setOpaque(false);
    top.add(UI.toolbar(range, UI.row(FlowLayout.RIGHT, btnExcel)), BorderLayout.NORTH);
    JPanel tiles = new JPanel(new GridLayout(1, 4, 14, 0));
    tiles.setOpaque(false);
    tiles.add(cRevenue);
    tiles.add(cOrders);
    tiles.add(cItems);
    tiles.add(cImport);
    top.add(tiles, BorderLayout.CENTER);
    add(top, BorderLayout.NORTH);

    tabs.addTab("Doanh thu theo ngày", chartTab(dayChart, dayModel, null));
    JSpinner spYear = new JSpinner(yearModel);
    spYear.setEditor(new JSpinner.NumberEditor(spYear, "#"));
    spYear.setPreferredSize(new Dimension(80, 30));
    yearModel.addChangeListener(e -> loadMonths());
    tabs.addTab("Doanh thu theo tháng", chartTab(monthChart, monthModel, UI.row(FlowLayout.LEFT, UI.label("Năm:"),
        spYear)));
    tabs.addTab("Sản phẩm bán chạy", tableTab(productModel));
    tabs.addTab("Theo thương hiệu", tableTab(categoryModel));
    tabs.addTab("Theo nhân viên", tableTab(employeeModel));
    tabs.addTab("Khách hàng mua nhiều", tableTab(customerModel));
    add(tabs, BorderLayout.CENTER);
  }

  private static RowTableModel<RankRow> rankModel(String nameCol, String qtyCol) {
    return RowTableModel.<RankRow>builder()
        .col(nameCol, RankRow::name)
        .col(qtyCol, Integer.class, RankRow::quantity)
        .col("Số hóa đơn", Integer.class, RankRow::orders)
        .col("Doanh thu", Double.class, RankRow::amount)
        .build();
  }

  private JPanel chartTab(BarChart chart, RowTableModel<Object[]> model, JPanel header) {
    JPanel p = new JPanel(new BorderLayout(12, 8));
    p.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));
    JPanel card = UI.card();
    card.setLayout(new BorderLayout());
    if (header != null) {
      card.add(header, BorderLayout.NORTH);
    }
    card.add(chart, BorderLayout.CENTER);
    p.add(card, BorderLayout.CENTER);
    JTable t = UI.table(model);
    tabTables.add(t);
    javax.swing.JScrollPane sp = UI.scroll(t);
    sp.setPreferredSize(new Dimension(280, 0));
    p.add(sp, BorderLayout.EAST);
    return p;
  }

  private JPanel tableTab(RowTableModel<RankRow> model) {
    JPanel p = new JPanel(new BorderLayout());
    p.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 0, 0, 0));
    JTable t = UI.table(model);
    UI.setColumnWidths(t, 360, 110, 110, 150);
    tabTables.add(t);
    p.add(UI.scroll(t), BorderLayout.CENTER);
    return p;
  }

  @Override
  public String getTitle() {
    return "Thống kê";
  }

  @Override
  public void reload() {
    UI.tryRun(this, () -> {
      range.validateRange();
      LocalDate to = range.getTo() == null ? LocalDate.now() : range.getTo();
      LocalDate from = range.getFrom() == null ? LocalDate.of(2000, 1, 1) : range.getFrom();
      double rev = ReportService.revenue(from, to);
      int orders = ReportService.orderCount(from, to);
      cRevenue.set(Formatter.money(rev), orders > 0 ? "TB " + Formatter.money(rev / orders) + " / hóa đơn" : "");
      cOrders.set(String.valueOf(orders), "không tính hóa đơn đã hủy");
      cItems.set(String.valueOf(ReportService.itemsSold(from, to)), "");
      cImport.set(Formatter.money(ReportService.importCost(from, to)), "tổng giá trị phiếu nhập");

      // theo ngày: khi chọn "Tất cả" chỉ vẽ 30 ngày gần nhất để biểu đồ dễ đọc
      LocalDate chartFrom = range.getFrom() == null ? to.minusDays(29) : from;
      Map<LocalDate, Double> days = ReportService.revenueByDay(chartFrom, to);
      List<String> labels = new ArrayList<>();
      List<Double> values = new ArrayList<>();
      List<Object[]> rows = new ArrayList<>();
      DateTimeFormatter f = DateTimeFormatter.ofPattern("dd/MM");
      days.forEach((d, v) -> {
        labels.add(d.format(f));
        values.add(v);
        rows.add(new Object[] { d.format(Formatter.DATE), v });
      });
      dayChart.setData(labels, values, null);
      dayModel.setRows(rows);

      productModel.setRows(ReportService.topProducts(from, to, 50));
      categoryModel.setRows(ReportService.revenueByCategory(from, to));
      employeeModel.setRows(ReportService.revenueByEmployee(from, to));
      customerModel.setRows(ReportService.topCustomers(from, to, 50));
      loadMonths();
    });
  }

  private void loadMonths() {
    int year = (int) yearModel.getValue();
    Map<Integer, Double> months = ReportService.revenueByMonth(year);
    List<String> labels = new ArrayList<>();
    List<Double> values = new ArrayList<>();
    List<Object[]> rows = new ArrayList<>();
    months.forEach((m, v) -> {
      labels.add("T" + m);
      values.add(v);
      rows.add(new Object[] { "Tháng " + m + "/" + year, v });
    });
    monthChart.setData(labels, values, null);
    monthModel.setRows(rows);
  }
}
