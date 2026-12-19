package com.roth.portal.model;

import java.io.Serializable;

import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.model.AuditBean;
import com.roth.jdbc.model.StateBean;

@JdbcTable(name = "setting", primaryKeyColumns = "setting_id")
public class SettingBean extends AuditBean implements Serializable, StateBean {
	private static final long serialVersionUID = -2678219419643625205L;

	private String category;
	private String name;
	private Long settingId;
	private String value;
	
	public SettingBean() {}
	
	public SettingBean(String category, String name, String value) {
		this.category = category;
		this.name = name;
		this.value = value;
	}
	
	public String getCategory() { return category; }
	public void setCategory(String category) { this.category = category; }

	public String getName() { return name; }
	public void setName(String name) { this.name = name; }

	public Long getSettingId() { return settingId; }
	public void setSettingId(Long settingId) { this.settingId = settingId; }

	public String getValue() { return value; }
	public void setValue(String value) { this.value = value; }

	@Override
	public boolean isNew() {
		boolean result = settingId == null;
		setAudit(result);
		return result;
	}
}
