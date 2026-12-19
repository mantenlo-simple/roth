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

@JdbcTable(name = "portlet",
		   primaryKeyColumns = {"portlet_id"})
public class PortletBean extends AuditBean implements Serializable, EnhancedBean {
	private static final long serialVersionUID = 1L;

	private Long portletId;
	private String portletName;
	private String portletUri;
	private String description;
	private Long applicationId;

	private String[] roles;
	
	public PortletBean() {
		applicationId = 0L;
	}

	public Long getPortletId() { return portletId; }
	public void setPortletId(Long portletId) { this.portletId = portletId; }

	public String getPortletName() { return portletName; }
	public void setPortletName(String portletName) { this.portletName = portletName; }

	public String getPortletUri() { return portletUri; }
	public void setPortletUri(String portletUri) { this.portletUri = portletUri; }

	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }

	public Long getApplicationId() { return applicationId; }
	public void setApplicationId(Long applicationId) { this.applicationId = applicationId; }

	public String[] getRoles() { return roles; }
	public void setRoles(String[] roles) { this.roles = roles; }

	@Override
	public boolean equals(Object other) {
		if (other != null && other instanceof PortletBean otherPortlet)
			return Data.eq(portletId, otherPortlet.portletId) &&
				   Data.eq(portletName, otherPortlet.portletName) &&
				   Data.eq(portletUri, otherPortlet.portletUri) &&
				   Data.eq(description, otherPortlet.description) &&
				   Data.eq(applicationId, otherPortlet.applicationId) &&
				   Data.eq(getCreatedBy(), otherPortlet.getCreatedBy()) &&
				   Data.eq(getCreatedDts(), otherPortlet.getCreatedDts()) &&
				   Data.eq(getUpdatedBy(), otherPortlet.getUpdatedBy()) &&
				   Data.eq(getUpdatedDts(), otherPortlet.getUpdatedDts());
		else
			return false;
	}

	@Override
	public int hashCode() {
		return Data.complexHashCode(portletId, portletName, portletUri, description,  applicationId, getCreatedBy(), getCreatedDts(), getUpdatedBy(), getUpdatedDts());
	}
	
	@Override
	public EnhancedBean copy() {
		PortletBean dest = new PortletBean();
		dest.portletId = portletId;
		dest.portletName = portletName;
		dest.portletUri = portletUri;
		dest.description = description;
		dest.applicationId = applicationId;
		dest.setCreatedBy(getCreatedBy());
		dest.setCreatedDts(getCreatedDts());
		dest.setUpdatedBy(getUpdatedBy());
		dest.setUpdatedDts(getUpdatedDts());
		dest.roles = roles;
		return dest;
	}

	@Override
	public void merge(EnhancedBean source) {
		if (source instanceof PortletBean sourcePortlet) {
			portletName = sourcePortlet.portletName;
			portletUri = sourcePortlet.portletUri;
			description = sourcePortlet.description;
			applicationId = sourcePortlet.applicationId;
			setCreatedBy(sourcePortlet.getCreatedBy());
			setCreatedDts(sourcePortlet.getCreatedDts());
			setUpdatedBy(sourcePortlet.getUpdatedBy());
			setUpdatedDts(sourcePortlet.getUpdatedDts());
			roles = sourcePortlet.roles;
		}
	}

	@Override
	public boolean isNew() {
		boolean result = portletId == null;
		setAudit(result);
		return result;
	}
}