package com.shoesstore.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Thẻ hiển thị một chỉ số (tiêu đề, giá trị lớn, dòng phụ). */
public class StatCard extends JPanel {

  private final JLabel value = new JLabel("—");
  private final JLabel sub = new JLabel(" ");

  public StatCard(String title, Color accent) {
    JPanel card = UI.card();
    setLayout(new BorderLayout());
    setOpaque(false);
    card.setLayout(new BorderLayout(0, 4));
    card.setBorder(BorderFactory.createCompoundBorder(card.getBorder(),
        BorderFactory.createMatteBorder(0, 4, 0, 0, accent)));
    JLabel t = UI.muted(title);
    t.setFont(UI.font(Font.PLAIN, 13));
    value.setFont(UI.font(Font.BOLD, 24));
    value.setForeground(UI.TEXT);
    sub.setFont(UI.font(Font.PLAIN, 12));
    sub.setForeground(UI.MUTED);
    card.add(t, BorderLayout.NORTH);
    card.add(value, BorderLayout.CENTER);
    card.add(sub, BorderLayout.SOUTH);
    add(card);
  }

  public void set(String v, String s) {
    value.setText(v);
    sub.setText(s == null || s.isEmpty() ? " " : s);
  }
}
