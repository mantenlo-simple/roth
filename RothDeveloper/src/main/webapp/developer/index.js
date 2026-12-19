function parseMultiDialectSql(sqlScript) {
	const statements = [];
	let currentStatement = "";
	let startLine = 1;
	let currentLine = 1;
	
	// State Tracking
	let inSingleQuote = false;
	let inDoubleQuote = false;
	let inBacktick = false;		  // MySQL Identifiers
	let inSingleLineComment = false; // -- or #
	let inMultiLineComment = false;  // /* ... */
	
	// Advanced Quoting States
	let postgresDollarTag = null;	// PostgreSQL $$ or $tag$
	let oracleQuoteChar = null;	  // Oracle q'[...]'
	
	// Dynamic Delimiter Configuration
	let activeDelimiter = ";";
	let isLineStart = true;
	
	for (let i = 0; i < sqlScript.length; i++) {
		const char = sqlScript[i];
		const nextChar = sqlScript[i + 1];
		
		// Track line numbers
		if (char === '\n') {
			currentLine++;
			isLineStart = true;
		} else if (char !== ' ' && char !== '\r' && char !== '\t') {
			isLineStart = false;
		}

		// --- 1. ESCAPE & COMMENT HANDLING ---
		if (inSingleLineComment) {
			currentStatement += char;
			if (char === '\n') inSingleLineComment = false;
			continue;
		}

		if (inMultiLineComment) {
			currentStatement += char;
			if (char === '*' && nextChar === '/') {
				currentStatement += '/';
				i++;
				inMultiLineComment = false;
			}
			continue;
		}

		// --- 2. DIALECT QUOTING BLOCKS ---
		// PostgreSQL Dollar-Quoted Strings ($$ or $tag$)
		if (postgresDollarTag !== null) {
			currentStatement += char;
			if (char === '$') {
				const subStr = sqlScript.substring(i, i + postgresDollarTag.length);
				if (subStr === postgresDollarTag) {
					currentStatement += subStr.substring(1);
					i += postgresDollarTag.length - 1;
					postgresDollarTag = null;
				}
			}
			continue;
		}

		// Oracle Alternative Quoting Mechanism (q'<char>...<char>')
		if (oracleQuoteChar !== null) {
			currentStatement += char;
			const closeMap = { '[': ']', '{': '}', '(': ')', '<': '>' };
			const closer = closeMap[oracleQuoteChar] || oracleQuoteChar;
			if (char === closer && nextChar === "'") {
				currentStatement += "'";
				i++;
				oracleQuoteChar = null;
			}
			continue;
		}

		// Standard String Quotes
		if (inSingleQuote) {
			currentStatement += char;
			if (char === "'" && nextChar === "'") { // SQL standard escaping
				currentStatement += "'";
				i++;
			} else if (char === "'") {
				inSingleQuote = false;
			}
			continue;
		}

		if (inDoubleQuote) {
			currentStatement += char;
			if (char === '"') inDoubleQuote = false;
			continue;
		}

		if (inBacktick) {
			currentStatement += char;
			if (char === '`') inBacktick = false;
			continue;
		}

		// --- 3. DETECT NEW BLOCK ENTRY ---
		// Single-line comments (-- or MySQL #)
		if ((char === '-' && nextChar === '-') || char === '#') {
			inSingleLineComment = true;
			currentStatement += (char === '#') ? char : char + nextChar;
			if (char !== '#') i++;
			continue;
		}

		// Multi-line comments
		if (char === '/' && nextChar === '*') {
			inMultiLineComment = true;
			currentStatement += char + nextChar;
			i++;
			continue;
		}

		// PostgreSQL Dollar Quote Detection
		if (char === '$') {
			const dollarMatch = sqlScript.substring(i).match(/^(\$[a-zA-Z0-9_]*\$)/);
			if (dollarMatch) {
				postgresDollarTag = dollarMatch[1];
				currentStatement += postgresDollarTag;
				i += postgresDollarTag.length - 1;
				continue;
			}
		}

		// Oracle Alternative Quote Detection (q'[key...key]')
		if ((char === 'q' || char === 'Q') && nextChar === "'") {
			const candidateChar = sqlScript[i + 2];
			if (candidateChar && !/\s/.test(candidateChar)) {
				oracleQuoteChar = candidateChar;
				currentStatement += char + nextChar + candidateChar;
				i += 2;
				continue;
			}
		}

		// Standard Literal Boundaries
		if (char === "'") { inSingleQuote = true; currentStatement += char; continue; }
		if (char === '"') { inDoubleQuote = true; currentStatement += char; continue; }
		if (char === '`') { inBacktick = true; currentStatement += char; continue; }

		// --- 4. ENGINE-SPECIFIC CLIENT COMMAND DELIMITERS ---
		const remainingText = sqlScript.substring(i);

		// MySQL Dynamic Delimiter Directive ("DELIMITER $$")
		const mysqlDelimiterMatch = remainingText.match(/^DELIMITER\s+(\S+)/i);
		if (mysqlDelimiterMatch && (isLineStart || currentStatement.trim() === "")) {
			activeDelimiter = mysqlDelimiterMatch[1];
			// Advance parser past the delimiter command line
			const endOfLineIdx = remainingText.indexOf('\n');
			const skipLength = endOfLineIdx !== -1 ? endOfLineIdx : remainingText.length;
			i += skipLength - 1; 
			continue;
		}

		// MS SQL Server "GO" Command / Oracle Line Terminator "/"
		// These tools require the command to sit isolated on its own row/line.
		const isolatedTokenMatch = remainingText.match(/^(GO|\/)(?:\s*[\r\n]|$)/i);
		if (isolatedTokenMatch && (isLineStart || currentStatement.trim() === "")) {
			const token = isolatedTokenMatch[1];
			const trimmedStmt = currentStatement.trim();
			if (trimmedStmt.length > 0) {
				statements.push({ statement: trimmedStmt, startLine, endLine: currentLine });
			}
			currentStatement = "";
			i += token.length - 1;
			startLine = currentLine;
			continue;
		}

		// --- 5. EVALUATE RUNNING DELIMITER ---
		if (remainingText.startsWith(activeDelimiter)) {
			currentStatement += activeDelimiter;
			const trimmed = currentStatement.trim();
			if (trimmed.length > 0) {
				statements.push({ statement: trimmed, startLine, endLine: currentLine });
			}
			i += activeDelimiter.length - 1;
			currentStatement = "";
			startLine = currentLine;
			continue;
		}

		// Adjust tracking index for start rows dynamically
		if (currentStatement.trim() === "" && char.trim() !== "") {
			startLine = currentLine;
		}

		currentStatement += char;
	}

	// Capture dangling text structures without trailing delimiters
	const finalTrim = currentStatement.trim();
	if (finalTrim.length > 0) {
		statements.push({ statement: finalTrim, startLine, endLine: currentLine });
	}

	return statements;
}

/**
 * Finds the SQL statement object that covers a specific line number.
 * 
 * @param {Array} parsedStatements - The array of objects returned by parseMultiDialectSql
 * @param {number} targetLine - The line number you want to look up
 * @returns {Object|null} The matching statement object, or null if not found
 */
function findStatementByLine(parsedStatements, targetLine) {
	let low = 0;
	let high = parsedStatements.length - 1;
	
	while (low <= high) {
		const mid = Math.floor((low + high) / 2);
		const current = parsedStatements[mid];
		
		if (targetLine >= current.startLine && targetLine <= current.endLine) {
			return current; // Found the statement containing the line
		} else if (targetLine < current.startLine) {
			high = mid - 1; // Search the left half
		} else {
			low = mid + 1;  // Search the right half
		}
	}
	return null; // Line number is out of bounds or falls into a gap
}

var stmcache = new Object();
var rsltcache = new Object();
var oldDsn;
var tableId;
var tableName;

function openSettings() {
	Roth.execDialog('jndiSettings', contextRoot + '/Developer/loadSettings', null, 'JNDI Settings', 'cog');
	
	/*
	Settings:
		- Move row limit and max length to settings dialog?
		X Allow SystemAdmin to set which data sources are available to the Developer role.
		X Allow SystemAdmin to set whether available data sources are readonly to the Developer role.
	
	*/
}

if (sysAdmin)
	Roth.menu.addItem(null, 2, 'pm_2', 'Settings', 'javascript:openSettings();');

function adhocKeyDown(e) {
	if (!e) e = window.event;
	// F9 or Ctrl-Enter
	if ((e.keyCode == 120) || (e.ctrlKey && (e.keyCode == 13))) {
		execStatement(e);
		e.stopPropagation();
	}
}
addEvent(window, 'keydown', adhocKeyDown);

function addDsnTab() {
	var jndiname = _$v('jndiname');
	if (!jndiname) {
		Roth.getDialog('error').error('"JNDI Name" is required.');
		return false;
	}
	_$('formjndiname').value = jndiname;
	var tabset = _$('datasources');
	var ul = getChild(tabset, '0');
	for (var i = 0; i < ul.children.length; i++)
		if (getChild(ul.children[i], '0.1').innerHTML == jndiname) {
			Roth.getDialog('error').error('A tab for this datasource is already open.');
			return false;
		}
	var c = Roth.tabset.getTabCount('datasources');
	Roth.tabset.newTab('datasources', 'datasource_' + c, jndiname, 'database', true);
	Roth.tabset.newPage('dsnCont', 'datasource_' + c, true);
	Roth.tabset.setSelected('datasources', 'datasource_' + c);
	initAdhoc();
	return true;
}

var execControl = new Object();
async function execStatement(e, inproc, pwd) {
	updateLocalStorage();
	var form = _$('execForm');
	if (!inproc) {
		execControl.e = e;
		execControl.value = null;
		execControl.params = false;
		execControl.password = false;
		_$('params').value = '';
		_$('password').value = '';
	}
	if (await validateAdhoc(execControl.e)) {
		Roth.getDialog('wait').wait();
		_$v('password', pwd);
		submitForm(form, '');
		_$('password').value = '';
		_$('adhocStatementSend').value = '';
	}
}

var dsitbl = null;
function selDsiTbl(which) {
	if (which == dsitbl)
		return false;
	which.className = which.className.or('dsiTblSel');
	which.style.background = '';
	if (dsitbl) dsitbl.className = dsitbl.className.nor('dsiTblSel');
	dsitbl = which;
	return true;
}

async function getStatement(e, message) {
	if (!e) e = window.event;
	var value = e.shiftKey ? window.stm['datasource'].getSelection().trim() : await getAdhocStmt();
	if (!message)
		message = 'A statement is required.';
	if (value == '') { 
		Roth.getDialog('error').error(message); 
		return false; 
	}
	var result = value.reverse();
	var s = value; 
	var i = s.indexOf(' ');
	s = s.substring(0, i).toUpperCase().trim();
	if (s != 'SELECT' && s != 'WITH') {
		Roth.getDialog('error').error('Only a SELECT or WITH statement may be used.'); 
		return null; 
	}
	return encodeURIComponent(result);
}

async function getAdhocStmt(all) {

	let data = await getCodeMirrorValue(_$('adhocStatement'));
	if (all)
		return data.text;
	let line = data.selection.cursor?.line;
	let statements = parseMultiDialectSql(data.text);
	let stmt = line ? findStatementByLine(statements, line).statement : data.text.substring(data.selection.from, data.selection.to);
	document.title = `${line} - ${stmt}`; 
	return stmt;
}

async function getModelForStatement() {
	var stmt = await getStatement(); 
	if (!stmt) 
		return false; 
	Roth.getDialog('wait').wait();
	Roth.execDialog('pojogen', '/RothDeveloper/Developer/abbreviated', 'jndiname=' + _$v('jndiname') + '&statement=' + stmt, 'Create Java Object', 'coffee', 'packageName');
}

async function saveStatementToFile() {
	var stmt = await getAdhocStmt(true); 
	if (!stmt) 
		return false;
	Roth.file.save(stmt, 'file.sql', 'text/sql');
}

async function loadStatementFromFile() {
	Roth.file.open(function(result) {
		_$v('adhocStatement', result)
		setCodeMirrorValue('#adhocStatement', result);
	});
}

async function validateAdhoc(e) {
	if (!e) e = window.event;
	if (!execControl.value) {
		_$v('jndiname', _$v('jndiNameSelect'));
		var value = await getAdhocStmt(); // e.shiftKey ? window.stm['datasource'].getSelection().trim() : getAdhocStmt();
		if (value == '') { 
			Roth.getDialog('error').error('A statement is required.'); 
			return false; 
		}
		_$v('adhocStatementSend', value.reverse());
		execControl.value = value;
	}
	var s = execControl.value.trim();
	var p = lesserOfPos(s.indexOf(' '), s.indexOf('\n'));
	s = s.substring(0, p).trim().toUpperCase();
	if ((s != 'SELECT') && (s != 'INSERT') && (s != 'UPDATE') && (s != 'DELETE') &&
		(s != 'CREATE') && (s != 'ALTER') && (s != 'DECLARE') && (s != 'DROP') &&
		(s != 'WITH') && (s != 'DESCRIBE') && (s != 'EXPLAIN') && (s != 'SHOW')) {
		Roth.getDialog('error').error('Invalid statement.');
		return false;
	}
	if (!execControl.params) {
		execControl.params = true;
		var params = detectParams(execControl.value);
		if (params && (_$('params').value == '')) {
			var callback = function() {
				var x = 0;
				var s = _$('name' + x);
				while (s) {
					var n = _$v('name' + x);
					if (paramCache[n]) {
						_$v('type' + x, paramCache[n].type);
						if (paramCache[n].type == 'DATE') _$v('valued' + x, paramCache[n].value);
						else if (paramCache[n].type == 'DATETIME') _$v('valuedt' + x, paramCache[n].value);
						else _$v('valuesn' + x, paramCache[n].value);
						var d = paramCache[n].type == 'DATE';
						var dt = paramCache[n].type == 'DATETIME';
						_$('vn' + x).style.display = !d && !dt ? 'block' : 'none';
						_$('vd' + x).style.display = d ? 'block' : 'none';
						_$('vdt' + x).style.display = dt ? 'block' : 'none';
					}
					x++;
					s = _$('name' + x);
				}
			};
			Roth.execDialog('paramDlg', '/RothDeveloper/developer/_params.jsp', 'params=' + params.joinCSV(), 'Parameters', 'filter', null, null, null, null, null, callback);
			return false;
		}
	}
	if (!execControl.password) {
		execControl.password = true;
		if ((s != 'SELECT') && (s != 'WITH') && (s != 'DESCRIBE') && (s != 'EXPLAIN') && (s != 'SHOW') && (_$('password').value == '')) { 
			Roth.execDialog('pwdDlg', '/RothDeveloper/developer/_password.jsp', null, 'Password', 'key', '_password'); 
			return false; 
		}
	}
	return true;
}
var paramCache = new Object();
function detectParams(statement) {
	var params = null;
	var push = function() {
		if (!params) params = new Array();
		if (params.find(v => v === p))
			return;
		var x = params.length;
		params[x] = p;
		p = '';
		param = false;
	}
	var escape = false;
	var param = false;
	var prid = false; // prior char was ident
	var prie = false; // prior char was colon
	var p = '';
	for (var i = 0; i < statement.length; i++) {
		var c = statement.charAt(i);
		var colon = c == ':';
		var ident = ('' + c).match(/^[a-z0-9|_]+$/i);
		if (colon && !escape && !prid && !prie) escape = true;
		else if (colon && escape) escape = false; // Not a param either
		else if (ident && escape) { escape = false; param = true; }
		if (param && ident) p += c;
		else if (!ident) param = false;
		if (!param && (p != '')) push();
		prid = ident;
		prie = colon;
	}
	if (p != '') push();
	return params;
}
function setOrientation() {
	let jndiName = _$v('jndiname');
	window.location = `/RothDeveloper/Developer?orientation=${editOrientation}&jndiName=${jndiName}`;
}
function jndiChange(jndiName) {
	_$('jndiname').value = jndiName;
	let label = _$('jndinameLabel');
	if (label)
		label.innerText = jndiName;
	getChild(_$('dsiTabs'), '0.0.1').click();
	_$('objCont').innerHTML = '';
	Roth.ajax.selectUpdate({action: contextRoot + "/Developer/getSchemaOptions", params: "jndiName=" + jndiName, selectId: "__schemaSel", callback: () => {
		window.loading = true;
		restoreLocalStorage();
		window.loading = undefined;
	}});
}
function schemaChange(schema) {
	_$('schema').value = schema;
	let label = _$('schemaLabel');
	if (label)
		label.innerText = schema;
	if (!window.loading && !window.updating) 
		updateLocalStorage();
}
let updateLocalStorage = async () => {
	if (window.loading)
		return;
	window.updating = true;
	let jndiName = _$('jndiname').value;
	let schema = _$('schema').value || '';
	let limit = _$('limit').value || 500;
	let maxlen = _$('maxlen').value || 50;
	localStorage.setItem(`${jndiName}_sql`, await getAdhocStmt(true) || '');
	localStorage.setItem(`${jndiName}_result`, _$('result').children.length > 0 ? _$('result').children[0].innerText : '')
	localStorage.setItem(`${jndiName}_limit`, limit);
	localStorage.setItem(`${jndiName}_maxlen`, maxlen);
	localStorage.setItem(`${jndiName}_schema`, schema);
	window.updating = undefined;
};
let restoreLocalStorage = async () => {
	if (window.updating)
		return;
	window.loading = true;
	let jndiName = _$('jndiname').value;
	let statement = localStorage.getItem(`${jndiName}_sql`) || '';
	setCodeMirrorValue('#adhocStatement', statement);

	_$('result').innerHTML = '';
	_$('result').appendChild(document.createElement('PRE'));
	_$('result').children[0].innerText = localStorage.getItem(`${jndiName}_result`);
	_$('limit').value = localStorage.getItem(`${jndiName}_limit`);
	setValue(_$("rowLimit"), _$v('limit'));
	_$('maxlen').value = localStorage.getItem(`${jndiName}_maxlen`);
	setValue(_$("maxLength"), _$v('maxlen'));
	_$('schema').value = localStorage.getItem(`${jndiName}_schema`);
	setValue(_$("schemaSel"), _$v('schema'));
	setValue(_$("__schemaSel"), _$v('schema'));
	window.loading = false;
}
addEvent(window, 'load', async () => { window.loading = true; await initCodeMirrorEditors(); restoreLocalStorage(); window.loading = undefined; });