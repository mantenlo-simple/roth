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
package com.roth.realm;

import java.util.List;

import org.apache.catalina.realm.GenericPrincipal;

import com.roth.portal.model.DomainBean;
import com.roth.portal.model.UserBean;

public class RothPrincipal extends GenericPrincipal {
	private static final long serialVersionUID = 6662716220097062016L;
	
	private Integer daysToExpire;
	private Long userId;
	private Long domainId;
	private String username;
	private String userImage;
	private String domainName;
	private String fullName;
	private String nickname;
	private String sslId;
	
	 // Should have userId (i.e., PK), domainId, username (e.g., 'admin'), userid (e.g., 'admin@default'), name 
	
	public RothPrincipal(String name, List<String> roles, UserBean user, DomainBean domain) {
		super(name, roles);
		this.userId = user.getUserId();
		this.username = user.getUsername();
		this.userImage = user.getUserImage();
		this.domainId = domain.getDomainId();
		this.domainName = domain.getDomainName();
		this.fullName = user.getName();
		this.nickname = user.getNickname();
	}
	
	public Integer getDaysToExpire() { return daysToExpire; }
	public void setDaysToExpire(Integer daysToExpire) { this.daysToExpire = daysToExpire; }
	
	public String getDomainUsername() { return getUserPrincipal().getName(); } 
	public Long getUserId() { return userId; }
	public String getUsername() { return username; }
	public String getUserImage() { return userImage; }
	public Long getDomainId() { return domainId; }
	public String getDomainName() { return domainName; }
	public String getFullName() { return fullName; }
	public String getNickname() { return nickname; }
	
	public void setUserImage(String userImage) { this.userImage = userImage; }
	
	/**
	 * Gets the first name from the fullName field, if applicable, compensating for last-name-first comma notation.<br/>
	 * Examples:<br/>
	 * John Doe -> John
	 * Doe, John -> John
	 * @return
	 */
	public String getFirstName() {
		if (nickname != null)
			return nickname;
		if (fullName == null)
			return null;
		int pos = fullName.indexOf(',');
		String name = pos < 0 ? fullName.trim() : fullName.substring(pos + 1).trim();
		return name.split(" ")[0];		
	}
	
	public String getSslId() { return sslId; }
	public void setSslId(String sslId) { this.sslId = sslId; }
}
