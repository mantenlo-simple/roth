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

import com.roth.jdbc.annotation.JdbcTable;

@JdbcTable(name = "page",
	       primaryKeyColumns = {"book_id", "portlet_id"})
public class PageExtBean extends PageBean {
	private static final long serialVersionUID = -2210728133010715092L;

	private String bookName;
	private String portletName;
	
	public String getBookName() { return bookName; }
	public void setBookName(String bookName) { this.bookName = bookName; }
	
	public String getPortletName() { return portletName; }
	public void setPortletName(String portletName) { this.portletName = portletName; }
}
