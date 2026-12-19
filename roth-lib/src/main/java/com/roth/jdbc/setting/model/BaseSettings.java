package com.roth.jdbc.setting.model;

import java.io.Serializable;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.roth.base.log.Log;
import com.roth.portal.model.SettingBean;
import com.roth.portal.util.Portal;

public abstract class BaseSettings implements Serializable {
	private static final long serialVersionUID = -3512508570232011659L;

	private String category;
	private List<SettingBean> deleted;
	private Map<String, SettingBean> values;
	private Map<String, SettingBean> changed;
	
	protected void setCategory(String category) { this.category = category; }
	
	protected Map<String, SettingBean> _getValues() { return values; }
	
	private void check() {
		if (values == null)
			values = new HashMap<>();
		if (changed == null)
			changed = new HashMap<>();
		if (deleted == null)
			deleted = new ArrayList<>();
	}
	
	protected SettingBean getSetting(String name) {
		check();
		return values.get(name);
	}
	protected void setSetting(String name, SettingBean setting) {
		check();
		values.put(name, setting);
	}
	
	protected String getValue(String name) {
		SettingBean setting = getSetting(name);
		return setting == null ? null : setting.getValue();
	}
	
	protected void setValue(String name, String value) {
		SettingBean setting = getSetting(name);
		if (value == null) {
			if (setting != null)
				deleted.add(values.remove(name));
			// else return; // Comment left to show intent.
		}
		else {
			if (setting == null) {
				setting = new SettingBean(category, name, value);
				values.put(name, setting);
				changed.put(name, setting);
			}
			else if (!setting.getValue().equals(value)) {
				setting.setValue(value);
				changed.put(name, setting);
			}
		}
	}
	
	public void load() {
		try {
			values = new Portal().getSettings(category);
		}
		catch (SQLException e) {
			Log.logException(e, null);
			Log.logWarning("Unable to gather data from 'roth.setting'.", null);
		}
	}
	
	public void save(String userid) {
		try {
			new Portal().saveSettings(category, changed, deleted, userid);
		}
		catch (SQLException e) {
			Log.logException("Unable to save data to 'roth.setting'.", null, e);
		}
	}
}
