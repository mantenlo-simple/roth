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
package com.roth.tags.ui;

import java.io.IOException;
import java.util.Date;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.Vector;

import com.roth.base.util.Data;
import com.roth.tags.el.Resource;
import com.roth.tags.ui.util.ParameterData;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.jsp.JspTagException;
// RothTag now extends RothBaseTag which itself extends TagSupport

public abstract class RothTag extends RothBaseTag {
	private static final long serialVersionUID = 1855079332367989479L;
	
	
	
	// All attributes
	// Attribute setters are inherited from RothBaseTag
	
	// All attribute setters are provided by RothBaseTag. Duplicates removed.
	/* ================================================================================
	 * 
	 * Abstract Getters
	 * 
	 * These getters are used by the base class to understand how to facilitate the
	 * functionality of descendant classes.
	 * 
	 * ================================================================================ */
	/**
	 * Get the attribute names supported by the descendant tag class.  Only attributes
	 * listed here are used in rendering the tag.
	 * @return
	 */
	public abstract String[][] getAttributes();

	/**
	 * Get the entity names to expect.
	 * @return
	 */
	public abstract String[] getEntities();

	/**
	 * Get the template for rendering the descendant tag class.
	 * @return
	 */
	public abstract String getTemplate();
	
	/* =========================================
	   COMMON TAG METHODS
	   ========================================= */
	
	public static String cssAttr(String name, String value) { 
		return Data.isEmpty(value) ? "" : "%s:%s;".formatted(name, value);
	}
	
	public static String htmlAttr(String name, String value) { 
		return Data.isEmpty(value) ? "" : " %s=\"%s\"".formatted(name, value);
	}
	
	public String generateAttr() {
		Enumeration<String> values = getValues();
		StringBuilder result = new StringBuilder();
		while (values.hasMoreElements()) {
			String key = values.nextElement();
			if (key.startsWith("_"))
				continue;
			Object value = getValue(key);
			result.append(htmlAttr(key, value.toString()));
		}
		return result.toString();
	}
	
	/**
	 * Generate tag ready for render.
	 * @throws JspTagException
	 */
	public String generateHtml() throws JspTagException {
		String[][] attributes = getAttributes();
		String[] entities = getEntities();
		String result = getTemplate();
		for (int i = 0; i < attributes.length; i++) {
			StringBuilder attributeSet = new StringBuilder(""); 
			for (String attributeName : attributes[i]) {
				String attributeValue = getTypedValue("%s_%d".formatted(attributeName, i));
				attributeSet.append("%s=\"%s\" ".formatted(attributeName, attributeValue));
			}
			String replacement = getTypedValue(attributeSet.toString());
			result.replace("{ATTRIBUTES_%d}".formatted(i), replacement);
		}
		for (String e : entities) {
			String replacement = getTypedValue(e);
			result.replace("{%s}".formatted(e), replacement);
		}
		return result;
	}
	
	/*
	 * Generate an ID unique within the context of the page.
	 */
	public String generateId() {
		Integer g = (Integer)pageContext.getSession().getServletContext().getAttribute("HtmlTagIdGen");
		if (g == null) g = -1;
		g++;
		pageContext.getSession().getServletContext().setAttribute("HtmlTagIdGen", g);
		String core = Data.dateToStr(new Date(), "DDDHHmmss");
		return "autogen" + core + g.toString();
	}
	
	/*
	 * Get the tag's ID attribute.  If one doesn't exist, then an ID is generated
	 * to ensure that all tags have unique IDs.
	 */
	public String getId() {
		if (getValue("id") == null)
			setValue("id", generateId());
		return (String)getValue("id"); 
	}
	
	/*
	 * Get the value from the tag value set and then remove it.
	 */
	@SuppressWarnings("unchecked")
	public <T> T getRemoveValue(String k) {
		Object result = getValue(k);
		removeValue(k);
		return (T)result;
	}
	
	/*
	 * Get a value from the tag value set as the intended type.
	 */
	@SuppressWarnings("unchecked")
	public <T> T getTypedValue(String k) { return (T)getValue(k); }
	
	/*
	 * Get a value from the tag value set as the intended type.  If the value is null, then the defaultValue is returned.
	 */
	@SuppressWarnings("unchecked")
	public <T> T getTypedValue(String k, T defaultValue) { return Data.nvl((T)getValue(k), defaultValue); }
	
	/**
	 * Determines whether the user has access to use the tag (e.g., clicking a button, or entering/changing the value of an input).
	 * Used with the rolesAllowed attribute.
	 * @return
	 */
	protected boolean hasAccess() {
		HttpServletRequest request = (HttpServletRequest)pageContext.getRequest();
		String rolesAllowed = getTypedValue("_rolesAllowed");
		if (rolesAllowed == null)
			return true;
		if (request.getUserPrincipal() == null)
			return false;
		else {
			String[] roles = rolesAllowed.split(",");
			for (String role : roles)
				if (request.isUserInRole(role))
					return true;
			return false;
		}
	}
	
	/**
	 * Return the localized string for the given source.
	 * If source starts with a '#', then it is assumed to be a localization key, unless it is escaped with another '#'.
	 * If not determined to be a localization key, then the source is returned without lookup, only replacing '##' with '#'.
	 * If source is determined to be a localization key, then it is looked up in the path associated with 
	 * request['__roth_resource_path'] is used, and if that is not found, then it will use the common path in roth-lib's class loader.
	 * @param source
	 * @param path
	 * @return
	 */
	public String localize(String source) {
		if (source == null || !source.startsWith("##"))
			return source;
		String key = source.substring(2);
		String result = Resource.getString(pageContext, key);
		if (result == null)
			result = String.format("UNKNOWN RESOURCE KEY: %s", source);
		return result;
	}
	
	/*
	 * Use the page context to print text to page renderer.
	 */
	protected void print(String output) throws JspTagException {
		try { pageContext.getOut().print(output); }
        catch (IOException e) { throw new JspTagException(e.getMessage()); }
	}
	
	/*
	 * Use the page context to print a line to page renderer.
	 */
	protected void println(String output) throws JspTagException {
		try { pageContext.getOut().println(output); }
        catch (IOException e) { throw new JspTagException(e.getMessage()); }
	}
	
	public void render() throws JspTagException {
		render(generateHtml());
	}
	
	public void render(String html) throws JspTagException {
		print(html);
	}
	
	/* =========================================
	   ACTION TAG METHODS
	   ========================================= */
	
	@SuppressWarnings("unchecked")
	public void addParameter(ParameterData parameter) {
		if (getValue("_parameters") == null) 
			setValue("_parameters", new Vector<ParameterData>());
		((Vector<ParameterData>)getValue("_parameters")).add(parameter);
	}
	
	@SuppressWarnings("unchecked")
	public String getParameters() {
		Vector<ParameterData> parameters = (Vector<ParameterData>)getValue("_parameters");
		StringBuilder result = new StringBuilder("");
		if (parameters != null)
			for (int i = 0; i < parameters.size(); i++) {
				result.append(i > 1 ? "&" : "?");
				result.append("%s=%s".formatted(parameters.get(i).name(), parameters.get(i).value()));
			}
		return result.toString();
	}
	
	/**
	 * <b>getActionUrl</b><br><br>
	 * Translates a servlet action to a host-root-relative URL.
	 * @return the host-root-relative URL for the action attribute.
	 */
	public String getActionUrl() {
		HttpServletRequest request = (HttpServletRequest)pageContext.getRequest();
		String action = (String)getRemoveValue("action");
		// A "#" is returned for an empty URL because some browsers will not
		// allow an anchor to function without a valid href, even if it has
		// an onclick event handler.
		return (Data.isEmpty(action)) ? "#" : request.getContextPath() + action + getParameters();
	}
	
	/**
	 * <b>evalHrefClickMap</b><br><br>
	 * Evaluates the href and onclick attributes, and adjusts them for form
	 * submission or reset, if applicable.
	 * @param attributes - The list of attributes.
	 */
	public void evalHrefClickMap() {
		String href = Data.nvl((String)getValue("href"));
		String onclick = (String)getValue("onclick");
		boolean submitForm = Data.nvl((String)getRemoveValue("formSubmit")).equals("true");
		boolean resetForm = Data.nvl((String)getRemoveValue("formReset")).equals("true");
		/* If submitForm or resetForm is true, then the href should be "#".  
		   If an actual href exists, it will be used later in the submission 
		   of the form, if submitForm is true.  It will not be used at all
		   if form reset is true. */
		setValue("href", (submitForm || resetForm) ? "#" : href);
		String onclick_ = (onclick == null) ? "" : onclick.trim();
		/* If an onclick event handler is present, then make sure it has a
		   semicolon at the end. */
		if (!onclick_.equals("") && (onclick_.charAt(onclick_.length() - 1) != ';')) 
			onclick_ += ";";
		 
		if (submitForm) {
			// Prepare the href for use in the form submission.
			String href_ = (href.equals("#")) ? "" : ", '" + href + "'";
			// Append the onclick event handler with the form submission code.
			onclick_ += " submitForm(this" + href_ + "); return false;";
		}
		else if (resetForm)
			onclick_ += " resetForm(this); return false;";
		else if (getValue("href").equals("#"))
			onclick_ += " return false;";
		
		if (!Data.isEmpty(onclick_)) 
			setValue("onclick", onclick_);
	}
}
