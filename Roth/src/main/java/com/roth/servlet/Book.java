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

import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

import com.roth.base.log.Log;
import com.roth.base.util.Data;
import com.roth.portal.db.PortalUtil;
import com.roth.portal.model.BookBean;
import com.roth.portal.model.BookTreeNode;
import com.roth.portal.model.PageBean;
import com.roth.servlet.annotation.ActionServletSecurity;
import com.roth.servlet.annotation.Navigation;
import com.roth.servlet.annotation.SimpleAction;

import jakarta.servlet.annotation.WebServlet;

@WebServlet(urlPatterns = "/Book/*")
@ActionServletSecurity(roles = "PortalAdmin")
@Navigation(contextPath = "/configuration",
	        simpleActions = { @SimpleAction(name = "begin", action = "load") })
public class Book extends ActionServlet {
	private static final long serialVersionUID = 1L;

	@Action(forwards = { @Forward(name = BEGIN, path = "/configuration/index.jsp"),
                         @Forward(name = SUCCESS, path = "_list.jsp") },
            responses = { @Response(name = FAILURE, httpStatusCode = 500) })
    public String load(ActionConnection conn) {
		conn.getRequest().setAttribute("tabpage", "book");
		try { 
			List<BookBean> books = new PortalUtil().getList(BookBean.class, null, "get_book_sort(book_id)", null);
			List<BookTreeNode> nodes = books.stream().map(e -> new BookTreeNode(e)).collect(Collectors.toList());
			for (BookTreeNode node : nodes)
			    if (node.getTreeNode().getLevel() > 0)
			    	for (BookTreeNode nodeb : nodes)
			    		if (nodeb.getTreeNode().getLevel() == 0)
			    			nodeb.getTreeNode().addChild(node.getTreeNode());
			
			conn.getRequest().setAttribute("books", nodes); 
		} 
		catch (Exception e) { 
			Log.logException(e, conn.getDomainUsername());
			conn.println("An error occurred while gathering data:<br/>");
			conn.println(e.getMessage());
			return FAILURE;
		}
		return isCallingActionName(BEGIN, conn) ? BEGIN : SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "_edit.jsp") })
	public String edit(ActionConnection conn) {
		BookBean bean = new BookBean();
		Long bookId = conn.getLong("bookId");
		String bookName = conn.getString("bookName");
		String params = conn.getString("_params");
		Long parentBookId = (params == null) ? null : Data.strToLong(Data.parseEncodedParam(params, "bookId"));
		if (parentBookId != null) 
			bean.setParentBookId(parentBookId);
		try {
			PortalUtil util = new PortalUtil();
			if (bookId != null)
				bean = util.get(BookBean.class, util.applyParameters("book_id = {1}", bookId));
			else if (bookName != null)
				bean = util.get(BookBean.class, util.applyParameters("book_name = {1}", bookName));
			String filter = (bean.getBookId() == null) 
				      ? null 
				      : "book_id != " + bean.getBookId() + " AND " +
				        "lineage NOT LIKE CONCAT('% ', " + bean.getBookId() + ", ' %') ";
			conn.getRequest().setAttribute("books", util.getList(BookBean.class, filter, "get_book_sort(book_id)", null));
		}
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
		putBean(bean, "book", "request", conn);
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, action = "load") })
	@Post(beans = { @Bean(name = "book", beanClass = BookBean.class) })
	public String save(ActionConnection conn) throws SQLException {
		BookBean book = getBean(0, conn);
		new PortalUtil().saveBook(book);
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, action = "load") })
	@Post(beans = { @Bean(name = "book", beanClass = BookBean.class) })
	public String delete(ActionConnection conn) throws SQLException {
		BookBean book = getBean(0, conn);
		new PortalUtil().delete(book);
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "__contents.jsp") })
	public String getContents(ActionConnection conn) throws SQLException {
		Long bookId = conn.getLong("bookId");
		if (bookId != null)
			conn.getRequest().setAttribute("bookContents", new PortalUtil().getBookContents(bookId));
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "__contentedit.jsp") })
	public String editPage(ActionConnection conn) {
		Long bookId = Data.strToLong(conn.getRequest().getParameter("bookId"));
		Long portletId = Data.strToLong(conn.getRequest().getParameter("tableId"));
		try {
			PageBean page = new PageBean();
			page.setBookId(bookId);
			page.setPortletId(portletId);

			if (portletId == null) {
				LinkedHashMap<String,String> portlets = new LinkedHashMap<String,String>(); 
				portlets.put("", "");
				portlets.putAll(new PortalUtil().getPortletsNotInBook(bookId));
				conn.getRequest().setAttribute("portlets", portlets);
			}
			else
				page = new PortalUtil().get(PageBean.class, "book_id = {bookId} AND portlet_id = {portletId}", page); 
				
			conn.getRequest().setAttribute("page", page);
		}
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, action = "getContents") })
	@Post(beans = { @Bean(name = "page", scope = "request", beanClass = PageBean.class) })
	public String savePage(ActionConnection conn) throws SQLException {
		PageBean page = getBean(0, conn);
		new PortalUtil().save(page);
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = "success", action = "getContents") })
	public String deletePage(ActionConnection conn) {
		PageBean page = new PageBean();
		Long bookId = Data.strToLong(conn.getRequest().getParameter("bookId"));
		Long portletId = Data.strToLong(conn.getRequest().getParameter("tableId"));
		page.setBookId(bookId);
		page.setPortletId(portletId);
		try {
			new PortalUtil().deletePage(page);
		}
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
		return "success";
	}
	
	@Action(forwards = { @Forward(name = "success", action = "getContents") })
	public String movePage(ActionConnection conn) {
		Long bookId = Data.strToLong(conn.getRequest().getParameter("bookId"));
		Long sequence = Data.strToLong(conn.getRequest().getParameter("sequence"));
		String direction = conn.getRequest().getParameter("direction");
		int dir = (direction.equalsIgnoreCase("up")) ? -1 : 1;
		try {
			new PortalUtil().movePage(bookId, sequence, dir);
		}
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
		return "success";
	}
}
