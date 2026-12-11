package com.shoesstore.ui;

import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/** Form 2 cột: nhãn bên trái, ô nhập bên phải. */
public class FormPanel extends JPanel {

  private int row = 0;

  public FormPanel() {
    super(new GridBagLayout());
    setOpaque(false);
    setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));
  }

  public FormPanel add(String label, JComponent field) {
    return add(label, field, false);
  }

  public FormPanel addRequired(String label, JComponent field) {
    return add(label, field, true);
  }

  private FormPanel add(String label, JComponent field, boolean required) {
    GridBagConstraints l = new GridBagConstraints();
    l.gridx = 0;
    l.gridy = row;
    l.anchor = GridBagConstraints.WEST;
    l.insets = new Insets(5, 0, 5, 12);
    JLabel lb = new JLabel(required ? "<html>" + label + " <font color='#dc2626'>*</font></html>" : label);
    lb.setFont(UI.font(Font.PLAIN, 13));
    super.add(lb, l);

    GridBagConstraints f = new GridBagConstraints();
    f.gridx = 1;
    f.gridy = row;
    f.weightx = 1;
    f.fill = GridBagConstraints.HORIZONTAL;
    f.insets = new Insets(5, 0, 5, 0);
    field.setPreferredSize(new java.awt.Dimension(Math.max(260, field.getPreferredSize().width), 34));
    super.add(field, f);
    row++;
    return this;
  }

  /** Thêm một thành phần chiếm cả 2 cột. */
  public FormPanel addFull(JComponent c) {
    GridBagConstraints f = new GridBagConstraints();
    f.gridx = 0;
    f.gridy = row++;
    f.gridwidth = 2;
    f.weightx = 1;
    f.fill = GridBagConstraints.HORIZONTAL;
    f.insets = new Insets(5, 0, 5, 0);
    super.add(c, f);
    return this;
  }
}
