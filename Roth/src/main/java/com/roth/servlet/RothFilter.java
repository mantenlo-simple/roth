package com.roth.servlet;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class RothFilter extends HttpFilter {
	private static final long serialVersionUID = 7981881782774838526L;

	@Override
	public void doFilter(final ServletRequest request, final ServletResponse response, final FilterChain chain) throws IOException, ServletException {
		final HttpServletRequest httpRequest = (HttpServletRequest) request;
		final String requestUri = httpRequest.getRequestURI();
		final HttpServletResponse httpResponse = (HttpServletResponse) response;
		if (requestUri.endsWith("roth-req-intercept.js"))
			httpResponse.addHeader("Service-Worker-Allowed", "/");
		chain.doFilter(request, response);
	}
}
