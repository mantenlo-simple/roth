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
package com.roth.portal.db;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.roth.base.log.Log;
import com.roth.base.util.Data;
import com.roth.jdbc.annotation.ConnectionDataSource;
import com.roth.jdbc.annotation.SQLFileContext;
import com.roth.jdbc.util.TableUtil;
import com.roth.portal.model.BookBean;
import com.roth.portal.model.BookContentBean;
import com.roth.portal.model.DesktopExtBean;
import com.roth.portal.model.DesktopLinkBean;
import com.roth.portal.model.DomainRoleBean;
import com.roth.portal.model.GroupBean;
import com.roth.portal.model.GroupRoleBean;
import com.roth.portal.model.GroupRoleExtBean;
import com.roth.portal.model.LinkBean;
import com.roth.portal.model.LinkRoleBean;
import com.roth.portal.model.PageBean;
import com.roth.portal.model.PortletRoleExtBean;
import com.roth.portal.model.ThemeLinkBean;
import com.roth.portal.model.UserDomainBean;
import com.roth.portal.model.UserGroupBean;
import com.roth.portal.model.UserGroupExtBean;
import com.roth.portal.model.UserRoleExtBean;
import com.roth.portal.util.AuthenticationUtil;

@ConnectionDataSource(jndiName = "roth")
@SQLFileContext(path = "/com/roth/portal/sql")
public class PortalUtil extends TableUtil {
	private static final long serialVersionUID = 3797862336668817596L;

	public PortalUtil() throws SQLException { super(); }
	
	//@Override
	//protected void openCallback(Connection conn) throws SQLException {
	//	setSchema("roth");
	//}
	
	// Get Book Contents
	public List<BookContentBean> getBookContents(Long bookId) throws SQLException {
		String statement = getSQLFile("getBookContents.sql");
		statement = applyParameters(statement, bookId);
		Log.logDebug(statement, null, "getBookContents");
		return execQuery(statement, ArrayList.class, BookContentBean.class);
	}
	
	// Get Portlets Not In Book
	public Map<String,String> getPortletsNotInBook(Long bookId) throws SQLException {
		String statement = getSQLFile("getPortletsNotInBook.sql");
		statement = applyParameters(statement, bookId);
		return execQuery(statement, LinkedHashMap.class);
	}
	
	public void movePage(Long bookId, Long sequence, int direction) throws SQLException {
		String statement = "CALL move_book_content({1}, {2}, {3});";
		statement = applyParameters(statement, bookId, sequence, direction);
		execUpdate(statement);
	}
	
	public void deletePage(PageBean bean) throws SQLException {
		delete(bean);
		String[] statements = {"UPDATE page SET sequence = sequence - 1 WHERE book_id = {bookId} AND sequence > {sequence}",
				               "UPDATE book SET sequence = sequence - 1 WHERE parent_book_id = {bookId} AND sequence > {sequence}"};
		statements[0] = applyParameterBean(statements[0], bean);
		statements[1] = applyParameterBean(statements[1], bean);
		execUpdate(statements);
	}
	
	// Save Book
	public void saveBook(BookBean bean) throws SQLException {
		save(bean);
		String statement = "CALL update_book_descendants({bookId})";
		statement = applyParameterBean(statement, bean);
		execUpdate(statement);
	}
	
	// Save Group
	public void saveGroup(GroupBean bean) throws SQLException {
		save(bean);
		bean = get(GroupBean.class, applyParameterBean("domain_id = {domainId} AND group_name = {groupName}", bean));
		if (bean.getParentGroupId() != null) {
			GroupBean parent = get(GroupBean.class, applyParameterBean("parent_group_id = {parentGroupId}", bean));
			bean.setLineage("%s %d ".formatted(parent.getLineage(), bean.getGroupId()));
		}
		else
			bean.setLineage(" %d ".formatted(bean.getGroupId()));
		save(bean);
		//String statement = "CALL update_group_descendants({groupId})";
		//statement = applyParameterBean(statement, bean);
		//execUpdate(statement);
	}
	
	// Get User-Groups
	public List<UserGroupExtBean> getUserGroups(Long userId, Long domainId, Long groupId) throws SQLException {
		String filename = (userId != null) ? "getUserGroupsByUser.sql" : "getUserGroupsByGroup.sql";
		String statement = getSQLFile(filename);
		statement = applyParameters(statement, userId, domainId, groupId);
		return execQuery(statement, ArrayList.class, UserGroupExtBean.class);
	}
	
	// Save User-Groups
	public void saveUserGroups(List<UserGroupBean> beans, Long userId, Long groupId) throws SQLException {
		List<UserGroupBean> deletes = new ArrayList<>();
		List<UserGroupBean> inserts = new ArrayList<>();
		for (int i = 0; i < beans.size(); i++) {
			UserGroupBean bean = beans.get(i);
			Long key = (userId != null) ? bean.getUserId() 
					 : (groupId != null) ? bean.getGroupId()
					 : null;
			if ((key != null) && (bean.getUserGroupId() == null))
				inserts.add(bean);
			else if ((key == null) && (bean.getUserGroupId() != null)) { 
				deletes.add(bean);
				if (userId != null) bean.setUserId(userId);
				else if (groupId != null) bean.setGroupId(groupId);
			}
		}
		if (deletes.size() > 0) delete(deletes);
		if (inserts.size() > 0) save(inserts);
	}
	
	// Get User-Roles
	public List<UserRoleExtBean> getUserRoles(Long userId, Long domainId, Long roleId, boolean filterByDomain) throws SQLException {
		String filename = (userId != null) ? "getUserRolesByUser.sql" : "getUserRolesByRole.sql";
		String statement = getSQLFile(filename);
		String filter = "AND EXISTS (SELECT dr.role_name FROM domain_role dr WHERE dr.domain_id = {1} AND dr.role_id = r.role_id) ";
		filter = applyParameters(filter, domainId);
		statement = applyParameters(statement, userId, roleId, filterByDomain ? filter : "");
		return execQuery(statement, ArrayList.class, UserRoleExtBean.class);
	}
	
	// Save User-Roles
	public void saveUserRoles(List<UserRoleExtBean> beans, Long userId, Long roleId) throws SQLException {
		List<UserRoleExtBean> deletes = new ArrayList<>();
		List<UserRoleExtBean> inserts = new ArrayList<>();
		
		for (int i = 0; i < beans.size(); i++) {
			UserRoleExtBean bean = beans.get(i);
			Long key = (userId != null) ? bean.getUserId() 
					 : (roleId != null) ? bean.getRoleId()
					 : null;
			if ((key != null) && (bean.getUserRoleId() == null))
				inserts.add(bean);
			else if ((key == null) && (bean.getUserRoleId() != null)) { 
				deletes.add(bean);
				if (userId != null) bean.setUserId(userId);
				else if (roleId != null) bean.setRoleId(roleId);
			}
		}
		if (deletes.size() > 0) delete(deletes);
		if (inserts.size() > 0) save(inserts);
	}
	
	// Get User-Domains
	public List<UserDomainBean> getUserDomains(String userid, Long domainId) throws SQLException {
		String filename = (userid != null) ? "getUserDomainsByUser.sql" : "getUserDomainsByDomain.sql";
		String statement = getSQLFile(filename);
		statement = applyParameters(statement, userid, domainId);
		return execQuery(statement, ArrayList.class, UserDomainBean.class);
	}
	
	// Save User-Domains
	public void saveUserDomains(List<UserDomainBean> beans, String userid, Long domainId) throws SQLException {
		List<UserDomainBean> deletes = new ArrayList<>();
		List<UserDomainBean> inserts = new ArrayList<>();
		
		for (int i = 0; i < beans.size(); i++) {
			UserDomainBean bean = beans.get(i);
			Object key = (userid != null) ? bean.getUserid() : bean.getDomainId();
			
			if ((key != null) && (bean.getUpdatedDts() == null))
				inserts.add(bean);
			else if ((key == null) && (bean.getUpdatedDts() != null)) { 
				deletes.add(bean);
				if (userid != null) bean.setUserid(userid);
				else bean.setDomainId(domainId);
			}
		}
		
		if (deletes.size() > 0) delete(deletes);
		if (inserts.size() > 0) save(inserts);
	}
	
	// Get Domain-Roles
	public List<DomainRoleBean> getDomainRoles(Long domainId, Long roleId) throws SQLException {
		String filename = (domainId != null) ? "getDomainRolesByDomain.sql" : "getDomainRolesByRole.sql";
		String statement = getSQLFile(filename);
		statement = applyParameters(statement, domainId, roleId);
		return execQuery(statement, ArrayList.class, DomainRoleBean.class);
	}
	
	// Save Domain-Roles
	public void saveDomainRoles(List<DomainRoleBean> beans, Long domainId, Long roleId) throws SQLException {
		List<DomainRoleBean> deletes = new ArrayList<>();
		List<DomainRoleBean> inserts = new ArrayList<>();
		
		for (DomainRoleBean bean : beans) {
			Object key = (domainId != null) ? bean.getDomainId() : bean.getRoleId();
			
			if ((key != null) && (bean.getDomainRoleId() == null))
				inserts.add(bean);
			else if ((key == null) && (bean.getDomainRoleId() != null)) { 
				deletes.add(bean);
				if (domainId != null) bean.setDomainId(domainId);
				else bean.setRoleId(roleId);
			}
		}
		
		if (deletes.size() > 0) delete(deletes);
		if (inserts.size() > 0) save(inserts);
	}
	
	// Get Group-Roles
	public List<GroupRoleExtBean> getGroupRoles(Long groupId, Long roleId, Long domainId) throws SQLException {
		String filename = (groupId != null) ? "getGroupRolesByGroup.sql" : "getGroupRolesByRole.sql";
		String statement = getSQLFile(filename);
		String filter = "AND EXISTS (SELECT dr.role_id FROM domain_role dr WHERE dr.domain_id = {1} AND dr.role_id = r.role_id) ";
		filter = applyParameters(filter, domainId);
		statement = applyParameters(statement, groupId, roleId, domainId != null ? filter : "");
		return execQuery(statement, ArrayList.class, GroupRoleExtBean.class);
	}
	
	// Save Group-Roles
	public void saveGroupRoles(List<GroupRoleBean> beans, Long groupId, Long roleId) throws SQLException {
		List<GroupRoleBean> deletes = new ArrayList<>();
		List<GroupRoleBean> inserts = new ArrayList<>();
		
		for (int i = 0; i < beans.size(); i++) {
			GroupRoleBean bean = beans.get(i);
			Object key = (groupId != null) ? bean.getGroupId() : bean.getRoleId();
			
			if ((key != null) && (bean.getGroupRoleId() == null))
				inserts.add(bean);
			else if ((key == null) && (bean.getGroupRoleId() != null)) { 
				deletes.add(bean);
				if (groupId != null) 
					bean.setGroupId(groupId);
				else 
					bean.setRoleId(roleId);
			}
		}
		
		if (deletes.size() > 0) delete(deletes);
		if (inserts.size() > 0) save(inserts);
	}

	// Get Portlet-Roles
	public List<PortletRoleExtBean> getPortletRoles(String roleName, Long portletId) throws SQLException {
		String filename = (roleName != null) ? "getPortletRolesByRole.sql" : "getPortletRolesByPortlet.sql";
		String statement = getSQLFile(filename);
		statement = applyParameters(statement, roleName, portletId);
		return execQuery(statement, ArrayList.class, PortletRoleExtBean.class);
	}
	
	// Save Portlet-Roles
	public void savePortletRoles(List<PortletRoleExtBean> beans, Long roleId, Long portletId) throws SQLException {
		List<PortletRoleExtBean> deletes = new ArrayList<>();
		List<PortletRoleExtBean> inserts = new ArrayList<>();
		
		for (PortletRoleExtBean bean : beans) {
			Object key = (roleId != null) ? bean.getRoleId() : bean.getPortletId();
			
			if ((key != null) && (bean.getCreatedDts() == null))
				inserts.add(bean);
			else if ((key == null) && (bean.getCreatedDts() != null)) { 
				deletes.add(bean);
				if (roleId != null) bean.setRoleId(roleId);
				else bean.setPortletId(portletId);
			}
		}
		
		if (deletes.size() > 0) delete(deletes);
		if (inserts.size() > 0) save(inserts);
	}
	
	/* Desktop Menu (Home Page) Support */
	public List<DesktopExtBean> getAvailableDesktops(Long userId) throws SQLException {
        String statement = getSQLFile("getAvailableDesktops.sql"); 
		statement = applyParameters(statement, userId);
		return execQuery(statement, ArrayList.class, DesktopExtBean.class);
	}
	
	// Dec[rement] Desktop Links
	public int decDesktopLinks(DesktopLinkBean bean) throws SQLException {
		String statement = getSQLFile("decDesktopLinks.sql");
		statement = applyParameterBean(statement, bean);
		return execUpdate(statement);
	}
	
	// Dec[rement] Theme Links
	public int decThemeLinks(ThemeLinkBean bean) throws SQLException {
		String statement = getSQLFile("decThemeLinks.sql");
		statement = applyParameterBean(statement, bean);
		return execUpdate(statement);
	}

	// Swap Desktop Links
	public int[] swapDesktopLinks(Long desktopId, Long sequenceA, Long sequenceB) throws SQLException {
		String statement = getSQLFile("updateDesktopLinkSequence.sql");
		String[] statements = new String[3];
		statements[0] = applyParameters(statement, desktopId,        -1, sequenceA);
		statements[1] = applyParameters(statement, desktopId, sequenceA, sequenceB);
		statements[2] = applyParameters(statement, desktopId, sequenceB,        -1);
		return execUpdate(statements);
	}
	
	// Swap Desktop Links
	public int[] swapThemeLinks(Long themeId, Long sequenceA, Long sequenceB) throws SQLException {
		String statement = getSQLFile("updateThemeLinkSequence.sql");
		String[] statements = new String[3];
		statements[0] = applyParameters(statement, themeId,        -1, sequenceA);
		statements[1] = applyParameters(statement, themeId, sequenceA, sequenceB);
		statements[2] = applyParameters(statement, themeId, sequenceB,        -1);
		return execUpdate(statements);
	}
	
	// Get Links
	public List<LinkBean> getLinks(Long userId) throws SQLException {
		String statement = getSQLFile("getLinks.sql");
		statement = applyParameters(statement, userId);
		return execQuery(statement, ArrayList.class, LinkBean.class);
	}
	
	// Get Link-Roles
	public List<LinkRoleBean> getLinkRoles(Long linkId) throws SQLException {
		String statement = getSQLFile("getLinkRoles.sql");
		statement = applyParameters(statement, linkId);
		return execQuery(statement, ArrayList.class, LinkRoleBean.class);
	}
	
	// Save Link-Roles
	public void saveLinkRoles(List<LinkRoleBean> beans, Long linkId) throws SQLException {
		List<LinkRoleBean> deletes = new ArrayList<>();
		List<LinkRoleBean> inserts = new ArrayList<>();
		
		for (int i = 0; i < beans.size(); i++) {
			LinkRoleBean bean = beans.get(i);
			Long key = bean.getLinkId();
			
			if ((key != null) && (bean.getUpdatedDts() == null))
				inserts.add(bean);
			else if ((key == null) && (bean.getUpdatedDts() != null)) { 
				deletes.add(bean);
				bean.setLinkId(linkId);
			}
		}
		
		if (deletes.size() > 0) delete(deletes);
		if (inserts.size() > 0) save(inserts);
	}
	
	/**
	 * Get the userId for the given entered domainUsername.  The domainUsername assumed
	 * by this method is that entered by the user in the Login dialog.  This can be a 
	 * username with or without a domain name (without assumes the "default" domain), 
	 * or an alias.<br/>
	 * <br/>
	 * Order of operation:<br/>
	 * 1 - Check for matching alias<br/>
	 * 2 - If missing domain, assume "default" domain<br/>
	 * 3 - Check for matching username/domain combination.
	 * @param username
	 * @return
	 */
	public Long getUserId(String domainUsername) throws SQLException {
		String statement = """
				SELECT user_id
				  FROM user
				 WHERE alias = {1}
				""";
		statement = applyParameters(statement, domainUsername);
		Long userId = execQuery(statement, Long.class);
		if (userId != null)
			return userId;
		String username = AuthenticationUtil.getUsername(domainUsername);
		String domainName = AuthenticationUtil.getDomainName(domainUsername);
		statement = """
				SELECT u.user_id
				  FROM user u
				  JOIN domain d
				    ON d.domain_id = u.domain_id
				 WHERE u.username = {1}
				   AND d.domain_name = {2}
				""";
		statement = applyParameters(statement, username, domainName);
		return execQuery(statement, Long.class);
	}
	
	public Long getDomainId(String domainName) throws SQLException {
		String statement = "SELECT domain_id FROM domain WHERE domain_name = {1}";
		statement = applyParameters(statement, domainName);
		return execQuery(statement, Long.class);
	}
	
	public String getDomainName(Long domainId) throws SQLException {
		String statement = "SELECT domain_name FROM domain WHERE domain_id = {1}";
		statement = applyParameters(statement, domainId);
		return execQuery(statement, String.class);
	}
	
	public Map<String,String> getDomains() throws SQLException {
		String statement = "SELECT domain_id, domain_name FROM domain";
		return execQuery(statement, LinkedHashMap.class);
	}
	
	public Map<String,String> getRoles() throws SQLException {
		String statement = "SELECT role_name, role_name FROM role ORDER BY role_name";
		return execQuery(statement, LinkedHashMap.class);
	}
	
	public Map<String,String> getThemes() throws SQLException {
		return getThemes(null);
	}
	
	public Map<String,String> getThemes(Long excludeThemeId) throws SQLException {
		String statement = "SELECT theme_id, theme_name FROM theme";
		if (excludeThemeId != null)
			statement += applyParameters(" WHERE theme_id != {1}", excludeThemeId);
		return execQuery(statement, LinkedHashMap.class);
	}
	
	public void deleteDescendantGroups(Long groupId) throws SQLException {
		String statement = "DELETE FROM `group` WHERE lineage LIKE '% {1} %'";
		statement = applyParameters(statement, groupId);
		execUpdate(statement);
	}
	
	public Map<String,String> getPasswordHistory(Long userId) throws SQLException {
		String statement = "SELECT password, password_history_id FROM password_history WHERE user_id = {1}";
		statement = applyParameters(statement, userId);
		return execQuery(statement, LinkedHashMap.class);
	}
	
	/**
	 * Update password history by adding the new password, and deleting older passwords.  The most
	 * recent x messages are retained, where x = count.
	 * @param userId
	 * @param newPassword
	 * @param count
	 * @throws SQLException
	 */
	public void updatePasswordHistory(Long userId, String newPassword, int count) throws SQLException {
		String[] statements = {
			applyParameters("""
			DELETE FROM password_history
			 WHERE user_id = {1}
			   AND password_history_id <
			       (SELECT MIN(password_history_id)
					  FROM (SELECT password_history_id
							  FROM (SELECT password_history_id
									  FROM password_history
									 WHERE user_id = {1}
									 ORDER BY password_history_id DESC) x
							 LIMIT {2}) y)
			""", userId, count - 1),
			applyParameters("""
			INSERT INTO password_history
			   (user_id, password, created_by, created_dts)
			VALUES
			   ({1}, {2},  
			    (SELECT CONCAT(u.username, '@', d.domain_name)
			       FROM user u
			       JOIN domain d
			         ON d.domain_id = u.domain_id
			      WHERE u.user_id = {1}),
			    NOW())
			""", userId, newPassword)
		};
		execUpdate(statements);
	}
	
	/**
	 * Get the most recent validation code for the userId.  This means that even if an older
	 * validation code has not yet expired, it is invalid because it is not the latest.
	 * @param userId
	 * @return
	 * @throws SQLException
	 */
	public String getValidationCode(Long userId) throws SQLException {
		String statement = """
				SELECT validation_code
				  FROM validation_code
				 WHERE user_id = {1}
				   AND expire_dts > NOW()
				   AND validation_code_id =
				       (SELECT MAX(validation_code_id)
				          FROM validation_code
				         WHERE user_id = {1})
				""";
		statement = applyParameters(statement, userId);
		return execQuery(statement, String.class);		
	}
	
	/**
	 * Insert a new validation code for the specified userId, while also deleting any expired codes.
	 * @param userId
	 * @param validationCode
	 * @throws SQLException
	 */
	public void updateValidationCode(Long userId, String validationCode) throws SQLException {
		String[] statements = {
			"""
			DELETE FROM validation_code 
			 WHERE expire_dts < NOW()
			""",
			"""
			INSERT INTO validation_code 
			   (user_id, validation_code, expire_dts, created_by, created_dts) 
			VALUES 
			   ({1}, {2}, DATE_ADD(NOW(), INTERVAL 5 MINUTE), '[SYSTEM]', NOW())
			"""
		};
		statements[1] = applyParameters(statements[1], userId, validationCode);
		execUpdate(statements);
	}
	
	public boolean canReset(String userid) throws SQLException {
		int dPos = userid.indexOf("@");
        String _domain = dPos < 0 ? "default" : userid.substring(dPos + 1);
		String statement = "SELECT pwd_allow_reset FROM domain WHERE domain_name = {1}";
		statement = applyParameters(statement, _domain);
		String result = execQuery(statement, String.class);
		return Data.nvl(result).equals("Y");
	}
	
	public Map<String,String> getGroups(Long domainId, String userid) throws SQLException {
		String statement = null;
		if (userid == null) {
			statement = "SELECT group_id, CONCAT(REPEAT('- ', LENGTH(TRIM(lineage)) - LENGTH(TRIM(REPLACE(lineage, ' ', '')))), group_name) AS group_name " +
				             "FROM `group` g ";
			if (domainId != null)
				statement += "WHERE domain_id = {1} ";
		}
		else
			statement = "SELECT g.group_id, CONCAT(REPEAT('- ', LENGTH(TRIM(g.lineage)) - LENGTH(TRIM(REPLACE(g.lineage, ' ', '')))), g.group_name) AS group_name " +
		                  "FROM `group` g JOIN user_group u " +
		                    "ON g.group_id = u.group_id " +
		                   "AND g.domain_id = u.domain_id " +
		                   "AND u.userid = {2} " +
		                 "WHERE g.domain_id = {1} ";
		statement += "ORDER BY get_group_sort(g.group_id)";
		statement = applyParameters(statement, domainId, userid);
		return execQuery(statement, LinkedHashMap.class);
	}
	
	public Map<String,String> getNewsGroups(Long domainId, String userid) throws SQLException {
		String statement = getSQLFile("getNewsGroups.sql");
		statement = applyParameters(statement, userid, domainId, userid);
		return execQuery(statement, LinkedHashMap.class);
	}
	
	public String getThemeName(Long themeId) throws SQLException {
		String statement = "SELECT theme_name " +
				             "FROM theme " +
				            "WHERE theme_id = {1}";
		statement = applyParameters(statement, themeId);
		return execQuery(statement, String.class);
	}
	
	public Long getThemeId(String themeName) throws SQLException {
		String statement = "SELECT theme_id " +
				             "FROM theme " +
				            "WHERE LOWER(theme_name) = {1}";
		statement = applyParameters(statement, themeName);
		return execQuery(statement, Long.class);
	}
}
