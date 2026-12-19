package com.roth.servlet;

import java.io.IOException;
// Use javax.servlet.* instead of jakarta.servlet.* if running Tomcat 9 or older
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;

@WebFilter("/js/sw.js")
public class ServiceWorkerFilter implements Filter {
	@Override
	public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
		if (response instanceof HttpServletResponse httpResponse)
			httpResponse.setHeader("Service-Worker-Allowed", "/");
		chain.doFilter(request, response);
	}
}