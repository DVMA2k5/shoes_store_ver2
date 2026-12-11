package com.shoesstore.ui;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;

import javax.swing.JComboBox;
import javax.swing.JPanel;

import com.toedter.calendar.JDateChooser;

/** Bộ chọn khoảng ngày (từ ngày - đến ngày) kèm các mốc nhanh. */
public class DateRangeBar extends JPanel {

  private static final String[] PRESETS = { "Tất cả", "Hôm nay", "7 ngày qua", "30 ngày qua", "Tháng này", "Năm nay",
      "Tùy chọn" };

  private final JComboBox<String> cbPreset = new JComboBox<>(PRESETS);
  private final JDateChooser dcFrom = new JDateChooser();
  private final JDateChooser dcTo = new JDateChooser();
  private Runnable onChange;
  private boolean adjusting;

  public DateRangeBar(int defaultPreset) {
    super(new FlowLayout(FlowLayout.LEFT, 6, 0));
    setOpaque(false);
    for (JDateChooser dc : new JDateChooser[] { dcFrom, dcTo }) {
      dc.setDateFormatString("dd/MM/yyyy");
      dc.setPreferredSize(new Dimension(125, 32));
      dc.getDateEditor().addPropertyChangeListener("date", e -> {
        if (!adjusting) {
          adjusting = true;
          cbPreset.setSelectedIndex(PRESETS.length - 1);
          adjusting = false;
          fire();
        }
      });
    }
    cbPreset.addActionListener(e -> {
      if (!adjusting) {
        applyPreset(cbPreset.getSelectedIndex());
        fire();
      }
    });
    add(cbPreset);
    add(UI.muted("Từ"));
    add(dcFrom);
    add(UI.muted("đến"));
    add(dcTo);
    adjusting = true;
    cbPreset.setSelectedIndex(defaultPreset);
    applyPreset(defaultPreset);
    adjusting = false;
  }

  public void setOnChange(Runnable onChange) {
    this.onChange = onChange;
  }

  private void fire() {
    if (onChange != null) {
      onChange.run();
    }
  }

  private void applyPreset(int index) {
    LocalDate today = LocalDate.now();
    LocalDate from = null;
    LocalDate to = null;
    switch (index) {
      case 1 -> from = to = today;
      case 2 -> {
        from = today.minusDays(6);
        to = today;
      }
      case 3 -> {
        from = today.minusDays(29);
        to = today;
      }
      case 4 -> {
        from = today.withDayOfMonth(1);
        to = today;
      }
      case 5 -> {
        from = today.withDayOfYear(1);
        to = today;
      }
      case 6 -> {
        return;
      }
      default -> {
      }
    }
    boolean old = adjusting;
    adjusting = true;
    dcFrom.setDate(toDate(from));
    dcTo.setDate(toDate(to));
    adjusting = old;
  }

  private static Date toDate(LocalDate d) {
    return d == null ? null : Date.from(d.atStartOfDay(ZoneId.systemDefault()).toInstant());
  }

  private static LocalDate toLocal(Date d) {
    return d == null ? null : d.toInstant().atZone(ZoneId.systemDefault()).toLocalDate();
  }

  public LocalDate getFrom() {
    return toLocal(dcFrom.getDate());
  }

  public LocalDate getTo() {
    return toLocal(dcTo.getDate());
  }

  /** Kiểm tra khoảng ngày hợp lệ. */
  public void validateRange() {
    LocalDate f = getFrom();
    LocalDate t = getTo();
    if (f != null && t != null && f.isAfter(t)) {
      throw new IllegalArgumentException("Ngày bắt đầu không được sau ngày kết thúc.");
    }
  }
}
