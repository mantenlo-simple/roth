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

import com.roth.jdbc.model.EnhancedBean;

public class UserGroupExtBean extends UserGroupBean implements EnhancedBean {
    private static final long serialVersionUID = 1L;

    private String groupName;
    private Long parentGroupId;
    private String lineage;
    private String username;
    
    public String getGroupName() { return groupName; }
    public void setGroupName(String groupName) { this.groupName = groupName; }
    
    public Long getParentGroupId() { return parentGroupId; }
	public void setParentGroupId(Long parentGroupId) { this.parentGroupId = parentGroupId; }
	
	public String getLineage() { return lineage; }
	public void setLineage(String lineage) { this.lineage = lineage; }
	
	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }
	
	@Override
	public EnhancedBean copy() {
		UserGroupExtBean dest = new UserGroupExtBean();
		dest.setGroupId(getGroupId());
		dest.setUserGroupId(getUserGroupId());
		dest.setUserId(getUserId());
		dest.groupName = groupName;
		dest.parentGroupId = parentGroupId;
		dest.lineage = lineage;
		dest.username = username;
		dest.setCreatedBy(getCreatedBy());
		dest.setCreatedDts(getCreatedDts());
		return dest;
	}
	@Override
	public void merge(EnhancedBean source) {
		if (source != null && source instanceof UserGroupExtBean sourceBean) {
			setGroupId(sourceBean.getGroupId());
			setUserId(sourceBean.getUserId());
			groupName = sourceBean.groupName;
			parentGroupId = sourceBean.parentGroupId;
			lineage = sourceBean.lineage;
			username = sourceBean.username;
			setCreatedBy(sourceBean.getCreatedBy());
			setCreatedDts(sourceBean.getCreatedDts());
		}
	}
}