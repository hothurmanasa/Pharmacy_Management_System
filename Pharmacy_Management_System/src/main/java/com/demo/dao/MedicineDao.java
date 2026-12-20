package com.demo.dao;

import java.util.List;

import com.demo.model.Medicine;

public interface MedicineDao {

	boolean addMedicine(Medicine m) throws Exception;

	List<Medicine> getAllMedicines() throws Exception;

	Medicine getMedicineById(int id) throws Exception;

	boolean updateMedicine(Medicine m) throws Exception;

	boolean deleteMedicine(int id) throws Exception;

	boolean isDuplicate(String name, String manufacturer, int excludeId) throws Exception;

	int countAll() throws Exception;

	int countLowStock(int limit) throws Exception;

	int countExpired() throws Exception;

	int countExpiringSoon(int days) throws Exception;
}
