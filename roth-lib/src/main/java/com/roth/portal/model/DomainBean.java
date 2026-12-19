package com.roth.portal.model;

import java.io.Serializable;

import com.roth.base.util.Data;
import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.annotation.PermissiveBinding;
import com.roth.jdbc.model.AuditBean;
import com.roth.jdbc.model.StateBean;

@JdbcTable(name = "domain",
           primaryKeyColumns = {"domain_id"})
@PermissiveBinding
public class DomainBean extends AuditBean implements StateBean, Serializable {
	private static final long serialVersionUID = 2655210693312289859L;

	private String description;
	private Long domainId;
	private String domainName;
	private Integer lockoutCount;
	private Integer lockoutTime;
	private String protect;
	private String pwdAllowReset;
	private Integer pwdChallengeMin;
	private Integer pwdMaxExpiredAge;
	private Integer pwdMinLength;
	private Integer pwdRememberCount;
	private String pwdRequireMixed;
	private String pwdRequireNumber;
	private String pwdRequireSpecial;
	private Integer pwdShelfLife;
	private String pwdSource;
	
	public String getDescription() { return description; }
	public void setDescription(String description) { this.description = description; }
	
	public Long getDomainId() { return domainId; }
	public void setDomainId(Long domainId) { this.domainId = domainId; }
	
	public String getDomainName() { return domainName; }
	public void setDomainName(String domainName) { this.domainName = domainName; }
	
	public Integer getLockoutCount() { return Data.nvl(lockoutCount, 5); }
	public void setLockoutCount(Integer lockoutCount) { this.lockoutCount = lockoutCount; }
	
	public Integer getLockoutTime() { return Data.nvl(lockoutTime, 5); }
	public void setLockoutTime(Integer lockoutTime) { this.lockoutTime = lockoutTime; }
	
	public String getProtect() { return Data.nvl(protect, "N"); }
	public void setProtect(String protect) { this.protect = protect; }	
	
	public String getPwdAllowReset() { return Data.nvl(pwdAllowReset, "N"); }
	public void setPwdAllowReset(String pwdAllowReset) { this.pwdAllowReset = pwdAllowReset; }
	
	public Integer getPwdChallengeMin() { return Data.nvl(pwdChallengeMin, 3); }
	public void setPwdChallengeMin(Integer pwdChallengeMin) { this.pwdChallengeMin = pwdChallengeMin; }
	
	public Integer getPwdMaxExpiredAge() { return Data.nvl(pwdMaxExpiredAge, 0); }
	public void setPwdMaxExpiredAge(Integer pwdMaxExpiredAge) { this.pwdMaxExpiredAge = pwdMaxExpiredAge; }
	
	public Integer getPwdMinLength() { return Data.nvl(pwdMinLength, 8); }
	public void setPwdMinLength(Integer pwdMinLength) { this.pwdMinLength = pwdMinLength; }
	
	public Integer getPwdRememberCount() { return Data.nvl(pwdRememberCount, 3); }
	public void setPwdRememberCount(Integer pwdRememberCount) { this.pwdRememberCount = pwdRememberCount; }
	
	public String getPwdRequireMixed() { return Data.nvl(pwdRequireMixed, "Y"); }
	public void setPwdRequireMixed(String pwdRequireMixed) { this.pwdRequireMixed = pwdRequireMixed; }
	
	public String getPwdRequireNumber() { return Data.nvl(pwdRequireNumber, "Y"); }
	public void setPwdRequireNumber(String pwdRequireNumber) { this.pwdRequireNumber = pwdRequireNumber; }
	
	public String getPwdRequireSpecial() { return Data.nvl(pwdRequireSpecial, "Y"); }
	public void setPwdRequireSpecial(String pwdRequireSpecial) { this.pwdRequireSpecial = pwdRequireSpecial; }
	
	public Integer getPwdShelfLife() { return Data.nvl(pwdShelfLife, 90); }
	public void setPwdShelfLife(Integer pwdShelfLife) { this.pwdShelfLife = pwdShelfLife; }
	
	public String getPwdSource() { return pwdSource; }
	public void setPwdSource(String pwdSource) { this.pwdSource = pwdSource; }

	@Override
	public boolean isNew() {
		boolean result = domainId == null;
		setAudit(result);
		return result;
	}
}
