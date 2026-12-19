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
//#[set path=com/roth/tags/html/resource/common]
function doAuthentication(redirect) {
	//Roth.execDialog('login', portalRoot + '/login.jsp', null, 'Login', 'login', 'userid');
	// php = Protocol Host Port
	//var php = location.protocol + '//' + location.host;
	var redirectRoot = location.pathname;
	redirectRoot = redirectRoot.substring(0, redirectRoot.indexOf('/', 1));
	redirectRoot += (redirectRoot == portalRoot) ? '/Auth' : '/auth.jsp';
	var themeId = !_$('_param_themeId') ? "" : _$('_param_themeId').value;
	var fontSize = parseFloat(window.getComputedStyle(document.body, null).getPropertyValue('font-size'));
	var dim = getWindowDimensions();
	var dlg = Roth.getDialog('login');
    dlg.caption = Roth.createIconCaption('sign-in-alt', '#[resource login]');
    dlg.message = ((!redirect) ? 'Your session has expired.<br/>Please login to continue.<br/>' + 
    	                         '<div class="jbreak" style="height: 0.5em;"></div>' : '') +
    	          '<iframe id="loginframe" style="" src="' + redirectRoot + '?' + (redirect ? 'redirect=' + encodeURIComponent(redirect) + '&' : '') + 'themeId=' + themeId + '&fontSize=' + fontSize + '" ' +
    	                   'style="border: none;" frameBorder="0" ' +  
    	                  // (isMobile ? '' :
    	                   'onload="Roth.sizeIframe(\'loginframe\', \'login\');"' + '/>';
    dlg.modal = true;
    dlg.show();
}
function authKeyDown(which, e) {
    if (window.event) e = window.event;
    if (e.keyCode == 13) {
    	if (which == _$('jsc_username')) {
        	_$('jsc_password').focus();
        }
        else if (which == _$('jsc_password')) {
            Roth.getDialog('wait').wait('Please wait while you are logged in...');
            document.forms[0].submit();
        }
    }
}
function getDaysToExpire() {
	if (!_$('pm_user.0')) return;
	var callback = function () {
		if ((this.readyState == 4) && (this.status == 200)) {
            var d = this.responseText;
            if (d.trim() != '') {
            	d = parseInt(d);
            	if (d > 10) {
            		var div = _$('pwdExpireWarning');
            		if (div) document.body.removeChild(div);
            		return;
            	}
            	var div = document.createElement('DIV');
            	div.id = 'pwdExpireWarning';
            	div.className = 'pwdExpire';
            	div.innerHTML = 'Your password will expire ' + (d == 1 ? 'tomorrow.' : 'in ' + d + ' days.');
            	document.body.appendChild(div);
            }
        }
	}
	executeAjax({callback: callback, method: 'GET', url: portalRoot + '/Profile/getDaysToExpire'});
}
addEvent(window, 'load', getDaysToExpire);
function openAdhoc() {
	Roth.getDialog('wait').wait();
	Roth.execDialog('adhoctool', developerRoot + '/Developer', 'dialog', 'Adhoc SQL Tool', 'sql', null, null, null, true, null,
		function() { 
		    window.stm = CodeMirror.fromTextArea(_$('adhocStatement'),
	                { mode: 'text/x-sql', 
	                  indentWithTabs: true, 
	                  smartIndent: true, 
	                  lineNumbers: true, 
	                  matchBrackets: true, 
	                  autofocus: true,
	                  reverseOnSave: true
		            });
	        window.stm.setSize(600, 300);
	        window.stm.refresh();
		});
}
function loadExtResource(filetype, filename, onload){
	if (filetype == 'js'){ //if filename is an external JavaScript file
		var fileref = document.createElement('script')
		fileref.setAttribute('type', 'text/javascript')
		fileref.setAttribute('src', filename)
		fileref.onload = onload;
	}
	else if (filetype == 'css'){ //if filename is an external CSS file
		var fileref = document.createElement('link')
		fileref.setAttribute('rel', 'stylesheet')
		fileref.setAttribute('type', 'text/css')
		fileref.setAttribute('href', filename)
	}
	if (typeof fileref != 'undefined')
		document.getElementsByTagName('head')[0].appendChild(fileref)
}
/*
var isCMinit = false;
function initCodeMirror(callback) {
	if (isCMinit) {
		if (callback) callback();
		return;
	}
	loadExtResource('css', portalRoot + '/codemirror/codemirror.css');
	loadExtResource('js', portalRoot + '/codemirror/codemirror.js', function() {
		loadExtResource('js', portalRoot + '/codemirror/xml.js');
		loadExtResource('js', portalRoot + '/codemirror/javascript.js');
		loadExtResource('js', portalRoot + '/codemirror/css.js');
		loadExtResource('js', portalRoot + '/codemirror/vbscript.js');
		loadExtResource('js', portalRoot + '/codemirror/htmlmixed.js');
		loadExtResource('js', portalRoot + '/codemirror/sql.js');
		isCMinit = true;
		if (callback) callback();
	});
}
*/
var isCJSinit = false;
function initChartJs(bundle) {
	if (isCJSinit)
		return;
	if (bundle)
		loadExtResource('js', portalRoot + '/chartjs/Chart.bundle.min.js');
	else
		loadExtResource('js', portalRoot + '/chartjs/Chart.min.js');
	isCJSinit = true;
}

let Avatar = {
	fileList: [],
	pageCount: 0,
	processList: (json, callback) => {
		Avatar.fileList = json;
		Avatar.pageCount = Math.ceil(json.length / 24);
		let grid = document.getElementById("avatars");
		_$v('avatar-page', parseInt(grid.dataset["page"]) + 1);
		_$('avatar-page-count').innerText = `${Avatar.pageCount}`;
		if (callback) callback();
	},
	load: (callback) => {
		Roth.ajax.jsonAction({action: `${portalRoot}/Profile/getAvatarList`, callback: json => { 
			setTimeout(Avatar.processList(json, callback), 100);
		}});
	},
	shift: (direction) => {
		let grid = document.getElementById("avatars");
		let page = parseInt(grid.dataset["page"]);
		
		if (direction === -1 && page > 0)
			page--;
		else if (direction === 1 && page < Avatar.pageCount - 1)
			page++;
		
		Avatar.setPage(page);
	},
	setPage: (page) => {
		let grid = document.getElementById("avatars");
		
		if (page < 0)
			page = 0;
		else if (page >= Avatar.pageCount)
			page = Avatar.pageCount - 1;
		
		for (let i = 0; i < 24; i++) {
			let img = grid.children[i].children[0];
			let x = page * 24 + i;
			if (x < Avatar.fileList.length) {
				img.src = `${portalRoot}${Avatar.fileList[x]}`;
				img.parentNode.title = Avatar.fileList[x];
				img.style.display = 'block';
				
			}
			else
				img.style.display = 'none';
		}
		
		grid.dataset["page"] = page;
		_$v('avatar-page', page + 1);
	},
	select: (filename) => {
		_$v('userImage', filename);
		_$('avatarImg').src = `/Roth${filename}`;
		Roth.getDialog('avatar').hide();
	},
	change: () => {
		Roth.execDialog({ id: 'avatar', url: `${portalRoot}/Profile/changeAvatar`, caption: 'Change Avatar', img: 'r.circle-user', execonshow: () => {
			Avatar.load();
		}});
	},
	delete: (uuid) => {
		var dlg = Roth.getDialog('confirmlogout');
		dlg.callback = function() {
			Roth.ajax.jsonAction({
				action: `${portalRoot}/Profile/deleteUploadedAvatar`,
				params: `uuid=${uuid}`,
				callback: json => {
					setTimeout(Avatar.processList(json, () => {
						Avatar.setPage(0);
						Roth.getDialog('alert').flash('Avatar deleted successfully.');
					}), 100);
				}
			});
		};
		dlg.confirm("Do you wish to permantently delete this avatar?");
	},
	closeDialog: () => { Roth.getDialog('upload').hide(); }
};
