// ==========================================
// GLOBALLY EXPOSED LAZY INITIALIZERS
// ==========================================

/**
 * Dynamically loads and instantiates HugeRTE rich text editor
 * @param {string|HTMLElement} target - The textarea element or its ID selector
 * @param {Object} [customOptions] - Optional configuration overrides
 */
window.loadHugeRTE = async function (target, customOptions = {}) {
	const targetElement = typeof target === 'string' ? document.getElementById(target) : target;
	if (!targetElement) {
		console.error('[LazyLoad] HugeRTE target element not found.');
		return null;
	}
	if (!targetElement.id) 
		targetElement.id = `hugerte-${Date.now()}-${Math.random()}`;

	try {
		// Lazy load HugeRTE module
		//const hugerte = await import('hugerte');
		const hugerte = window.hugerte; // Use global UMD version loaded via script tag
		const uploadUrl = targetElement.dataset.uploadUrl;
		// Default configuration following HugeRTE conventions
		const defaultOptions = {
			plugins: 'autolink code codesample fullscreen image link lists table wordcount',
			toolbar: 'undo redo | formatselect | bold italic underline | alignleft aligncenter alignright | bullist numlist | outdent indent | code | codesample image link table',
			height: '100%',
			width: '100%',
			resize: false,
			statusbar: true,
			menubar: false,
			promotion: false,
			branding: false,
			//images_upload_url: uploadUrl,
			images_upload_handler: !uploadUrl ? undefined : (blobInfo, progress) => new Promise((resolve, reject) => {
				const formData = new FormData();
				// 1. Append the csrf token
				const tokens = document.getElementsByName("_csrf-token");
				const token = tokens.length > 0 ? tokens[0].value : '';
				formData.append('_csrf-token', token);
				// 2. Append the image file
				formData.append('file', blobInfo.blob(), blobInfo.filename());
				const xhr = new XMLHttpRequest();
				xhr.open('POST', uploadUrl);
				// Track upload progress for the editor UI
				xhr.upload.onprogress = (e) => {
					if (e.lengthComputable) {
						progress((e.loaded / e.total) * 100);
					}
				};
				xhr.onload = () => {
					if (xhr.status < 200 || xhr.status >= 300) {
						reject(`HTTP Error: ${xhr.status}`);
						return;
					}
					const json = JSON.parse(xhr.responseText);
					if (!json || typeof json.location !== 'string') {
						reject(`Invalid JSON response: ${xhr.responseText}`);
						return;
					}
					// Resolve with the uploaded image URL
					resolve(json.location);
				};
				xhr.onerror = () => {
					reject('Image upload failed due to a network error.');
				};
				xhr.send(formData);
			}),
			codesample_languages: [
				{ text: 'SQL', value: 'sql' },
				{ text: 'HTML/XML', value: 'markup' },
				{ text: 'JavaScript', value: 'javascript' },
				{ text: 'Python', value: 'python' }
			],
			...customOptions
		};

		// Initialize HugeRTE
		const editors = hugerte.init({
			selector: `#${targetElement.id}`,
			...defaultOptions
		});
		
		const editor = Array.isArray(editors) ? editors[0] : editors;
		if (!editor) {
			console.error('[LazyLoad] HugeRTE failed to create an editor.');
			return null;
		}
		
		// Sync content back to original textarea on blur
		// THIS IS A PROBLEM SECTION.  "on" is not a function.  This may be OBE becuase of the submitForm function in roth.js.
		/*
		editor.on('blur', () => {
			if (typeof targetElement !== 'undefined' && targetElement.tagName === 'TEXTAREA') {
				targetElement.value = editor.getContent();
			}
		});
		*/

		return editor;
	} catch (err) {
		console.error('[LazyLoad] Failed to initialize HugeRTE:', err);
		return null;
	}
};

/**
 * Initializes all HugeRTE editors on the page with data attributes
 * Looks for elements with class 'roth-hugerte' and initializes them
 */
window.initHugeRTEEditors = async function () {
	const hugerteinputs = document.querySelectorAll('.roth-hugerte');
	for (const input of hugerteinputs) {
		if (!input.boundTo) {
			try {
				const customOptions = {};
				
				// Allow configuration via data attributes
				if (input.dataset.toolbar) {
					customOptions.toolbar = input.dataset.toolbar;
				}
				if (input.dataset.plugins) {
					customOptions.plugins = input.dataset.plugins;
				}
				if (input.dataset.height) {
					customOptions.height = input.dataset.height;
				}

				// Ensure element has an ID for HugeRTE
				if (!input.id) {
					input.id = `hugerte-${Date.now()}-${Math.random()}`;
				}

				const editor = await window.loadHugeRTE(input, customOptions);
				if (editor) {
					input.boundTo = editor;
				}
			} catch (err) {
				console.error('[LazyLoad] Failed to initialize HugeRTE on', input, err);
			}
		}
	}
};

/**
 * Dynamically loads and instantiates CodeMirror 6.0.2
 * @param {HTMLElement} parentElement - The container element to mount CodeMirror into
 * @param {string} [initialDoc] - Optional initial text content
 */
window.loadCodeMirror = async function (parentElement, initialDoc = '') {
	if (!parentElement) {
		console.error('[LazyLoad] CodeMirror parent element not found.');
		return null;
	}
	const tabSize = parentElement.dataset.tabSize || 4;
	const indent = parentElement.dataset.useTab === 'false' ? " ".repeat(tabSize) : "\t";
	const language = parentElement.dataset.language || 'javascript';
	const sqlDialect = parentElement.dataset.dialect;

	// Lazy load core setup modules and language packs
	const { EditorView, basicSetup } = await import('codemirror');
	const { keymap, showPanel } = await import('@codemirror/view');
	const { EditorState } = await import('@codemirror/state');
	const { defaultKeymap, indentWithTab, goLineLeft, goLineRight } = await import('@codemirror/commands');
	const { indentUnit } = await import("@codemirror/language");
	
	
	let langExtensions = [];
	if (language === 'javascript') {
		const { javascript } = await import('@codemirror/lang-javascript');
		langExtensions = [ javascript() ];
	} 
	else if (language === 'html') {
		const { html } = await import('@codemirror/lang-html');
		langExtensions = [ html() ];
	}
	else if (language === 'sql') {
		const { sql } = await import('@codemirror/lang-sql');
		langExtensions = sqlDialect ? [ sql({dialect:{name:sqlDialect}}) ] : [ sql() ];
	}
	else if (language === 'java') {
		const { java } = await import('@codemirror/lang-java');
		langExtensions = [ java() ];
	}	
	else if (language === 'json') {
		const { json } = await import('@codemirror/lang-json');
		langExtensions = [ json() ];
	}
	else if (language === 'xml') {
		const { xml } = await import('@codemirror/lang-xml');
		langExtensions = [ xml() ];
	}
	else if (language === 'markdown') {
		const { markdown } = await import('@codemirror/lang-markdown');
		langExtensions = [ markdown() ];
	}
	
	function statusBarPanel(view) {
		// Create the DOM element for the status bar
		const dom = document.createElement("div");
		dom.className = "cm-status-bar";

		// Helper to update the text inside the status bar
		function updateText(state) {
			const chars = state.doc.length;
			const lines = state.doc.lines;
			dom.textContent = `Lines: ${lines}  |  Characters: ${chars}`;
		}

		// Set initial value
		updateText(view.state);

		return {
			dom,
			// Automatically called by CodeMirror whenever the editor updates
			update(update) {
				if (update.docChanged) {
					updateText(update.state);
				}
			}
		};
	}
	const statusBarExtension = showPanel.of((view) => statusBarPanel(view));
	const statusBarTheme = EditorView.theme({
		".cm-status-bar": {
			padding: "2px 8px 3px 8px",
			backgroundColor: "#fafafa",
			borderTop: "1px solid #eee",
			fontFamily: "monospace",
			fontSize: "12px",
			color: "#333",
			display: "flex",
			justifyContent: "flex-end"
		}
	});
	
	
	const RothBlurExtension = EditorView.domEventHandlers({
		blur(event, view) {
			const docContent = view.state.doc.toString();
			parentElement.previousElementSibling.value = docContent;
		}
	});
	
	return new EditorView({
		doc: initialDoc,
		extensions: [
			...langExtensions,
			basicSetup, 
			// javascript(),
			keymap.of([
				...defaultKeymap,
				indentWithTab,
				{ key: "Home", run: goLineLeft },
			 	{ key: "End", run: goLineRight }
			]),
			indentUnit.of(indent), 
			EditorState.tabSize.of(tabSize),
			RothBlurExtension,
			statusBarExtension,
			statusBarTheme
		],
		parent: parentElement
	});
};

// Get the text and selection/caret info from a CodeMirror editor instance.
// Returns an object with `text` (string) and `selection` (indexes and line/col info).
// Usage: const info = await window.getCodeMirrorValue(containerOrSelector);
window.getCodeMirrorValue = async function (containerOrSelector) {
	let container = typeof containerOrSelector === 'string'
		? document.querySelector(containerOrSelector)
		: containerOrSelector;
	if (!container) {
		console.warn('getCodeMirrorValue: container not found', containerOrSelector);
		return null;
	}
	let bound = container.boundTo;
	if (!bound) {
		console.warn('getCodeMirrorValue: editor not initialized on', container);
		return null;
	}
	// bound might be a Promise or an EditorView instance
	const view = (typeof bound.then === 'function') ? await bound : bound;
	if (!view || !view.state) {
		console.warn('getCodeMirrorValue: invalid EditorView', view);
		return null;
	}

	const text = view.state.doc.toString();
	const mainSel = view.state.selection.main; // single primary selection
	const from = mainSel.from;
	const to	= mainSel.to;
	const collapsed = mainSel.empty;

	// helper: convert absolute pos to { line, col } (1-based)
	function posToLineCol(pos) {
		const line = view.state.doc.lineAt(pos);
		return { line: line.number, col: pos - line.from + 1 };
	}

	const selection = {
		from,					 // start index (0-based)
		to,						// end index (0-based)
		collapsed,			  // true if caret (no range)
		start: posToLineCol(from),
		end:	posToLineCol(to),
		cursor: collapsed ? posToLineCol(from) : null
	};

	return { text, selection };
};

window.setCodeMirrorValue = async function (containerOrSelector, text, options = {}) {
	let container = typeof containerOrSelector === 'string' ? document.querySelector(containerOrSelector) : containerOrSelector;
	if (!container) {
		console.warn('setCodeMirrorValue: container not found', containerOrSelector);
		return;
	}
	let bound = container.boundTo;
	if (!bound) {
		console.warn('setCodeMirrorValue: editor not initialized on', container);
		return;
	}
	// bound may be a Promise (if some other code stored the promise) or the EditorView
	const view = (typeof bound.then === 'function') ? await bound : bound;
	if (!view || typeof view.dispatch !== 'function') {
		console.warn('setCodeMirrorValue: invalid EditorView', view);
		return;
	}
	const newText = String(text || '');
	view.dispatch({
		changes: { from: 0, to: view.state.doc.length, insert: newText }
	});
	// Optionally place cursor at end
	if (options.cursor === 'end') {
		try {
			const { EditorSelection } = await import('@codemirror/state');
			const pos = newText.length;
			view.dispatch({ selection: EditorSelection.cursor(pos) });
		} catch (err) {
			// non-fatal: EditorSelection import failed
			console.warn('setCodeMirrorValue: could not set cursor position', err);
		}
	}
	// Keep underlying form element (if present) in sync
	if (container.previousElementSibling && 'value' in container.previousElementSibling) {
		container.previousElementSibling.value = newText;
	}
};

window.initCodeMirrorEditors = async () => {
	const cminputs = document.querySelectorAll('.roth-codemirror');
	for (const input of cminputs) {
		if (!input.boundTo) {
			try {
				const initial = input.previousElementSibling?.value || '';
				const view = await window.loadCodeMirror(input, initial);
				input.boundTo = view;
			}
			catch (err) {
				console.error('[LazyLoad] Failed to initialize CodeMirror on', input, err);
			}
		}
	}
};

/**
 * Dynamically loads and instantiates Chart.js 4.5.1
 * @param {HTMLCanvasElement|string} canvas - The canvas element or its ID selector
 * @param {Object} chartConfig - Full Chart.js configuration object (type, data, options)
 */
window.loadChartJS = async function (canvas, chartConfig) {
	const canvasElement = typeof canvas === 'string' ? document.getElementById(canvas) : canvas;
	if (!canvasElement) {
		console.error('[LazyLoad] Chart.js canvas element not found.');
		return null;
	}

	// Lazy load Chart class and standard components
	const { Chart, registerables } = await import('chart.js');
	Chart.register(...registerables);

	return new Chart(canvasElement, chartConfig);
};

console.log('[LazyLoad API] Main bundle ready. Global methods attached to window object.');
