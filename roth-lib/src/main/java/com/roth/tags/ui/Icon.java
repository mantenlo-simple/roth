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

import jakarta.servlet.jsp.JspException;

import java.util.Arrays;
import java.util.List;

import com.roth.base.log.Log;
import com.roth.base.util.Data;
import com.roth.tags.el.Resource;

/**
 * The Icon tag creates a Font Awesome icon.  The name attribute specifies the icon name, 
 * and an optional style prefix may be included to specify the style of the icon.  If no 
 * style is specified, the solid style is used by default.  The type attribute is a 
 * convenience attribute that sets the iconName and title attributes based on the specified 
 * type.  The title is set to the value of the resource key "com/jp/html/resource/icon.{type}".  
 * If an action or onclick attribute is included, the icon will be wrapped in an anchor tag 
 * with the specified action or onclick behavior.
 */
public class Icon extends NewTagBase {
	private static final long serialVersionUID = -1277739412609961935L;

	private static final String ICON_TEMPLATE = """
			<i class="fa%s fa-%s" %s></i>""";
	private static final String SPAN_TEMPLATE = """
			<span class="%s" %s>
				%s
			</span>""";
	private static final String[] ICON_ATTRS = new String[] {"title", "id", "style", "class", "keyId"};
		
	// Attribute Setters
	public void setIconName(String iconName) { setValue("iconName", iconName.toLowerCase()); }
	public void setText(String text) { setValue("text", text); }
	public void setCounter(String counter) { setValue("counter", counter); }
	public void setInverse(boolean inverse) { setValue("inverse", inverse); }
	public void setTransform(String transform) { setValue("data-fa-transform", transform); }
	/**
	 * The keyId attribute is used to tie the icon to the input in a calendarSelect tag.  When the calendar icon is clicked, the calendar will be displayed for the input with the specified keyId.
	 * @param keyId
	 */
	public void setKeyId(String keyId) { setValue("keyId", keyId); }
	public void setCalendar(String calendar) { setValue("calendar", calendar); }
	/**
	 * The type attribute is a convenience attribute that sets the iconName and title attributes based on the specified type.  The title is set to the value of the resource key "com/jp/html/resource/icon.{type}".
	 */
	public void setType(String type) { processType(type); }
	
	// doEndTag
	public int doEndTag() throws JspException {
		@SuppressWarnings("unchecked")
		List<String> icons = (List<String>)getValue("icons");
		if (icons != null) {
			// Switch to layered icon, and process the icons in the list.  The first icon is the base, and the remaining icons are overlays.
			print(getLayeredIcon((String)getValue("style"), String.join("\n", icons)));
			return EVAL_PAGE;
		}
		processType(getStringValue("type"));
		validateOnClick();
		
		// If text is specified, the icon is a text layer.  If counter is specified, the icon is a counter layer.  Otherwise, the icon is a standard icon.
		String text = (String)getValue("text");
		String counter = (String)getValue("counter");
		String iconName = (String)getValue("iconName");
		String attr = getHtmlAttributes(ICON_ATTRS);
		
		String icon = text != null ? getText(attr, text, getBooleanValue("inverse")) 
				    : counter != null ? getCounter(attr, counter, getBooleanValue("inverse")) 
				    : getIcon(iconName, attr);
		
		String onClick = getStringValue("onclick");
		String href = Data.nvl(getActionUrl(), getStringValue("href"), onClick != null ? "#" : null);
		boolean hasAction = href != null;
		Icon parent = (Icon)findAncestorWithClass(this, Icon.class);
		if (parent != null) {
			if (hasAction)
				Log.logWarning("An action or onclick attribute is not valid when an icon is nested within another icon; the action will be ignored.", null);
			parent.addIcon(icon);
		}
		else if (hasAction) {
			setValue("href", href);
			String anchorAttr = getHtmlAttributes(Anchor.ANCHOR_ATTRS);
			print(Anchor.getAnchor(icon, anchorAttr));
		}
		else
			print(icon);
		release();
		return EVAL_PAGE;
	}

	/**
	 * Validates the onclick attribute by ensuring that it ends with "return false;".  If it does not, 
	 * "return false;" is appended to the end of the onclick attribute.  This is necessary to prevent 
	 * the default action from occurring when the icon is clicked.
	 */
	private void validateOnClick() {
		String onClick = getStringValue("onclick").trim();
		if (onClick == null)
			return;
		if (!onClick.endsWith(";"))
			onClick += ";";
		if (!onClick.contains("return false;"))
			setValue("onclick", onClick + " return false;");
	}
	
	/**
	 * Processes the type attribute by setting the iconName and title attributes based on the specified type.  The title is set to the value of the resource key "com/jp/html/resource/icon.{type}".
	 * @param type
	 */
	protected void processType(String type) {
		setValue("iconName", type);
		setValue("title", Resource.getString(pageContext, "com/jp/html/resource/icon", type));
	}

	/**
	 * Creates the HTML code for a Font Awesome icon.
	 * The name parameter is the icon name.  The default style is 'solid'.  
	 * If a different style is desired, the name should be prefixed with a
	 * single character identifying the style, followed by a period.<br/>  
	 * <br/>
	 * Examples:<br/>
	 * name = "plus" -- This translates to "fas fa-plus".<br/>
	 * name = 'r.plus" -- This translates to "far fa-plus".<br/>
	 * <br/>
	 * Styles: 's' - solid, 'r' - regular, 'l' - light, 't' - thin (new in 6.0), and 'd' - duotone<br/>
	 * <br/>
	 * Note: This framework only includes the free icon set.  
	 * The pro set may be used by overriding the JavaScript inclusion.
	 * @param name
	 * @return
	 */
	public static String getIcon(String name) {
		return getIcon(name, null);
	}
	
	/**
	 * Creates the HTML code for a Font Awesome icon.
	 * The name parameter is the icon name.  The default style is 'solid'.  
	 * If a different style is desired, the name should be prefixed with a
	 * single character identifying the style, followed by a period.<br/>  
	 * <br/>
	 * Examples:<br/>
	 * name = "plus" -- This translates to "fa-solid fa-plus".<br/>
	 * name = 'r.plus" -- This translates to "fa-regular fa-plus".<br/>
	 * name = 'l.plus" -- This translates to "fa-light fa-plus".<br/>
	 * name = 't.plus" -- This translates to "fa-thin fa-plus".<br/>
	 * <br/>
	 * Styles: 's' - solid, 'r' - regular, 'l' - light, 't' - thin (new in 6.0), and 'd' - duotone<br/>
	 * <br/>
	 * Note: This framework only includes the free icon set.  
	 * The pro set may be used by overriding the JavaScript inclusion.
	 * @param name - The name of the icon, with an optional style prefix.
	 * @param attr - Additional attributes to include in the icon element, if applicable.
	 * @return
	 */
	public static String getIcon(String name, String attr) {
		if (name == null)
			throw new IllegalArgumentException("The name argument may not be null.");
		String[] n = name.split("\\.");
		name = n[n.length - 1]; // The name is the last element after splitting on the period.
		String style = "";
		if (n.length > 1)
			style = switch (n[n.length - 2]) {
				case "l" -> " fa-light";
				case "r" -> " fa-regular";
				case "sb" -> " fa_semibold";
				case "t" -> " fa-thin";
				default -> " fa-solid";
			};
		String family = "";
		if (n.length > 2)
			family = switch (n[n.length - 3]) {
				case "b" -> " fa-brands";
				case "ch" -> " fa-chisel";
				case "d" -> " fa-duotone";
				case "e" -> " fa-etch";
				case "g" -> " fa-graphite";
				case "j" -> " fa-jelly";
				case "jf" -> " fa-jelly-fill";
				case "jd" -> " fa-jelly-duo";
				case "n" -> " fa-notdog";
				case "nd" -> " fa-notdog-duo";
				case "s" -> " fa-sharp";
				case "sd" -> " fa-sharp-duotone";
				case "sl" -> " fa-slab";
				case "slp" -> " fa-slab-press";
				case "t" -> " fa-thumbprint";
				case "u" -> " fa-utility";
				case "uf" -> " fa-utility-fill";
				case "ud" -> " fa-utility-duo";
				case "w" -> " fa-whiteboard";
				default -> " fa-classic";
			};
		style = validateStyle(family, style);
		return ICON_TEMPLATE.formatted(family + style, name, Data.nvl(attr));
	}

	private static String[] CLASSIC_STYLES = {"fa-solid", "fa-regular", "fa-light", "fa-thin"};
	private static String[] DUOTONE_STYLES = CLASSIC_STYLES; // The duotone family uses the same styles as the classic family.
	private static String[] SHARP_STYLES = CLASSIC_STYLES; // The sharp family uses the same styles as the classic family.
	private static String[] BRANDS_STYLES = {}; // The brands family uses the same styles as the classic family.
	private static String[] CHISEL_STYLES = {"fa-regular"};
	private static String[] ETCH_STYLES = {"fa-solid"};
	private static String[] GRAPHITE_STYLES = {"fa-thin"};
	private static String[] JELLY_STYLES = {"fa-regular"}; // for all of the jelly families
	private static String[] NOTDOG_STYLES = {"fa-solid"}; // for both notdog and notdog-duo
	private static String[] SLAB_STYLES = {"fa-regular"}; // for both slab and slab-press
	private static String[] THUMBPRINT_STYLES = {"fa-light"};
	private static String[] UTILITY_STYLES = {"fa-semibold"};
	private static String[] WHITEBOARD_STYLES = UTILITY_STYLES; // The whiteboard family uses the same styles as the utility family.
	
	/**
	 * Validates the style for the specified family.  If the style is not valid for the family, a warning is logged and the default style is returned.
	 * @param family
	 * @param style
	 * @return
	 */
	private static String validateStyle(String family, String style) {
		family = family.trim();
		if (family.equals("fa-classic"))
			return validateStyle(family, style, CLASSIC_STYLES, " fa-solid");
		if (family.equals("fa-duotone"))
			return validateStyle(family, style, DUOTONE_STYLES, " fa-solid");
		if (family.startsWith("fa-sharp"))
			return validateStyle(family, style, SHARP_STYLES, " fa-solid");
		if (family.equals("fa-brands"))
			return validateStyle(family, style, BRANDS_STYLES, "");
		if (family.equals("fa-chisel"))
			return validateStyle(family, style, CHISEL_STYLES, " fa-regular");
		if (family.equals("fa-etch"))
			return validateStyle(family, style, ETCH_STYLES, " fa-solid");
		if (family.equals("fa-graphite"))
			return validateStyle(family, style, GRAPHITE_STYLES, " fa-thin");
		if (family.startsWith("fa-jelly"))
			return validateStyle(family, style, JELLY_STYLES, " fa-regular");
		if (family.startsWith("fa-notdog"))
			return validateStyle(family, style, NOTDOG_STYLES, " fa-solid");
		if (family.startsWith("fa-slab"))
			return validateStyle(family, style, SLAB_STYLES, " fa-regular");
		if (family.equals("fa-thumbprint"))
			return validateStyle(family, style, THUMBPRINT_STYLES, " fa-light");
		if (family.startsWith("fa-utility"))
			return validateStyle(family, style, UTILITY_STYLES, " fa-semibold");
		if (family.equals("fa-whiteboard"))
			return validateStyle(family, style, WHITEBOARD_STYLES, " fa-semibold");
		return "";
	}
	
	/**
	 * Validates the style for the specified family.  If the style is not valid for the family, a warning is logged and the default style is returned.
	 * @param family
	 * @param style
	 * @param validStyles
	 * @param defaultStyle
	 * @return
	 */
	private static String validateStyle(String family, String style, String[] validStyles, String defaultStyle) {
		if (Data.in(style.trim(), validStyles))
			return style;
		Log.logWarning("Style %s is not valid for family %s; using default %s.".formatted(style.trim(), family, defaultStyle.trim()), null);
		return defaultStyle;
	}
	
	/**
	 * Creates the HTML code for a Font Awesome layered icon.
	 * @param style
	 * @param body
	 * @return
	 */
	public static String getLayeredIcon(String attr, String body) {
		return getSpan("fa-layers fa-fw", attr, body, false);
	}
	
	/**
	 * Creates the HTML code for a Font Awesome layered icon text element.
	 * @param attr
	 * @param body
	 * @param inverse
	 * @return
	 */
	public static String getText(String attr, String body, boolean inverse) {
		return getSpan("fa-layers-text", attr, body, inverse);
	}
	
	/**
	 * Creates the HTML code for a Font Awesome layered icon counter element.
	 * @param attr
	 * @param body
	 * @param inverse
	 * @return
	 */
	public static String getCounter(String attr, String body, boolean inverse) {
		return getSpan("fa-layers-counter", attr, body, inverse);
	}
	
	/**
	 * Creates the HTML code for a Font Awesome layered icon element with the specified class, attributes, and body.  If inverse is true, the fa-inverse class is added to the element.
	 * @param className
	 * @param attr
	 * @param body
	 * @param inverse
	 * @return
	 */
	public static String getSpan(String className, String attr, String body, boolean inverse) {
		if (attr == null)
			attr = "";
		if (inverse)
			className += " fa-inverse";
		return SPAN_TEMPLATE.formatted(className, attr, body);
	}
	
	/**
	 * Adds an icon to the list of icons for this icon.  If this icon does not already have a list of icons, a new list is created and the icon is added to it.
	 * @param icon
	 */
	private void addIcon(String icon) {
		@SuppressWarnings("unchecked")
		List<String> icons = (List<String>)getValue("icons");
		if (icons == null) {
			icons = Arrays.asList(icon);
			setValue("icons", icons);
		}
		else
			icons.add(icon);
	}
}