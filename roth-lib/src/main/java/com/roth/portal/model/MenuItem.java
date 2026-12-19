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
import java.sql.SQLException;

import com.roth.base.log.Log;
import com.roth.portal.util.Portal;

public class MenuItem implements Serializable {
	private static final long serialVersionUID = 5310939424173003714L;

	private String itemType;
	private Long bookId;
	private String title;
	private String portletUri;
	private Long sequence;
	private MenuItem[] menuItems;
	private MenuItem parent;
	
	private boolean _menuItemsLoaded;

	public String getItemType() { return itemType; }
	public void setItemType(String itemType) { this.itemType = itemType; }
	
	public Long getBookId() { return bookId; }
	public void setBookId(Long bookId) { this.bookId = bookId; }
	
	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	
	public String getPortletUri() { return portletUri; }
	public void setPortletUri(String portletUri) { this.portletUri = portletUri; }
	
	public Long getSequence() { return sequence; }
	public void setSequence(Long sequence) { this.sequence = sequence; }	
	
	public MenuItem[] getMenuItems(Long userId) {
		if (bookId == null) 
			return null;
		
		if (!_menuItemsLoaded) {
			try {
				Portal p = new Portal();
				menuItems = p.getMenuItems(bookId, userId); 
			}
			catch (SQLException e) { Log.logException(e, null); }
			_menuItemsLoaded = true;
		}
		
		if (menuItems != null)
			for (int i = 0; i < menuItems.length; i++)
				menuItems[i].setParent(this);
		
		return menuItems; 
	}
	
	public MenuItem getParent() { return parent; }
	public void setParent(MenuItem parent) { this.parent = parent; }
}
