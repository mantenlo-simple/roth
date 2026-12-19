package com.roth.tags.ui;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.Vector;

import com.roth.base.util.Data;
import com.roth.tags.el.Resource;
import com.roth.tags.html.util.ParameterData;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.jsp.JspTagException;
import jakarta.servlet.jsp.tagext.BodyTagSupport;

public abstract class NewTagBase extends BodyTagSupport {
	private static final long serialVersionUID = -495785068722245453L;

	/**
	 * Array of all (commonly-used) HTML5 boolean attributes. Attribute names are lower-case.
	 * Presence of these attributes on an element implies a true value.
	 */
	public static final String[] HTML5_BOOLEAN_ATTRIBUTES = new String[] {
		"allowfullscreen", "async", "autofocus", "autoplay", "checked", "controls", "default", "defer", "disabled", "download",
		"formnovalidate", "hidden", "inert", "ismap", "itemscope", "loop", "multiple", "muted", "nomodule", "novalidate", "open",
		"playsinline", "readonly", "required", "reversed", "selected", "typemustmatch"
	};

	/**
	 * Set view of the array for fast lookups. All entries are lower-case.
	 */
	public static final Set<String> HTML5_BOOLEAN_ATTRIBUTE_SET = new HashSet<>(Arrays.asList(HTML5_BOOLEAN_ATTRIBUTES));

	/**
	 * Returns true if the supplied attribute name is an HTML5 boolean attribute (case-insensitive).
	 */
	public static boolean isHtml5BooleanAttribute(String name) {
		if (name == null)
			return false;
		return HTML5_BOOLEAN_ATTRIBUTE_SET.contains(name.toLowerCase());
	}

	/**
	 * Returns the string value of the specified attribute, or null if the attribute is not set or is null.
	 * Dates and date-times are formatted as strings using ISO formatting.
	 * For example, a LocalDate of 2024-06-01 would be returned, and a LocalDateTime of 2024-06-01 12:34:56 would be returned.
	 * @param name
	 * @return
	 */
	public String getStringValue(String name) {
		Object value = getValue(name);
		if (value == null)
			return null;
		if (value instanceof LocalDate)
			return Data.dateToStr((LocalDate)value);
		else if (value instanceof LocalDateTime)
			return Data.dtsToStr((LocalDateTime)value);
		return value.toString();
	}
	
	/**
	 * Returns the string value of the specified attribute, or the default value if the attribute is not set or is null.
	 * Dates and date-times are formatted as strings using ISO formatting.
	 * For example, a LocalDate of 2024-06-01 would be returned, and a LocalDateTime of 2024-06-01 12:34:56 would be returned.
	 * @param name
	 * @param defaultValue
	 * @return
	 */
	public String getStringValue(String name, String defaultValue) {
		return Data.nvl(getStringValue(name), defaultValue);
	}
	
	/**
	 * Returns the boolean value of the specified attribute, or null if the attribute is not set or is null.
	 * @param name
	 * @return
	 */
	public Boolean getBooleanValue(String name) {
		return (Boolean)getValue(name);
	}
	
	/**
	 * Returns the boolean value of the specified attribute, or the default value if the attribute is not set or is null.
	 * @param name
	 * @param defaultValue
	 * @return
	 */
	public Boolean getBooleanValue(String name, boolean defaultValue) {
		return Data.nvl(getBooleanValue(name), defaultValue);
	}

	/**
	 * Returns the integer value of the specified attribute, or null if the attribute is not set or is null.
	 * @param name
	 * @return
	 */
	public Integer getIntegerValue(String name) {
		return (Integer)getValue(name);
	}
	
	/**
	 * Returns the integer value of the specified attribute, or the default value if the attribute is not set or is null.
	 * @param name
	 * @param defaultValue
	 * @return
	 */
	public Integer getIntegerValue(String name, int defaultValue) {
		return Data.nvl(getIntegerValue(name), defaultValue);
	}
	
	/**
	 * Returns the long value of the specified attribute, or null if the attribute is not set or is null.
	 * @param name
	 * @return
	 */
	public Long getLongValue(String name) {
		return (Long)getValue(name);
	}
	
	/**
	 * Returns the long value of the specified attribute, or the default value if the attribute is not set or is null.
	 * @param name
	 * @param defaultValue
	 * @return
	 */	
	public Long getLongValue(String name, long defaultValue) {
		return Data.nvl(getLongValue(name), defaultValue);
	}
	
	/**
	 * Returns the float value of the specified attribute, or null if the attribute is not set or is null.
	 * @param name
	 * @return
	 */
	public Float getFloatValue(String name) {
		return (Float)getValue(name);
	}
	
	/**
	 * Returns the float value of the specified attribute, or the default value if the attribute is not set or is null.
	 * @param name
	 * @param defaultValue
	 * @return
	 */
	public Float getFloatValue(String name, float defaultValue) {
		return Data.nvl(getFloatValue(name), defaultValue);
	}
	
	/**
	 * Returns the double value of the specified attribute, or null if the attribute is not set or is null.
	 * @param name
	 * @return
	 */
	public Double getDoubleValue(String name) {
		return (Double)getValue(name);
	}
	
	/**
	 * Returns the double value of the specified attribute, or the default value if the attribute is not set or is null.
	 * @param name
	 * @param defaultValue
	 * @return
	 */
	public Double getDoubleValue(String name, double defaultValue) {
		return Data.nvl(getDoubleValue(name), defaultValue);
	}
	
	/**
	 * Returns the LocalDate value of the specified attribute, or null if the attribute is not set or is null.
	 * @param name
	 * @return
	 */
	public LocalDate getLocalDateValue(String name) {
		return (LocalDate)getValue(name);
	}

	/**
	 * Returns the LocalDate value of the specified attribute, or the default value if the attribute is not set or is null.
	 * @param name
	 * @param defaultValue
	 * @return
	 */
	public LocalDate getLocalDateValue(String name, LocalDate defaultValue) {
		return Data.nvl(getLocalDateValue(name), defaultValue);
	}
	
	/**
	 * Returns the LocalDateTime value of the specified attribute, or null if the attribute is not set or is null.
	 * @param name
	 * @return
	 */
	public LocalDateTime getLocalDateTimeValue(String name) {
		return (LocalDateTime)getValue(name);
	}
	
	/**
	 * Returns the LocalDateTime value of the specified attribute, or the default value if the attribute is not set or is null.
	 * @param name
	 * @param defaultValue
	 * @return
	 */
	public LocalDateTime getLocalDateTimeValue(String name, LocalDateTime defaultValue) {
		return Data.nvl(getLocalDateTimeValue(name), defaultValue);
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
	 * Returns the string value of the specified attribute, escaped and quoted for use in an HTML attribute.
	 * For example, a value of Hello "World" would be returned as "Hello &quot;World&quot;".
	 * @param s
	 * @return
	 */
	private static String quote(String source) {
		return Data.isEmpty(source) ? "\"\"" : "\"%s\"".formatted(source.replace("\"", "&quot;"));
	}
	
	/**
	 * Returns a string of HTML attributes for the specified attribute names, including only those attributes that are set.
	 * For boolean attributes, the presence of the attribute implies a true value, so the attribute is included without a value.
	 * For example, if the "disabled" attribute is set to true, then " disabled" would be included in the result.  If the "title" attribute is set to "Hello", then " title=\"Hello\"" would be included in the result.
	 * @param include - An array of attribute names to include.  If null, then no attributes will be included.
	 * @return
	 */
	public String getHtmlAttributes(String[] include) {
		StringBuilder result = new StringBuilder();
		if (include != null)
			for (String name : include) {
				String value = getStringValue(name);
				if (value != null)
					result.append(isHtml5BooleanAttribute(name) ? " %s".formatted(name) : " %s=%s".formatted(name, quote(value)));
			}
		return result.toString();
	}
	
	/*
	 * Get the tag's ID attribute.  If one doesn't exist, then an ID is generated
	 * to ensure that all tags have unique IDs.
	 */
	public String getId() {
		if (getValue("id") == null)
			setValue("id", "autogen-%s".formatted(UUID.randomUUID().toString()));
		return (String)getValue("id"); 
	}
	
	@SuppressWarnings("unchecked")
	public String getParameters() {
		Vector<ParameterData> parameters = (Vector<ParameterData>)getValue("_parameters");
		String result = "";
		
		if (parameters != null)
			for (int i = 0; i < parameters.size(); i++)
				result += ((i == 0) ? "?" : "&") + parameters.get(i).getName() + "=" + parameters.get(i).getValue();
		return result;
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
        
	// Generated setters for common HTML attributes (alphabetical by attribute name)
	public void setAccept(String accept) { setValue("accept", accept); }
	public void setAcceptCharset(String acceptCharset) { setValue("accept-charset", acceptCharset); }
	public void setAccessKey(String accessKey) { setValue("accesskey", accessKey); }
	public void setAction(String action) { setValue("action", action); }
	public void setAlign(String align) { setValue("align", align); }
	public void setAlt(String alt) { setValue("alt", alt); }
	public void setAllowfullscreen(boolean allowfullscreen) { setValue("allowfullscreen", allowfullscreen); }
	public void setAsync(boolean async) { setValue("async", async); }
	public void setAutoCapitalize(String autoCapitalize) { setValue("autocapitalize", autoCapitalize); }
	public void setAutoComplete(String autoComplete) { setValue("autocomplete", autoComplete); }
	public void setAutofocus(boolean autofocus) { setValue("autofocus", autofocus); }
	public void setAutoplay(boolean autoplay) { setValue("autoplay", autoplay); }
	public void setCharset(String charset) { setValue("charset", charset); }
	public void setChecked(boolean checked) { setValue("checked", checked); }
	public void setClass(String className) { setValue("class", className); }
	public void setCols(String cols) { setValue("cols", cols); }
	public void setColSpan(String colSpan) { setValue("colspan", colSpan); }
	public void setContent(String content) { setValue("content", content); }
	public void setContentEditable(String contentEditable) { setValue("contenteditable", contentEditable); }
	public void setContextMenu(String contextMenu) { setValue("contextmenu", contextMenu); }
	public void setControls(boolean controls) { setValue("controls", controls); }
	public void setCoords(String coords) { setValue("coords", coords); }
	public void setCrossOrigin(String crossOrigin) { setValue("crossorigin", crossOrigin); }
	public void setDefer(boolean defer) { setValue("defer", defer); }
	public void setDir(String dir) { setValue("dir", dir); }
	public void setDisabled(boolean disabled) { setValue("disabled", disabled); }
	public void setDownload(boolean download) { setValue("download", download); }
	public void setEnctype(String enctype) { setValue("enctype", enctype); }
	public void setFor(String forAttr) { setValue("for", forAttr); }
	public void setForm(String form) { setValue("form", form); }
	public void setFormAction(String formAction) { setValue("formaction", formAction); }
	public void setFormEncType(String formEncType) { setValue("formenctype", formEncType); }
	public void setFormMethod(String formMethod) { setValue("formmethod", formMethod); }
	public void setFormNoValidate(boolean formNoValidate) { setValue("formnovalidate", formNoValidate); }
	public void setFormTarget(String formTarget) { setValue("formtarget", formTarget); }
	public void setHeight(String height) { setValue("height", height); }
	public void setHidden(boolean hidden) { setValue("hidden", hidden); }
	public void setHref(String href) { setValue("href", href); }
	public void setHrefLang(String hrefLang) { setValue("hreflang", hrefLang); }
	public void setId(String id) { setValue("id", id); }
	public void setIntegrity(String integrity) { setValue("integrity", integrity); }
	public void setIsMap(boolean isMap) { setValue("ismap", isMap); }
	public void setItemProp(String itemProp) { setValue("itemprop", itemProp); }
	public void setItemScope(boolean itemScope) { setValue("itemscope", itemScope); }
	public void setLabel(String label) { setValue("label", label); }
	public void setLang(String lang) { setValue("lang", lang); }
	public void setList(String list) { setValue("list", list); }
	public void setLoop(boolean loop) { setValue("loop", loop); }
	public void setMax(String max) { setValue("max", max); }
	public void setMaxLength(String maxLength) { setValue("maxlength", maxLength); }
	public void setMedia(String media) { setValue("media", media); }
	public void setMethod(String method) { setValue("method", method); }
	public void setMin(String min) { setValue("min", min); }
	public void setMultiple(boolean multiple) { setValue("multiple", multiple); }
	public void setMuted(boolean muted) { setValue("muted", muted); }
	public void setName(String name) { setValue("name", name); }
	public void setNoModule(boolean noModule) { setValue("nomodule", noModule); }
	public void setNoValidate(boolean noValidate) { setValue("novalidate", noValidate); }
	public void setOpen(boolean open) { setValue("open", open); }
	public void setPattern(String pattern) { setValue("pattern", pattern); }
	public void setPlaceholder(String placeholder) { setValue("placeholder", placeholder); }
	public void setPoster(String poster) { setValue("poster", poster); }
	public void setPreload(String preload) { setValue("preload", preload); }
	public void setReadOnly(boolean readOnly) { setValue("readonly", readOnly); }
	public void setRel(String rel) { setValue("rel", rel); }
	public void setRequired(boolean required) { setValue("required", required); }
	public void setReversed(boolean reversed) { setValue("reversed", reversed); }
	public void setRows(String rows) { setValue("rows", rows); }
	public void setRowSpan(String rowSpan) { setValue("rowspan", rowSpan); }
	public void setSandbox(String sandbox) { setValue("sandbox", sandbox); }
	public void setScope(String scope) { setValue("scope", scope); }
	public void setSelected(boolean selected) { setValue("selected", selected); }
	public void setSize(String size) { setValue("size", size); }
	public void setSrc(String src) { setValue("src", src); }
	public void setSrcSet(String srcSet) { setValue("srcset", srcSet); }
	public void setStep(String step) { setValue("step", step); }
	public void setStyle(String style) { setValue("style", style); }
	public void setTabIndex(String tabIndex) { setValue("tabindex", tabIndex); }
	public void setTarget(String target) { setValue("target", target); }
	public void setTitle(String title) { setValue("title", title); }
	public void setType(String type) { setValue("type", type); }
	public void setValue(String value) { setValue("value", value);}
	public void setWidth(String width) { setValue("width", width); }
	public void setWrap(String wrap) { setValue("wrap", wrap); }

	// Generated setters for HTML event attributes
	public void setOnAbort(String onAbort) { setValue("onabort", onAbort); }
	public void setOnAuxClick(String onAuxClick) { setValue("onauxclick", onAuxClick); }
	public void setOnBlur(String onBlur) { setValue("onblur", onBlur); }
	public void setOnCanPlay(String onCanPlay) { setValue("oncanplay", onCanPlay); }
	public void setOnCanPlayThrough(String onCanPlayThrough) { setValue("oncanplaythrough", onCanPlayThrough); }
	public void setOnChange(String onChange) { setValue("onchange", onChange); }
	public void setOnClick(String onClick) { setValue("onclick", onClick); }
	public void setOnClose(String onClose) { setValue("onclose", onClose); }
	public void setOnContextMenu(String onContextMenu) { setValue("oncontextmenu", onContextMenu); }
	public void setOnCueChange(String onCueChange) { setValue("oncuechange", onCueChange); }
	public void setOnDblClick(String onDblClick) { setValue("ondblclick", onDblClick); }
	public void setOnDrag(String onDrag) { setValue("ondrag", onDrag); }
	public void setOnDragEnd(String onDragEnd) { setValue("ondragend", onDragEnd); }
	public void setOnDragEnter(String onDragEnter) { setValue("ondragenter", onDragEnter); }
	public void setOnDragExit(String onDragExit) { setValue("ondragexit", onDragExit); }
	public void setOnDragLeave(String onDragLeave) { setValue("ondragleave", onDragLeave); }
	public void setOnDragOver(String onDragOver) { setValue("ondragover", onDragOver); }
	public void setOnDragStart(String onDragStart) { setValue("ondragstart", onDragStart); }
	public void setOnDrop(String onDrop) { setValue("ondrop", onDrop); }
	public void setOnDurationChange(String onDurationChange) { setValue("ondurationchange", onDurationChange); }
	public void setOnEnded(String onEnded) { setValue("onended", onEnded); }
	public void setOnError(String onError) { setValue("onerror", onError); }
	public void setOnFocus(String onFocus) { setValue("onfocus", onFocus); }
	public void setOnFocusIn(String onFocusIn) { setValue("onfocusin", onFocusIn); }
	public void setOnFocusOut(String onFocusOut) { setValue("onfocusout", onFocusOut); }
	public void setOnInput(String onInput) { setValue("oninput", onInput); }
	public void setOnInvalid(String onInvalid) { setValue("oninvalid", onInvalid); }
	public void setOnKeyDown(String onKeyDown) { setValue("onkeydown", onKeyDown); }
	public void setOnKeyPress(String onKeyPress) { setValue("onkeypress", onKeyPress); }
	public void setOnKeyUp(String onKeyUp) { setValue("onkeyup", onKeyUp); }
	public void setOnLoad(String onLoad) { setValue("onload", onLoad); }
	public void setOnLoadedData(String onLoadedData) { setValue("onloadeddata", onLoadedData); }
	public void setOnLoadedMetadata(String onLoadedMetadata) { setValue("onloadedmetadata", onLoadedMetadata); }
	public void setOnLoadStart(String onLoadStart) { setValue("onloadstart", onLoadStart); }
	public void setOnMouseDown(String onMouseDown) { setValue("onmousedown", onMouseDown); }
	public void setOnMouseEnter(String onMouseEnter) { setValue("onmouseenter", onMouseEnter); }
	public void setOnMouseLeave(String onMouseLeave) { setValue("onmouseleave", onMouseLeave); }
	public void setOnMouseMove(String onMouseMove) { setValue("onmousemove", onMouseMove); }
	public void setOnMouseOut(String onMouseOut) { setValue("onmouseout", onMouseOut); }
	public void setOnMouseOver(String onMouseOver) { setValue("onmouseover", onMouseOver); }
	public void setOnMouseUp(String onMouseUp) { setValue("onmouseup", onMouseUp); }
	public void setOnPause(String onPause) { setValue("onpause", onPause); }
	public void setOnPlay(String onPlay) { setValue("onplay", onPlay); }
	public void setOnPlaying(String onPlaying) { setValue("onplaying", onPlaying); }
	public void setOnProgress(String onProgress) { setValue("onprogress", onProgress); }
	public void setOnRateChange(String onRateChange) { setValue("onratechange", onRateChange); }
	public void setOnReset(String onReset) { setValue("onreset", onReset); }
	public void setOnResize(String onResize) { setValue("onresize", onResize); }
	public void setOnScroll(String onScroll) { setValue("onscroll", onScroll); }
	public void setOnSeeked(String onSeeked) { setValue("onseeked", onSeeked); }
	public void setOnSeeking(String onSeeking) { setValue("onseeking", onSeeking); }
	public void setOnSelect(String onSelect) { setValue("onselect", onSelect); }
	public void setOnSubmit(String onSubmit) { setValue("onsubmit", onSubmit); }
	public void setOnSuspend(String onSuspend) { setValue("onsuspend", onSuspend); }
	public void setOnTimeUpdate(String onTimeUpdate) { setValue("ontimeupdate", onTimeUpdate); }
	public void setOnToggle(String onToggle) { setValue("ontoggle", onToggle); }
	public void setOnTouchCancel(String onTouchCancel) { setValue("ontouchcancel", onTouchCancel); }
	public void setOnTouchEnd(String onTouchEnd) { setValue("ontouchend", onTouchEnd); }
	public void setOnTouchMove(String onTouchMove) { setValue("ontouchmove", onTouchMove); }
	public void setOnTouchStart(String onTouchStart) { setValue("ontouchstart", onTouchStart); }
	public void setOnTransitionEnd(String onTransitionEnd) { setValue("ontransitionend", onTransitionEnd); }
	public void setOnVolumeChange(String onVolumeChange) { setValue("onvolumechange", onVolumeChange); }
	public void setOnWaiting(String onWaiting) { setValue("onwaiting", onWaiting); }
	public void setOnWheel(String onWheel) { setValue("onwheel", onWheel); }
	public void setOnPointerDown(String onPointerDown) { setValue("onpointerdown", onPointerDown); }
	public void setOnPointerMove(String onPointerMove) { setValue("onpointermove", onPointerMove); }
	public void setOnPointerUp(String onPointerUp) { setValue("onpointerup", onPointerUp); }
	public void setOnPointerCancel(String onPointerCancel) { setValue("onpointercancel", onPointerCancel); }
	public void setOnPointerOver(String onPointerOver) { setValue("onpointerover", onPointerOver); }
	public void setOnPointerEnter(String onPointerEnter) { setValue("onpointerenter", onPointerEnter); }
	public void setOnPointerLeave(String onPointerLeave) { setValue("onpointerleave", onPointerLeave); }
	public void setOnPointerOut(String onPointerOut) { setValue("onpointerout", onPointerOut); }
	public void setOnGotPointerCapture(String onGotPointerCapture) { setValue("ongotpointercapture", onGotPointerCapture); }
	public void setOnLostPointerCapture(String onLostPointerCapture) { setValue("onlostpointercapture", onLostPointerCapture); }

}