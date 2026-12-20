package com.demo.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.demo.exceptions.InvalidCredentialsException;
import com.demo.exceptions.MedicineException;
import com.demo.model.User;
import com.demo.service.AuthService;
import com.demo.util.RoleUtil;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

	private AuthService service;

	@Override
	public void init() {
		service = new AuthService();
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		try {
			User user = service.login(request.getParameter("email"), request.getParameter("password"));

			// prevent session fixation
			HttpSession old = request.getSession(false);
			if (old != null) {
				old.invalidate();
			}
			HttpSession session = request.getSession(true);
			session.setAttribute("userId", user.getId());
			session.setAttribute("fullname", user.getFullname());
			// the role is decided by the email address, not by what is stored in the database
			session.setAttribute("role", RoleUtil.roleFor(user.getEmail()));
			session.setMaxInactiveInterval(20 * 60);

			// two separate dashboards: admin@pharmacy.demo -> admin, every other email -> user
			response.sendRedirect(request.getContextPath() + RoleUtil.dashboardFor(user.getEmail()));

		} catch (InvalidCredentialsException e) {
			request.setAttribute("error", e.getMessage());
			request.setAttribute("email", request.getParameter("email"));
			request.getRequestDispatcher("/login.jsp").forward(request, response);

		} catch (MedicineException e) {
			getServletContext().log("Login error", e);
			request.setAttribute("error", "Unable to login. Please try again.");
			request.getRequestDispatcher("/login.jsp").forward(request, response);
		}
	}
}
