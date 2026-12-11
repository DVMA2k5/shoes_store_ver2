package com.shoesstore.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.shoesstore.interfaces.IDAO;
import com.shoesstore.models.SupplierModel;

public class SupplierDAO implements IDAO<SupplierModel> {

  private static SupplierDAO instance;

  public static SupplierDAO getInstance() {
    if (instance == null) {
      instance = new SupplierDAO();
    }
    return instance;
  }

  private static SupplierModel map(ResultSet rs) throws SQLException {
    return new SupplierModel(
        rs.getInt("id"),
        rs.getString("name"),
        rs.getString("phone"),
        rs.getString("email"),
        rs.getString("address"),
        rs.getInt("status"));
  }

  @Override
  public ArrayList<SupplierModel> readDatabase() {
    ArrayList<SupplierModel> list = new ArrayList<>();
    try (ResultSet rs = DatabaseConnection.executeQuery("SELECT * FROM suppliers ORDER BY name")) {
      while (rs.next()) {
        list.add(map(rs));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return list;
  }

  @Override
  public int insert(SupplierModel s) {
    String insertSql = "INSERT INTO suppliers (name, phone, email, address, status) VALUES (?, ?, ?, ?, ?)";
    try {
      return DatabaseConnection.executeInsert(insertSql, s.getName(), s.getPhone(), s.getEmail(), s.getAddress(),
          s.getStatus());
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  @Override
  public int update(SupplierModel s) {
    String sql = "UPDATE suppliers SET name = ?, phone = ?, email = ?, address = ?, status = ? WHERE id = ?";
    try {
      return DatabaseConnection.executeUpdate(sql, s.getName(), s.getPhone(), s.getEmail(), s.getAddress(),
          s.getStatus(), s.getId());
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  @Override
  public int delete(int id) {
    try {
      return DatabaseConnection.executeUpdate("DELETE FROM suppliers WHERE id = ?", id);
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  @Override
  public List<SupplierModel> search(String condition, String[] columnNames) {
    String like = "%" + (condition == null ? "" : condition.trim()) + "%";
    List<SupplierModel> list = new ArrayList<>();
    try (ResultSet rs = DatabaseConnection.executeQuery(
        "SELECT * FROM suppliers WHERE name LIKE ? OR phone LIKE ? OR email LIKE ? ORDER BY name", like, like, like)) {
      while (rs.next()) {
        list.add(map(rs));
      }
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
    return list;
  }
}
