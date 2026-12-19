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
import java.util.List;

import com.roth.base.annotation.Ignore;
import com.roth.base.util.Data;
import com.roth.export.annotation.JsonCollection;
import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.model.AuditBean;
import com.roth.jdbc.model.EnhancedBean;

@JdbcTable(name = "theme",
		   primaryKeyColumns = {"theme_id"})
public class ThemeBean extends AuditBean implements Serializable, EnhancedBean {
	private static final long serialVersionUID = 1L;

	private Long themeId;
	private String themeName;
	private String customCssUri;
	private String customJsUri;
	private String customHeaderHtml;
	private String customFooterHtml;
	private String copyrightName;
	private Long mobileThemeId;
	private String passwordUri;
	private String homeUri;
	private String homeUriViewType;
	private String logoutUri;
	
	List<ThemeLinkBean> links;
	List<ThemeOverrideBean> overrides;

	public Long getThemeId() { return themeId; }
	public void setThemeId(Long themeId) { this.themeId = themeId; }

	public String getThemeName() { return themeName; }
	public void setThemeName(String themeName) { this.themeName = themeName; }

	public String getCustomCssUri() { return customCssUri; }
	public void setCustomCssUri(String customCssUri) { this.customCssUri = customCssUri; }
	
	public String getCustomJsUri() { return customJsUri; }
	public void setCustomJsUri(String customJsUri) { this.customJsUri = customJsUri; }

	public String getCustomHeaderHtml() { return customHeaderHtml; }
	public void setCustomHeaderHtml(String customHeaderHtml) { this.customHeaderHtml = customHeaderHtml; }

	public String getCustomFooterHtml() { return customFooterHtml; }
	public void setCustomFooterHtml(String customFooterHtml) { this.customFooterHtml = customFooterHtml; }

	@Ignore
	public String getCustomHtml() {
		if ((customHeaderHtml == null) && (customFooterHtml == null))
			return null;
		return Data.nvl(customHeaderHtml) + "<portletcontent/>" + Data.nvl(customFooterHtml); 
	}
	public void setCustomHtml(String customHtml) {
		if (customHtml == null) {
			customHeaderHtml = null;
			customFooterHtml = null;
			return;
		}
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
	
	public String getCopyrightName() { return copyrightName; }
	public void setCopyrightName(String copyrightName) { this.copyrightName = copyrightName; }
	
	public Long getMobileThemeId() { return mobileThemeId; }
	public void setMobileThemeId(Long mobileThemeId) { this.mobileThemeId = mobileThemeId; }
	
	public String getPasswordUri() { return passwordUri; }
	public void setPasswordUri(String passwordUri) { this.passwordUri = passwordUri; }
	
	public String getHomeUri() { return homeUri; }
	public void setHomeUri(String homeUri) { this.homeUri = homeUri; }
	
	public String getHomeUriViewType() { return homeUriViewType; }
	public void setHomeUriViewType(String homeUriViewType) { this.homeUriViewType = homeUriViewType; }
	
	public String getLogoutUri() { return logoutUri; }
	public void setLogoutUri(String logoutUri) { this.logoutUri = logoutUri; }
	
   	public List<ThemeLinkBean> getLinks() { return links; }
   	@JsonCollection(elementClass = ThemeLinkBean.class)
	public void setLinks(List<ThemeLinkBean> links) { this.links = links; }
	
	public List<ThemeOverrideBean> getOverrides() { return overrides; }
	@JsonCollection(elementClass = ThemeOverrideBean.class)
	public void setOverrides(List<ThemeOverrideBean> overrides) { this.overrides = overrides; }
	
	@Override
	public boolean isNew() { 
		boolean result = themeId == null; 
		setAudit(result);
		return result;
	}
	
	@Override
	public boolean equals(Object other) {
		if (other != null && other instanceof ThemeBean otherTheme)
			return Data.eq(themeId, otherTheme.themeId) &&
				   Data.eq(themeName, otherTheme.themeName) &&
				   Data.eq(customCssUri, otherTheme.customCssUri) &&
				   Data.eq(customJsUri, otherTheme.customJsUri) &&
				   Data.eq(customHeaderHtml, otherTheme.customHeaderHtml) &&
				   Data.eq(customFooterHtml, otherTheme.customFooterHtml) &&
				   Data.eq(copyrightName, otherTheme.copyrightName) &&
				   Data.eq(mobileThemeId, otherTheme.mobileThemeId) &&
				   Data.eq(passwordUri, otherTheme.passwordUri) &&
				   Data.eq(homeUri, otherTheme.homeUri) &&
				   Data.eq(homeUriViewType, otherTheme.homeUriViewType) &&
				   Data.eq(logoutUri, otherTheme.logoutUri) &&
				   Data.eq(getCreatedBy(), otherTheme.getCreatedBy()) &&
				   Data.eq(getCreatedDts(), otherTheme.getCreatedDts()) &&
				   Data.eq(getUpdatedBy(), otherTheme.getUpdatedBy()) &&
				   Data.eq(getUpdatedDts(), otherTheme.getUpdatedDts());
		else
			return false;
	}
	
	@Override
	public int hashCode() {
		return Data.complexHashCode(themeId, themeName, customCssUri, customJsUri, customHeaderHtml, customFooterHtml, copyrightName, 
									mobileThemeId, passwordUri, homeUri, homeUriViewType, logoutUri, getCreatedBy(), getCreatedDts(), getUpdatedBy(), getUpdatedDts());
	}
	

	@Override
	public EnhancedBean copy() {
		ThemeBean dest = new ThemeBean();
		dest.themeId = themeId;
		dest.themeName = themeName;
		dest.customCssUri = customCssUri;
		dest.customJsUri = customJsUri;
		dest.customHeaderHtml = customHeaderHtml;
		dest.customFooterHtml = customFooterHtml;
		dest.copyrightName = copyrightName;
		dest.mobileThemeId = mobileThemeId;
		dest.passwordUri = passwordUri;
		dest.homeUri = homeUri;
		dest.homeUriViewType = homeUriViewType;
		dest.logoutUri = logoutUri;
		dest.setCreatedBy(getCreatedBy());
		dest.setCreatedDts(getCreatedDts());
		dest.setUpdatedBy(getUpdatedBy());
		dest.setUpdatedDts(getUpdatedDts());
		return dest;
	}

	@Override
	public void merge(EnhancedBean source) {
		if (source instanceof ThemeBean sourceTheme) {
			themeName = sourceTheme.themeName;
			customCssUri = sourceTheme.customCssUri;
			customJsUri = sourceTheme.customJsUri;
			customHeaderHtml = sourceTheme.customHeaderHtml;
			customFooterHtml = sourceTheme.customFooterHtml;
			copyrightName = sourceTheme.copyrightName;
			mobileThemeId = sourceTheme.mobileThemeId;
			passwordUri = sourceTheme.passwordUri;
			homeUri = sourceTheme.homeUri;
			homeUriViewType = sourceTheme.homeUriViewType;
			logoutUri = sourceTheme.logoutUri;
			setUpdatedBy(sourceTheme.getUpdatedBy());
			setUpdatedDts(sourceTheme.getUpdatedDts());
		}
	}
}