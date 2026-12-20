package com.demo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.demo.model.Medicine;
import com.demo.util.DBConnection;

public class MedicineDaoImpl implements MedicineDao {

	@Override
	public boolean addMedicine(Medicine m) throws Exception {
		String sql = "INSERT INTO medicines(name,manufacturer,price,stock_quantity,expiry_date) VALUES(?,?,?,?,?)";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, m.getName());
			ps.setString(2, m.getManufacturer());
			ps.setBigDecimal(3, m.getPrice());
			ps.setInt(4, m.getStockQuantity());
			ps.setDate(5, Date.valueOf(m.getExpiryDate()));

			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public List<Medicine> getAllMedicines() throws Exception {
		List<Medicine> list = new ArrayList<>();
		String sql = "SELECT * FROM medicines ORDER BY expiry_date ASC, name ASC";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(sql);
				ResultSet rs = ps.executeQuery()) {

			while (rs.next()) {
				list.add(mapMedicine(rs));
			}
		}
		return list;
	}

	@Override
	public Medicine getMedicineById(int id) throws Exception {
		String sql = "SELECT * FROM medicines WHERE id=?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setInt(1, id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					return mapMedicine(rs);
				}
			}
		}
		return null;
	}

	@Override
	public boolean updateMedicine(Medicine m) throws Exception {
		String sql = "UPDATE medicines SET name=?, manufacturer=?, price=?, stock_quantity=?, expiry_date=? WHERE id=?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, m.getName());
			ps.setString(2, m.getManufacturer());
			ps.setBigDecimal(3, m.getPrice());
			ps.setInt(4, m.getStockQuantity());
			ps.setDate(5, Date.valueOf(m.getExpiryDate()));
			ps.setInt(6, m.getId());

			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public boolean deleteMedicine(int id) throws Exception {
		String sql = "DELETE FROM medicines WHERE id=?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setInt(1, id);
			return ps.executeUpdate() > 0;
		}
	}

	@Override
	public boolean isDuplicate(String name, String manufacturer, int excludeId) throws Exception {
		String sql = "SELECT id FROM medicines WHERE LOWER(name)=LOWER(?) AND LOWER(manufacturer)=LOWER(?) AND id<>?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, name);
			ps.setString(2, manufacturer);
			ps.setInt(3, excludeId);
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next();
			}
		}
	}

	@Override
	public int countAll() throws Exception {
		return count("SELECT COUNT(*) FROM medicines", null);
	}

	@Override
	public int countLowStock(int limit) throws Exception {
		return count("SELECT COUNT(*) FROM medicines WHERE stock_quantity < ?", limit);
	}

	@Override
	public int countExpired() throws Exception {
		return count("SELECT COUNT(*) FROM medicines WHERE expiry_date < CURDATE()", null);
	}

	@Override
	public int countExpiringSoon(int days) throws Exception {
		return count("SELECT COUNT(*) FROM medicines WHERE expiry_date >= CURDATE() "
				+ "AND expiry_date <= DATE_ADD(CURDATE(), INTERVAL ? DAY)", days);
	}

	private int count(String sql, Integer param) throws SQLException {
		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			if (param != null) {
				ps.setInt(1, param);
			}
			try (ResultSet rs = ps.executeQuery()) {
				return rs.next() ? rs.getInt(1) : 0;
			}
		}
	}

	// convert one ResultSet row into a Medicine object
	private Medicine mapMedicine(ResultSet rs) throws SQLException {
		Medicine m = new Medicine();
		m.setId(rs.getInt("id"));
		m.setName(rs.getString("name"));
		m.setManufacturer(rs.getString("manufacturer"));
		m.setPrice(rs.getBigDecimal("price"));
		m.setStockQuantity(rs.getInt("stock_quantity"));
		m.setExpiryDate(rs.getDate("expiry_date").toLocalDate());
		return m;
	}
}
