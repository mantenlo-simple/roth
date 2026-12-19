package com.roth.portal.model;

import java.io.Serializable;

import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.annotation.PermissiveBinding;
import com.roth.jdbc.model.StateBean;
import com.roth.jdbc.model.SubAuditBean;

@JdbcTable(schema = "roth", name = "user_role",
           primaryKeyColumns = {"user_role_id"})
@PermissiveBinding()
public class UserRoleBean extends SubAuditBean implements Serializable, StateBean {
    private static final long serialVersionUID = 1L;

    private Long roleId;
    private Long userRoleId;
    private Long userId;

    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }

    public Long getUserRoleId() { return userRoleId; }
    public void setUserRoleId(Long userRoleId) { this.userRoleId = userRoleId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    @Override
    public boolean isNew() {
        boolean result = userRoleId == null;
        setAudit(result);
        return result;
    }
}