package com.roth.portal.model;

import java.io.Serializable;

import com.roth.jdbc.model.EnhancedBean;

public class GroupRoleExtBean extends GroupRoleBean implements Serializable, EnhancedBean {
	private static final long serialVersionUID = -5133443936489381699L;

	private String groupName;
    private Long parentGroupId;
    private String lineage;
    private String roleName;
    
	public String getGroupName() { return groupName; }
	public void setGroupName(String groupName) { this.groupName = groupName; }
	
	public Long getParentGroupId() { return parentGroupId; }
	public void setParentGroupId(Long parentGroupId) { this.parentGroupId = parentGroupId; }
	
	public String getLineage() { return lineage; }
	public void setLineage(String lineage) { this.lineage = lineage; }
	
	public String getRoleName() { return roleName; }
	public void setRoleName(String roleName) { this.roleName = roleName; }
	
	@Override
	public EnhancedBean copy() {
		GroupRoleExtBean dest = new GroupRoleExtBean();
		dest.setGroupId(getGroupId());
		dest.setGroupRoleId(getGroupRoleId());
		dest.setRoleId(getRoleId());
		dest.groupName = groupName;
		dest.parentGroupId = parentGroupId;
		dest.lineage = lineage;
		dest.roleName = roleName;
		dest.setCreatedBy(getCreatedBy());
		dest.setCreatedDts(getCreatedDts());
		return dest;
	}
	@Override
	public void merge(EnhancedBean source) {
		if (source != null && source instanceof GroupRoleExtBean sourceBean) {
			setGroupRoleId(sourceBean.getGroupRoleId());
			setGroupId(sourceBean.getGroupId());
			setRoleId(sourceBean.getRoleId());
			groupName = sourceBean.groupName;
			parentGroupId = sourceBean.parentGroupId;
			lineage = sourceBean.lineage;
			roleName = sourceBean.roleName;
			setCreatedBy(sourceBean.getCreatedBy());
			setCreatedDts(sourceBean.getCreatedDts());
		}
	}
}
