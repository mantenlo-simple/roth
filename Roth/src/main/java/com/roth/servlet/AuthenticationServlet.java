/*
Copyright 2010 James M. Payne

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
 */
package com.roth.servlet;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import com.roth.base.log.Log;
import com.roth.base.util.Data;
import com.roth.portal.db.PortalUtil;
import com.roth.portal.model.DomainBean;
import com.roth.portal.model.UserBean;
import com.roth.portal.util.AuthenticationUtil;
import com.roth.portal.util.PasswordUtil;
import com.roth.realm.RothRealm;
import com.roth.realm.util.RothRealmUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;

@WebServlet( urlPatterns = "/AuthenticationServlet/*" )
public class AuthenticationServlet extends ActionServlet {
	private static final long serialVersionUID = 1L;

	@Action(responses = { @Response(name = "404", httpStatusCode = 404) })
	public String begin(ActionConnection conn) {
		String id = getCookie(conn, "JSESSIONIDSSO", null) +
		            conn.getRequest().getHeader("User-Agent") +
		            conn.getRequest().getRemoteAddr();
		System.out.println(id);
		String crypt = mergeCrypt("jpayne", "password");
		System.out.println("[" + crypt + "]");
		System.out.println("[" + splitDecrypt(crypt) + "]");
		
		String c = Data.encrypt("Hello", 5);
		System.out.println("[encrypt]" + c);
		System.out.println("[decrypt]" + Data.decrypt(c, 5));
		return "404";
	}
	
	private String mergeCrypt(String username, String password) {
		String result = Data.toHexString(username.length(), 2) + username + password;
		return Data.encrypt(result, 42);
	}
	
	private String splitDecrypt(String crypt) {
		crypt = Data.decrypt(crypt, 42);
		int length = Integer.parseInt(crypt.substring(0, 2), 16);
		String username = crypt.substring(2, 2 + length);
		String password = crypt.substring(2 + length);
		return username + "|" + password;
	}
	
	/**
	 * Used to login through AJAX.
	 * Expected POST parameters: j_username, j_password
	 * @param conn
	 * @return
	 */
	@Action(responses = { @Response(name = SUCCESS, message = SUCCESS),
                          @Response(name = FAILURE, httpStatusCode = 401) })
	public String login(ActionConnection conn) {
		//String ssoid = getCookie(conn, "JSESSIONIDSSO", null);
		String username = conn.getRequest().getParameter("j_username");
		String password = conn.getRequest().getParameter("j_password");
		try { conn.getRequest().login(username, password); }
		catch (ServletException e) { return FAILURE; }
		return SUCCESS;
	}
	
	/**
	 * Used to logout through AJAX.
	 * No POST parameters expected.
	 * @param conn
	 * @return
	 */
	@Action(responses = { @Response(name = SUCCESS, message = SUCCESS),
                          @Response(name = FAILURE, httpStatusCode = 500) })
	public String logout(ActionConnection conn) {
		try { conn.getRequest().logout(); }
		catch (ServletException e) { return FAILURE; }
		return SUCCESS;
	}
	
	@Action(responses = { @Response(name = SUCCESS, message = SUCCESS),
				          @Response(name = "unathorized", httpStatusCode = 401),
				          @Response(name = "notfound", httpStatusCode = 404),
				          @Response(name = "invalid", httpStatusCode = 406),
				          @Response(name = FAILURE, httpStatusCode = 500) })
	public String changeExpiredPassword(ActionConnection conn) {
		String username = conn.getString("username"); 
		String oldPassword = conn.getString("oldPassword");
		String newPassword = conn.getString("newPassword");
		String[] result = PasswordUtil.changePassword(username, oldPassword, newPassword, null).split(":");
		if (result.length > 1)
			conn.println(result[1]);
		return result[0];
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "changeforgottenpassword.jsp") },
			responses = { @Response(name = FAILURE, httpStatusCode = 500, message = "The username or PIN is invalid.") })
	public String getValidationCode(ActionConnection conn) {
		// As this point userid is actually domainUsername. 
		String domainUsername = conn.getString("username");
		String pin = conn.getString("pin");
		Long userId = null;
		
		try {
			userId = new PortalUtil().getUserId(domainUsername);
		}
		catch (SQLException e) {
			Log.logException(e, null);
		}
		
		if (userId == null || AuthenticationUtil.validatePin(userId, pin) != AuthenticationUtil.PIN_VALID)
			return FAILURE;
		
		AuthenticationUtil.sendValidationCode(userId, pin);
		putBean("forgotten", "true", "request", conn);
		return SUCCESS;
	}
	
	@Action(responses = { @Response(name = SUCCESS, message = SUCCESS),
				          @Response(name = "unathorized", httpStatusCode = 401),
				          @Response(name = "notfound", httpStatusCode = 404),
				          @Response(name = "invalid", httpStatusCode = 406),
				          @Response(name = FAILURE, httpStatusCode = 500) })
	public String changeForgottenPassword(ActionConnection conn) {
		String username = conn.getString("username");
		String validationCode = conn.getString("validationCode");
		String newPassword = conn.getString("newPassword");
		String[] result = PasswordUtil.changePassword(username, null, newPassword, validationCode).split(":");
		if (result.length > 1)
			conn.println(result[1]);
		return result[0];
	}
	
	@Action(responses = { @Response(name = SUCCESS) })
	public String getDaysToExpire(ActionConnection conn) {
		Integer dte = null;
		String userid = conn.getString("userid");
		String password = conn.getString("password");
		try {
			RothRealmUtil util = new RothRealmUtil();
			Long userId = util.getUserId(userid);
			UserBean user = util.get(UserBean.class, util.applyParameters("user_id = {1}", userId));
			DomainBean domain = util.get(DomainBean.class, util.applyParameters("domain_id = {1}", user.getDomainId()));
			// If the password is authorized from a secondary source, then the expiration date is unknown.
			if (domain.getPwdSource() != null) {
				conn.print("");
				return SUCCESS;
			}
			dte = user.getExpireDts() == null ? null 
				: Integer.valueOf((int)ChronoUnit.DAYS.between(LocalDateTime.now(), user.getExpireDts()));
			String stored = dte == null || dte + domain.getPwdMaxExpiredAge() > 0 ? user.getPassword() : null;
			if (!RothRealm.compareCredentials(stored, password)) {
				conn.print(new PortalUtil().canReset(userid) ? "canReset" : "");
				return SUCCESS;
			}
			String result = Data.nvl(Data.integerToStr(dte));
	    	conn.print(result);
		}
		catch (Exception e) { Log.logException(e, userid); }
    	return SUCCESS; 
    }
}
