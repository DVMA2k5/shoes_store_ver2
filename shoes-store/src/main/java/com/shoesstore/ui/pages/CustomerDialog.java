package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JPanel;
import javax.swing.JTextField;

import com.shoesstore.models.CustomerModel;
import com.shoesstore.service.CatalogService;
import com.shoesstore.ui.FormPanel;
import com.shoesstore.ui.UI;

/** Thêm / sửa khách hàng. */
public class CustomerDialog extends JDialog {

  private final JTextField txtName = UI.textField("Họ và tên");
  private final JTextField txtPhone = UI.textField("VD: 0901234567");
  private final JTextField txtEmail = UI.textField("Không bắt buộc");
  private boolean saved;

  public CustomerDialog(Component parent, CustomerModel c, String presetPhone) {
    super(UI.windowOf(parent), c == null ? "Thêm khách hàng" : "Sửa khách hàng", ModalityType.APPLICATION_MODAL);
    JPanel root = new JPanel(new BorderLayout(0, 10));
    root.setBackground(UI.SURFACE);
    root.setBorder(BorderFactory.createEmptyBorder(16, 18, 12, 18));
    FormPanel form = new FormPanel();
    form.addRequired("Họ tên", txtName);
    form.addRequired("Số điện thoại", txtPhone);
    form.add("Email", txtEmail);
    root.add(form, BorderLayout.CENTER);
    if (c != null) {
      txtName.setText(c.getCustomerName());
      txtPhone.setText(c.getPhone());
      txtEmail.setText(c.getEmail() == null || "null".equals(c.getEmail()) ? "" : c.getEmail());
    } else if (presetPhone != null) {
      txtPhone.setText(presetPhone);
    }

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    buttons.setOpaque(false);
    JButton cancel = UI.button("Hủy");
    cancel.addActionListener(e -> dispose());
    JButton ok = UI.primaryButton("Lưu");
    ok.addActionListener(e -> {
      CustomerModel m = new CustomerModel(c == null ? 0 : c.getId(), txtName.getText(), txtPhone.getText().trim(),
          txtEmail.getText());
      if (UI.tryRun(this, () -> CatalogService.saveCustomer(m))) {
        saved = true;
        dispose();
      }
    });
    buttons.add(cancel);
    buttons.add(ok);
    root.add(buttons, BorderLayout.SOUTH);
    getRootPane().setDefaultButton(ok);
    setContentPane(root);
    pack();
    setLocationRelativeTo(parent);
  }

  public boolean showDialog() {
    setVisible(true);
    return saved;
  }
}
