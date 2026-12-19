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

import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.model.AuditBean;
import com.roth.jdbc.model.StateBean;

@JdbcTable(name = "role_property",
           primaryKeyColumns = {"role_property_id"})
public class RolePropertyBean extends AuditBean implements Serializable, StateBean {
    private static final long serialVersionUID = 1L;

    private Long rolePropertyId;
    private Long roleId;
    private String propertyName;
    private String propertyValue;
    
    public Long getRolePropertyId() { return rolePropertyId; }
	public void setRolePropertyId(Long rolePropertyId) { this.rolePropertyId = rolePropertyId; }
	
	public Long getRoleId() { return roleId; }
	public void setRoleId(Long roleId) { this.roleId = roleId; }
	
	public String getPropertyName() { return propertyName; }
    public void setPropertyName(String propertyName) { this.propertyName = propertyName; }
    
    public String getPropertyValue() { return propertyValue; }
    public void setPropertyValue(String propertyValue) { this.propertyValue = propertyValue; }

    @Override
    public boolean isNew() { 
    	boolean result = rolePropertyId == null;
    	setAudit(result); 
    	return result; 
    }
}