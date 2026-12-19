package com.roth.tags.ui;

import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.jsp.tagext.TagSupport;

/**
 * Base tag that provides storage for attributes and setters for common HTML
 * attributes. This class is intended to be extended by tag implementations
 * to centralize attribute handling.
 *
 * Setters are grouped in the Javadoc by the attributes they apply to. The
 * first group lists common (global) attributes that apply to all HTML
 * elements. Subsequent groups list attributes that apply to multiple tags;
 * the Javadoc for each setter denotes which tags it commonly applies to.
 */
public abstract class RothBaseTag extends TagSupport {
    private static final long serialVersionUID = 1L;

    /* ==========================================================
     * Common (global) attributes - apply to all HTML elements
     * ==========================================================
     */

    /**
     * id - Global attribute applied to all HTML elements.
     * @param id the unique identifier for the element
     */
    public void setId(String id) { setValue("id", id); }

    /**
     * class - Global attribute applied to all HTML elements.
     * @param cssClass space-separated list of classes
     */
    public void setClass(String cssClass) { setValue("class", cssClass); }

    /**
     * cssClass - alias for class attribute.
     * @param cssClass space-separated list of classes
     */
    public void setCssClass(String cssClass) { setValue("class", cssClass); }

    /**
     * style - Global attribute applied to all HTML elements.
     * @param style inline CSS style string
     */
    public void setStyle(String style) { setValue("style", style); }

    /**
     * title - Global attribute applied to all HTML elements.
     * @param title advisory title text
     */
    public void setTitle(String title) { setValue("title", title); }

    /**
     * lang - Global attribute applied to all HTML elements.
     * @param lang language code (e.g. en, fr)
     */
    public void setLang(String lang) { setValue("lang", lang); }

    /**
     * dir - Global attribute applied to all HTML elements.
     * @param dir directionality (e.g. ltr or rtl)
     */
    public void setDir(String dir) { setValue("dir", dir); }

    /**
     * accesskey - Global attribute applied to all HTML elements.
     * @param accessKey a shortcut key to activate/focus the element
     */
    public void setAccessKey(String accessKey) { setValue("accesskey", accessKey); }

    /**
     * tabindex - Global attribute applied to all HTML elements.
     * @param tabIndex integer tab order value
     */
    public void setTabIndex(String tabIndex) { setValue("tabindex", tabIndex); }

    /**
     * hidden - Global boolean attribute applied to all HTML elements.
     * @param hidden true to hide the element
     */
    public void setHidden(boolean hidden) { setValue("hidden", hidden ? "" : null); }

    /**
     * draggable - Global attribute applied to all HTML elements.
     * @param draggable true/false for drag behavior
     */
    public void setDraggable(String draggable) { setValue("draggable", draggable); }

    /**
     * spellcheck - Global attribute applied to all HTML elements.
     * @param spellcheck true/false to enable spell checking
     */
    public void setSpellCheck(String spellcheck) { setValue("spellcheck", spellcheck); }

    /**
     * contenteditable - Global attribute applied to all HTML elements.
     * @param editable true/false to make content editable
     */
    public void setContentEditable(String editable) { setValue("contenteditable", editable); }

    /**
     * translate - Global attribute applied to all HTML elements.
     * @param translate yes/no
     */
    public void setTranslate(String translate) { setValue("translate", translate); }

    /**
     * role - Global ARIA role attribute. Applies to most interactive elements.
     * @param role ARIA role name
     */
    public void setRole(String role) { setValue("role", role); }

    /* ==========================================================
     * Attributes shared by multiple tags (ordered roughly by how many
     * tags they commonly apply to)
     * ==========================================================
     */

    // Form-related attributes (form, input, button, textarea, select)

    /**
     * name - Applies to form-associated elements: input, select, textarea, button,
     * output, object, and a few others.
     * @param name the form control name
     */
    public void setName(String name) { setValue("name", name); }

    /**
     * form - Applies to input, button, select, textarea, output; refers to form id.
     * @param form the id of the form this element is associated with
     */
    public void setForm(String form) { setValue("form", form); }

    /**
     * disabled - Applies to form controls: input, button, select, textarea, optgroup, option.
     * @param disabled true to disable the control
     */
    public void setDisabled(boolean disabled) { setValue("disabled", disabled ? "" : null); }

    /**
     * readonly - Applies to input and textarea elements.
     * @param readOnly true to make the control read-only
     */
    public void setReadOnly(boolean readOnly) { setValue("readonly", readOnly ? "" : null); }

    /**
     * required - Applies to input, select, textarea.
     * @param required true to make the control required
     */
    public void setRequired(boolean required) { setValue("required", required ? "" : null); }

    /**
     * autofocus - Applies to input, textarea, select, and button.
     * @param autoFocus true to autofocus the element
     */
    public void setAutoFocus(boolean autoFocus) { setValue("autofocus", autoFocus ? "" : null); }

    /**
     * autocomplete - Applies to form and input elements.
     * @param autoComplete "on" or "off"
     */
    public void setAutoComplete(String autoComplete) { setValue("autocomplete", autoComplete); }

    /**
     * enctype - Applies to form elements.
     * @param enctype the encoding type (e.g. multipart/form-data)
     */
    public void setEncType(String enctype) { setValue("enctype", enctype); }

    /**
     * method - Applies to form elements.
     * @param method HTTP method for form submission (GET or POST)
     */
    public void setMethod(String method) { setValue("method", method); }

    /**
     * action - Applies to form elements.
     * @param action action URL for the form
     */
    public void setAction(String action) { setValue("action", action); }

    /**
     * accept-charset - Applies to form elements.
     * @param acceptCharset character encodings for form submission
     */
    public void setAcceptCharset(String acceptCharset) { setValue("accept-charset", acceptCharset); }

    // Input / control attributes

    /**
     * type - Applies to input and button elements.
     * @param type input type (text, checkbox, radio, submit, etc.)
     */
    public void setType(String type) { setValue("type", type); }

    /**
     * value - Applies to input, option, button, and a few others.
     * @param value the element value
     */
    public void setValue(String value) { setValue("value", value); }

    /**
     * placeholder - Applies to input and textarea.
     * @param placeholder placeholder text
     */
    public void setPlaceholder(String placeholder) { setValue("placeholder", placeholder); }

    /**
     * maxlength - Applies to input and textarea.
     * @param maxlength maximum number of characters
     */
    public void setMaxLength(String maxlength) { setValue("maxlength", maxlength); }

    /**
     * minlength - Applies to input and textarea.
     * @param minlength minimum number of characters
     */
    public void setMinLength(String minlength) { setValue("minlength", minlength); }

    /**
     * pattern - Applies to input elements.
     * @param pattern regular expression the value must match
     */
    public void setPattern(String pattern) { setValue("pattern", pattern); }

    /**
     * multiple - Applies to input (file) and select (multiple).
     * @param multiple true to allow multiple values
     */
    public void setMultiple(boolean multiple) { setValue("multiple", multiple ? "" : null); }

    /**
     * size - Applies to input and select elements.
     * @param size visual size (number)
     */
    public void setSize(String size) { setValue("size", size); }

    /**
     * min - Applies to input (number, date, etc.).
     * @param min minimum value
     */
    public void setMin(String min) { setValue("min", min); }

    /**
     * max - Applies to input (number, date, etc.).
     * @param max maximum value
     */
    public void setMax(String max) { setValue("max", max); }

    /**
     * step - Applies to input (number, range, date/time controls).
     * @param step stepping interval
     */
    public void setStep(String step) { setValue("step", step); }

    // Anchor / link attributes

    /**
     * href - Applies to a, area, link, base.
     * @param href the URL
     */
    public void setHref(String href) { setValue("href", href); }

    /**
     * target - Applies to a, form, base, area.
     * @param target browsing context name or _blank/_self/etc.
     */
    public void setTarget(String target) { setValue("target", target); }

    /**
     * rel - Applies to a and link elements.
     * @param rel relationship type(s)
     */
    public void setRel(String rel) { setValue("rel", rel); }

    /**
     * download - Applies to a and area elements.
     * @param download filename or boolean
     */
    public void setDownload(String download) { setValue("download", download); }

    /**
     * hreflang - Applies to a and link elements.
     * @param hreflang language of the linked resource
     */
    public void setHrefLang(String hreflang) { setValue("hreflang", hreflang); }

    // Image / media attributes

    /**
     * src - Applies to img, script, iframe, audio, video, source, track, input(image), etc.
     * @param src resource URL
     */
    public void setSrc(String src) { setValue("src", src); }

    /**
     * alt - Applies to img and area elements.
     * @param alt alternative text
     */
    public void setAlt(String alt) { setValue("alt", alt); }

    /**
     * width - Applies to img, video, canvas, iframe, etc.
     * @param width width in CSS pixels or other units
     */
    public void setWidth(String width) { setValue("width", width); }

    /**
     * height - Applies to img, video, canvas, iframe, etc.
     * @param height height in CSS pixels or other units
     */
    public void setHeight(String height) { setValue("height", height); }

    /**
     * controls - Applies to audio and video elements.
     * @param controls boolean-like value to show controls
     */
    public void setControls(boolean controls) { setValue("controls", controls ? "" : null); }

    /**
     * autoplay - Applies to audio and video elements.
     * @param autoplay boolean-like value to autoplay
     */
    public void setAutoPlay(boolean autoplay) { setValue("autoplay", autoplay ? "" : null); }

    /**
     * muted - Applies to audio and video elements.
     * @param muted boolean-like value to mute
     */
    public void setMuted(boolean muted) { setValue("muted", muted ? "" : null); }

    /**
     * loop - Applies to audio and video elements.
     * @param loop boolean-like value to loop playback
     */
    public void setLoop(boolean loop) { setValue("loop", loop ? "" : null); }

    // Table attributes

    /**
     * colspan - Applies to td and th elements.
     * @param colspan number of columns to span
     */
    public void setColSpan(String colspan) { setValue("colspan", colspan); }

    /**
     * rowspan - Applies to td and th elements.
     * @param rowspan number of rows to span
     */
    public void setRowSpan(String rowspan) { setValue("rowspan", rowspan); }

    /**
     * headers - Applies to td and th elements.
     * @param headers list of header cell ids
     */
    public void setHeaders(String headers) { setValue("headers", headers); }

    /**
     * scope - Applies to th elements.
     * @param scope row/col scope value
     */
    public void setScope(String scope) { setValue("scope", scope); }

    // ARIA attributes (generic setter for aria-* attributes)

    /**
     * Set an ARIA attribute (aria-*) on the element. Use the full attribute
     * name including the aria- prefix.
     * @param ariaName full aria attribute name (e.g. aria-label)
     * @param value value for the aria attribute
     */
    public void setAria(String ariaName, String value) { setValue(ariaName, value); }

    // Data-* attributes (generic setter)

    /**
     * Set a data-* attribute for the element. Provide the full attribute
     * name including the data- prefix.
     * @param dataName full data attribute name (e.g. data-test)
     * @param value value for the data attribute
     */
    public void setData(String dataName, String value) { setValue(dataName, value); }

    // Event handler attributes (common events - apply to many interactive elements)

    /**
     * onclick - Common event attribute for many elements (a, button, input, etc.).
     * @param onClick JavaScript code to run on click
     */
    public void setOnClick(String onClick) { setValue("onclick", onClick); }

    public void setOnDblClick(String onDblClick) { setValue("ondblclick", onDblClick); }
    public void setOnMouseDown(String onMouseDown) { setValue("onmousedown", onMouseDown); }
    public void setOnMouseUp(String onMouseUp) { setValue("onmouseup", onMouseUp); }
    public void setOnMouseOver(String onMouseOver) { setValue("onmouseover", onMouseOver); }
    public void setOnMouseOut(String onMouseOut) { setValue("onmouseout", onMouseOut); }
    public void setOnMouseMove(String onMouseMove) { setValue("onmousemove", onMouseMove); }
    public void setOnKeyDown(String onKeyDown) { setValue("onkeydown", onKeyDown); }
    public void setOnKeyPress(String onKeyPress) { setValue("onkeypress", onKeyPress); }
    public void setOnKeyUp(String onKeyUp) { setValue("onkeyup", onKeyUp); }
    public void setOnFocus(String onFocus) { setValue("onfocus", onFocus); }
    public void setOnBlur(String onBlur) { setValue("onblur", onBlur); }
    public void setOnChange(String onChange) { setValue("onchange", onChange); }
    public void setOnInput(String onInput) { setValue("oninput", onInput); }

    // Drag & drop events
    public void setOnDrag(String onDrag) { setValue("ondrag", onDrag); }
    public void setOnDragStart(String onDragStart) { setValue("ondragstart", onDragStart); }
    public void setOnDragEnd(String onDragEnd) { setValue("ondragend", onDragEnd); }
    public void setOnDragEnter(String onDragEnter) { setValue("ondragenter", onDragEnter); }
    public void setOnDragLeave(String onDragLeave) { setValue("ondragleave", onDragLeave); }
    public void setOnDragOver(String onDragOver) { setValue("ondragover", onDragOver); }
    public void setOnDrop(String onDrop) { setValue("ondrop", onDrop); }

    // Pointer / touch events
    public void setOnPointerDown(String onPointerDown) { setValue("onpointerdown", onPointerDown); }
    public void setOnPointerUp(String onPointerUp) { setValue("onpointerup", onPointerUp); }
    public void setOnPointerMove(String onPointerMove) { setValue("onpointermove", onPointerMove); }
    public void setOnPointerCancel(String onPointerCancel) { setValue("onpointercancel", onPointerCancel); }
    public void setOnPointerOver(String onPointerOver) { setValue("onpointerover", onPointerOver); }
    public void setOnPointerOut(String onPointerOut) { setValue("onpointerout", onPointerOut); }
    public void setOnPointerEnter(String onPointerEnter) { setValue("onpointerenter", onPointerEnter); }
    public void setOnPointerLeave(String onPointerLeave) { setValue("onpointerleave", onPointerLeave); }
    public void setOnTouchStart(String onTouchStart) { setValue("ontouchstart", onTouchStart); }
    public void setOnTouchMove(String onTouchMove) { setValue("ontouchmove", onTouchMove); }
    public void setOnTouchEnd(String onTouchEnd) { setValue("ontouchend", onTouchEnd); }
    public void setOnTouchCancel(String onTouchCancel) { setValue("ontouchcancel", onTouchCancel); }

    // Clipboard / selection / input events
    public void setOnCopy(String onCopy) { setValue("oncopy", onCopy); }
    public void setOnCut(String onCut) { setValue("oncut", onCut); }
    public void setOnPaste(String onPaste) { setValue("onpaste", onPaste); }
    public void setOnBeforeInput(String onBeforeInput) { setValue("onbeforeinput", onBeforeInput); }
    public void setOnBeforeCopy(String onBeforeCopy) { setValue("onbeforecopy", onBeforeCopy); }
    public void setOnBeforeCut(String onBeforeCut) { setValue("onbeforecut", onBeforeCut); }
    public void setOnBeforePaste(String onBeforePaste) { setValue("onbeforepaste", onBeforePaste); }
    public void setOnSelect(String onSelect) { setValue("onselect", onSelect); }

    // Wheel / scroll / context
    public void setOnWheel(String onWheel) { setValue("onwheel", onWheel); }
    public void setOnScroll(String onScroll) { setValue("onscroll", onScroll); }
    public void setOnContextMenu(String onContextMenu) { setValue("oncontextmenu", onContextMenu); }

    // Load / error / abort
    public void setOnLoad(String onLoad) { setValue("onload", onLoad); }
    public void setOnError(String onError) { setValue("onerror", onError); }
    public void setOnAbort(String onAbort) { setValue("onabort", onAbort); }

    // Media-specific events (audio / video)
    public void setOnCanPlay(String onCanPlay) { setValue("oncanplay", onCanPlay); }
    public void setOnCanPlayThrough(String onCanPlayThrough) { setValue("oncanplaythrough", onCanPlayThrough); }
    public void setOnDurationChange(String onDurationChange) { setValue("ondurationchange", onDurationChange); }
    public void setOnEmptied(String onEmptied) { setValue("onemptied", onEmptied); }
    public void setOnEnded(String onEnded) { setValue("onended", onEnded); }
    public void setOnPause(String onPause) { setValue("onpause", onPause); }
    public void setOnPlay(String onPlay) { setValue("onplay", onPlay); }
    public void setOnPlaying(String onPlaying) { setValue("onplaying", onPlaying); }
    public void setOnProgress(String onProgress) { setValue("onprogress", onProgress); }
    public void setOnRateChange(String onRateChange) { setValue("onratechange", onRateChange); }
    public void setOnSeeked(String onSeeked) { setValue("onseeked", onSeeked); }
    public void setOnSeeking(String onSeeking) { setValue("onseeking", onSeeking); }
    public void setOnStalled(String onStalled) { setValue("onstalled", onStalled); }
    public void setOnSuspend(String onSuspend) { setValue("onsuspend", onSuspend); }
    public void setOnTimeUpdate(String onTimeUpdate) { setValue("ontimeupdate", onTimeUpdate); }
    public void setOnVolumeChange(String onVolumeChange) { setValue("onvolumechange", onVolumeChange); }
    public void setOnLoadedMetadata(String onLoadedMetadata) { setValue("onloadedmetadata", onLoadedMetadata); }
    public void setOnLoadedData(String onLoadedData) { setValue("onloadeddata", onLoadedData); }

    // Form/button additional attributes
    public void setFormAction(String formAction) { setValue("formaction", formAction); }
    public void setFormMethod(String formMethod) { setValue("formmethod", formMethod); }
    public void setFormEncType(String formEncType) { setValue("formenctype", formEncType); }
    public void setFormTarget(String formTarget) { setValue("formtarget", formTarget); }
    public void setFormNoValidate(boolean formNoValidate) { setValue("formnovalidate", formNoValidate ? "" : null); }
    public void setNoValidate(boolean noValidate) { setValue("novalidate", noValidate ? "" : null); }

    // Input/file attributes
    public void setAccept(String accept) { setValue("accept", accept); }
    public void setCapture(String capture) { setValue("capture", capture); }
    public void setList(String list) { setValue("list", list); }
    public void setInputMode(String inputMode) { setValue("inputmode", inputMode); }

    // Image / resource attributes
    public void setCrossOrigin(String crossOrigin) { setValue("crossorigin", crossOrigin); }
    public void setDecoding(String decoding) { setValue("decoding", decoding); }
    public void setLoading(String loading) { setValue("loading", loading); }
    public void setSrcSet(String srcset) { setValue("srcset", srcset); }
    public void setSizes(String sizes) { setValue("sizes", sizes); }
    public void setReferrerPolicy(String referrerPolicy) { setValue("referrerpolicy", referrerPolicy); }

    // Script / link / resource attributes
    public void setAsync(boolean async) { setValue("async", async ? "" : null); }
    public void setDefer(boolean defer) { setValue("defer", defer ? "" : null); }
    public void setNoModule(boolean noModule) { setValue("nomodule", noModule ? "" : null); }
    public void setIntegrity(String integrity) { setValue("integrity", integrity); }
    public void setMedia(String media) { setValue("media", media); }
    public void setFetchPriority(String fetchPriority) { setValue("fetchpriority", fetchPriority); }

    // Media attributes
    public void setPlaysInline(boolean playsInline) { setValue("playsinline", playsInline ? "" : null); }
    public void setPreload(String preload) { setValue("preload", preload); }

    // Iframe attributes
    public void setAllowFullScreen(boolean allowFullScreen) { setValue("allowfullscreen", allowFullScreen ? "" : null); }
    public void setSandbox(String sandbox) { setValue("sandbox", sandbox); }

    // Area attributes
    public void setPing(String ping) { setValue("ping", ping); }
    public void setCoords(String coords) { setValue("coords", coords); }
    public void setShape(String shape) { setValue("shape", shape); }

    // Misc: crossorigin alias
    public void setCrossorigin(String crossorigin) { setValue("crossorigin", crossorigin); }

    // Miscellaneous attributes

    /**
     * titleAttr - alias for title to avoid clashing with Javadoc tools
     * @param title title text
     */
    public void setTitleAttr(String title) { setValue("title", title); }

    /*
     * Remaining HTML5 attributes / events not explicitly implemented above:
     *
     * Global / Microdata / Web Component attributes:
     * - autocapitalize (global)
     * - slot (Web Components)
     * - part (Web Components)
     * - is (type extension for custom elements)
     * - inert (global - make subtree inert)
     * - itemprop, itemscope, itemtype, itemid (microdata / schema)
     * - nonce (CSP - present on script/style)
     *
     * Resource / link / image attributes not exhaustively listed above:
     * - referrerpolicy (added above), crossorigin (added), integrity (added)
     * - importance (non-standard / UA hint)
     * - picture/source specific attributes (type/media already covered partly)
     *
     * Additional events (mostly document/window-level or rare per-element):
     * - onselectionchange (document-level)
     * - onresize (window-level)
     * - onbeforeunload / onunload (window-level)
     * - onhashchange (window-level)
     *
     * Deprecated / presentational attributes intentionally omitted:
     * - cellpadding, cellspacing, border (presentational table attributes)
     * - bgcolor, align (deprecated)
     *
     * If you prefer to support every single HTML attribute explicitly, we can
     * add more setters. Alternatively, you can call setValue(name,value)
     * directly (the tag storage accepts arbitrary attribute names) or add a
     * generic helper such as:
     *   public void setAttribute(String name, String value) { setValue(name, value); }
     *
     * The above list is not exhaustive but documents the higher-value items
     * remaining after adding the prioritized attributes and events.
     */
}
