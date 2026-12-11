package com.shoesstore.ui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import services.Formatter;

/**
 * Biểu đồ cột một chuỗi số liệu (doanh thu theo ngày/tháng).
 * Cột mảnh bo góc ở đầu, lưới nhạt, chỉ ghi nhãn cột cao nhất, rê chuột để xem giá trị.
 */
public class BarChart extends JPanel {

  private static final Color BAR = new Color(37, 99, 235);
  private static final Color BAR_HOVER = new Color(29, 78, 216);
  private static final Color GRID = new Color(226, 232, 240);
  private static final Color AXIS_TEXT = new Color(100, 116, 139);

  private final List<String> labels = new ArrayList<>();
  private final List<Double> values = new ArrayList<>();
  private final List<String> tooltips = new ArrayList<>();
  private int hover = -1;
  private String emptyText = "Chưa có dữ liệu trong khoảng thời gian này";

  private static final int PAD_LEFT = 64;
  private static final int PAD_RIGHT = 16;
  private static final int PAD_TOP = 24;
  private static final int PAD_BOTTOM = 34;

  public BarChart() {
    setOpaque(false);
    setPreferredSize(new Dimension(600, 300));
    setToolTipText("");
    addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
      @Override
      public void mouseMoved(MouseEvent e) {
        int idx = indexAt(e.getX());
        if (idx != hover) {
          hover = idx;
          repaint();
        }
      }
    });
    addMouseListener(new java.awt.event.MouseAdapter() {
      @Override
      public void mouseExited(MouseEvent e) {
        hover = -1;
        repaint();
      }
    });
  }

  /** Đặt dữ liệu. tooltips có thể null (khi đó dùng nhãn + giá trị). */
  public void setData(List<String> labels, List<Double> values, List<String> tooltips) {
    this.labels.clear();
    this.values.clear();
    this.tooltips.clear();
    this.labels.addAll(labels);
    this.values.addAll(values);
    if (tooltips != null) {
      this.tooltips.addAll(tooltips);
    }
    hover = -1;
    repaint();
  }

  public void setEmptyText(String emptyText) {
    this.emptyText = emptyText;
  }

  private int indexAt(int x) {
    int n = values.size();
    if (n == 0) {
      return -1;
    }
    double slot = (double) (getWidth() - PAD_LEFT - PAD_RIGHT) / n;
    int idx = (int) ((x - PAD_LEFT) / slot);
    return x < PAD_LEFT || idx < 0 || idx >= n ? -1 : idx;
  }

  @Override
  public String getToolTipText(MouseEvent e) {
    int i = indexAt(e.getX());
    if (i < 0) {
      return null;
    }
    if (i < tooltips.size() && tooltips.get(i) != null) {
      return tooltips.get(i);
    }
    return "<html>" + labels.get(i) + "<br><b>" + Formatter.money(values.get(i)) + "</b></html>";
  }

  /** Làm tròn trục lên mốc "đẹp" (1, 2, 2.5, 5 × 10^n). */
  private static double niceMax(double max) {
    if (max <= 0) {
      return 1;
    }
    double exp = Math.pow(10, Math.floor(Math.log10(max)));
    for (double m : new double[] { 1, 2, 2.5, 5, 10 }) {
      if (m * exp >= max) {
        return m * exp;
      }
    }
    return 10 * exp;
  }

  @Override
  protected void paintComponent(Graphics g0) {
    super.paintComponent(g0);
    Graphics2D g = (Graphics2D) g0.create();
    g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
    g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    int w = getWidth();
    int h = getHeight();
    int plotW = w - PAD_LEFT - PAD_RIGHT;
    int plotH = h - PAD_TOP - PAD_BOTTOM;
    Font small = UI.font(Font.PLAIN, 11);
    g.setFont(small);
    FontMetrics fm = g.getFontMetrics();

    double max = values.stream().mapToDouble(Double::doubleValue).max().orElse(0);
    if (values.isEmpty() || max <= 0) {
      g.setColor(AXIS_TEXT);
      g.setFont(UI.font(Font.PLAIN, 13));
      int tw = g.getFontMetrics().stringWidth(emptyText);
      g.drawString(emptyText, (w - tw) / 2, h / 2);
      g.dispose();
      return;
    }
    double top = niceMax(max);

    // lưới ngang + nhãn trục Y (4 khoảng)
    g.setStroke(new BasicStroke(1f));
    for (int i = 0; i <= 4; i++) {
      double v = top * i / 4;
      int y = PAD_TOP + plotH - (int) Math.round(plotH * i / 4.0);
      g.setColor(GRID);
      g.drawLine(PAD_LEFT, y, w - PAD_RIGHT, y);
      g.setColor(AXIS_TEXT);
      String s = Formatter.shortMoney(v);
      g.drawString(s, PAD_LEFT - 8 - fm.stringWidth(s), y + fm.getAscent() / 2 - 1);
    }

    int n = values.size();
    double slot = (double) plotW / n;
    double barW = Math.max(2, Math.min(42, slot - 2 - slot * 0.3)); // luôn chừa khe trống giữa các cột
    int labelEvery = Math.max(1, (int) Math.ceil(n / (plotW / 46.0)));
    int maxIdx = 0;
    for (int i = 1; i < n; i++) {
      if (values.get(i) > values.get(maxIdx)) {
        maxIdx = i;
      }
    }
    int baseY = PAD_TOP + plotH;
    for (int i = 0; i < n; i++) {
      double v = values.get(i);
      double x = PAD_LEFT + slot * i + (slot - barW) / 2;
      double bh = plotH * v / top;
      if (v > 0) {
        bh = Math.max(bh, 2);
        g.setColor(i == hover ? BAR_HOVER : BAR);
        g.fill(roundedTop(x, baseY - bh, barW, bh, Math.min(4, barW / 2)));
      }
      // nhãn trục X (thưa bớt khi nhiều cột)
      if (i % labelEvery == 0 || i == n - 1 && n <= 12) {
        g.setColor(AXIS_TEXT);
        String s = labels.get(i);
        g.drawString(s, (int) (PAD_LEFT + slot * i + slot / 2 - fm.stringWidth(s) / 2.0), baseY + fm.getAscent() + 8);
      }
    }
    // chỉ ghi giá trị cho cột cao nhất (và cột đang rê chuột)
    g.setColor(UI.TEXT);
    g.setFont(UI.font(Font.BOLD, 11));
    for (int i : new int[] { maxIdx, hover }) {
      if (i < 0 || values.get(i) <= 0) {
        continue;
      }
      String s = Formatter.shortMoney(values.get(i));
      FontMetrics bfm = g.getFontMetrics();
      double cx = PAD_LEFT + slot * i + slot / 2;
      double y = baseY - plotH * values.get(i) / top - 6;
      int tx = (int) Math.max(PAD_LEFT, Math.min(w - PAD_RIGHT - bfm.stringWidth(s), cx - bfm.stringWidth(s) / 2.0));
      g.drawString(s, tx, (int) Math.max(PAD_TOP - 6 + bfm.getAscent(), y));
    }
    // đường đáy
    g.setColor(new Color(203, 213, 225));
    g.drawLine(PAD_LEFT, baseY, w - PAD_RIGHT, baseY);
    g.dispose();
  }

  /** Hình chữ nhật chỉ bo góc phía trên (đầu cột), đáy phẳng bám trục. */
  private static Path2D roundedTop(double x, double y, double w, double h, double r) {
    Path2D p = new Path2D.Double();
    r = Math.min(r, h);
    p.moveTo(x, y + h);
    p.lineTo(x, y + r);
    p.quadTo(x, y, x + r, y);
    p.lineTo(x + w - r, y);
    p.quadTo(x + w, y, x + w, y + r);
    p.lineTo(x + w, y + h);
    p.closePath();
    return p;
  }
}
