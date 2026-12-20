package com.demo.controller;

import java.io.IOException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.demo.exceptions.MedicineException;
import com.demo.service.AuthService;

@WebServlet("/register")
public class RegisterServlet extends HttpServlet {

	private AuthService service;

	@Override
	public void init() {
		service = new AuthService();
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.getRequestDispatcher("/register.jsp").forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		String fullname = request.getParameter("fullname");
		String email = request.getParameter("email");

		try {
			service.register(fullname, email, request.getParameter("password"),
					request.getParameter("confirmPassword"));

			response.sendRedirect(request.getContextPath() + "/login.jsp?registered=1");

		} catch (MedicineException e) {
			// validation / duplicate email messages are user-friendly
			request.setAttribute("error", e.getMessage());
			request.setAttribute("fullname", fullname);
			request.setAttribute("email", email);
			request.getRequestDispatcher("/register.jsp").forward(request, response);
		}
	}
}
