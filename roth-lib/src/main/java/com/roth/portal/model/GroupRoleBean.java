package com.roth.portal.model;

import java.io.Serializable;

import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.annotation.PermissiveBinding;
import com.roth.jdbc.model.StateBean;
import com.roth.jdbc.model.SubAuditBean;

@JdbcTable(schema = "roth", name = "group_role",
           primaryKeyColumns = {"group_role_id"})
@PermissiveBinding()
public class GroupRoleBean extends SubAuditBean implements Serializable, StateBean {
    private static final long serialVersionUID = 1L;

    private Long groupId;
    private Long groupRoleId;
    private Long roleId;

    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }

    public Long getGroupRoleId() { return groupRoleId; }
    public void setGroupRoleId(Long groupRoleId) { this.groupRoleId = groupRoleId; }

    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }

    @Override
    public boolean isNew() {
        boolean result = groupRoleId == null;
        setAudit(result);
        return result;
    }
}