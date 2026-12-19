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

import com.roth.base.util.Data;

import jakarta.servlet.jsp.JspException;

public class Anchor extends NewTagBase {
	private static final long serialVersionUID = -415852944833909100L;
	
	private static final String ANCHOR_TEMPLATE = """
			<a %s>%s</a>
			""";
	static final String[] ANCHOR_ATTRS = new String[] {"download", "href", "hreflang", "rel", "formId", "target", "onblur", "onclick", "ondblclick", "onfocus"};
	
	// Attribute Setters
	public void setFormReset(boolean formReset) { setValue("formReset", Boolean.toString(formReset)); }
	public void setFormSubmit(boolean formSubmit) { setValue("formSubmit", Boolean.toString(formSubmit)); }
	public void setFormId(String formId) { setValue("formId", formId); }
	
	@Override
	public int doStartTag() throws JspException {
		return EVAL_BODY_BUFFERED;
	}
	
	@Override
	public int doEndTag() throws JspException {
		setValue("href", getActionUrl());
		evalHrefClickMap();
		boolean disabled = Data.nvl((String)getRemoveValue("disabled")).equals("true");
		if (disabled) {
			setValue("whenclick", getValue("onclick"));
			setValue("onclick", "return false;");
			setValue("class", getValue("class") + " disabled");
		}
		else if (getValue("onclick") != null) {
			String onclick = getTypedValue("onclick");
			setValue("onclick", onclick + (onclick.endsWith(";") ? "" : ";") + " return false;");
		}
		
		print(getAnchor(getBodyContent().toString(), getHtmlAttributes(ANCHOR_ATTRS)));
        release();
        return EVAL_PAGE;
	}
	
	/**
	 * Returns an anchor tag with the specified body and attributes.
	 * @param body
	 * @param attr
	 * @return
	 */
	public static String getAnchor(String body, String attr) {
		return ANCHOR_TEMPLATE.formatted(attr, body);
	}
}
