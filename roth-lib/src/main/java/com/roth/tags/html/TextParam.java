package com.roth.tags.html;

import jakarta.servlet.jsp.JspException;
import jakarta.servlet.jsp.JspTagException;
import jakarta.servlet.jsp.tagext.TagSupport;

public class TextParam extends TagSupport {
	private static final long serialVersionUID = 3236559078783990717L;

	public void setParam(String param) { setValue("param", param); }
	
	@Override
	public int doEndTag() throws JspException {
		String param = (String)getValue("param");
		Text parent = (Text)findAncestorWithClass(this, Text.class);
		if (parent == null) throw new JspTagException("TextParam tag must be inside a Text tag");
		parent.addParameter(param);
		release();
		return EVAL_PAGE;
	}
}
