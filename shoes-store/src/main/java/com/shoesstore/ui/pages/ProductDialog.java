package com.shoesstore.ui.pages;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.io.File;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

import com.shoesstore.models.ProductModel;
import com.shoesstore.models.SizeModel;
import com.shoesstore.service.CatalogService;
import com.shoesstore.ui.FormPanel;
import com.shoesstore.ui.ImageLoader;
import com.shoesstore.ui.UI;
import com.shoesstore.ui.pages.ProductPage.Item;

import services.Authentication;
import services.Formatter;
import services.Validation;

/** Hộp thoại thêm / sửa / xem sản phẩm. */
public class ProductDialog extends JDialog {

  private final ProductModel product;
  private final boolean editable = Authentication.isManagerOrAbove();
  private final JTextField txtName = UI.textField("VD: Nike Air Force 1");
  private final JComboBox<Item> cbCategory = new JComboBox<>();
  private final JComboBox<String> cbGender = new JComboBox<>(new String[] { "Nữ", "Nam", "Unisex" });
  private final JTextField txtPrice = UI.textField("VD: 1.250.000");
  private final JComboBox<String> cbStatus = new JComboBox<>(new String[] { "Ngừng bán", "Đang bán" });
  private final JLabel imgPreview = new JLabel();
  private String imagePath;
  private boolean saved = false;

  public ProductDialog(Component parent, ProductModel product) {
    super(UI.windowOf(parent), product == null ? "Thêm sản phẩm" : "Sản phẩm #" + product.getId(),
        ModalityType.APPLICATION_MODAL);
    this.product = product;
    this.imagePath = product == null ? "" : product.getImage();

    Map<Integer, String> cats = CatalogService.categoryNames();
    cats.forEach((id, name) -> cbCategory.addItem(new Item(id, name)));

    JPanel root = new JPanel(new BorderLayout(18, 0));
    root.setBorder(BorderFactory.createEmptyBorder(18, 18, 12, 18));
    root.setBackground(UI.SURFACE);

    // Ảnh
    JPanel left = new JPanel(new BorderLayout(0, 8));
    left.setOpaque(false);
    imgPreview.setPreferredSize(new Dimension(220, 220));
    imgPreview.setHorizontalAlignment(SwingConstants.CENTER);
    imgPreview.setBorder(BorderFactory.createLineBorder(UI.BORDER));
    left.add(imgPreview, BorderLayout.CENTER);
    if (editable) {
      JButton btnImg = UI.button("Chọn ảnh...");
      btnImg.addActionListener(e -> chooseImage());
      left.add(btnImg, BorderLayout.SOUTH);
    }
    root.add(left, BorderLayout.WEST);

    // Thông tin
    FormPanel form = new FormPanel();
    form.addRequired("Tên sản phẩm", txtName);
    form.addRequired("Thương hiệu", cbCategory);
    form.add("Giới tính", cbGender);
    form.addRequired("Giá bán (đ)", txtPrice);
    form.add("Trạng thái", cbStatus);

    if (product != null) {
      txtName.setText(product.getName());
      for (int i = 0; i < cbCategory.getItemCount(); i++) {
        if (cbCategory.getItemAt(i).id() == product.getCategoryId()) {
          cbCategory.setSelectedIndex(i);
        }
      }
      cbGender.setSelectedIndex(Math.min(2, Math.max(0, product.getGender())));
      txtPrice.setText(Formatter.number(product.getPrice()));
      cbStatus.setSelectedIndex(product.getStatus() == 1 ? 1 : 0);
      form.addFull(stockPanel(product.getId()));
    } else {
      cbGender.setSelectedIndex(1);
      cbStatus.setSelectedIndex(1);
      JLabel hint = UI.muted("<html>Sản phẩm mới có tồn kho = 0. Hãy tạo <b>phiếu nhập</b> để nhập hàng theo từng size.</html>");
      form.addFull(hint);
    }
    if (!editable) {
      txtName.setEditable(false);
      cbCategory.setEnabled(false);
      cbGender.setEnabled(false);
      txtPrice.setEditable(false);
      cbStatus.setEnabled(false);
    }
    root.add(form, BorderLayout.CENTER);

    JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    buttons.setOpaque(false);
    JButton btnClose = UI.button(editable ? "Hủy" : "Đóng");
    btnClose.addActionListener(e -> dispose());
    buttons.add(btnClose);
    if (editable) {
      JButton btnSave = UI.primaryButton("Lưu");
      btnSave.addActionListener(e -> save());
      buttons.add(btnSave);
      getRootPane().setDefaultButton(btnSave);
    }
    root.add(buttons, BorderLayout.SOUTH);

    setContentPane(root);
    updatePreview();
    pack();
    setMinimumSize(new Dimension(720, getHeight()));
    setLocationRelativeTo(parent);
  }

  private JPanel stockPanel(int productId) {
    Map<Integer, Integer> stock = CatalogService.stockBySize(productId);
    List<SizeModel> sizes = CatalogService.sizes();
    StringBuilder sb = new StringBuilder("<html><b>Tồn kho theo size:</b><br>");
    int total = 0;
    for (SizeModel s : sizes) {
      int q = stock.getOrDefault(s.getId(), 0);
      total += q;
      String color = q == 0 ? "#94a3b8" : q <= 5 ? "#d97706" : "#0f172a";
      sb.append("<span style='color:").append(color).append("'>Size ").append(s.getSize()).append(": <b>").append(q)
          .append("</b></span>&nbsp;&nbsp;&nbsp;");
    }
    sb.append("<br>Tổng: <b>").append(total).append("</b> đôi</html>");
    JPanel p = new JPanel(new BorderLayout());
    p.setOpaque(false);
    p.setBorder(BorderFactory.createEmptyBorder(8, 0, 0, 0));
    JLabel l = new JLabel(sb.toString());
    l.setPreferredSize(new Dimension(400, 70));
    p.add(l);
    return p;
  }

  private void chooseImage() {
    JFileChooser chooser = new JFileChooser();
    chooser.setFileFilter(new FileNameExtensionFilter("Ảnh (png, jpg, jpeg, gif)", "png", "jpg", "jpeg", "gif"));
    if (chooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
      File f = chooser.getSelectedFile();
      UI.tryRun(this, () -> {
        imagePath = ImageLoader.importImage(f);
        updatePreview();
      });
    }
  }

  private void updatePreview() {
    imgPreview.setIcon(ImageLoader.load(imagePath, 210, 210));
  }

  private void save() {
    Double price = Validation.parseMoney(txtPrice.getText());
    if (price == null) {
      UI.warn(this, "Giá bán không hợp lệ.");
      return;
    }
    Item cat = (Item) cbCategory.getSelectedItem();
    ProductModel p = product == null ? new ProductModel() : product;
    p.setName(txtName.getText());
    p.setCategoryId(cat == null ? 0 : cat.id());
    p.setGender(cbGender.getSelectedIndex());
    p.setPrice(price);
    p.setStatus(cbStatus.getSelectedIndex() == 1 ? 1 : 0);
    p.setImage(imagePath);
    if (UI.tryRun(this, () -> CatalogService.saveProduct(p))) {
      ImageLoader.evict(imagePath);
      saved = true;
      dispose();
    }
  }

  /** Hiển thị hộp thoại, trả về true nếu đã lưu thay đổi. */
  public boolean showDialog() {
    setVisible(true);
    return saved;
  }
}
