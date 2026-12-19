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
package com.roth.realm.util;

import java.security.Principal;
import java.sql.SQLException;
import java.util.ArrayList;

import com.roth.jdbc.annotation.ConnectionDataSource;
import com.roth.jdbc.annotation.SQLFileContext;
import com.roth.jdbc.util.TableUtil;
import com.roth.portal.model.DomainBean;
import com.roth.portal.model.UserBean;
import com.roth.realm.RothPrincipal;
import com.roth.realm.model.AuthLogBean;

@ConnectionDataSource(jndiName = "roth")
@SQLFileContext(path = "/com/roth/realm/sql/")
public class RothRealmUtil extends TableUtil {
    private static final long serialVersionUID = 4819559478910883371L;
    
    public RothRealmUtil() throws SQLException { super(); }
    
    public String getPasswordSource(Long domainId) throws SQLException {
        String statement = """
        		SELECT pwd_source
				  FROM domain
				 WHERE domain_id = {1}
        		""";
        statement = applyParameters(statement, domainId);
        return execQuery(statement, String.class);
    }
    
    public Long getUserId(String source) throws SQLException {
		String statement = """
				WITH params AS
				   (SELECT CASE WHEN input LIKE '%@%' THEN SUBSTRING_INDEX(input, '@', 1)
								ELSE input END AS username,
						   CASE WHEN input LIKE '%@%' THEN SUBSTRING_INDEX(input, '@', -1)
								ELSE 'default' END AS domain_name
					  FROM (SELECT {1} AS input) x)
				SELECT user_id
				  FROM user u
				  JOIN domain d
				    ON d.domain_id = u.domain_id
				 WHERE u.alias = (SELECT username FROM params)
				    OR (u.username, d.domain_name) = (SELECT username, domain_name FROM params)
				""";
		statement = applyParameters(statement, source);
		return execQuery(statement, Long.class);
	}
    
    private String getDomainUsername(UserBean user, DomainBean domain) {
		return "%s@%s".formatted(user.getUsername(), domain.getDomainName());
	}
    
    public String getPassword(String userid) throws SQLException {
    	Long userId = getUserId(userid); // Ensure user exists before attempting to get password.
        String statement = """
        		SELECT password
        		  FROM user
        		 WHERE user_id = {1}
        		   AND LENGTH(password) IN (40, 64, 128, 256)
        		   AND (active IS NULL
        		    OR  active = 'Y')
        		   AND (locked IS NULL
				    OR  locked = 'N')
				   AND (expire_dts IS NULL
				    OR  expire_dts > CURRENT_TIMESTAMP)
        		""";
        statement = applyParameters(statement, userId);
        return execQuery(statement, String.class);
    }
    
    protected ArrayList<String> getRoles(Long userId) throws SQLException {
    	String statement = getSQLFile("getRoles.sql");
        statement = applyParameters(statement, userId);
        ArrayList<String> result = execQuery(statement, ArrayList.class, String.class);
        return result;
    }
    
    public Principal getPrincipal(UserBean user, DomainBean domain) throws SQLException {
        String pwd = user.getPassword();
        return (pwd == null) ? null : new RothPrincipal(getDomainUsername(user, domain), getRoles(user.getUserId()), user, domain);
    }
    
    public void updateAuthLog(String userid, int pwdHash, String remoteHost, boolean validated) throws SQLException {
        AuthLogBean log = new AuthLogBean(userid, pwdHash, remoteHost, validated); 
        save(log);
    }
}
