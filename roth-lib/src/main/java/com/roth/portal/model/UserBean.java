package com.roth.portal.model;

import java.io.Serializable;
import java.time.LocalDateTime;

import com.roth.base.util.Data;
import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.annotation.OmitWhenNull;
import com.roth.jdbc.annotation.PermissiveBinding;
import com.roth.jdbc.model.AuditBean;
import com.roth.jdbc.model.EnhancedBean;

@JdbcTable(name = "user",
           primaryKeyColumns = {"user_id"})
@PermissiveBinding
public class UserBean extends AuditBean implements EnhancedBean, Serializable {
	private static final long serialVersionUID = 2655210693312289859L;

	private String active;
	private String alias;
	private Long domainId;
	private String emailWork;
	private LocalDateTime expireDts;
	private String locked;
	private LocalDateTime lockedDts;
	private String name;
	private String nickname;
	private String password;
    private String phoneCell;
    private String phoneWork;
	private String protect;
	private Long userId;
    private String userImage;
	private String username;
	private String x509Thumbprint;
	
	public String getActive() { return active; }
	public void setActive(String active) { this.active = active; }

	public String getAlias() { return alias; }
	public void setAlias(String alias) { this.alias = alias; }
	
	public Long getDomainId() { return domainId; }
	public void setDomainId(Long domainId) { this.domainId = domainId; }

	public String getEmailWork() { return emailWork; }
	public void setEmailWork(String emailWork) { this.emailWork = emailWork; }
	
	public LocalDateTime getExpireDts() { return expireDts; }
	public void setExpireDts(LocalDateTime expireDts) { this.expireDts = expireDts; }

	public String getLocked() { return locked; }
	public void setLocked(String locked) { this.locked = locked; }

	public LocalDateTime getLockedDts() { return lockedDts; }
	public void setLockedDts(LocalDateTime lockedDts) { this.lockedDts = lockedDts; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public String getNickname() { return nickname; }
	public void setNickname(String nickname) { this.nickname = nickname; }
	
	@OmitWhenNull
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }

	public String getPhoneCell() { return phoneCell; }
	public void setPhoneCell(String phoneCell) { this.phoneCell = phoneCell; }
	
	public String getPhoneWork() { return phoneWork; }
	public void setPhoneWork(String phoneWork) { this.phoneWork = phoneWork; }
	
	@OmitWhenNull
	public String getProtect() { return protect; }
	public void setProtect(String protect) { this.protect = protect; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

	public String getUserImage() { return Data.nvl(userImage, "/images/avatars/0000.png"); }
	public void setUserImage(String userImage) { this.userImage = userImage; }
	
	public String getUsername() { return username; }
	public void setUsername(String username) { this.username = username; }

	public String getX509Thumbprint() { return x509Thumbprint; }
	public void setX509Thumbprint(String x509Thumbprint) { this.x509Thumbprint = x509Thumbprint; }

	@Override
	public boolean isNew() {
		boolean result = userId == null;
		setAudit(result);
		return result;
	}
	
	@Override
	public EnhancedBean copy() {
		// TODO Auto-generated method stub
		return null;
	}
	
	@Override
	public void merge(EnhancedBean source) {
		if (source instanceof UserBean user) {
			name = user.name;
			emailWork = user.emailWork;
			phoneCell = user.phoneCell;
			phoneWork = user.phoneWork;
			password = user.password;
		}
	}
}
