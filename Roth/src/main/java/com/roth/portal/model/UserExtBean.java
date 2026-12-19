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
package com.roth.portal.model;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.roth.base.log.Log;
import com.roth.base.util.Data;
import com.roth.jdbc.model.EnhancedBean;
import com.roth.portal.db.PortalUtil;

public class UserExtBean extends UserBean {
	private static final long serialVersionUID = -8317238518850899043L;

	private String domain;
	private String passwordReset;
	private String[] groupNames;
	
	private Map<String,String> passwordHistory;
	
	public String getDomain() { return domain; }
	public void setDomain(String domain) { this.domain = domain; }
	
	public String getPasswordReset() { return passwordReset; }
	public void setPasswordReset(String passwordReset) { this.passwordReset = passwordReset; }

	public String sayHello(String name) { return "Hello, " + name; }

	public Map<String,String> getPasswordHistory() { 
		if (passwordHistory == null)
			try { passwordHistory = new PortalUtil().getPasswordHistory(getUserId()); }
			catch (SQLException e) { Log.logException(e, "%s@%s".formatted(getUsername(), domain)); }
		if (passwordHistory == null)
			passwordHistory = new HashMap<>();
		return passwordHistory; 
	}
	
	public String[] getGroupNames() { return groupNames; }
    public void setGroupNames(String[] groupNames) { this.groupNames = groupNames; }
    public void setGroupNameList(String groupNames) { this.groupNames = (groupNames == null) ? null : groupNames.split(","); }
    
    @Override
	public void merge(EnhancedBean source) {
		if (source instanceof UserBean user) {
			setUsername(user.getUsername());
			setName(user.getName());
			if (user.getPassword() != null)
				setPassword(user.getPassword());
			if (!"Y".equals(getProtect()))
				setProtect(user.getProtect());
			setLocked(user.getLocked());
			setExpireDts(user.getExpireDts());
			setEmailWork(user.getEmailWork());
			setPhoneCell(user.getPhoneCell());
			setPhoneWork(user.getPhoneWork());
			setAlias(user.getAlias());
			setNickname(user.getNickname());
		}
    }
}
