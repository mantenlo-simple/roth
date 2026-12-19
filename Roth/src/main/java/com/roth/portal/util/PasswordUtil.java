package com.roth.portal.util;

import java.io.Serializable;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.Map;

import com.roth.base.log.Log;
import com.roth.base.util.Data;
import com.roth.portal.db.PortalUtil;
import com.roth.portal.model.DomainBean;
import com.roth.portal.model.UserExtBean;
import com.roth.realm.RothRealm;
import com.roth.tags.html.Image;

public class PasswordUtil implements Serializable {
	private static final long serialVersionUID = 7452519289622792855L;

	protected static boolean hasMixed(String source) {
		return (source == null) ? false : source.matches(".*[a-z].*") && source.matches(".*[A-Z].*");
	}
	
	protected static boolean hasNumber(String source) {
		return (source == null) ? false : source.matches(".*[0-9].*");
	}
	
	protected static boolean hasSpecial(String source) {
		return (source == null) ? false : source.replaceAll("[0-9a-zA-Z]", "").length() > 0;
	}
	
	public static String validateNewPassword(String newPassword, DomainBean domain) {
		// If the new password is invalid, then return failure status.
		boolean valid = true;
		if ((domain.getPwdMinLength() != null) && (newPassword.length() < domain.getPwdMinLength()))
			valid = false;
		if (domain.getPwdRequireMixed().equals("Y") && !hasMixed(newPassword))
			valid = false;
		if (domain.getPwdRequireNumber().equals("Y") && !hasNumber(newPassword))
			valid = false;
		if (domain.getPwdRequireSpecial().equals("Y") && !hasSpecial(newPassword))
			valid = false;
		String good = Image.getImage("check");
		String bad = Image.getImage("close");
		if (!valid) {
			String message = "The \"New Password\" supplied is invalid.<br/>";
			if (domain.getPwdMinLength() != null)
				message += ((newPassword.length() < domain.getPwdMinLength()) ? bad : good) + 
				           " &nbsp; It must contain at least " + domain.getPwdMinLength() + " characters.<br/>";
			if (domain.getPwdRequireMixed().equals("Y"))
				message += (hasMixed(newPassword) ? good : bad) + 
				           " &nbsp; It must contain both upper and lower case characters.<br/>";
			if (domain.getPwdRequireNumber().equals("Y"))
				message += (hasNumber(newPassword) ? good : bad) + 
				           " &nbsp; It must contain at least one number.<br/>";
			if (domain.getPwdRequireSpecial().equals("Y"))
				message += (hasSpecial(newPassword) ? good : bad) + 
				           " &nbsp; It must contain at least one special character.<br/>";
			return "invalid:" + message;
		}
		return null;
	}
	
	public static boolean equalsDigested(String password, String digestedSource) {
		if (password == null || digestedSource == null)
			return false;
		return digestedSource.equals(RothRealm.digest(password, "SHA")) ||
			   digestedSource.equals(RothRealm.digest(password, "SHA-256")) ||
			   digestedSource.equals(RothRealm.digest(password, "SHA-512")) ||
			   digestedSource.equals(RothRealm.digest(password, "SHA3-512"));
	}
	
	public static boolean containsDigested(String password, Map<String,String> digestedSource) {
		if (password == null || digestedSource == null)
			return false;
		return digestedSource.get(RothRealm.digest(password, "SHA")) != null ||
			   digestedSource.get(RothRealm.digest(password, "SHA-256")) != null ||
			   digestedSource.get(RothRealm.digest(password, "SHA-512")) != null ||
			   digestedSource.get(RothRealm.digest(password, "SHA3-512")) != null;
	}
	
	/**
	 * Change password using old password or validation code.
	 * @param username
	 * @param oldPassword
	 * @param newPassword
	 * @param validationCode
	 * @return
	 */ /* This was rewritten to utilize common code for consistency. */
	public static String changePassword(String username, String oldPassword, String newPassword, String validationCode) {
		// Prepare result in case an error or exception occurs.
		String result = "failure";
		try {
			PortalUtil util = new PortalUtil();
			// Get userId for username entered
			result = "invalid:The username or password is invalid.";
			Long userId = util.getUserId(username);
			if (userId == null)
				return result;
			// Get User and Domain records
			UserExtBean user = util.get(UserExtBean.class, util.applyParameters("user_id = {1}", userId));
			result = "failure";
			DomainBean domain = util.get(DomainBean.class, util.applyParameters("domain_id = {1}", user.getDomainId()));
			if (validationCode == null && oldPassword == null)
				return "failure";
			// Does the validation code match?
			if (validationCode != null && !equalsDigested(validationCode, util.getValidationCode(userId))) 
			    return "unathorized";
			// Does the old password match?
			else if (oldPassword != null && !equalsDigested(oldPassword, user.getPassword()) )
			    return "unathorized";
			// Is the new password in the password history?
			if (containsDigested(newPassword, user.getPasswordHistory()))
				return "invalid:The \"New Password\" has been used before.";
			// Validate new password
			result = validateNewPassword(newPassword, domain);
			if (result != null)
				return result;
			// Set the password, and if applicable, the expiration 
			user.setPassword(RothRealm.digest(newPassword, "SHA3-512"));
			if (domain.getPwdShelfLife() != null)
				user.setExpireDts(LocalDateTime.now().plusDays(domain.getPwdShelfLife()));
			// Save user
			result = "failure";
			util.save(user);
			if (Data.nvl(domain.getPwdRememberCount(), 0) > 0)
				util.updatePasswordHistory(userId, user.getPassword(), domain.getPwdRememberCount());
		}
		catch (SQLException e) {
			Log.logException(e, username);
			return result;
		}
		// Return success status.
		return "success";
	}
}
