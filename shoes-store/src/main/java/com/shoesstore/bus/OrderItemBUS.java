package com.shoesstore.bus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.shoesstore.dao.OrderItemDAO;
import com.shoesstore.interfaces.IBUS;
import com.shoesstore.models.OrderItemModel;

public class OrderItemBUS implements IBUS<OrderItemModel> {
    private final List<OrderItemModel> orderItemList = new ArrayList<>();
    private static OrderItemBUS instance;

    public static OrderItemBUS getInstance() {
        if (instance == null) {
            instance = new OrderItemBUS();
        }
        return instance;
    }

    private OrderItemBUS() {
        refreshData();
    }

    @Override
    public List<OrderItemModel> getAllModels() {
        return Collections.unmodifiableList(orderItemList);
    }

    @Override
    public void refreshData() {
        orderItemList.clear();
        orderItemList.addAll(OrderItemDAO.getInstance().readDatabase());
    }

    @Override
    public OrderItemModel getModelById(int id) {
        for (OrderItemModel item : orderItemList) {
            if (item.getId() == id) return item;
        }
        return null;
    }

    private OrderItemModel cloneModel(OrderItemModel src) {
        OrderItemModel dst = new OrderItemModel();
        dst.setId(src.getId());
        dst.setOrderId(src.getOrderId());
        dst.setProductId(src.getProductId());
        dst.setSizeId(src.getSizeId());
        dst.setQuantity(src.getQuantity());
        dst.setPrice(src.getPrice());
        return dst;
    }

    @Override
    public int addModel(OrderItemModel model) {
        int id = OrderItemDAO.getInstance().insert(cloneModel(model));
        if (id <= 0) return id;

        refreshData();
        return id;
    }

    @Override
    public int updateModel(OrderItemModel model) {
        int rows = OrderItemDAO.getInstance().update(model);
        if (rows > 0) {
            OrderItemModel existing = getModelById(model.getId());
            if (existing != null) {
                existing.setOrderId(model.getOrderId());
                existing.setProductId(model.getProductId());
                existing.setSizeId(model.getSizeId());
                existing.setQuantity(model.getQuantity());
                existing.setPrice(model.getPrice());
            }
        }
        return rows;
    }

    @Override
    public int deleteModel(int id) {
        int rows = OrderItemDAO.getInstance().delete(id);
        if (rows > 0) {
            orderItemList.removeIf(item -> item.getId() == id);
        }
        return rows;
    }

    @Override
    public List<OrderItemModel> searchModel(String value, String[] columns) {
        return OrderItemDAO.getInstance().search(value, columns);
    }
}
