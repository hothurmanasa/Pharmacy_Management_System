package com.demo.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.demo.dao.MedicineDao;
import com.demo.dao.MedicineDaoImpl;
import com.demo.exceptions.DuplicateMedicineException;
import com.demo.exceptions.MedicineException;
import com.demo.exceptions.MedicineNotFoundException;
import com.demo.model.Medicine;

public class MedicineServiceImpl implements MedicineService {

	private final MedicineDao dao = new MedicineDaoImpl();

	@Override
	public void addMedicine(Medicine m) throws DuplicateMedicineException, MedicineException {
		try {
			validate(m);
			if (dao.isDuplicate(m.getName(), m.getManufacturer(), 0)) {
				throw new DuplicateMedicineException("This medicine from the same manufacturer already exists.");
			}
			dao.addMedicine(m);
		} catch (MedicineException e) {
			throw e;
		} catch (Exception e) {
			if (isDuplicateKey(e)) {
				throw new DuplicateMedicineException("This medicine from the same manufacturer already exists.");
			}
			throw new MedicineException("Unable to add medicine.", e);
		}
	}

	@Override
	public List<Medicine> getAllMedicines() throws MedicineException {
		try {
			return dao.getAllMedicines();
		} catch (Exception e) {
			throw new MedicineException("Unable to fetch medicines.", e);
		}
	}

	@Override
	public Medicine getMedicineById(int id) throws MedicineNotFoundException, MedicineException {
		try {
			Medicine m = dao.getMedicineById(id);
			if (m == null) {
				throw new MedicineNotFoundException("Medicine record not found.");
			}
			return m;
		} catch (MedicineException e) {
			throw e;
		} catch (Exception e) {
			throw new MedicineException("Unable to fetch medicine.", e);
		}
	}

	@Override
	public void updateMedicine(Medicine m) throws MedicineNotFoundException, MedicineException {
		try {
			validate(m);
			if (dao.isDuplicate(m.getName(), m.getManufacturer(), m.getId())) {
				throw new DuplicateMedicineException("Another record with this name and manufacturer already exists.");
			}
			if (!dao.updateMedicine(m)) {
				throw new MedicineNotFoundException("Medicine record not found.");
			}
		} catch (MedicineException e) {
			throw e;
		} catch (Exception e) {
			throw new MedicineException("Update failed.", e);
		}
	}

	@Override
	public void deleteMedicine(int id) throws MedicineNotFoundException, MedicineException {
		try {
			if (!dao.deleteMedicine(id)) {
				throw new MedicineNotFoundException("Medicine record not found.");
			}
		} catch (MedicineException e) {
			throw e;
		} catch (Exception e) {
			throw new MedicineException("Delete failed.", e);
		}
	}

	@Override
	public Map<String, Integer> getDashboardStats() throws MedicineException {
		try {
			Map<String, Integer> stats = new LinkedHashMap<>();
			stats.put("total", dao.countAll());
			stats.put("lowStock", dao.countLowStock(Medicine.LOW_STOCK_LIMIT));
			stats.put("expired", dao.countExpired());
			stats.put("expiringSoon", dao.countExpiringSoon(Medicine.EXPIRY_ALERT_DAYS));
			return stats;
		} catch (Exception e) {
			throw new MedicineException("Unable to fetch dashboard statistics.", e);
		}
	}

	// ---- validation ----
	private void validate(Medicine m) throws MedicineException {
		if (m.getName() == null || m.getName().trim().length() < 2) {
			throw new MedicineException("Medicine name must be at least 2 characters.");
		}
		if (m.getManufacturer() == null || m.getManufacturer().trim().length() < 2) {
			throw new MedicineException("Manufacturer must be at least 2 characters.");
		}
		if (m.getPrice() == null || m.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
			throw new MedicineException("Price must be greater than 0.");
		}
		if (m.getStockQuantity() < 0) {
			throw new MedicineException("Stock quantity cannot be negative.");
		}
		if (m.getExpiryDate() == null) {
			throw new MedicineException("Expiry date is required.");
		}
	}

	// MySQL duplicate-key violation (SQLState 23000)
	private boolean isDuplicateKey(Exception e) {
		Throwable t = e;
		while (t != null) {
			if (t instanceof SQLException && "23000".equals(((SQLException) t).getSQLState())) {
				return true;
			}
			t = t.getCause();
		}
		return false;
	}
}
