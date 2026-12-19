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

import java.io.File;
import java.io.FileFilter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.apache.tomcat.util.http.fileupload.FileItem;

import com.roth.base.log.Log;
import com.roth.base.util.Data;
import com.roth.jdbc.util.TableUtil;
import com.roth.portal.model.DomainBean;
import com.roth.portal.model.UserProfileBean;
import com.roth.portal.model.UserProperty;
import com.roth.portal.util.PasswordUtil;
import com.roth.realm.RothPrincipal;
import com.roth.servlet.annotation.ActionServletSecurity;
import com.roth.servlet.annotation.Navigation;

import jakarta.servlet.annotation.WebServlet;

@WebServlet(urlPatterns = "/Profile/*")
@ActionServletSecurity(roles = "Authenticated")
@Navigation()
public class Profile extends ActionServlet {
	private static final long serialVersionUID = 1L;

	@Action(forwards = { @Forward(name = SUCCESS, path = "index.jsp") })
	public String begin(ActionConnection conn) {
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "edit.jsp") },
			responses = { @Response(name = FAILURE, httpStatusCode = 500) })
	public String edit(ActionConnection conn) {
		try {
			TableUtil util = new TableUtil("roth");
			Long userId = conn.getUserId();
			String filter = util.applyParameters("user_id = {1}", userId);
			UserProfileBean profile = util.get(UserProfileBean.class, filter);
			putBean(conn.getFullName(), "userFullName", conn);
			putBean(profile, "profile", conn);
			DomainBean domain = util.get(DomainBean.class, util.applyParameters("domain_id = (SELECT domain_id FROM user WHERE user_id = {1})", conn.getUserId()));
			putBean(domain, "domain", conn);
		}
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
			conn.println("Unable to retrieve user profile due to a database error.");
			return FAILURE;
		}
		return SUCCESS;
	}
	
	@Action(responses = { @Response(name = SUCCESS, message = "User profile successfully saved."),
			              @Response(name = FAILURE, httpStatusCode = 500) })
	@Post(beans = { @Bean(name = "profile", scope = "request", beanClass = UserProfileBean.class) })
	public String save(ActionConnection conn) {
		try { 
			UserProfileBean profile = getBean(0, conn);
			if (profile.getUserId() != conn.getUserId()) {
				conn.println("Unable to save user profile due to a PEBKAC error.");
				return FAILURE;
			}
			new TableUtil("roth").update(profile);
			RothPrincipal principal = (RothPrincipal)conn.getRequest().getUserPrincipal();
			if (!Data.eq(profile.getUserImage(), principal.getUserImage()))
				principal.setUserImage(profile.getUserImage());
		}
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
			conn.println("45000".equals(e.getSQLState()) ? e.getMessage() : "Unable to save user profile due to a database error.");
			return FAILURE;
		}
		return SUCCESS;
	}

	@Action(responses = { @Response(name = SUCCESS, message = SUCCESS),
			              @Response(name = "unathorized", httpStatusCode = 401),
			              @Response(name = "notfound", httpStatusCode = 404),
			              @Response(name = "invalid", httpStatusCode = 406),
			              @Response(name = FAILURE, httpStatusCode = 500) })
	public String changePassword(ActionConnection conn) {
		conn.getResponse().setContentType("text/plain");
		// If the user is not logged in, then return not found status.
		if (conn.getRequest().getUserPrincipal() == null)
			return "notfound";
		String username = conn.getUsername(); 
		String oldPassword = conn.getString("oldPassword");
		String newPassword = conn.getString("newPassword");
		if (username.equalsIgnoreCase(newPassword) || username.contains(newPassword) || newPassword.contains(username)) {
			conn.println("Invalid password: You cannot use a password derived from the userid.");
			return "invalid";
		}
		String[] result = PasswordUtil.changePassword(conn.getDomainUsername(), oldPassword, newPassword, null).split(":");
		if (result.length > 1)
			conn.println(result[1]);
		return result[0];
	}
	
    @Action(responses = { @Response(name = SUCCESS, message = "You are still logged in.") })
    public String keepAlive(ActionConnection conn) { return SUCCESS; }
    
    @Action(responses = { @Response(name = SUCCESS) })
    public String getDaysToExpire(ActionConnection conn) {
		RothPrincipal principal = ActionServlet.getThreadPrincipal();
    	Integer dte = principal == null ? null : principal.getDaysToExpire();
    	String result = Data.nvl(Data.integerToStr(dte));
    	conn.getResponse().setContentType("text/plain");
    	conn.print(result);
    	return SUCCESS; 
    }
    
    @Action(forwards = { @Forward(name = SUCCESS, path = "reset.jsp"),
    		             @Forward(name = "getpin", path = "getpin.jsp") },
            responses = { @Response(name = FAILURE, httpStatusCode = 500) })
    public String getResetInfo(ActionConnection conn) {
    	// Password reset is based on a PIN and email.  If the PIN is valid,
    	// then an email with a generated validation number is sent to the
    	// stored email address.  The validation number will expire in 5 minutes.
    	try {
	    	UserProperty p = UserProperty.getUserProperty(conn.getUserId(), "_reset_pin");
	    	String compare = null;
	    	String pin = Data.envl(conn.getString("pin"));
	    	boolean redo = Data.nvl(conn.getString("redo")).equals("Y");
	    	if ((pin == null) && (p.getPropertyValue() != null) && !redo)
	    		return "getpin";
	    	else if (redo || ((pin == null) && (p.getPropertyValue() == null)))
	    		return SUCCESS;
	    	compare = Data.decrypt(p.getPropertyValue(), Long.valueOf(pin));
	    	if (!compare.equals(pin)) {
	    		// If the decryption succeeded, but the decrypted value is invalid...
	    		conn.println("The entered PIN does not match.");
	    		return FAILURE;
	    	}
	    	UserProperty e = UserProperty.getUserProperty(conn.getUserId(), "_reset_email");
	    	String email = Data.decrypt(e.getPropertyValue(), Long.valueOf(pin));
	    	
	    	putBean(pin, "pin", "request", conn);
	    	putBean(email, "email", "request", conn);
    	}
    	catch (NumberFormatException e) {
    		// Decryption may fail when the seed is bad. 
    		return returnLogException(e, conn, FAILURE, "The entered PIN does not match.");
    	}
    	catch (SQLException e) {
    		return returnLogException(e, conn, FAILURE, "Unable to get stored reset information.");
    	}
    	catch (Exception e) {
    		return returnLogException(e, conn, FAILURE, "An unexpected error occurred.");
    	}
    	
    	return SUCCESS;
    }
    
    @Action(forwards = { @Forward(name = SUCCESS, action = "getResetInfo") },
            responses = { @Response(name = FAILURE, httpStatusCode = 500) })
    public String saveResetInfo(ActionConnection conn) {
    	String pin = Data.nvl(conn.getString("pin"), conn.getString("storedPin"));
    	String email = conn.getString("email");
    	try {
    		UserProperty p = UserProperty.getUserProperty(conn.getUserId(), "_reset_pin");
	    	p.setPropertyValue(Data.encrypt(pin, Long.valueOf(pin)));
	    	UserProperty.setUserProperty(p);
	    	
	    	UserProperty e = UserProperty.getUserProperty(conn.getUserId(), "_reset_email");
	    	e.setPropertyValue(Data.encrypt(email, Long.valueOf(pin)));
	    	UserProperty.setUserProperty(e);
    	}
    	catch (Exception e) {
    		return returnLogException(e, conn, FAILURE, "ERROR: Unable to save reset information.");
    	}
    	
    	return SUCCESS;
    }
    
    private String getManifestPath(Long userId) {
		String rothData = (String)Data.getWebEnv("rothData");
		if (rothData == null) {
			Log.logException(new IllegalStateException("Unable to get avatar manifest path for user %d -- The 'rothData' environment variable hasn't been set.".formatted(userId)), null);
			return null;
		}
		String path = "%suserData/%d".formatted(Data.enforceEnd(rothData, "/"), userId);
		try {
			Files.createDirectories(Paths.get(path));
		} catch (IOException e) {
			Log.logException(e, null);
		}
		return path;
    }
    private String getAvatarManifest(Long userId, String path) {
   		return Data.nvl(Data.readTextFileQuiet("%s/manifest.txt".formatted(path)));
   }
    
    private void saveAvatarManifest(Long userId, String path, String manifest) {
		try {
    		Data.writeTextFile("%s/manifest.txt".formatted(path), manifest);
		} catch (IOException e) {
			Log.logException(e, "Unable to save avatar manifest for user %d".formatted(userId));
		}
    }
    
    private List<String> getAvatars(ActionConnection conn) {
    	String path = getManifestPath(conn.getUserId());
    	String manifest = getAvatarManifest(conn.getUserId(), path);
    	List<String> avatars = Arrays.stream(manifest.split("\n")).filter(line -> line.contains("=")).map(line -> "/Profile/getUploadedAvatar?uuid=%s".formatted(line.split("=")[0])).collect(Collectors.toList());
    	path = conn.getRequest().getServletContext().getRealPath("/images/avatars");
    	File directory = new File(path);
    	FileFilter filter = (file) -> file.getName().toLowerCase().endsWith(".webp");
    	avatars.addAll(Arrays.stream(directory.listFiles(filter)).map(file -> "/images/avatars/%s".formatted(file.getName())).collect(Collectors.toList()));
    	return avatars;
    }
    
    @Action(forwards = { @Forward(name = SUCCESS, path = "avatar.jsp") })
	public String changeAvatar(ActionConnection conn) {
    	putBean(getAvatars(conn), "avatars", conn);
		return SUCCESS;
	}
    
    @Action(responses = { @Response(name = SUCCESS) })
    public String getAvatarList(ActionConnection conn) {
    	conn.printJson(getAvatars(conn));
    	return SUCCESS;
    }
    
    @Action(responses = { @Response(name = SUCCESS) })
    public String upload(ActionConnection conn) {
    	List<FileItem> files = conn.getFiles(128 * KILOBYTE);
    	if (files != null) {
    		try {
        		String path = getManifestPath(conn.getUserId());
        		String manifest = getAvatarManifest(conn.getUserId(), path);
	    		for (FileItem file : files) {
	    			if (!"avatar".equals(file.getFieldName()))
	    				continue;
	    			String uuid = UUID.randomUUID().toString();
	    			File f = new File("%s/%s".formatted(path, uuid));
	    			file.write(f);
	    			manifest += "%s=%s\n".formatted(uuid, file.getName());
	    		}
	    		saveAvatarManifest(conn.getUserId(), path, manifest);
	    		conn.println("Avatar successfully uploaded.");
    		}
    		catch (Exception e) {
    			Log.logException(e, conn.getDomainUsername());
    			conn.println("Unable to upload avatar due to an unexpected error.");
    		}
    	}
    	return SUCCESS;
    }
    
    @Action(responses = { @Response(name = SUCCESS) })
    public String getUploadedAvatar(ActionConnection conn) {
		String uuid = conn.getString("uuid");
		String path = getManifestPath(conn.getUserId());
		File f = new File("%s/%s".formatted(path, uuid));
		if (f.exists()) {
			conn.getResponse().setContentType("image/png");
			try {
				Files.copy(f.toPath(), conn.getResponse().getOutputStream());
			}
			catch (Exception e) {
				Log.logException(e, conn.getDomainUsername());
			}
		}
		return SUCCESS;
	}
    
    @Action(forwards = { @Forward(name = SUCCESS, action = "getAvatarList") })
    public String deleteUploadedAvatar(ActionConnection conn) {
		String uuid = conn.getString("uuid");
		String path = getManifestPath(conn.getUserId());
		String filename = "%s/%s".formatted(path, uuid);
		File f = new File(filename);
		String manifest = "";
		if (f.exists()) {
			f.delete();
			try {
	    		manifest = getAvatarManifest(conn.getUserId(), path);
	    		List<String> avatars = new ArrayList<>();
	    		avatars.addAll(List.of(Data.splitLF(manifest)));
	    		avatars.removeIf(s -> s.startsWith(uuid));
	    		manifest = Data.join(avatars.toArray(new String[] {}), "\n");
			}
			catch (Exception e) {
				Log.logException(e, null);
			}
    		
    			try {
    				String manifestPath = "%smanifest.txt".formatted(Data.enforceEnd(path, "/"));
    				Files.deleteIfExists(Path.of(manifestPath));
    				if (!manifest.isBlank())
    					Data.writeTextFile(manifestPath, manifest);
    			}
    			catch (IOException e) {
    				Log.logException(e, null);
    			}
		}
		else
			throw new IllegalArgumentException("File not found.");
    	return SUCCESS;
    }
 }
