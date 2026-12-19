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
import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.model.AuditBean;
import com.roth.jdbc.model.EnhancedBean;

@JdbcTable(name = "role",
		   primaryKeyColumns = {"role_id"})
public class RoleBean extends AuditBean implements Serializable, EnhancedBean {
	private static final long serialVersionUID = 1L;

	private Long roleId;
	private String roleName;
	private String description;
	private String protect;

	public Long getRoleId() { return roleId; }
	public void setRoleId(Long roleId) { this.roleId = roleId; }
	
	public String getRoleName() { return roleName; }
	public void setRoleName(String roleName) { this.roleName = roleName; }

	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }

	public String getProtect() { return Data.nvl(protect, "N"); }
	public void setProtect(String protect) { this.protect = protect; }
	
	@Override
	public boolean isNew() { 
		boolean result = roleId == null;
		setAudit(result);
		return result; 
	}
	
	@Override
	public boolean equals(Object other) {
		if (other != null && other instanceof RoleBean otherRole)
			return Data.eq(roleName, otherRole.roleName) &&
				   Data.eq(description, otherRole.description) &&
				   Data.eq(protect, otherRole.protect) &&
				   Data.eq(getCreatedBy(), otherRole.getCreatedBy()) &&
				   Data.eq(getCreatedDts(), otherRole.getCreatedDts()) &&
				   Data.eq(getUpdatedBy(), otherRole.getUpdatedBy()) &&
				   Data.eq(getUpdatedDts(), otherRole.getUpdatedDts());
		else
			return false;
	}
	
	@Override
	public int hashCode() {
		return Data.complexHashCode(roleId, roleName, description, protect, getCreatedBy(), getCreatedDts(), getUpdatedBy(), getUpdatedDts());
	}

	@Override
	public EnhancedBean copy() {
		RoleBean dest = new RoleBean();
		dest.roleName = roleName;
		dest.description = description;
		dest.protect = protect;
		dest.setCreatedBy(getCreatedBy());
		dest.setCreatedDts(getCreatedDts());
		dest.setUpdatedBy(getUpdatedBy());
		dest.setUpdatedDts(getUpdatedDts());
		return dest;
	}
	
	@Override
	public void merge(EnhancedBean source) {
		if (source instanceof RoleBean sourceRole) {
			description = sourceRole.description;
			protect = sourceRole.protect;
			setCreatedBy(sourceRole.getCreatedBy());
			setCreatedDts(sourceRole.getCreatedDts());
			setUpdatedBy(sourceRole.getUpdatedBy());
			setUpdatedDts(sourceRole.getUpdatedDts());
		}
	}
}
