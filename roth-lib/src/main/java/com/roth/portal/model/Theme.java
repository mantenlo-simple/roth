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
import com.roth.base.util.Data;
import com.roth.portal.util.Portal;

public class Theme implements Serializable {
	private static final long serialVersionUID = 4187802184618263062L;

	private BigDecimal themeId;
	private String themeName;
	private String customCssUri;
	private String customJsUri;
	private String copyrightName;
	private String customHeaderHtml;
	private String customFooterHtml;
	private BigDecimal mobileThemeId;
	private String passwordUri;
	private String homeUri;
	private String homeUriViewType;
    private String logoutUri;
	
	public BigDecimal getThemeId() { return themeId; }
	public void setThemeId(BigDecimal themeId) { this.themeId = themeId; }
	
	public String getThemeName() { return themeName; }
	public void setThemeName(String themeName) { this.themeName = themeName; }
	
	public String getCustomCssUri() { return customCssUri; }
	public void setCustomCssUri(String customCssUri) { this.customCssUri = customCssUri; }
	
	public String getCustomJsUri() { return customJsUri; }
	public void setCustomJsUri(String customJsUri) { this.customJsUri = customJsUri; }
	
	public String getCopyrightName() { return copyrightName; }
	public void setCopyrightName(String copyrightName) { this.copyrightName = copyrightName; }
	
	public String getCustomHeaderHtml() { return customHeaderHtml; }
	public void setCustomHeaderHtml(String customHeaderHtml) { this.customHeaderHtml = customHeaderHtml; }
	
	public String getCustomFooterHtml() { return customFooterHtml; }
	public void setCustomFooterHtml(String customFooterHtml) { this.customFooterHtml = customFooterHtml; }
	
	public BigDecimal getMobileThemeId() { return mobileThemeId; }
	public void setMobileThemeId(BigDecimal mobileThemeId) { this.mobileThemeId = mobileThemeId; }
	
	public String getPasswordUri() { return passwordUri; }
	public void setPasswordUri(String passwordUri) { this.passwordUri = passwordUri; }
	
	public String getHomeUri() { return homeUri; }
	public void setHomeUri(String homeUri) { this.homeUri = homeUri; }
	
	public String getHomeUriViewType() { return homeUriViewType; }
	public void setHomeUriViewType(String homeUriViewType) { this.homeUriViewType = homeUriViewType; }
	
	public String getLogoutUri() { return logoutUri; }
	public void setLogoutUri(String logoutUri) { this.logoutUri = logoutUri; }
	
	private Link[] links;
	private boolean linksLoaded;
	
	public Link[] getLinks() {
		if (!linksLoaded) {
			try {
				Portal p = new Portal();
				links = p.getLinks(themeId); 
			}
			catch (SQLException e) { Log.logException(e, null); }
			linksLoaded = true;
		}
		
		return links; 
	}
	
	public void parseStaticTheme(String staticTheme) {
		String[] c = staticTheme.replaceAll("\r\n", "\n").split("\\{BREAK\\}");
		String[] details = c[0].trim().split("\n");
		for (String det : details) {
			String[] ds = det.split("=");
			if (ds[0].equals("customCssUri")) {
				customCssUri = ds.length > 1 ? ds[1] : null;
				if (customCssUri != null)
					customCssUri = customCssUri.replaceAll("\\|", "\n");
			}
			else if (ds[0].equals("customJsUri")) {
				customJsUri = ds.length > 1 ? ds[1] : null;
				if (customJsUri != null)
					customJsUri = customJsUri.replaceAll("\\|", "\n");
			}
			else if (ds[0].equals("homeUri"))
				homeUri = ds.length > 1 ? ds[1] : null;
			else if (ds[0].equals("homeUriViewType"))
				homeUriViewType = ds.length > 1 ? ds[1] : null;
		}
		
		copyrightName = c[1].trim();
		
		if (c[2] != null && !Data.isEmpty(c[2].trim())) {
			String customHtml = c[2].trim();
			int p = customHtml.indexOf("<portletcontent/>");
	    	if (p < 0) {
	    		customHeaderHtml = customHtml;
	    		customFooterHtml = null;
	    	}
	    	else {
	    		customHeaderHtml = customHtml.substring(0, p);
	    		customFooterHtml = customHtml.substring(p + 17);
	    	}
		}
		
		if (c[3] != null && !Data.isEmpty(c[3].trim())) {
			String[] slinks = c[3].trim().split("\n");
			links = new Link[slinks.length];
			for (int i = 0; i < links.length; i++) {
				String[] l = slinks[i].split("=");
				String[] ld = l[1].split("\\|");
				links[i] = new Link();
				links[i].setTitle(l[0]);
				links[i].setLinkUri(ld[0]);
				links[i].setTarget("blank");
			}
		}
		linksLoaded = true;
	}
}
