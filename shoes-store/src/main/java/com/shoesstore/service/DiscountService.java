package com.shoesstore.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.shoesstore.dao.DataAccessException;
import com.shoesstore.dao.DatabaseConnection;
import com.shoesstore.models.DiscountModel;

import services.Validation;

/**
 * Chương trình khuyến mãi: giảm % cho các thương hiệu (category) trong một khoảng thời gian.
 */
public final class DiscountService {

  private DiscountService() {
  }

  /** % khuyến mãi lớn nhất đang có hiệu lực của từng thương hiệu. */
  public static Map<Integer, Integer> activeDiscountByCategory() {
    Map<Integer, Integer> map = new HashMap<>();
    String sql = "SELECT di.category_id, MAX(d.discount_percentage) FROM discounts d "
        + "JOIN discount_items di ON di.discount_id = d.id "
        + "WHERE GETDATE() BETWEEN d.start_day AND d.end_day GROUP BY di.category_id";
    try (ResultSet rs = DatabaseConnection.executeQuery(sql)) {
      while (rs.next()) {
        map.put(rs.getInt(1), rs.getInt(2));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return map;
  }

  public static List<DiscountModel> getAll() {
    List<DiscountModel> list = new ArrayList<>();
    try (ResultSet rs = DatabaseConnection.executeQuery("SELECT * FROM discounts ORDER BY start_day DESC, id DESC")) {
      while (rs.next()) {
        list.add(new DiscountModel(rs.getInt("id"), rs.getString("name"), rs.getInt("discount_percentage"),
            rs.getTimestamp("start_day"), rs.getTimestamp("end_day")));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return list;
  }

  public static List<Integer> getCategoryIds(int discountId) {
    List<Integer> ids = new ArrayList<>();
    try (ResultSet rs = DatabaseConnection.executeQuery(
        "SELECT category_id FROM discount_items WHERE discount_id = ?", discountId)) {
      while (rs.next()) {
        ids.add(rs.getInt(1));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return ids;
  }

  /** Thêm mới (id = 0) hoặc cập nhật chương trình khuyến mãi cùng danh sách thương hiệu áp dụng. */
  public static int save(DiscountModel d, List<Integer> categoryIds) {
    if (Validation.isBlank(d.getDiscountName())) {
      throw new IllegalArgumentException("Tên chương trình không được để trống.");
    }
    if (d.getDiscountPercentage() < 1 || d.getDiscountPercentage() > 90) {
      throw new IllegalArgumentException("Mức giảm phải từ 1% đến 90%.");
    }
    if (d.getStartDay() == null || d.getEndDay() == null || d.getEndDay().before(d.getStartDay())) {
      throw new IllegalArgumentException("Ngày kết thúc phải sau ngày bắt đầu.");
    }
    if (categoryIds == null || categoryIds.isEmpty()) {
      throw new IllegalArgumentException("Hãy chọn ít nhất một thương hiệu được áp dụng.");
    }
    return DatabaseConnection.inTransaction(() -> {
      int id = d.getId();
      if (id == 0) {
        id = DatabaseConnection.executeInsert(
            "INSERT INTO discounts (name, discount_percentage, start_day, end_day) VALUES (?, ?, ?, ?)",
            d.getDiscountName().trim(), d.getDiscountPercentage(), d.getStartDay(), d.getEndDay());
      } else {
        DatabaseConnection.executeUpdate(
            "UPDATE discounts SET name = ?, discount_percentage = ?, start_day = ?, end_day = ? WHERE id = ?",
            d.getDiscountName().trim(), d.getDiscountPercentage(), d.getStartDay(), d.getEndDay(), id);
        DatabaseConnection.executeUpdate("DELETE FROM discount_items WHERE discount_id = ?", id);
      }
      for (int categoryId : categoryIds) {
        DatabaseConnection.executeInsert("INSERT INTO discount_items (category_id, discount_id) VALUES (?, ?)",
            categoryId, id);
      }
      return id;
    });
  }

  public static void delete(int discountId) {
    DatabaseConnection.inTransaction(() -> {
      DatabaseConnection.executeUpdate("DELETE FROM discount_items WHERE discount_id = ?", discountId);
      DatabaseConnection.executeUpdate("DELETE FROM discounts WHERE id = ?", discountId);
      return null;
    });
  }

  /** Kết thúc ngay một chương trình đang chạy. */
  public static void endNow(int discountId) {
    try {
      DatabaseConnection.executeUpdate("UPDATE discounts SET end_day = ? WHERE id = ?",
          new Timestamp(System.currentTimeMillis()), discountId);
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }
}
