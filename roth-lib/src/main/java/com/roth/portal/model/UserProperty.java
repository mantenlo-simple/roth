/*
Copyright 2010 James M. Payne

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
 */
package com.roth.portal.model;

import java.sql.SQLException;

import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.annotation.PermissiveBinding;
import com.roth.jdbc.util.TableUtil;

@JdbcTable(name = "user_property",
           primaryKeyColumns = {"user_property_id"})
@PermissiveBinding
public class UserProperty extends AbstractProperty {
    private static final long serialVersionUID = 1L;

    private Long userPropertyId;
    private Long userId;
    
    public Long getUserPropertyId() { return userPropertyId; }
	public void setUserPropertyId(Long userPropertyId) { this.userPropertyId = userPropertyId; }

	public Long getUserId() { return userId; }
	public void setUserId(Long userId) { this.userId = userId; }

    public static UserProperty getUserProperty(Long userId, String propertyName) throws SQLException {
    	TableUtil t = new TableUtil("roth");
    	String filter = t.applyParameters("user_id = {1} AND property_name = {2}", userId, propertyName);
    	UserProperty p = t.get(UserProperty.class, filter);
    	if (p == null) {
    		p = new UserProperty();
    		p.setUserId(userId);
    		p.setPropertyName(propertyName);
    	}
    	return p;
    }
    public static void setUserProperty(UserProperty p) throws SQLException { new TableUtil("roth").save(p); }
    public static void removeUserProperty(UserProperty p) throws SQLException { new TableUtil("roth").delete(p); }
}