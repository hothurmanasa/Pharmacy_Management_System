package com.demo.controller;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

import com.demo.exceptions.DuplicateMedicineException;
import com.demo.exceptions.MedicineException;
import com.demo.exceptions.MedicineNotFoundException;
import com.demo.model.Medicine;
import com.demo.service.MedicineService;
import com.demo.service.MedicineServiceImpl;

/**
 * Front controller for all medicine operations.
 *   GET  /medicines/dashboard  /list  /new  /edit?id=
 *   POST /medicines/create  /update  /delete
 * Login is enforced by AuthenticationFilter.
 */
@WebServlet("/medicines/*")
public class MedicineServlet extends HttpServlet {

	private MedicineService service;

	@Override
	public void init() {
		service = new MedicineServiceImpl();
	}

	// the role was stored in the session by LoginServlet
	private boolean isAdmin(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		return session != null && "ADMIN".equals(session.getAttribute("role"));
	}

	// users may only view; add / edit / delete belong to the admin
	private void forbidden(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.setStatus(HttpServletResponse.SC_FORBIDDEN);
		request.setAttribute("error", "Access denied. Only the admin can add, edit or delete medicines.");
		request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
	}

	private void showError(HttpServletRequest request, HttpServletResponse response, String message)
			throws ServletException, IOException {
		request.setAttribute("error", message);
		request.getRequestDispatcher("/WEB-INF/views/error.jsp").forward(request, response);
	}

	// re-open the form with the error message and what the user typed
	private void showFormError(HttpServletRequest request, HttpServletResponse response, String message,
			Medicine m, boolean editing) throws ServletException, IOException {
		request.setAttribute("error", message);
		request.setAttribute("medicine", m);
		request.setAttribute("editing", editing);
		request.getRequestDispatcher("/WEB-INF/views/medicine-form.jsp").forward(request, response);
	}

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String action = request.getPathInfo();
		if (action == null) {
			action = "/dashboard";
		}

		try {
			switch (action) {

			case "/dashboard":                       // admin dashboard
				if (!isAdmin(request)) {
					response.sendRedirect(request.getContextPath() + "/medicines/user-dashboard");
					break;
				}
				request.setAttribute("stats", service.getDashboardStats());
				request.setAttribute("medicines", service.getAllMedicines());
				request.getRequestDispatcher("/WEB-INF/views/dashboard.jsp").forward(request, response);
				break;

			case "/user-dashboard":                  // read-only user dashboard
				if (isAdmin(request)) {
					response.sendRedirect(request.getContextPath() + "/medicines/dashboard");
					break;
				}
				request.setAttribute("stats", service.getDashboardStats());
				request.setAttribute("medicines", service.getAllMedicines());
				request.getRequestDispatcher("/WEB-INF/views/user-dashboard.jsp").forward(request, response);
				break;

			case "/list":
				request.setAttribute("medicines", service.getAllMedicines());
				request.getRequestDispatcher("/WEB-INF/views/medicine-list.jsp").forward(request, response);
				break;

			case "/new":
				if (!isAdmin(request)) {
					forbidden(request, response);
					break;
				}
				request.setAttribute("editing", false);
				request.getRequestDispatcher("/WEB-INF/views/medicine-form.jsp").forward(request, response);
				break;

			case "/edit":
				if (!isAdmin(request)) {
					forbidden(request, response);
					break;
				}
				int id = Integer.parseInt(request.getParameter("id"));
				request.setAttribute("medicine", service.getMedicineById(id));
				request.setAttribute("editing", true);
				request.getRequestDispatcher("/WEB-INF/views/medicine-form.jsp").forward(request, response);
				break;

			default:
				response.sendError(HttpServletResponse.SC_NOT_FOUND);
			}

		} catch (MedicineNotFoundException e) {
			showError(request, response, e.getMessage());
		} catch (NumberFormatException e) {
			showError(request, response, "Invalid medicine ID.");
		} catch (MedicineException e) {
			getServletContext().log("Medicine GET error", e);
			showError(request, response, "Unable to process your request.");
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");
		String action = request.getPathInfo();
		if (action == null) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		// every POST here changes data: admin only
		if (!isAdmin(request)) {
			forbidden(request, response);
			return;
		}

		Medicine m = null;
		boolean editing = "/update".equals(action);

		try {
			switch (action) {

			case "/create":
				m = new Medicine();
				readForm(request, m);
				service.addMedicine(m);
				response.sendRedirect(request.getContextPath() + "/medicines/list");
				break;

			case "/update":
				m = new Medicine();
				m.setId(Integer.parseInt(request.getParameter("id")));
				readForm(request, m);
				service.updateMedicine(m);
				response.sendRedirect(request.getContextPath() + "/medicines/list");
				break;

			case "/delete":
				service.deleteMedicine(Integer.parseInt(request.getParameter("id")));
				response.sendRedirect(request.getContextPath() + "/medicines/list");
				break;

			default:
				response.sendError(HttpServletResponse.SC_NOT_FOUND);
			}

		} catch (DuplicateMedicineException e) {
			showFormError(request, response, e.getMessage(), m, editing);
		} catch (MedicineNotFoundException e) {
			showError(request, response, e.getMessage());
		} catch (NumberFormatException | DateTimeParseException e) {
			if (m != null) {
				showFormError(request, response, "Please enter valid values for price, stock and expiry date.", m, editing);
			} else {
				showError(request, response, "Invalid medicine ID.");
			}
		} catch (MedicineException e) {
			// validation messages are user-friendly, show them on the form
			if (m != null) {
				showFormError(request, response, e.getMessage(), m, editing);
			} else {
				getServletContext().log("Medicine POST error", e);
				showError(request, response, "Operation failed. Please try again.");
			}
		}
	}

	// build a Medicine from the submitted form (may throw NumberFormat/DateTimeParse)
	private void readForm(HttpServletRequest request, Medicine m) {
		m.setName(trim(request.getParameter("name")));
		m.setManufacturer(trim(request.getParameter("manufacturer")));
		m.setPrice(new BigDecimal(request.getParameter("price").trim()));
		m.setStockQuantity(Integer.parseInt(request.getParameter("stockQuantity").trim()));
		m.setExpiryDate(LocalDate.parse(request.getParameter("expiryDate").trim()));
	}

	private String trim(String s) {
		return s == null ? null : s.trim();
	}
}
