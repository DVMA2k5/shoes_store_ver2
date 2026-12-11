package com.shoesstore.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.shoesstore.bus.CategoryBUS;
import com.shoesstore.bus.CustomerBUS;
import com.shoesstore.bus.ProductBUS;
import com.shoesstore.bus.SizeBUS;
import com.shoesstore.dao.DataAccessException;
import com.shoesstore.dao.DatabaseConnection;
import com.shoesstore.models.CategoryModel;
import com.shoesstore.models.CustomerModel;
import com.shoesstore.models.ProductModel;
import com.shoesstore.models.SizeModel;

import services.Validation;

/** Nghiệp vụ danh mục: sản phẩm, thương hiệu, kích cỡ, khách hàng. */
public final class CatalogService {

  public static final int GENDER_MALE = 1;
  public static final int GENDER_FEMALE = 0;
  public static final int GENDER_UNISEX = 2;

  private CatalogService() {
  }

  public static String genderName(int gender) {
    return switch (gender) {
      case GENDER_MALE -> "Nam";
      case GENDER_FEMALE -> "Nữ";
      default -> "Unisex";
    };
  }

  // ------------------------------------------------------------------ tra cứu nhanh

  public static Map<Integer, String> categoryNames() {
    Map<Integer, String> map = new LinkedHashMap<>();
    CategoryBUS.getInstance().refreshData();
    for (CategoryModel c : CategoryBUS.getInstance().getAllCategories()) {
      map.put(c.getId(), c.getCategoryName());
    }
    return map;
  }

  /** Danh sách size sắp xếp theo tên (số size giày tăng dần). */
  public static List<SizeModel> sizes() {
    SizeBUS.getInstance().refreshData();
    List<SizeModel> list = new java.util.ArrayList<>(SizeBUS.getInstance().getAllModels());
    list.sort((a, b) -> {
      Integer x = Validation.parseInt(a.getSize());
      Integer y = Validation.parseInt(b.getSize());
      if (x != null && y != null) {
        return Integer.compare(x, y);
      }
      return a.getSize().compareToIgnoreCase(b.getSize());
    });
    return list;
  }

  /** Tồn kho theo size của một sản phẩm: sizeId -> số lượng. */
  public static Map<Integer, Integer> stockBySize(int productId) {
    Map<Integer, Integer> map = new LinkedHashMap<>();
    try (ResultSet rs = DatabaseConnection.executeQuery(
        "SELECT size_id, SUM(quantity) FROM size_items WHERE product_id = ? GROUP BY size_id", productId)) {
      while (rs.next()) {
        map.put(rs.getInt(1), rs.getInt(2));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return map;
  }

  /** Tổng tồn kho của mọi sản phẩm: productId -> số lượng. */
  public static Map<Integer, Integer> totalStock() {
    Map<Integer, Integer> map = new LinkedHashMap<>();
    try (ResultSet rs = DatabaseConnection.executeQuery(
        "SELECT product_id, SUM(quantity) FROM size_items GROUP BY product_id")) {
      while (rs.next()) {
        map.put(rs.getInt(1), rs.getInt(2));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return map;
  }

  // ------------------------------------------------------------------ sản phẩm

  public static List<ProductModel> products() {
    ProductBUS.getInstance().refreshData();
    return ProductBUS.getInstance().getAllModels();
  }

  public static int saveProduct(ProductModel p) {
    if (Validation.isBlank(p.getName()) || p.getName().trim().length() > 50) {
      throw new IllegalArgumentException("Tên sản phẩm không được để trống (tối đa 50 ký tự).");
    }
    if (p.getCategoryId() <= 0) {
      throw new IllegalArgumentException("Hãy chọn thương hiệu.");
    }
    if (p.getPrice() <= 0) {
      throw new IllegalArgumentException("Giá bán phải lớn hơn 0.");
    }
    if (Validation.isBlank(p.getImage())) {
      p.setImage("");
    }
    p.setName(p.getName().trim());
    try {
      if (p.getId() == 0) {
        int id = DatabaseConnection.executeInsert(
            "INSERT INTO products (name, category_id, image, gender, price, status) VALUES (?, ?, ?, ?, ?, ?)",
            p.getName(), p.getCategoryId(), p.getImage(), p.getGender(), p.getPrice(), p.getStatus());
        p.setId(id);
      } else {
        DatabaseConnection.executeUpdate(
            "UPDATE products SET name = ?, category_id = ?, image = ?, gender = ?, price = ?, status = ? WHERE id = ?",
            p.getName(), p.getCategoryId(), p.getImage(), p.getGender(), p.getPrice(), p.getStatus(), p.getId());
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    ProductBUS.getInstance().refreshData();
    return p.getId();
  }

  public static void setProductStatus(int productId, int status) {
    try {
      DatabaseConnection.executeUpdate("UPDATE products SET status = ? WHERE id = ?", status, productId);
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    ProductBUS.getInstance().refreshData();
  }

  /**
   * Xóa sản phẩm nếu chưa từng bán/nhập; nếu đã có giao dịch thì chỉ ngừng kinh doanh.
   *
   * @return true nếu đã xóa hẳn, false nếu chỉ ngừng kinh doanh
   */
  public static boolean deleteOrDisableProduct(int productId) {
    try {
      boolean used = DatabaseConnection.queryScalar(
          "SELECT (SELECT COUNT(*) FROM order_items WHERE product_id = ?) + (SELECT COUNT(*) FROM import_items WHERE product_id = ?)",
          productId, productId) > 0;
      if (used) {
        setProductStatus(productId, 0);
        return false;
      }
      DatabaseConnection.inTransaction(() -> {
        DatabaseConnection.executeUpdate("DELETE FROM size_items WHERE product_id = ?", productId);
        DatabaseConnection.executeUpdate("DELETE FROM products WHERE id = ?", productId);
        return null;
      });
      ProductBUS.getInstance().refreshData();
      return true;
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  // ------------------------------------------------------------------ thương hiệu & size

  public static void saveCategory(int id, String name) {
    if (Validation.isBlank(name) || name.trim().length() > 50) {
      throw new IllegalArgumentException("Tên thương hiệu không được để trống (tối đa 50 ký tự).");
    }
    try {
      if (DatabaseConnection.queryScalar("SELECT COUNT(*) FROM categories WHERE LOWER(name) = LOWER(?) AND id <> ?",
          name.trim(), id) > 0) {
        throw new IllegalArgumentException("Thương hiệu \"" + name.trim() + "\" đã tồn tại.");
      }
      if (id == 0) {
        DatabaseConnection.executeInsert("INSERT INTO categories (name) VALUES (?)", name.trim());
      } else {
        DatabaseConnection.executeUpdate("UPDATE categories SET name = ? WHERE id = ?", name.trim(), id);
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    CategoryBUS.getInstance().refreshData();
  }

  public static void deleteCategory(int id) {
    try {
      if (DatabaseConnection.queryScalar("SELECT COUNT(*) FROM products WHERE category_id = ?", id) > 0) {
        throw new IllegalArgumentException("Thương hiệu đang có sản phẩm, không thể xóa.");
      }
      DatabaseConnection.inTransaction(() -> {
        DatabaseConnection.executeUpdate("DELETE FROM discount_items WHERE category_id = ?", id);
        DatabaseConnection.executeUpdate("DELETE FROM categories WHERE id = ?", id);
        return null;
      });
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    CategoryBUS.getInstance().refreshData();
  }

  public static void saveSize(int id, String name) {
    if (Validation.isBlank(name) || name.trim().length() > 10) {
      throw new IllegalArgumentException("Tên size không được để trống (tối đa 10 ký tự).");
    }
    try {
      if (DatabaseConnection.queryScalar("SELECT COUNT(*) FROM sizes WHERE LOWER(name) = LOWER(?) AND id <> ?",
          name.trim(), id) > 0) {
        throw new IllegalArgumentException("Size \"" + name.trim() + "\" đã tồn tại.");
      }
      if (id == 0) {
        DatabaseConnection.executeInsert("INSERT INTO sizes (name) VALUES (?)", name.trim());
      } else {
        DatabaseConnection.executeUpdate("UPDATE sizes SET name = ? WHERE id = ?", name.trim(), id);
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    SizeBUS.getInstance().refreshData();
  }

  public static void deleteSize(int id) {
    try {
      double used = DatabaseConnection.queryScalar(
          "SELECT (SELECT COUNT(*) FROM order_items WHERE size_id = ?) + (SELECT COUNT(*) FROM import_items WHERE size_id = ?)"
              + " + (SELECT COALESCE(SUM(quantity),0) FROM size_items WHERE size_id = ?)",
          id, id, id);
      if (used > 0) {
        throw new IllegalArgumentException("Size đã có hàng tồn hoặc giao dịch, không thể xóa.");
      }
      DatabaseConnection.inTransaction(() -> {
        DatabaseConnection.executeUpdate("DELETE FROM size_items WHERE size_id = ?", id);
        DatabaseConnection.executeUpdate("DELETE FROM sizes WHERE id = ?", id);
        return null;
      });
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    SizeBUS.getInstance().refreshData();
  }

  // ------------------------------------------------------------------ khách hàng

  public static CustomerModel findCustomerByPhone(String phone) {
    if (Validation.isBlank(phone)) {
      return null;
    }
    try (ResultSet rs = DatabaseConnection.executeQuery("SELECT * FROM customers WHERE phone = ? AND id <> 1",
        phone.trim())) {
      if (rs.next()) {
        return new CustomerModel(rs.getInt("id"), rs.getString("name"), rs.getString("phone"), rs.getString("email"));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return null;
  }

  public static int saveCustomer(CustomerModel c) {
    if (!Validation.isValidName(c.getCustomerName())) {
      throw new IllegalArgumentException("Tên khách hàng không hợp lệ.");
    }
    if (!Validation.isValidPhoneNumber(c.getPhone())) {
      throw new IllegalArgumentException("Số điện thoại không hợp lệ (10 số, bắt đầu bằng 03/05/07/08/09).");
    }
    String email = Validation.isBlank(c.getEmail()) ? null : c.getEmail().trim();
    if (email != null && !Validation.isValidEmail(email)) {
      throw new IllegalArgumentException("Email không hợp lệ.");
    }
    int id = DatabaseConnection.inTransaction(() -> {
      if (DatabaseConnection.queryScalar("SELECT COUNT(*) FROM customers WHERE phone = ? AND id <> ?",
          c.getPhone().trim(), c.getId()) > 0) {
        throw new IllegalArgumentException("Số điện thoại đã thuộc về khách hàng khác.");
      }
      if (c.getId() == 0) {
        int newId = DatabaseConnection.executeInsert("INSERT INTO customers (name, phone, email) VALUES (?, ?, ?)",
            c.getCustomerName().trim(), c.getPhone().trim(), email);
        DatabaseConnection.executeInsert(
            "INSERT INTO points (customer_id, points_earned, points_used) VALUES (?, 0, 0)", newId);
        return newId;
      }
      DatabaseConnection.executeUpdate("UPDATE customers SET name = ?, phone = ?, email = ? WHERE id = ?",
          c.getCustomerName().trim(), c.getPhone().trim(), email, c.getId());
      return c.getId();
    });
    CustomerBUS.getInstance().refreshData();
    return id;
  }

  public static void deleteCustomer(int id) {
    if (id == SalesService.WALK_IN_CUSTOMER_ID) {
      throw new IllegalArgumentException("Không thể xóa khách vãng lai.");
    }
    try {
      if (DatabaseConnection.queryScalar("SELECT COUNT(*) FROM orders WHERE customer_id = ?", id) > 0) {
        throw new IllegalArgumentException("Khách hàng đã có hóa đơn, không thể xóa.");
      }
      DatabaseConnection.inTransaction(() -> {
        DatabaseConnection.executeUpdate("DELETE FROM point_transactions WHERE customer_id = ?", id);
        DatabaseConnection.executeUpdate("DELETE FROM points WHERE customer_id = ?", id);
        DatabaseConnection.executeUpdate("DELETE FROM customers WHERE id = ?", id);
        return null;
      });
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    CustomerBUS.getInstance().refreshData();
  }
}
