package com.roth.portal.model;

import java.io.Serializable;

import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.annotation.PermissiveBinding;
import com.roth.jdbc.model.StateBean;
import com.roth.jdbc.model.SubAuditBean;

@JdbcTable(schema = "roth", name = "user_group",
           primaryKeyColumns = {"user_group_id"})
@PermissiveBinding()
public class UserGroupBean extends SubAuditBean implements Serializable, StateBean {
    private static final long serialVersionUID = 1L;

    private Long groupId;
    private Long userGroupId;
    private Long userId;

    public Long getGroupId() { return groupId; }
    public void setGroupId(Long groupId) { this.groupId = groupId; }

    public Long getUserGroupId() { return userGroupId; }
    public void setUserGroupId(Long userGroupId) { this.userGroupId = userGroupId; }

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    @Override
    public boolean isNew() {
        boolean result = userGroupId == null;
        setAudit(result);
        return result;
    }
}