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
package com.roth.servlet;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import com.roth.base.log.Log;
import com.roth.base.util.Data;
import com.roth.portal.db.PortalUtil;
import com.roth.portal.model.DomainBean;
import com.roth.portal.model.UserExtBean;
import com.roth.portal.model.UserGroupBean;
import com.roth.portal.model.UserGroupExtBean;
import com.roth.portal.model.UserGroupTreeNode;
import com.roth.portal.model.UserPropertyBean;
import com.roth.portal.model.UserRoleExtBean;
import com.roth.realm.RothRealm;
import com.roth.servlet.annotation.ActionServletSecurity;
import com.roth.servlet.annotation.Navigation;
import com.roth.servlet.annotation.SimpleAction;

import jakarta.servlet.annotation.WebServlet;

@WebServlet(urlPatterns = "/User/*")
@ActionServletSecurity(roles = {"SecurityAdmin", "DomainAdmin"})
@Navigation(contextPath = "/configuration",
		    simpleActions = { @SimpleAction(name = "begin", action = "load") })
public class User extends ActionServlet {
	private static final long serialVersionUID = 1L;
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "/configuration/index.jsp"),
			             @Forward(name = "ajax", path = "_list.jsp") },
			responses = { @Response(name = FAILURE, httpStatusCode = 500) })
	public String load(ActionConnection conn) {
		try { 
			conn.getRequest().setAttribute("tabpage", "user");
			PortalUtil util = new PortalUtil();
			boolean securityAdmin = conn.getRequest().isUserInRole("SecurityAdmin");
			String where = securityAdmin ? "username != 'anonymous'" : util.applyParameters("username != 'anonymous' AND domain_id = {1}", util.getDomainId(conn.getDomainName()));
			
			Long domainId = conn.getLong("fDomainId");
			String username = conn.getString("fUserid");
			String name = conn.getString("fName");
			String fActive = conn.getString("fActive", "Y");
			String fLocked = conn.getString("fLocked", "YN");
			
			if (domainId != null)
				where += util.applyParameters(" AND domain_id = {1}", domainId);
			if (!Data.isEmpty(username))
			    where += util.applyParameters(" AND username LIKE '%{sql: 1}%'", username);
			if (!Data.isEmpty(name))
				where += util.applyParameters(" AND name LIKE '%{sql: 1}%'", name);
			where += " AND active IN (%s)".formatted(fActive.chars().mapToObj(c -> "'%s'".formatted((char)c)).collect(Collectors.joining(", "))); 
			where += " AND locked IN (%s)".formatted(fLocked.chars().mapToObj(c -> "'%s'".formatted((char)c)).collect(Collectors.joining(", ")));
			putBean(util.getList(UserExtBean.class, where), "users", "request", conn);
			putBean(util.getDomains(), "domains", "request", conn);
			putBean(fActive, "fActive", conn);
			putBean(fLocked, "fLocked", conn);
		} 
		catch (Exception e) { return returnLogException(e, conn, FAILURE); }
		return isCallingActionName("begin", conn) ? SUCCESS : "ajax";
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "_edit.jsp") },
			responses = { @Response(name = FAILURE, httpStatusCode = 500) })
	public String edit(ActionConnection conn) {
		try {
			Long userId = conn.getLong("userId");
			Long domainId = conn.getLong("domainId");
			String username = conn.getString("username");
			PortalUtil util = new PortalUtil();
			boolean securityAdmin = conn.getRequest().isUserInRole("SecurityAdmin");
			// If not a securityAdmin, then they only have access to their own domain.
			if (!securityAdmin)
				domainId = conn.getDomainId();
			if (userId != null) {
				String filter = util.applyParameters("user_id = {1}", userId);
				UserExtBean user = util.get(UserExtBean.class, filter);
				putBean(user, "user", "request", conn);
			}
			else if (username != null) {
				String filter = util.applyParameters("username = {1} AND domain_id = {2}", username, domainId);
				UserExtBean user = util.get(UserExtBean.class, filter);
				putBean(user, "user", "request", conn);
			}
			putBean(util.getDomains(), "domains", "request", conn);
			putBean(util.getDomainId(conn.getDomainName()), "domainId", "request", conn);
			DomainBean d = util.get(DomainBean.class, util.applyParameters("domain_id = {1}", domainId));
			putBean(d == null ? null : d.getPwdShelfLife(), "pwdShelfLife", "request", conn);
		}
		catch (SQLException e) { return returnLogException(e, conn, FAILURE, "Error loading user:<br/>", true); }
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, action = "load") },
			responses = { @Response(name = FAILURE, httpStatusCode = 500) })
	@Post(beans = { @Bean(name = "user", beanClass = UserExtBean.class, scope = "request") })
	public String save(ActionConnection conn) {
		try { 
			UserExtBean user = getBean(0, conn);
			PortalUtil util = new PortalUtil();
			boolean securityAdmin = conn.getRequest().isUserInRole("SecurityAdmin");
			// The SecurityAdmin role allows the assignment of all domains, but the DomainAdmin role limits the domain to that of the current user.
			if (!securityAdmin) 
				user.setDomainId(util.getDomainId(conn.getDomainName()));
			String passwordNew = conn.getString("passwordNew");
			if (!Data.isEmpty(passwordNew))
				user.setPassword(RothRealm.digest(passwordNew, "SHA3-512"));
			if (user.getUserId() == null)
				user.setActive("Y");
			util.saveWithMerge(user);
		}
		catch (SQLException e) { return returnLogException(e, conn, FAILURE, "Error saving user:<br/>", true); }
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, action = "load"),
			             @Forward(name = "return", path = "/configuration/index.jsp") },
			responses = { @Response(name = FAILURE, httpStatusCode = 500),
			              @Response(name = "admin", httpStatusCode = 403, message = "The 'admin' user cannot be deleted.") })
	public String delete(ActionConnection conn) {
		try { 
			PortalUtil util = new PortalUtil();
			String where = util.applyParameters("user_id = {1}", conn.getLong("userId"));
			UserExtBean user = util.get(UserExtBean.class, where);
			if (user.getUsername().equals("admin") && user.getDomainId() == 1)
				return "admin";
			new PortalUtil().delete(user); 
		}
		catch (SQLException e) { return returnLogException(e, conn, FAILURE, "Error deleting user:<br/>", true); }
    	return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, action = "edit") },
			responses = { @Response(name = FAILURE, httpStatusCode = 500) })
	public String toggleActive(ActionConnection conn) {
		try { 
			PortalUtil util = new PortalUtil();
			String where = util.applyParameters("user_id = {1}", conn.getLong("userId"));
			UserExtBean user = util.get(UserExtBean.class, where);
			user.setActive("Y".equals(Data.nvl(user.getActive(), "Y")) ? "N" : "Y");
			util.save(user); 
		}
		catch (SQLException e) { return returnLogException(e, conn, FAILURE, "Error toggling active:<br/>", true); }
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "__groups.jsp") },
			responses = { @Response(name = FAILURE, httpStatusCode = 500) })
	public String loadGroups(ActionConnection conn) {
		try { 
			Long userId = conn.getLong("userId");
			Long domainId = conn.getLong("domainId");
			List<UserGroupExtBean> groups = new PortalUtil().getUserGroups(userId, domainId, null);
			if (groups != null) {
				List<UserGroupTreeNode> nodes = groups.stream().map(e -> new UserGroupTreeNode(e)).collect(Collectors.toList());
				for (UserGroupTreeNode nodei : nodes) {
					if (nodei.getTreeNode().getLevel() > 0)
						for (UserGroupTreeNode nodej : nodes) {
							if (nodej.getTreeNode().getLevel() == 0)
								nodej.getTreeNode().addChild(nodei.getTreeNode());
						}
				}
				putBean(nodes, "userGroups", conn);
			}
		} 
		catch (SQLException e) { return returnLogException(e, conn, FAILURE, "Error loading groups:<br/>", true); }
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, action = "loadGroups") })
	@Post(beans = { @Bean(name = "userGroups", scope = "request", beanClass = UserGroupBean.class, typeClass = ArrayList.class) })
	public String saveGroups(ActionConnection conn) {
		ArrayList<UserGroupBean> beans = getBean(0, conn);
		Long userId = conn.getLong("userId");
		for (int i = 0; i < beans.size(); i++)
			beans.get(i).setCreatedBy(conn.getRequest().getUserPrincipal().getName());
		try { new PortalUtil().saveUserGroups(beans, userId, null); }
		catch (SQLException e) { return returnLogException(e, conn, FAILURE, "Error saving groups:<br/>", true); }
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "__roles.jsp") })
    public String loadRoles(ActionConnection conn) {
		Long userId = conn.getLong("userId");
		Long domainId = conn.getLong("domainId");
		try { 
			PortalUtil util = new PortalUtil();
			boolean filterByDomain = !conn.getRequest().isUserInRole("SecurityAdmin");
			conn.getRequest().setAttribute("userRoles", util.getUserRoles(userId, domainId, null, filterByDomain)); 
		} 
		catch (SQLException e) { return returnLogException(e, conn, FAILURE, "Error loading roles:<br/>", true); }
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, action = "loadRoles") })
	@Post(beans = { @Bean(name = "userRoles", scope = "request", beanClass = UserRoleExtBean.class, typeClass = ArrayList.class) })
	public String saveRoles(ActionConnection conn) {
		ArrayList<UserRoleExtBean> beans = getBean(0, conn);
		Long userId = conn.getLong("userId");
		for (int i = 0; i < beans.size(); i++)
			beans.get(i).setCreatedBy(conn.getRequest().getUserPrincipal().getName());
		try { new PortalUtil().saveUserRoles(beans, userId, null); }
		catch (SQLException e) { return returnLogException(e, conn, FAILURE, "Error saving roles:<br/>", true); }
    	return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "__properties.jsp") })
    public String loadProperties(ActionConnection conn) {
        Long userId = conn.getLong("userId");
        try {
        	PortalUtil util = new PortalUtil();
        	String filter = util.applyParameters("user_id = {1}", userId);
        	conn.getRequest().setAttribute("userProperties", util.getList(UserPropertyBean.class, filter)); 
        } 
        catch (SQLException e) { return returnLogException(e, conn, FAILURE, "Error loading properties:<br/>", true); }
        return SUCCESS;
    }
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "___editproperty.jsp") })
    public String editProperty(ActionConnection conn) {
        Long userId = conn.getLong("userId");
        String propertyName = conn.getRequest().getParameter("propertyName");
        if (propertyName != null)
            try { 
            	PortalUtil util = new PortalUtil();
                String filter = util.applyParameters("user_id = {1} AND property_name = {2}", userId, propertyName);
                putBean(util.get(UserPropertyBean.class, filter), "userProperty", "request", conn); 
            }
        	catch (SQLException e) { Log.logException(e, conn.getDomainUsername()); }
        else {
            UserPropertyBean bean = new UserPropertyBean();
            bean.setUserId(userId);
            putBean(bean, "userProperty", "request", conn);
        }
        return SUCCESS;
    }
    
    @Action(forwards = { @Forward(name = SUCCESS, action = "loadProperties") })
    @Post(beans = { @Bean(name = "userProperty", scope = "request", beanClass = UserPropertyBean.class) })
    public String saveProperty(ActionConnection conn) throws SQLException {
        UserPropertyBean bean = getBean(0, conn);
        new PortalUtil().save(bean);
        return SUCCESS;
    }
    
    @Action(forwards = { @Forward(name = SUCCESS, action = "loadProperties") })
    @Post(beans = { @Bean(name = "userProperty", scope = "request", beanClass = UserPropertyBean.class) })
    public String deleteProperty(ActionConnection conn) throws SQLException {
        UserPropertyBean bean = getBean(0, conn);
        new PortalUtil().delete(bean);
        return SUCCESS;
    }
}
