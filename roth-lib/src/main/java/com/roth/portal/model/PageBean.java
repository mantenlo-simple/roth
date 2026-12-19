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
import com.roth.jdbc.model.AuditBean;
import com.roth.jdbc.model.EnhancedBean;

@JdbcTable(schema = "roth", name = "page",
	       primaryKeyColumns = {"book_id", "portlet_id"})
public class PageBean extends AuditBean implements Serializable, EnhancedBean {
	private static final long serialVersionUID = -2210728133010715092L;

	private Long pageId;
	private Long bookId;
	private Long portletId;
	private String pageTitle;
	private Long sequence;
	
	private String bookName;
	private String portletName;
	
	public Long getPageId() { return pageId; }
	public void setPageId(Long pageId) { this.pageId = pageId; }
	
	public Long getBookId() { return bookId; }
	@JdbcLookup(table = "book", key = "book_id", value = "book_name", valueField = "bookName")
    public void setBookId(Long bookId) { this.bookId = bookId; }

	public Long getPortletId() { return portletId; }
	@JdbcLookup(table = "portlet", key = "portlet_id", value = "portlet_name", valueField = "portletName")
    public void setPortletId(Long portletId) { this.portletId = portletId; }

	public String getPageTitle() { return pageTitle; }
	public void setPageTitle(String pageTitle) { this.pageTitle = pageTitle; }

	public Long getSequence() { return sequence; }
	public void setSequence(Long sequence) { this.sequence = sequence; }

	public String getBookName() { return bookName; }
	public void setBookName(String bookName) { this.bookName = bookName; }
	
	public String getPortletName() { return portletName; }
	public void setPortletName(String portletName) { this.portletName = portletName; }
	
	@Override
	public boolean isNew() { 
		boolean result = pageId == null;
		setAudit(result);
		return result;
	}

	@Override
	public boolean equals(Object other) {
		if (other != null && other instanceof PageBean otherPage)
			return Data.eq(pageId, otherPage.pageId) &&
				   Data.eq(bookId, otherPage.bookId) &&
				   Data.eq(portletId, otherPage.portletId) &&
				   Data.eq(pageTitle, otherPage.pageTitle) &&
				   Data.eq(sequence, otherPage.sequence) &&
				   Data.eq(getCreatedBy(), otherPage.getCreatedBy()) &&
				   Data.eq(getCreatedDts(), otherPage.getCreatedDts()) &&
				   Data.eq(getUpdatedBy(), otherPage.getUpdatedBy()) &&
				   Data.eq(getUpdatedDts(), otherPage.getUpdatedDts());
		else
			return false;
	}
	
	@Override
	public int hashCode() {
		return Data.complexHashCode(pageId, bookId, portletId, pageTitle, sequence, getCreatedBy(), getCreatedDts(), getUpdatedBy(), getUpdatedDts());
	}

	@Override
	public EnhancedBean copy() {
		PageBean dest = new PageBean();
		dest.pageId = pageId;
    	dest.bookId = bookId;
    	dest.portletId = portletId;
    	dest.pageTitle = pageTitle;
    	dest.sequence = sequence;
    	dest.setCreatedBy(getCreatedBy());
    	dest.setCreatedDts(getCreatedDts());
    	dest.setUpdatedBy(getUpdatedBy());
    	dest.setUpdatedDts(getUpdatedDts());
    	return dest;
    }

	@Override
	public void merge(EnhancedBean source) {
		if (source instanceof PageBean sourcePage) {
			bookId = sourcePage.bookId;
			portletId = sourcePage.portletId;
			pageTitle = sourcePage.pageTitle;
			sequence = sourcePage.sequence;
			setUpdatedBy(sourcePage.getUpdatedBy());
			setUpdatedDts(sourcePage.getUpdatedDts());
		}
	}
}
