package com.roth.portal.util;

import java.io.Serializable;

import com.roth.portal.model.BookTreeNode;
import com.roth.portal.model.DesktopExtBean;
import com.roth.portal.model.PageBean;
import com.roth.portal.model.PortletBean;
import com.roth.portal.model.RoleBean;

public class PortalConfig implements Serializable {
	private static final long serialVersionUID = 9125095860836935616L;
	
	private RoleBean[] roles;
	private PortletBean[] portlets;
	private BookTreeNode[] books;
	private PageBean[] pages;
	private String[] themes;
	private DesktopExtBean[] desktops;
	
	public RoleBean[] getRoles() { return roles; }
	public void setRoles(RoleBean[] roles) { this.roles = roles; }
	
	public PortletBean[] getPortlets() { return portlets; }
	public void setPortlets(PortletBean[] portlets) { this.portlets = portlets; }
	
	public BookTreeNode[] getBooks() { return books; }
	public void setBooks(BookTreeNode[] books) { this.books = books; }
	
	public PageBean[] getPages() { return pages; }
	public void setPages(PageBean[] pages) { this.pages = pages; }
	
	public String[] getThemes() { return themes; }
	public void setThemes(String[] themes) { this.themes = themes; }
	
	public DesktopExtBean[] getDesktops() { return desktops; }
	public void setDesktops(DesktopExtBean[] desktops) { this.desktops = desktops; }
}
