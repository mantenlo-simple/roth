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
import com.roth.jdbc.util.TableUtil;
import com.roth.portal.db.PortalUtil;
import com.roth.portal.model.DomainRoleBean;
import com.roth.portal.model.GroupRoleBean;
import com.roth.portal.model.GroupRoleExtBean;
import com.roth.portal.model.GroupRoleTreeNode;
import com.roth.portal.model.PortletRoleExtBean;
import com.roth.portal.model.RoleBean;
import com.roth.portal.model.RolePropertyBean;
import com.roth.portal.model.UserRoleExtBean;
import com.roth.servlet.annotation.ActionServletSecurity;
import com.roth.servlet.annotation.Navigation;
import com.roth.servlet.annotation.SimpleAction;
import com.roth.tags.el.Util;

import jakarta.servlet.annotation.WebServlet;

@WebServlet(urlPatterns = "/Role/*")
@ActionServletSecurity(roles = "SecurityAdmin")
@Navigation(contextPath = "/configuration",
	        simpleActions = { @SimpleAction(name = "begin", action = "load") })
public class Role extends ActionServlet {
	private static final long serialVersionUID = 1L;

	@Action(forwards = { @Forward(name = "success", path = "/configuration/index.jsp"),
                         @Forward(name = "ajax", path = "_list.jsp") })
    public String load(ActionConnection conn) {
		conn.getRequest().setAttribute("tabpage", "role");
		try {
			PortalUtil util = new PortalUtil();
			String where = "role_name NOT IN ('Anonymous', 'Authenticated')";
			// Filter for roleName (fRoleName)
			String roleName = conn.getString("fRoleName");
			if (roleName != null)
				where += util.applyParameters(" AND role_name LIKE '%{sql: 1}%'", roleName);
			conn.getRequest().setAttribute("roles", util.getList(RoleBean.class, where)); 
		} 
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
		return isCallingActionName("begin", conn) ? "success" : "ajax";
	}
	
	@Action(forwards = { @Forward(name = "success", path = "_edit.jsp") })
	public String edit(ActionConnection conn) {
		RoleBean bean = new RoleBean();
		String roleName = conn.getRequest().getParameter("roleName");
		if (roleName != null)
			try {
				TableUtil util = new TableUtil("roth");
				bean = util.get(RoleBean.class, util.applyParameters("role_name = {1}", roleName)); 
			}
			catch (SQLException e) {
				Log.logException(e, conn.getDomainUsername());
			}
		putBean(bean, "role", "request", conn);
		return "success";
	}
	
	@Action(forwards = { @Forward(name = "success", action = "load") })
	@Post(beans = { @Bean(name = "role", beanClass = RoleBean.class, scope = "request") })
	public String save(ActionConnection conn) {
		RoleBean role = getBean(0, conn);
		try {
			new PortalUtil().save(role);
		}
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
    	return "success";
	}
	
	@Action(forwards = { @Forward(name = "success", action = "load"),
			             @Forward(name = "return", path = "/configuration/index.jsp") },
			responses = { @Response(name = "protected", httpStatusCode = 403, message = "Built-in roles cannot be deleted.") })
	public String delete(ActionConnection conn) {
		RoleBean role = new RoleBean();
		role.setRoleName(conn.getString("roleName"));
		String[] protectedRoles = {"GroupAdmin", "Developer", "DomainAdmin", "ExternalUser", "InternalUser",
				                   "manager-gui", "PortalAdmin", "ReportAdmin", "SecurityAdmin", "SystemAdmin"};
		if (Util.in(role.getRoleName(), protectedRoles)) 
			return "protected";
		try { new PortalUtil().delete(role); }
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
    	return "success";
	}
	
	@Action(forwards = { @Forward(name = "success", path = "__domains.jsp") })
    public String loadDomains(ActionConnection conn) {
		Long roleId = conn.getLong("roleId");
		try { 
			PortalUtil util = new PortalUtil();
			conn.getRequest().setAttribute("roleDomains", util.getDomainRoles(null, roleId));
		} 
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
		return "success";
	}
	
	@Action(forwards = { @Forward(name = "success", action = "loadDomains") })
	@Post(beans = { @Bean(name = "roleDomains", scope = "request", beanClass = DomainRoleBean.class, typeClass = ArrayList.class) })
	public String saveDomains(ActionConnection conn) {
		ArrayList<DomainRoleBean> beans = getBean(0, conn);
		Long roleId = conn.getLong("roleId");
		try { 
			new PortalUtil().saveDomainRoles(beans, null, roleId);
		}
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
    	return "success";
	}
	
	@Action(forwards = { @Forward(name = "success", path = "__users.jsp") })
    public String loadUsers(ActionConnection conn) {
		Long roleId = conn.getLong("roleId");
		try { 
			PortalUtil util = new PortalUtil();
			putBean(util.getUserRoles(null, null, roleId, false), "roleUsers", conn);
			putBean(util.getDomains(), "domains", conn);
		} 
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
		return "success";
	}
	
	@Action(forwards = { @Forward(name = "success", action = "loadUsers") })
	@Post(beans = { @Bean(name = "roleUsers", scope = "request", beanClass = UserRoleExtBean.class, typeClass = ArrayList.class) })
	public String saveUsers(ActionConnection conn) {
		ArrayList<UserRoleExtBean> beans = getBean(0, conn);
		Long roleId = conn.getLong("roleId");
		try { new PortalUtil().saveUserRoles(beans, null, roleId); }
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
    	return "success";
	}
	
	@Action(forwards = { @Forward(name = "success", path = "__groups.jsp") })
    public String loadGroups(ActionConnection conn) {
		Long roleId = conn.getLong("roleId");
		try {
			List<GroupRoleExtBean> groups = new PortalUtil().getGroupRoles(null, roleId, null);
			List<GroupRoleTreeNode> nodes = groups.stream().map(e -> new GroupRoleTreeNode(e)).collect(Collectors.toList());
			
			if (groups != null)
				for (GroupRoleTreeNode nodei : nodes)
				    if (nodei.getTreeNode().getLevel() > 0)
				    	for (GroupRoleTreeNode nodej : nodes)
				    		if (nodej.getTreeNode().getLevel() == 0)
				    			nodej.getTreeNode().addChild(nodei.getTreeNode());
			
			putBean(nodes, "roleGroups", conn);
		} 
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
		return "success";
	}
	
	@Action(forwards = { @Forward(name = "success", action = "loadGroups") })
	@Post(beans = { @Bean(name = "roleGroups", scope = "request", beanClass = GroupRoleBean.class, typeClass = ArrayList.class) })
	public String saveGroups(ActionConnection conn) {
		ArrayList<GroupRoleBean> beans = getBean(0, conn);
		Long roleId = conn.getLong("roleId");
		try { new PortalUtil().saveGroupRoles(beans, null, roleId); }
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
    	return "success";
	}
	
	@Action(forwards = { @Forward(name = "success", path = "__portlets.jsp") })
    public String loadPortlets(ActionConnection conn) {
		String roleName = conn.getRequest().getParameter("roleName");
		try { conn.getRequest().setAttribute("rolePortlets", new PortalUtil().getPortletRoles(roleName, null)); } 
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
		return "success";
	}
	
	@Action(forwards = { @Forward(name = "success", action = "loadPortlets") })
	@Post(beans = { @Bean(name = "rolePortlets", scope = "request", beanClass = PortletRoleExtBean.class, typeClass = ArrayList.class) })
	public String savePortlets(ActionConnection conn) {
		ArrayList<PortletRoleExtBean> beans = getBean(0, conn);
		Long roleId = conn.getLong("roleId");
		try { new PortalUtil().savePortletRoles(beans, roleId, null); }
		catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
    	return "success";
	}
	
	@Action(forwards = { @Forward(name = "success", path = "__properties.jsp") })
    public String loadProperties(ActionConnection conn) {
		Long roleId = conn.getLong("roleId");
        try { 
        	PortalUtil util = new PortalUtil();
        	String filter = util.applyParameters("role_id = {1}", roleId);
        	conn.getRequest().setAttribute("roleProperties", util.getList(RolePropertyBean.class, filter)); 
        } 
        catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
        return "success";
    }
    
    @Action(forwards = { @Forward(name = "success", path = "___editproperty.jsp") })
    public String editProperty(ActionConnection conn) {
    	Long roleId = conn.getLong("roleId");
    	Long rolePropertyId = conn.getLong("rolePropertyId");
        if (rolePropertyId != null)
            try { 
            	PortalUtil util = new PortalUtil();
            	String filter = util.applyParameters("role_property_id = {1}", rolePropertyId);
            	putBean(util.get(RolePropertyBean.class, filter), "roleProperty", "request", conn); 
            }
	        catch (SQLException e) {
				Log.logException(e, conn.getDomainUsername());
			}
        else {
            RolePropertyBean bean = new RolePropertyBean();
            bean.setRoleId(roleId);
            putBean(bean, "roleProperty", "request", conn);
        }
        return "success";
    }
    
    @Action(forwards = { @Forward(name = "success", action = "loadProperties") })
    @Post(beans = { @Bean(name = "roleProperty", scope = "request", beanClass = RolePropertyBean.class) })
    public String saveProperty(ActionConnection conn) {
        RolePropertyBean bean = getBean(0, conn);
        try { new PortalUtil().save(bean); }
        catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
        return "success";
    }
    
    @Action(forwards = { @Forward(name = "success", action = "loadProperties") })
    @Post(beans = { @Bean(name = "roleProperty", scope = "request", beanClass = RolePropertyBean.class) })
    public String deleteProperty(ActionConnection conn) {
        RolePropertyBean bean = getBean(0, conn);
        try { new PortalUtil().delete(bean); }
        catch (SQLException e) {
			Log.logException(e, conn.getDomainUsername());
		}
        return "success";
    }
}
