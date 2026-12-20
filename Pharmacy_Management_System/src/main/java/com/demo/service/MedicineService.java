package com.demo.service;

import java.util.List;
import java.util.Map;

import com.demo.exceptions.DuplicateMedicineException;
import com.demo.exceptions.MedicineException;
import com.demo.exceptions.MedicineNotFoundException;
import com.demo.model.Medicine;

public interface MedicineService {

	void addMedicine(Medicine m) throws DuplicateMedicineException, MedicineException;

	List<Medicine> getAllMedicines() throws MedicineException;

	Medicine getMedicineById(int id) throws MedicineNotFoundException, MedicineException;

	void updateMedicine(Medicine m) throws MedicineNotFoundException, MedicineException;

	void deleteMedicine(int id) throws MedicineNotFoundException, MedicineException;

	Map<String, Integer> getDashboardStats() throws MedicineException;
}

