package com.shoesstore.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.shoesstore.interfaces.IDAO;
import com.shoesstore.models.OrderModel;

public class OrderDAO implements IDAO<OrderModel> {

    private static OrderDAO instance;

    public static OrderDAO getInstance() {
        if (instance == null) {
            instance = new OrderDAO();
        }
        return instance;
    }

    private static OrderModel createOrderModelFromResultSet(ResultSet rs) throws SQLException {
        OrderModel order = new OrderModel();

        order.setId(rs.getInt("id"));
        order.setCustomerId(rs.getInt("customer_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setOrderDate(rs.getTimestamp("order_date"));

        // Đọc tổng tiền đúng và chống null
        double total = rs.getDouble("total_amount");
        if (rs.wasNull()) total = 0.0;
        order.setTotalPrice(total);
        order.setStatus(rs.getString("status"));
        order.setDiscountAmount(rs.getDouble("discount_amount"));
        order.setPointsUsed(rs.getInt("points_used"));

        return order;
    }

    @Override
    public ArrayList<OrderModel> readDatabase() {
        ArrayList<OrderModel> orderList = new ArrayList<>();
        try (ResultSet rs = DatabaseConnection.executeQuery("SELECT * FROM orders")) {
            while (rs.next()) {
                orderList.add(createOrderModelFromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return orderList;
    }

    @Override
    public int insert(OrderModel orderModel) {
        String insertSql = 
            "INSERT INTO orders (customer_id, user_id, order_date, total_amount, status, discount_amount, points_used) VALUES (?, ?, ?, ?, ?, ?, ?)";

        Object[] args = {
            orderModel.getCustomerId(),
            orderModel.getUserId(),
            orderModel.getOrderDate(),
            orderModel.getTotalPrice(),
            orderModel.getStatus(),
            orderModel.getDiscountAmount(),
            orderModel.getPointsUsed()
        };

        try {
            return DatabaseConnection.executeInsert(insertSql, args);
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public int update(OrderModel orderModel) {
        String updateSql = 
            "UPDATE orders SET customer_id = ?, user_id = ?, order_date = ?, total_amount = ?, status = ?, discount_amount = ?, points_used = ? WHERE id = ?";

        Object[] args = {
            orderModel.getCustomerId(),
            orderModel.getUserId(),
            orderModel.getOrderDate(),
            orderModel.getTotalPrice(),
            orderModel.getStatus(),
            orderModel.getDiscountAmount(),
            orderModel.getPointsUsed(),
            orderModel.getId()
        };

        try {
            return DatabaseConnection.executeUpdate(updateSql, args);
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public int delete(int id) {
        String sql = "DELETE FROM orders WHERE id = ?";
        try {
            return DatabaseConnection.executeUpdate(sql, new Object[]{id});
        } catch (SQLException e) {
            throw new DataAccessException(e);
        }
    }

    @Override
    public List<OrderModel> search(String condition, String[] columns) {
        try {
            if (condition == null || condition.trim().isEmpty()) {
                throw new IllegalArgumentException("Search condition cannot be empty");
            }

            String query;

            if (columns == null || columns.length == 0) {
                query = "SELECT * FROM orders WHERE CONCAT(id, customer_id, user_id, order_date, total_amount) LIKE ?";
            } else if (columns.length == 1) {
                query = "SELECT * FROM orders WHERE " + columns[0] + " LIKE ?";
            } else {
                query = "SELECT * FROM orders WHERE CONCAT(" + String.join(",", columns) + ") LIKE ?";
            }

            try (PreparedStatement pst = DatabaseConnection.getPreparedStatement(query, "%" + condition + "%");
                 ResultSet rs = pst.executeQuery()) {

                List<OrderModel> list = new ArrayList<>();
                while (rs.next()) {
                    list.add(createOrderModelFromResultSet(rs));
                }
                return list;
            }

        } catch (SQLException e) {
            e.printStackTrace();
            return Collections.emptyList();
        }
    }

    public List<OrderModel> searchDatetoDate(String from, String to) {
        List<OrderModel> list = new ArrayList<>();
        String query;

        try {
            if ((from == null || from.isEmpty()) && (to == null || to.isEmpty())) {
                query = "SELECT * FROM orders";
                try (PreparedStatement pst = DatabaseConnection.getPreparedStatement(query);
                     ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) list.add(createOrderModelFromResultSet(rs));
                }
            } else if (from == null || from.isEmpty() || to == null || to.isEmpty()) {
                throw new IllegalArgumentException("Cần chọn cả ngày bắt đầu và ngày kết thúc!");
            } else {
                query = "SELECT * FROM orders WHERE order_date BETWEEN ? AND ?";
                try (PreparedStatement pst = 
                        DatabaseConnection.getPreparedStatement(query, 
                            from + " 00:00:00", 
                            to + " 23:59:59");
                     ResultSet rs = pst.executeQuery()) {

                    while (rs.next()) {
                        list.add(createOrderModelFromResultSet(rs));
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }
}
