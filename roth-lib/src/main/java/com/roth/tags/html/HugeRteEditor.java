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
package com.roth.tags.html;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;

import com.roth.base.util.Data;

import jakarta.servlet.jsp.JspException;

public class HugeRteEditor extends InputTag {
	private static final long serialVersionUID = -8914190588350396313L;

	private static String TEMPLATE = """
			<div class="roth-input" ${size}>
				<textarea id="${id}" class="roth-hugerte" name="${name}" ${attributes}>${value}</textarea>
			</div>
			""";
	
	public void setMaxLength(int maxLength) { setValue("data-max-length", Integer.toString(maxLength)); }
	public void setCharCounter(Boolean charCounter) { setValue("data-char-counter", charCounter); }
	public void setWordCounter(Boolean wordCounter) { setValue("data-word-counter", wordCounter); }
	public void setButtonGroup(String buttonGroup) { setValue("data-button-group", buttonGroup); }
	public void setUploadUrl(String uploadUrl) { setValue("data-upload-url", uploadUrl); }
		
	public int doEndTag() throws JspException {
		MobiScroll mobiScroll = (MobiScroll)findAncestorWithClass(this, MobiScroll.class);
		if (mobiScroll != null)
			setValue("onfocus", "var mobiScroll = getAncestorWithClass(this, 'mobi-scroll'); mobiScroll.scrollTop = this.parentNode.parentNode.offsetTop;");
		String value = (String)getRemoveValue("value");
		if (value == null) {
			Object dsValue = getDataSourceValue();
			value = (dsValue == null) ? "" : dsValue.toString();
		}
		println(getHugeRteEditor(getId(), (String)getValue("_datasource"), escapeValue(value), (String)getValue("_label"), null, (String)getValue("_width"), (String)getValue("_height"), this.getHTMLAttributes()));
		release();
		return EVAL_PAGE;
	}
	
	protected static String applyTemplate(Map<String,String> parameters) {
		String template = TEMPLATE;
		for (Entry<String,String> e : parameters.entrySet())
			template = template.replace(String.format("${%s}", e.getKey()), e.getValue());
		return template;
	}
	
	public static String getHugeRteEditor(String id, String name, String value, String label, String title, String width, String height, String attributes) {
		if (id == null)
			throw new IllegalArgumentException("The id argument may not be null.");
		String size = getSize(width, height);
		Map<String,String> params = new HashMap<>();
		params.put("id", id);
		params.put("label", Data.nvl(label));
		params.put("name", name);
		params.put("value", value);
		params.put("size", Data.isEmpty(label) ? size : " style=\"height: calc(100% - 22px);\"");
		params.put("attributes", Data.nvl(attributes) + " style=\"width:100%;height:100%;\"");
		String input = applyTemplate(params);
		return Data.isEmpty(label) ? input : getLabledInput(id, label, title, input, size, attributes.contains("required"), attributes.contains("noRender"));
	}
}
