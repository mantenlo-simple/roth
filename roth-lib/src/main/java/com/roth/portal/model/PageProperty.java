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

import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.model.StateBean;
import com.roth.jdbc.util.TableUtil;

@JdbcTable(name = "page_property",
           primaryKeyColumns = {"page_property_id"})
public class PageProperty extends AbstractProperty implements Serializable, StateBean {
    private static final long serialVersionUID = 1L;

    private Long pagePropertyId;
    private Long pageId;

    public Long getPagePropertyId() { return pagePropertyId; }
	public void setPagePropertyId(Long pagePropertyId) { this.pagePropertyId = pagePropertyId; }
	
	public Long getPageId() { return pageId; }
	public void setPageId(Long pageId) { this.pageId = pageId; }
	
	public static PageProperty getPageProperty(Long pageId, String propertyName) throws SQLException {
    	TableUtil t = new TableUtil("roth");
    	String filter = "page_id = {1} AND property_name = {2}";
    	filter = t.applyParameters(filter, pageId, propertyName);
    	PageProperty p = t.get(PageProperty.class, filter);
    	if (p == null) {
    		p = new PageProperty();
    		p.setPageId(pageId);
    		p.setPropertyName(propertyName);
    	}
    	return p;
    }
    
    public static void setUserProperty(PageProperty p) throws SQLException {
    	TableUtil t = new TableUtil("roth");
    	t.save(p);
    }
    
    public static void removeUserProperty(PageProperty p) throws SQLException {
    	TableUtil t = new TableUtil("roth");
    	t.delete(p);
    }
    
    @Override
    public boolean isNew() { 
    	boolean result = pagePropertyId == null; 
    	setAudit(result); 
    	return result; 
    }
}