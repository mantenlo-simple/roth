package com.roth.tags.html;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.roth.tags.el.Resource;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspTagException;
import jakarta.servlet.jsp.tagext.TagSupport;

public class Text extends TagSupport {
	private static final long serialVersionUID = 3236559078783990717L;

	public void setKey(String key) { setValue("key", key); }
	public void setResource(String resource) { setValue("resource", resource); }
	
	@Override
	public int doStartTag() throws JspException {
		return EVAL_BODY_INCLUDE;
	}
	
	@Override
	public int doEndTag() throws JspException {
		String key = (String)getValue("key");
		String resource = (String)getValue("resource");
		String value = resource == null ? Resource.getString(pageContext, key) : Resource.getString(pageContext, resource, key);
		print(value == null ? "[key '%s' not found]".formatted(key) : applyParameters(value));
		release();
		return EVAL_PAGE;
	}
	
	protected void print(String output) throws JspTagException {
		try { 
			pageContext.getOut().print(output); 
		}
        catch (IOException e) { 
        	throw new JspTagException(e.getMessage());
        }
	}
	
	void addParameter(String parameter) {
		@SuppressWarnings("unchecked")
		List<String> parameters = (List<String>)getValue("parameters");
		if (parameters == null) setValue("parameters", parameters = new ArrayList<String>());
		parameters.add(parameter);
	}
	
	protected String applyParameters(String value) {
		@SuppressWarnings("unchecked")
		List<String> parameters = (List<String>)getValue("parameters");
		if (parameters != null)
			for (int i = 0; i < parameters.size(); i++)
				value = value.replace("{%d}".formatted(i), parameters.get(i));
		return value;
	}
	
}
