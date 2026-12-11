package com.shoesstore.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.shoesstore.interfaces.IDAO;
import com.shoesstore.models.ImportModel;

public class ImportDAO implements IDAO<ImportModel> {
  private static ImportDAO instance;

  public static ImportDAO getInstance() {
    if (instance == null) {
      instance = new ImportDAO();
    }
    return instance;
  }

  private static ImportModel createImportModelFromResultSet(ResultSet rs) throws SQLException {
    int id = rs.getInt("id");
    LocalDateTime importDateTime = rs.getTimestamp("import_date").toLocalDateTime();
    int userId = rs.getInt("user_id");
    Double totalCost = rs.getDouble("total_price");
    ImportModel model = new ImportModel(id, userId, importDateTime, totalCost);
    int supplierId = rs.getInt("supplier_id");
    model.setSupplierId(rs.wasNull() ? null : supplierId);
    model.setNote(rs.getString("note"));
    return model;
  }

  @Override
  public ArrayList<ImportModel> readDatabase() {
    ArrayList<ImportModel> importList = new ArrayList<>();
    try (ResultSet rs = DatabaseConnection.executeQuery("SELECT * FROM imports")) {
      while (rs.next()) {
        ImportModel importModel = createImportModelFromResultSet(rs);
        importList.add(importModel);
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return importList;
  }

  @Override
  public int insert(ImportModel importModel) {
    String insertSql = "INSERT INTO imports (user_id, import_date, total_price, supplier_id, note) VALUES (?, CURRENT_TIMESTAMP, ?, ?, ?)";
    Object[] args = {
        importModel.getUserId(),
        importModel.getTotalPrice(),
        importModel.getSupplierId(),
        importModel.getNote()
    };
    try {
      return DatabaseConnection.executeInsert(insertSql, args);
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  @Override
  public int update(ImportModel importModel) {
    String updateSql = "UPDATE imports SET import_date = ?, total_price = ? WHERE id = ?";
    Object[] args = {
        importModel.getImportDate(),
        importModel.getTotalPrice(),
        importModel.getId()
    };
    try {
      return DatabaseConnection.executeUpdate(updateSql, args);
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  @Override
  public int delete(int id) {
    String deleteSql = "DELETE FROM imports WHERE id = ?";
    Object[] args = { id };
    try {
      return DatabaseConnection.executeUpdate(deleteSql, args);
    } catch (SQLException e) {
      throw new DataAccessException(e);
    }
  }

  @Override
  public List<ImportModel> search(String condition, String[] columnNames) {
    if (condition == null || condition.trim().isEmpty()) {
      throw new IllegalArgumentException("Search condition cannot be empty or null");
    }

    String query;
    if (columnNames == null || columnNames.length == 0) {
      query = "SELECT * FROM imports WHERE CONCAT(id, user_id, import_date, total_price) LIKE ?";
    } else if (columnNames.length == 1) {
      String column = columnNames[0];
      query = "SELECT * FROM imports WHERE " + column + " LIKE ?";
    } else {
      String columns = String.join(",", columnNames);
      query = "SELECT id, user_id, import_date, total_price FROM imports WHERE CONCAT(" + columns + ") LIKE ?";
    }

    try (PreparedStatement pst = DatabaseConnection.getPreparedStatement(query, "%" + condition + "%")) {
      try (ResultSet rs = pst.executeQuery()) {
        List<ImportModel> importList = new ArrayList<>();
        while (rs.next()) {
          ImportModel importModel = createImportModelFromResultSet(rs);
          importList.add(importModel);
        }
        if (importList.isEmpty()) {
          throw new SQLException("No records found for the given condition: " + condition);
        }
        return importList;
      }
    } catch (SQLException e) {
      e.printStackTrace();
      return Collections.emptyList();
    }
  }

  // ✅ ĐÃ SỬA HOÀN CHỈNH HÀM NÀY
  public List<ImportModel> searchDatetoDate(String fromDate, String toDate) {
    List<ImportModel> importList = new ArrayList<>();
    try {
      if (fromDate == null || toDate == null) {
        throw new IllegalArgumentException("Both fromDate and toDate must be specified.");
      }

      // ✅ Bao gồm toàn bộ đơn trong ngày kết thúc
      String query = "SELECT * FROM imports WHERE import_date >= ? AND import_date < DATEADD(day, 1, ?)";

      try (PreparedStatement pst = DatabaseConnection.getPreparedStatement(query, fromDate, toDate);
           ResultSet rs = pst.executeQuery()) {

        while (rs.next()) {
          ImportModel importModel = createImportModelFromResultSet(rs);
          importList.add(importModel);
        }
      }
    } catch (SQLException e) {
      e.printStackTrace();
    }
    return importList;
  }
}
