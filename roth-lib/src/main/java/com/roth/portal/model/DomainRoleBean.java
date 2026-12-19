package com.roth.portal.model;

import java.io.Serializable;

import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.annotation.PermissiveBinding;
import com.roth.jdbc.model.StateBean;
import com.roth.jdbc.model.SubAuditBean;

@JdbcTable(schema = "roth", name = "domain_role",
           primaryKeyColumns = {"domain_role_id"})
@PermissiveBinding()
public class DomainRoleBean extends SubAuditBean implements Serializable, StateBean {
    private static final long serialVersionUID = 1L;

    private Long domainId;
    private String domainName;
    private Long domainRoleId;
    private Long roleId;
    private String roleName;

    public Long getDomainId() { return domainId; }
    public void setDomainId(Long domainId) { this.domainId = domainId; }

    public String getDomainName() { return domainName; }
	public void setDomainName(String domainName) { this.domainName = domainName; }
	
	public Long getDomainRoleId() { return domainRoleId; }
    public void setDomainRoleId(Long domainRoleId) { this.domainRoleId = domainRoleId; }

    public Long getRoleId() { return roleId; }
    public void setRoleId(Long roleId) { this.roleId = roleId; }

    public String getRoleName() { return roleName; }
	public void setRoleName(String roleName) { this.roleName = roleName; }
	
	@Override
    public boolean isNew() {
        boolean result = domainRoleId == null;
        setAudit(result);
        return result;
    }
}