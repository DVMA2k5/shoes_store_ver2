package com.shoesstore.bus;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import com.shoesstore.dao.OrderDAO;
import com.shoesstore.interfaces.IBUS;
import com.shoesstore.models.OrderModel;

public class OrderBUS implements IBUS<OrderModel> {
    private final List<OrderModel> orderList = new ArrayList<>();
    private static OrderBUS instance;

    public static OrderBUS getInstance() {
        if (instance == null) {
            instance = new OrderBUS();
        }
        return instance;
    }

    private OrderBUS() {
        this.refreshData();
    }

    @Override
    public List<OrderModel> getAllModels() {
        return Collections.unmodifiableList(orderList);
    }

    @Override
    public void refreshData() {
        orderList.clear();
        orderList.addAll(OrderDAO.getInstance().readDatabase());
    }

    @Override
    public OrderModel getModelById(int id) {
        refreshData();
        for (OrderModel order : orderList) {
            if (order.getId() == id) {
                return order;
            }
        }
        return null;
    }

    private OrderModel mapToEntity(OrderModel from) {
        OrderModel to = new OrderModel();
        updateEntityFields(from, to);
        return to;
    }

    private void updateEntityFields(OrderModel from, OrderModel to) {
        to.setId(from.getId());
        to.setCustomerId(from.getCustomerId());
        to.setUserId(from.getUserId());
        to.setOrderDate(from.getOrderDate());
        to.setTotalPrice(from.getTotalPrice());
    }

    @Override
    public int addModel(OrderModel model) {
        if (model == null || model.getUserId() <= 0) {
            throw new IllegalArgumentException("Invalid order model");
        }

        // ❗ Lúc tạo hóa đơn mới tổng tiền = 0 là hợp lệ
        if (model.getTotalPrice() < 0) {
            throw new IllegalArgumentException("Total price cannot be negative");
        }

        // Insert vào DB trước
        int id = OrderDAO.getInstance().insert(mapToEntity(model));

        // Gắn ID do DB sinh ra vào model
        model.setId(id);

        // Load lại list từ DB để đảm bảo dữ liệu chuẩn
        refreshData();

        return id;
    }

    @Override
    public int updateModel(OrderModel model) {
        int updatedRows = OrderDAO.getInstance().update(model);

        if (updatedRows > 0) {
            refreshData(); // ❗ cần load lại từ DB để không bị sai tổng tiền
        }

        return updatedRows;
    }

    @Override
    public int deleteModel(int id) {
        OrderModel order = getModelById(id);
        if (order == null) {
            throw new IllegalArgumentException("Order with ID: " + id + " doesn't exist.");
        }

        int deletedRows = OrderDAO.getInstance().delete(id);
        if (deletedRows > 0) {
            refreshData();
        }

        return deletedRows;
    }

    private boolean checkFilter(OrderModel order, String value, String[] columns) {
        for (String column : columns) {
            switch (column.toLowerCase()) {
                case "id" -> {
                    if (value.equals(String.valueOf(order.getId()))) return true;
                }
                case "customer_id" -> {
                    if (value.equals(String.valueOf(order.getCustomerId()))) return true;
                }
                case "user_id" -> {
                    if (value.equals(String.valueOf(order.getUserId()))) return true;
                }
                case "total_amount", "total_price" -> {
                    if (value.equals(String.valueOf(order.getTotalPrice()))) return true;
                }
                default -> {
                    if (checkAllColumns(order, value)) return true;
                }
            }
        }
        return false;
    }

    private boolean checkAllColumns(OrderModel order, String value) {
        return value.equals(String.valueOf(order.getId())) ||
               value.equals(String.valueOf(order.getCustomerId())) ||
               value.equals(String.valueOf(order.getUserId())) ||
               value.equals(String.valueOf(order.getTotalPrice()));
    }

    @Override
    public List<OrderModel> searchModel(String value, String[] columns) {
        List<OrderModel> results = new ArrayList<>();
        List<OrderModel> entities = OrderDAO.getInstance().search(value, columns);

        for (OrderModel entity : entities) {
            if (checkFilter(entity, value, columns)) {
                results.add(entity);
            }
        }

        return results;
    }

    public List<OrderModel> searchDateToDate(Date fromDate, Date toDate) {
        checkDateValidation(fromDate, toDate);

        String from = new SimpleDateFormat("yyyy-MM-dd").format(fromDate);
        String to = new SimpleDateFormat("yyyy-MM-dd").format(toDate);

        List<OrderModel> results = OrderDAO.getInstance().searchDatetoDate(from, to);

        if (results == null || results.isEmpty()) {
            throw new IllegalArgumentException("Không có hóa đơn nào trong khoảng thời gian tìm kiếm");
        }

        return results;
    }

    private void checkDateValidation(Date fromDate, Date toDate) {
        Date now = new Date();

        if (fromDate == null || toDate == null)
            throw new IllegalArgumentException("Ngày bắt đầu và ngày kết thúc không được để trống");

        if (fromDate.after(now) || toDate.after(now))
            throw new IllegalArgumentException("Ngày không thể lớn hơn ngày hiện tại");

        if (fromDate.after(toDate))
            throw new IllegalArgumentException("Ngày bắt đầu không thể lớn hơn ngày kết thúc");
    }
}
