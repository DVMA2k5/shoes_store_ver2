package com.shoesstore.bus;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.shoesstore.dao.SupplierDAO;
import com.shoesstore.interfaces.IBUS;
import com.shoesstore.models.SupplierModel;

import services.Validation;

public class SupplierBUS implements IBUS<SupplierModel> {

  private static SupplierBUS instance;
  private final List<SupplierModel> list = new ArrayList<>();

  public static SupplierBUS getInstance() {
    if (instance == null) {
      instance = new SupplierBUS();
    }
    return instance;
  }

  private SupplierBUS() {
    refreshData();
  }

  @Override
  public List<SupplierModel> getAllModels() {
    return Collections.unmodifiableList(list);
  }

  @Override
  public void refreshData() {
    list.clear();
    list.addAll(SupplierDAO.getInstance().readDatabase());
  }

  @Override
  public SupplierModel getModelById(int id) {
    return list.stream().filter(s -> s.getId() == id).findFirst().orElse(null);
  }

  private void validate(SupplierModel s) {
    if (Validation.isBlank(s.getName())) {
      throw new IllegalArgumentException("Tên nhà cung cấp không được để trống.");
    }
    if (!Validation.isBlank(s.getPhone()) && !s.getPhone().trim().matches("^0\\d{9,10}$")) {
      throw new IllegalArgumentException("Số điện thoại nhà cung cấp không hợp lệ.");
    }
    if (!Validation.isBlank(s.getEmail()) && !Validation.isValidEmail(s.getEmail())) {
      throw new IllegalArgumentException("Email nhà cung cấp không hợp lệ.");
    }
  }

  @Override
  public int addModel(SupplierModel model) {
    validate(model);
    int id = SupplierDAO.getInstance().insert(model);
    model.setId(id);
    refreshData();
    return id;
  }

  @Override
  public int updateModel(SupplierModel model) {
    validate(model);
    int rows = SupplierDAO.getInstance().update(model);
    refreshData();
    return rows;
  }

  @Override
  public int deleteModel(int id) {
    int rows = SupplierDAO.getInstance().delete(id);
    refreshData();
    return rows;
  }

  @Override
  public List<SupplierModel> searchModel(String value, String[] columns) {
    return SupplierDAO.getInstance().search(value, columns);
  }
}
