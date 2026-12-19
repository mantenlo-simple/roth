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

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.SQLException;

import com.roth.base.log.Log;
import com.roth.portal.util.Portal;

public class Desktop implements Serializable {
	private static final long serialVersionUID = 6795377816801883796L;

	private BigDecimal desktopId;
	private String desktopName;
	private String desktopTitle;
	private BigDecimal bookId;
	private MenuItem book;
	//private Link[] _links;
	//private String _passwordUri;
	//private String _homeUri;
	//private String _logoutUri;
	private BigDecimal themeId;
	private Theme theme;	
	
	private boolean bookLoaded;
	//private boolean _linksLoaded;
	private boolean themeLoaded;
	
	private String hostname;
	public void setHostname(String hostname) { this.hostname = hostname; }
	
	private boolean mobile = false;
	public void setMobile(boolean mobile) { this.mobile = mobile; }
	public boolean getMobile() { return mobile; }
	
	public BigDecimal getDesktopId() { return desktopId; }
	public void setDesktopId(BigDecimal desktopId) { this.desktopId = desktopId; }
	
	public String getDesktopName() { return desktopName; }
	public void setDesktopName(String desktopName) { this.desktopName = desktopName; }
	
	public String getDesktopTitle() { return desktopTitle; }
	public void setDesktopTitle(String desktopTitle) { this.desktopTitle = desktopTitle; }
	
	public BigDecimal getBookId() { return bookId; }
	public void setBookId(BigDecimal bookId) { this.bookId = bookId; }
	
	public MenuItem getBook() {
		if (bookId == null) 
			return null;
		
		if (!bookLoaded) {
			try {
				Portal p = new Portal();
				book = p.getBook(bookId); 
			}
			catch (SQLException e) { Log.logException(e, null); }
			bookLoaded = true;
		}
		
		return book; 
	}
	
	//public Link[] getLinks() {
	//	if (!_linksLoaded) {
	//		Portal p = new Portal();
	//		try { _links = p.getLinks(_desktopId); }
	//		catch (SQLException e) { Logger.logException(this.getClass().getCanonicalName() + ".getLinks", e); }
	//		_linksLoaded = true;
	//	}
	//	
	//	return _links; 
	//}
	
	//public String getPasswordUri() {  return (_passwordUri != null) ? _passwordUri : getTheme().getPasswordUri(); }
	//public void setPasswordUri(String passwordUri) { _passwordUri = passwordUri; }
	
	//public String getHomeUri() {  return (_homeUri != null) ? _homeUri : getTheme().getHomeUri(); }
	//public void setHomeUri(String homeUri) { _homeUri = homeUri; }
	
	//public String getLogoutUri() { return (_logoutUri != null) ? _logoutUri : getTheme().getLogoutUri(); }
	//public void setLogoutUri(String logoutUri) { _logoutUri = logoutUri; }
	
	public BigDecimal getThemeId() { return themeId; }
	public void setThemeId(BigDecimal themeId) { this.themeId = themeId; themeLoaded = false; }
	
	public Theme getTheme() {
		if (!themeLoaded) {
			try {
				Portal p = new Portal();
				if (themeId != null) 
					theme = p.getTheme(themeId, hostname, mobile); 
			}
			catch (SQLException e) { Log.logException(e, null); }
			if (theme == null) theme = new Theme();
			themeLoaded = true;
		}
		
		return theme;
	}
}
