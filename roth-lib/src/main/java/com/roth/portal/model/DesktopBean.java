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

import com.roth.base.util.Data;
import com.roth.jdbc.annotation.JdbcLookup;
import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.annotation.PermissiveBinding;
import com.roth.jdbc.model.AuditBean;
import com.roth.jdbc.model.EnhancedBean;

@JdbcTable(name = "desktop",
		   primaryKeyColumns = {"desktop_id"})
@PermissiveBinding
public class DesktopBean extends AuditBean implements Serializable, EnhancedBean {
	private static final long serialVersionUID = 1L;

	private Long desktopId;
	private String desktopName;
	private String desktopTitle;
	private String desktopUri;
	private String desktopIcon;
	private String description;
	private Long bookId;
	private Long themeId;
	
	private String bookName;
	private String themeName;

	public Long getDesktopId() { return desktopId; }
	public void setDesktopId(Long desktopId) { this.desktopId = desktopId; }

	public String getDesktopName() { return desktopName; }
	public void setDesktopName(String desktopName) { this.desktopName = desktopName; }

	public String getDesktopTitle() { return desktopTitle; }
	public void setDesktopTitle(String desktopTitle) { this.desktopTitle = desktopTitle; }

	public String getDesktopUri() { return desktopUri; }
	public void setDesktopUri(String desktopUri) { this.desktopUri = desktopUri; }
	
	public String getDesktopIcon() { return desktopIcon; }
	public void setDesktopIcon(String desktopIcon) { this.desktopIcon = desktopIcon; }

	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }

	public Long getBookId() { return bookId; }
	@JdbcLookup(table = "book", key = "book_id", value = "book_name", valueField = "bookName")
	public void setBookId(Long bookId) { this.bookId = bookId; }

	public Long getThemeId() { return themeId; }
	@JdbcLookup(table = "theme", key = "theme_id", value = "theme_name", valueField = "themeName")
	public void setThemeId(Long themeId) { this.themeId = themeId; }

	public String getBookName() { return bookName; }
	public void setBookName(String bookName) { this.bookName = bookName; }
	
	public String getThemeName() { return themeName; }
	public void setThemeName(String themeName) { this.themeName = themeName; }
	
	@Override
	public boolean isNew() { 
		boolean result = desktopId == null; 
		setAudit(result);
		return result; 
	}
	
	@Override
	public boolean equals(Object other) {
		if (other != null && other instanceof DesktopBean otherDesktop)
			return Data.eq(desktopId, otherDesktop.desktopId) &&
				   Data.eq(desktopName, otherDesktop.desktopName) &&
				   Data.eq(desktopTitle, otherDesktop.desktopTitle) &&
				   Data.eq(desktopUri, otherDesktop.desktopUri) &&
				   Data.eq(desktopIcon, otherDesktop.desktopIcon) &&
				   Data.eq(description, otherDesktop.description) &&
				   Data.eq(bookId, otherDesktop.bookId) &&
				   Data.eq(themeId, otherDesktop.themeId) &&
				   Data.eq(getCreatedBy(), otherDesktop.getCreatedBy()) &&
				   Data.eq(getCreatedDts(), otherDesktop.getCreatedDts()) &&
				   Data.eq(getUpdatedBy(), otherDesktop.getUpdatedBy()) &&
				   Data.eq(getUpdatedDts(), otherDesktop.getUpdatedDts());
		else
			return false;
	}
	
	@Override
	public int hashCode() {
		return Data.complexHashCode(desktopId, desktopName, desktopTitle, desktopUri, desktopIcon, description, bookId, themeId, getCreatedBy(), getCreatedDts(), getUpdatedBy(), getUpdatedDts());
	}
	
	@Override
	public EnhancedBean copy() {
		DesktopBean dest = new DesktopBean();
		dest.desktopId = desktopId;
		dest.desktopName = desktopName;
		dest.desktopTitle = desktopTitle;
		dest.desktopUri = desktopUri;
		dest.desktopIcon = desktopIcon;
		dest.description = description;
		dest.bookId = bookId;
		dest.themeId = themeId;
		dest.setCreatedBy(getCreatedBy());
		dest.setCreatedDts(getCreatedDts());
		dest.setUpdatedBy(getUpdatedBy());
		dest.setUpdatedDts(getUpdatedDts());
		return dest;
	}

	@Override
	public void merge(EnhancedBean source) {
		if (source instanceof DesktopBean sourceDesktop) {
			desktopName = sourceDesktop.desktopName;
			desktopTitle = sourceDesktop.desktopTitle;
			desktopUri = sourceDesktop.desktopUri;
			desktopIcon = sourceDesktop.desktopIcon;
			description = sourceDesktop.description;
			bookId = sourceDesktop.bookId;
			themeId = sourceDesktop.themeId;
		}
	}
}