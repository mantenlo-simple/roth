package com.roth.portal.model;

import java.io.Serializable;

import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.annotation.PermissiveBinding;
import com.roth.jdbc.model.AuditBean;
import com.roth.jdbc.model.EnhancedBean;

@JdbcTable(schema = "roth", name = "`group`",
		   primaryKeyColumns = {"group_id"})
@PermissiveBinding()
public class GroupBean extends AuditBean implements Serializable, EnhancedBean {
	private static final long serialVersionUID = 1L;

	private String description;
	private Long domainId;
	private Long groupId;
	private String groupName;
	private String lineage;
	private Long parentGroupId;

	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }

	public Long getDomainId() { return domainId; }
	public void setDomainId(Long domainId) { this.domainId = domainId; }

	public Long getGroupId() { return groupId; }
	public void setGroupId(Long groupId) { this.groupId = groupId; }

	public String getGroupName() { return groupName; }
	public void setGroupName(String groupName) { this.groupName = groupName; }

	public String getLineage() { return lineage; }
	public void setLineage(String lineage) { this.lineage = lineage; }

	public Long getParentGroupId() { return parentGroupId; }
	public void setParentGroupId(Long parentGroupId) { this.parentGroupId = parentGroupId; }

	@Override
	public boolean isNew() {
		boolean result = groupId == null;
		setAudit(result);
		return result;
	}
	
	@Override
	public EnhancedBean copy() {
		GroupBean dest = new GroupBean();
		dest.groupId = groupId;
		dest.groupName = groupName;
		dest.domainId = domainId;
		dest.parentGroupId = parentGroupId;
		dest.description = description;
		dest.lineage = lineage;
		dest.setCreatedBy(getCreatedBy());
		dest.setCreatedDts(getCreatedDts());
		dest.setUpdatedBy(getUpdatedBy());
		dest.setUpdatedDts(getUpdatedDts());
		return dest;
	}
	@Override
	public void merge(EnhancedBean source) {
		if (source != null && source instanceof GroupBean sourceBean) {
			groupName = sourceBean.groupName;
			domainId = sourceBean.domainId;
			parentGroupId = sourceBean.parentGroupId;
			description = sourceBean.description;
			lineage = sourceBean.lineage;
			setCreatedBy(sourceBean.getCreatedBy());
			setCreatedDts(sourceBean.getCreatedDts());
			setUpdatedBy(sourceBean.getUpdatedBy());
			setUpdatedDts(sourceBean.getUpdatedDts());
		}
	}
}