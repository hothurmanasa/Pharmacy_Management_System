package com.demo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.demo.model.User;
import com.demo.util.DBConnection;

public class UserDaoImpl implements UserDao {

	@Override
	public User findByEmail(String email) throws Exception {
		String sql = "SELECT * FROM users WHERE email=?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

			ps.setString(1, email);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					User u = new User();
					u.setId(rs.getInt("id"));
					u.setFullname(rs.getString("fullname"));
					u.setEmail(rs.getString("email"));
					u.setPassword(rs.getString("password"));
					u.setRole(rs.getString("role"));
					return u;
				}
			}
		}
		return null;
	}

	@Override
	public boolean register(User u) throws Exception {
		String sql = "INSERT INTO users(fullname,email,password,role) VALUES(?,?,?,?)";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
			ps.setString(1, u.getFullname());
			ps.setString(2, u.getEmail());
			ps.setString(3, u.getPassword());
			ps.setString(4, "PHARMACIST");
			return ps.executeUpdate() > 0;
		}
	}
}
