package com.roth.servlet;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.roth.base.log.Log;
import com.roth.base.util.Data;
import com.roth.base.util.Data.Pad;
import com.roth.base.util.FileHandler;
import com.roth.export.util.JsonUtil;
import com.roth.jdbc.annotation.ConnectionDataSource;
import com.roth.jdbc.model.EnhancedBean;
import com.roth.jdbc.model.StateBean;
import com.roth.jdbc.util.TableUtil;
import com.roth.portal.model.BookBean;
import com.roth.portal.model.DesktopBean;
import com.roth.portal.model.PageBean;
import com.roth.portal.model.PortletBean;
import com.roth.portal.model.PortletRoleBean;
import com.roth.portal.model.RoleBean;
import com.roth.portal.model.ThemeBean;

import jakarta.servlet.ServletContext;

@ConnectionDataSource(jndiName = "roth")
final class RothContextUtil extends TableUtil {
	private static final long serialVersionUID = -6147188822968162293L;
	
	private static final String MESSAGE = "MESSAGE: ";
	private static final String ORIGIN = "com.roth.servlet.RothContextUtil";
	private static final String SYSTEM = "[SYSTEM]";
	
	RothContextUtil() throws SQLException { }

	private static final String[] PROTECTED_ROLES = 
		{"Developer", "DomainAdmin", "ExternalUser", "GroupAdmin", "InternalUser", 
		 "manager-gui", "NewsAdmin", "PortalAdmin", "SecurityAdmin", "SystemAdmin"};
	
	
	void logDelete(String reference) {
		Log.log(MESSAGE, String.format("    Removing %s", reference), ORIGIN, SYSTEM, false, null);
	}
	
	void logInsert(String reference) {
		Log.log(MESSAGE, String.format("      Adding %s", reference), ORIGIN, SYSTEM, false, null);
	}
	
	void logUpdate(String reference) {
		Log.log(MESSAGE, String.format("    Updating %s", reference), ORIGIN, SYSTEM, false, null);
	}
	
	private static Map<Class<? extends EnhancedBean>, String[]> classMap;
	static {
		classMap = new HashMap<>();
		classMap.put(RoleBean.class, new String[] { "role_name" });
		classMap.put(PortletBean.class, new String[] { "portlet_name" });
		classMap.put(BookBean.class, new String[] { "book_name" });
		classMap.put(PageBean.class, new String[] { "book_id", "portlet_id" });
		classMap.put(ThemeBean.class, new String[] { "theme_name" });
		classMap.put(DesktopBean.class, new String[] { "desktop_name" });
	}
	
	private static final String ROLENAME = "roleName";
	private static final String PORTLETNAME = "portletName";
	private static final String BOOKNAME = "bookName";
	private static final String PAGETITLE = "pageTitle";
	private static final String DESKTOPNAME = "desktopName";
	
	private boolean isRemove(EnhancedBean bean) throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		String className = bean.getClass().getName().replace("com.roth.portal.model.", "");
		return switch(className) {
		case "RoleBean" -> getValue(ROLENAME, bean).startsWith("-");
		case "PortletBean" -> getValue(PORTLETNAME, bean).startsWith("-");
		case "BookBean" -> getValue(BOOKNAME, bean).startsWith("-");
		case "PageBean" -> getValue(BOOKNAME, bean).startsWith("-");
		case "DesktopBean" -> getValue(DESKTOPNAME, bean).startsWith("-");
		default -> false;
		};
	}
	
	private void cleanRemove(EnhancedBean bean) throws IllegalArgumentException {
		if (bean instanceof RoleBean role)
			role.setRoleName(absValue(role.getRoleName()));
		else if (bean instanceof PortletBean portlet)
			portlet.setPortletName(absValue(portlet.getPortletName()));
		else if (bean instanceof BookBean book)
			book.setBookName(absValue(book.getBookName()));
		else if (bean instanceof PageBean page) {
			page.setBookName(absValue(page.getBookName()));
			page.setPortletName(absValue(page.getPortletName()));
		}
		else if (bean instanceof DesktopBean desktop)
			desktop.setDesktopName(absValue(desktop.getDesktopName()));
	}
	
	private static final String FORMAT1 = "%s ( %s )";
	private static final String FORMAT2 = "%s, %s, %s";
	
	private String getReference(EnhancedBean bean) throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		String className = bean.getClass().getName().replace("com.roth.portal.model.", "");
		return switch(className) {
		case "RoleBean" -> String.format(FORMAT1, "role   ", Data.pad(getValue(ROLENAME, bean), ' ', 30, Pad.RIGHT));
		case "PortletBean" -> String.format(FORMAT1, "portlet", Data.pad(getValue(PORTLETNAME, bean), ' ', 30, Pad.RIGHT));
		case "BookBean" -> String.format(FORMAT1, "book   ", Data.pad(getValue(BOOKNAME, bean), ' ', 30, Pad.RIGHT));
		case "PageBean" -> String.format(FORMAT1, "page   ", Data.pad(FORMAT2.formatted(getValue(BOOKNAME, bean), getValue(PORTLETNAME, bean), getValue(PAGETITLE, bean)), ' ', 30, Pad.RIGHT));
		case "DesktopBean" -> String.format(FORMAT1, "desktop", Data.pad(getValue(DESKTOPNAME, bean), ' ', 30, Pad.RIGHT));
		default -> null;
		};
	}
	
	private boolean isRemove(String value) {
		return value.startsWith("-");
	}
	
	private String absValue(String value) {
		return isRemove(value) ? value.substring(1) : value;
	}
	
	private String getValue(String name, EnhancedBean bean) throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		Method getter = Data.getDeclaredMethod(bean.getClass(), Data.getGetterName(name));
		return (String) getter.invoke(bean);
	}
	
	private Long getLongValue(String name, EnhancedBean bean) throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		Method getter = Data.getDeclaredMethod(bean.getClass(), Data.getGetterName(name));
		return (Long) getter.invoke(bean);
	}
	
	private String getFilter(String name, EnhancedBean bean) throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		return applyParameters(String.format("%s = {1}", name), getValue(name, bean));
	}
	
	private String getLongFilter(String name, EnhancedBean bean) throws NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		return applyParameters(String.format("%s = {1}", name), getLongValue(name, bean));
	}
	
	private boolean isProtected(EnhancedBean bean) {
		if (bean instanceof RoleBean role && role.getRoleName().startsWith("-"))
			return Data.in(role.getRoleName().substring(1), PROTECTED_ROLES);
		return false;
	}
	
	void processBean(EnhancedBean bean) throws SQLException, IllegalAccessException, IllegalArgumentException, InvocationTargetException, NoSuchMethodException {
		boolean remove = isRemove(bean);
		cleanRemove(bean);
		fullLookup(bean);
		String[] refs = classMap.get(bean.getClass());
		EnhancedBean existing = null;
		String filter = null;
		if (refs.length == 1)
			filter = getFilter(refs[0], bean);
		else {
			StringBuilder filterBuilder = new StringBuilder("");
			for (String ref : refs) {
				String f = ref.endsWith("_id") ? getLongFilter(ref, bean) : getFilter(ref, bean);
				filterBuilder.append(filterBuilder.isEmpty() ? "" : " AND ").append(f);
			}
			filter = filterBuilder.toString();
		}
		existing = get(bean.getClass(), filter);
		if (remove) {
			doRemove(existing);
			return;
		}
		existing = doSave(bean, existing, filter);
		if (existing instanceof PortletBean portlet) {
			portlet.setRoles(((PortletBean)bean).getRoles());
		}
		processBeanRelationships(existing);
	}
	
	private void doRemove(EnhancedBean bean) throws SQLException, NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		if (bean == null || isProtected(bean))
			return;
		logDelete(getReference(bean));
		delete(bean);
	}
	
	private EnhancedBean doSave(EnhancedBean bean, EnhancedBean existing, String filter) throws SQLException, NoSuchMethodException, IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		String reference = getReference(bean);
		if (existing == null) {
			logInsert(reference);
			bean.isNew();
			insert(bean);
			return get(bean.getClass(), filter);
		}
		EnhancedBean temp = existing.copy();
		existing.merge(bean);
		if (!existing.equals(temp)) {
			logUpdate(reference);
			existing.isNew();
			update(existing);
			return existing;
		}
		return existing;
	}
	
	private void processBeanRelationships(EnhancedBean bean) throws SQLException {
		if (bean instanceof PortletBean portlet) {
			execUpdate(applyParameters("DELETE FROM portlet_role WHERE portlet_id = {1}", portlet.getPortletId()));
			List<StateBean> list = new ArrayList<>();
			if (portlet.getRoles() != null) {
				String filter = applyParameters("role_name IN ({sql: 1})", Data.sqlList(getDbName(), portlet.getRoles()));
				List<RoleBean> roles = getList(RoleBean.class, filter);
				if (!Data.isEmpty(roles))
					for (RoleBean role : roles) {
						PortletRoleBean rbean = new PortletRoleBean();
						rbean.setPortletId(portlet.getPortletId());
						rbean.setRoleId(role.getRoleId());
						rbean.setCreatedBy(portlet.getUpdatedBy());
						rbean.setCreatedDts(portlet.getUpdatedDts());
						list.add(rbean);
					}
			}
			insert(list);
		}
	}
	
	/**
	 * Processes a file that contains a JSON object representing a ThemeBean object.  Because different environments
	 * may have different primary key values, the themeId field is ignored, and the theme is inserted or updated based
	 * on the themeName field, as there is a unique constraint on it.<br/>
	 * <br/>
	 * If the filename starts with '-', then the filename after the '-' will be treated as a themeName value and the 
	 * theme will be deleted.
	 * @param filename
	 * @param servletContext
	 * @throws SQLException
	 */
	void processTheme(String filename, ServletContext servletContext) throws SQLException {
		if (filename.startsWith("-")) {
			ThemeBean existing = get(ThemeBean.class, applyParameters("theme_name = {1}", absValue(filename)));
			if (existing != null) {
				logDelete(String.format("theme   ( %s )", Data.pad(existing.getThemeName(), ' ', 30, Pad.RIGHT)));
				delete(existing);
			}
			return;
		}
		ThemeBean theme = new FileHandler(servletContext).readJsonObject("/WEB-INF/%s".formatted(filename), ThemeBean.class);
		/*
		String staticTheme = Data.readTextFile(servletContext, "/WEB-INF/" + filename, StandardCharsets.UTF_8);
		ThemeBean theme = new ThemeBean();
		try {
			theme = JsonUtil.jsonToObj(staticTheme, ThemeBean.class);
		} catch (Exception e) {
			Log.logException(e, null);
		}
		*/
		if (theme == null) {
			Log.logException(new IllegalArgumentException("The file /WEB-INF/%s could not be loaded.  Possible reasons: file doesn't exist, file not a valid json file, or file does not represent a Theme object.".formatted(filename)), null);
			return;
		}
		ArrayList<Object> toInsert = new ArrayList<>();
		toInsert.add(theme);
		if (theme.getLinks() != null)
			toInsert.addAll(theme.getLinks());
		if (theme.getOverrides() != null)
			toInsert.addAll(theme.getOverrides());
		delete(theme); // If it already exists, delete it to be overwritten.
		logInsert(String.format("theme   ( %s )", Data.pad(theme.getThemeName(), ' ', 30, Pad.RIGHT)));
		insert(toInsert);
	}
}
