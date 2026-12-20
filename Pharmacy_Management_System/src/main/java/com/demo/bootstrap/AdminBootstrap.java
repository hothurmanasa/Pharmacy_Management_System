package com.demo.bootstrap;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import com.demo.util.DBConnection;
import com.demo.util.PasswordUtil;
import com.demo.util.RoleUtil;

public class AdminBootstrap {

	public static void main(String[] args) throws Exception {

		String name = "Pharmacy Admin";
		String email = RoleUtil.ADMIN_EMAIL;      // admin@pharmacy.demo
		String password = "Admin@123";

		String check = "SELECT id FROM users WHERE email=?";
		String insert = "INSERT INTO users(fullname,email,password,role) VALUES(?,?,?,?)";

		try (Connection con = DBConnection.getConnection()) {

			try (PreparedStatement ps = con.prepareStatement(check)) {
				ps.setString(1, email);
				try (ResultSet rs = ps.executeQuery()) {
					if (rs.next()) {
						System.out.println("Admin already exists. Nothing to do.");
						return;
					}
				}
			}

			try (PreparedStatement ps = con.prepareStatement(insert)) {
				ps.setString(1, name);
				ps.setString(2, email);
				ps.setString(3, PasswordUtil.hash(password)); // stored as SHA-256 hash
				ps.setString(4, RoleUtil.ADMIN);
				ps.executeUpdate();
			}

			System.out.println("Admin account created!");
			System.out.println("Email: " + email);
			System.out.println("Password: " + password);
		}
	}
}
