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

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.roth.base.log.Log;
import com.roth.base.util.Data;
import com.roth.groupadmin.db.GroupAdminUtil;
import com.roth.portal.db.PortalUtil;
import com.roth.portal.model.UserDomainBean;
import com.roth.portal.model.UserExtBean;
import com.roth.portal.model.UserGroupExtBean;
import com.roth.portal.model.UserGroupTreeNode;
import com.roth.portal.model.UserRoleExtBean;
import com.roth.servlet.annotation.ActionServletSecurity;

import jakarta.servlet.annotation.WebServlet;

@WebServlet(urlPatterns = "/GroupAdmin/*")
@ActionServletSecurity(roles = "GroupAdmin")
public class GroupAdmin extends ActionServlet {
	private static final long serialVersionUID = 1L;

	protected String setToCsv(Set<String> set) {
	    String result = "";
	    Iterator<String> i = set.iterator();
	    while (i.hasNext()) result += (Data.isEmpty(result) ? "" : ",") + i.next();
	    return result;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "_index.jsp"),
	                     @Forward(name = "reload", path = "_users.jsp") })
	public String begin(ActionConnection conn) {
	    try {
	    	GroupAdminUtil util = new GroupAdminUtil();
	        putBean(conn.getDomainName(), "domainName", "request", conn);
	    	List<UserExtBean> users = util.getList(UserExtBean.class, util.applyParameters("domain_id = {1} AND protect = 'N'", conn.getDomainId()));
	        putBean(users, "users", "request", conn);
	    }
	    catch (SQLException e) { e.printStackTrace(); }
	    return Data.nvl(getCallingActionName(conn)).equals("save") ? "reload" : SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, path = "user/_edit.jsp") })
	public String edit(ActionConnection conn) {
	    try {
	        GroupAdminUtil util = new GroupAdminUtil();
	        Long userId = conn.getLong("userId");
	        // Strengthened filter in case the user tries to do something nefarious with the URL and userId parameter.  This will ensure that they can only access users in their own domain and that are not protected.
	        String filter = util.applyParameters("user_id = {1} AND domain_id = {2} AND protect = 'N'", userId, conn.getDomainId());
	        UserExtBean user = util.get(UserExtBean.class, filter); 
	        if (user == null) {
	        	user = new UserExtBean();
	        	user.setDomainId(conn.getDomainId());
	        }
	        putBean(user, "user", "request", conn);
	    }
	    catch (SQLException e) { e.printStackTrace(); }
	    return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, action = BEGIN) },
	        responses = { @Response(name = "failure", httpStatusCode = 500) })
	@Post(beans = { @Bean(name = "user", beanClass = UserExtBean.class) })
    public String save(ActionConnection conn) {
	    UserExtBean user = getBean(0, conn);
        try {
            GroupAdminUtil util = new GroupAdminUtil();
            boolean isNew = user.getUserId() == null;
            if (isNew) {
				user.setDomainId(conn.getDomainId()); // Enforce domain to prevent nefarious users from trying to create users in other domains.
				user.setProtect("N"); // Enforce protect to prevent nefarious users from trying to create protected users.
			}
            else {
            	// This will produce an error if the user tries to update a user that is not in their domain or that is protected, which is the desired behavior.  
            	// This will also ensure that they cannot change the domain or protect status of the user.
                UserExtBean bean = util.get(UserExtBean.class, util.applyParameters("user_id = {1} AND domain_id = {2} AND protect = 'N'", user.getUserId(), conn.getDomainId()));
                bean.setName(user.getName());
                bean.setEmailWork(user.getEmailWork());
                bean.setPhoneCell(user.getPhoneCell());
                bean.setPhoneWork(user.getPhoneWork());
                if (user.getPassword() != null) 
                	bean.setPassword(user.getPassword());
                user = bean;
            }
            user.setUpdatedBy(conn.getDomainUsername());
            util.save(user);
        }
        catch (SQLException e) { 
            String errorMessage = "<span>An unknown error has occurred.</span>";
            if (e.getMessage().contains("Duplicate entry")) 
                errorMessage = "<span>A user with the specified ID already exists.</span>";
            else 
                Log.logException(e, conn.getDomainUsername());
            try { 
                conn.getResponse().getWriter().write(errorMessage); 
                return "failure"; 
            }
            catch (IOException e2) { 
            	Log.logException(e2, conn.getDomainUsername()); 
            }
        }
        return SUCCESS;
    }
	
	@Action(forwards = { @Forward(name = SUCCESS, action = BEGIN) })
    public String delete(ActionConnection conn) {
	    // Hmmm... probably dont' want to do this here...
        return SUCCESS;
    }
	
	// ------- Domains -------
	@Action(forwards = { @Forward(name = SUCCESS, path = "user/__domains.jsp") })
    public String loadDomains(ActionConnection conn) {
		String userid = conn.getString("userid");
		try { conn.getRequest().setAttribute("userDomains", new GroupAdminUtil().getUserDomains(userid, conn.getDomainUsername())); } 
		catch (Exception e) { Log.logException(e, conn.getDomainUsername()); }
		return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, action = "loadDomains") })
	@Post(beans = { @Bean(name = "userDomains", scope = "request", beanClass = UserDomainBean.class, typeClass = ArrayList.class) })
	public String saveDomains(ActionConnection conn) {
		ArrayList<UserDomainBean> beans = getBean(0, conn);
		String userid = conn.getString("userid");
		for (int i = 0; i < beans.size(); i++)
			beans.get(i).setUpdatedBy(conn.getDomainUsername());
		try { new PortalUtil().saveUserDomains(beans, userid, null); }
		catch (SQLException e) { Log.logException(e, conn.getDomainUsername()); }
    	return SUCCESS;
	}
	
	// ------- Groups --------
	@Action(forwards = { @Forward(name = SUCCESS, path = "user/__groups.jsp") })
	public String loadGroups(ActionConnection conn) {
	    try {
	        GroupAdminUtil util = new GroupAdminUtil();
	        putBean(util.getGroups(conn.getUserId()), "groups", "request", conn);
	        String userid = conn.getString("userid");
	        
	        List<UserGroupExtBean> groups = util.getUserGroups(conn.getDomainUsername(), userid);
	        List<UserGroupTreeNode> nodes = groups.stream().map(e -> new UserGroupTreeNode(e)).collect(Collectors.toList());
	        
			if (groups != null)
				for (UserGroupTreeNode nodei : nodes) {
				    if (nodei.getTreeNode().getLevel() > 0)
				    	for (UserGroupTreeNode nodej : nodes) {
				    		if (nodej.getTreeNode().getLevel() == 0)
				    			nodej.getTreeNode().addChild(nodei.getTreeNode());
				    	}
				}
			putBean(groups, "userGroups", "request", conn);
	    }
	    catch (SQLException e) { e.printStackTrace(); }
	    return SUCCESS;
	}
	
	@Action(forwards = { @Forward(name = SUCCESS, action = "loadGroups") })
    @Post(beans = { @Bean(name = "userGroups", scope = "request", beanClass = UserGroupExtBean.class, typeClass = ArrayList.class) })
    public String saveGroups(ActionConnection conn) {
        ArrayList<UserGroupExtBean> beans = getBean(0, conn);
        Long userId = conn.getLong("userId");
        for (int i = 0; i < beans.size(); i++)
            if (beans.get(i) != null)
                beans.get(i).setCreatedBy(conn.getRequest().getUserPrincipal().getName());
        try { new GroupAdminUtil().saveUserGroups(beans, userId, null); }
        catch (SQLException e) { e.printStackTrace(); }
        return SUCCESS;
    }
	
	// ------- Roles --------
    @Action(forwards = { @Forward(name = SUCCESS, path = "user/__roles.jsp") })
    public String loadRoles(ActionConnection conn) {
        try {
        	GroupAdminUtil util = new GroupAdminUtil();
            LinkedHashMap<String,String> groups = util.getGroups(conn.getUserId());
            String userid = conn.getRequest().getParameter("userid");
            if (groups != null) putBean(util.getUserRoles(setToCsv(groups.keySet()), userid), "userRoles", "request", conn);
        }
        catch (SQLException e) { e.printStackTrace(); }
        return SUCCESS;
    }
    
    @Action(forwards = { @Forward(name = SUCCESS, action = "loadRoles") })
    @Post(beans = { @Bean(name = "userRoles", scope = "request", beanClass = UserRoleExtBean.class, typeClass = ArrayList.class) })
    public String saveRoles(ActionConnection conn) {
        ArrayList<UserRoleExtBean> beans = getBean(0, conn);
        Long userId = conn.getLong("userId");
        for (int i = 0; i < beans.size(); i++)
            beans.get(i).setCreatedBy(conn.getRequest().getUserPrincipal().getName());
        try { new GroupAdminUtil().saveUserRoles(beans, userId, null); }
        catch (SQLException e) { e.printStackTrace(); }
        return SUCCESS;
    }
    
    // ------- Properties --------
    @Action(forwards = { @Forward(name = SUCCESS, path = "user/__properties.jsp") })
    public String loadProperties(ActionConnection conn) {
        return SUCCESS;
    }
}
 