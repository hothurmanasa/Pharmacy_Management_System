package com.demo.filter;


import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

// protects every /medicines/* URL: only logged-in users get through
@WebFilter("/medicines/*")
public class AuthenticationFilter implements Filter {

	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
			throws IOException, ServletException {

		HttpServletRequest req = (HttpServletRequest) request;
		HttpServletResponse res = (HttpServletResponse) response;

		HttpSession session = req.getSession(false);

		if (session == null || session.getAttribute("userId") == null) {
			res.sendRedirect(req.getContextPath() + "/login.jsp");
			return;
		}

		// do not cache protected pages (back button after logout)
		res.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
		chain.doFilter(request, response);
	}
}
