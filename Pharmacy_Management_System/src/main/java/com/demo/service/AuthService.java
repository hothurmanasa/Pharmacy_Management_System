package com.demo.service;


import java.sql.SQLException;

import com.demo.dao.UserDao;
import com.demo.dao.UserDaoImpl;
import com.demo.exceptions.DuplicateEmailException;
import com.demo.exceptions.InvalidCredentialsException;
import com.demo.exceptions.MedicineException;
import com.demo.model.User;
import com.demo.util.PasswordUtil;
import com.demo.util.RoleUtil;
import com.demo.util.ValidationUtil;

public class AuthService {

	private final UserDao dao = new UserDaoImpl();

	/**
	 * Login succeeds only when the email has a valid format, the password is
	 * filled in, and both match a stored account. The returned user carries the
	 * role (ADMIN or USER) that decides which dashboard opens.
	 */
	public User login(String email, String password) throws InvalidCredentialsException, MedicineException {

		if (email == null || email.isBlank()) {
			throw new InvalidCredentialsException("Please enter your email address.");
		}
		if (!ValidationUtil.isValidEmail(email)) {
			throw new InvalidCredentialsException("Enter a valid email address, for example name@example.com.");
		}
		if (password == null || password.isEmpty()) {
			throw new InvalidCredentialsException("Please enter your password.");
		}

		try {
			User u = dao.findByEmail(ValidationUtil.normalizeEmail(email));
			if (u == null || !u.getPassword().equals(PasswordUtil.hash(password))) {
				throw new InvalidCredentialsException("Invalid email or password.");
			}
			return u;
		} catch (InvalidCredentialsException e) {
			throw e;
		} catch (Exception e) {
			throw new MedicineException("Login failed. Please try again.", e);
		}
	}

	/** New accounts are always regular users; the admin email (RoleUtil.ADMIN_EMAIL) is reserved. */
	public void register(String fullname, String email, String password, String confirm)
			throws DuplicateEmailException, MedicineException {

		if (!ValidationUtil.isValidFullName(fullname)) {
			throw new MedicineException("Full name must be 3 to 60 letters (spaces, . ' - allowed).");
		}
		if (!ValidationUtil.isValidEmail(email)) {
			throw new MedicineException("Enter a valid email address, for example name@example.com.");
		}
		if (RoleUtil.isAdminEmail(email)) {
			throw new MedicineException("This email address is reserved. Please use another email.");
		}
		if (password == null || password.length() < 8) {
			throw new MedicineException("Password must be at least 8 characters.");
		}
		if (!password.equals(confirm)) {
			throw new MedicineException("Passwords do not match.");
		}

		String mail = ValidationUtil.normalizeEmail(email);

		try {
			if (dao.findByEmail(mail) != null) {
				throw new DuplicateEmailException("This email is already registered.");
			}
			User u = new User();
			u.setFullname(fullname.trim());
			u.setEmail(mail);
			u.setPassword(PasswordUtil.hash(password));
			dao.register(u);
		} catch (MedicineException e) {
			throw e;
		} catch (Exception e) {
			if (isDuplicateKey(e)) {
				throw new DuplicateEmailException("This email is already registered.");
			}
			throw new MedicineException("Registration failed. Please try again.", e);
		}
	}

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
