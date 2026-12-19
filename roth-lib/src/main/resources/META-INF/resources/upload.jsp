<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c"%>
<%@taglib uri="jakarta.tags.functions" prefix="fn"%>
<%@taglib uri="roth" prefix="r"%>
<%@taglib uri="roth-functions" prefix="rf"%>

<r:jspSecurity rolesAllowed="Authenticated"/>

<% com.roth.servlet.ActionServlet.processXsrf("GET", request, response); %>

<r:form action="${fn:startsWith(param['action'], 'javascript:') ? '#' : param['action']}" method="AJAX" encType="multipart/form-data" onAjax="Roth.ajax.messageCallback(request); ${not empty param['callback'] ? param['callback'] : ''}">
	<%--
	<r:file id="importFile" dataSource="${param['dataSource']}" filenameDataSource="" accept="${param['accept']}"/>
	 --%>
	<r:style>
		.upload-drag {
			background: #ffe;
		}/*
		.roth-input {
			input[type="file"] + span + svg {
				right: 10px;
				position: absolute;
				top: 8px;
				z-index: 0;
				cursor: pointer;
				padding: 10px 10px 10px 7px;
				margin: -9px -11px -9px 0;
			}
			
			&:hover {
				input[type="file"] + span + svg {
					background: #4442;
				}
			}
		}*/
	</r:style>
	<%--
	<r:wrap label="${param['inputLabel']}">
		<div class="roth-input" onclick="_$('importFile').click();" 
		     ondragover="this.classList.add('upload-drag');" 
		     ondragleave="this.classList.remove('upload-drag');"
		     ondrop="let fileInput = _$('importFile'); fileInput.files = event.dataTransfer.files; fileInput.onchange();"
		     onmouseover="let fileInput = _$('importFile'); if (!fileInput.onchange) fileInput.onchange = Roth.file.onChange;"
		     onclick="_$('importFile').click();">
			<input id="importFile" type="file" name="${param['dataSource']}" size="30" accept="${param['accept']}" multiple>
			<span style="position: absolute; left: 8px; top: 9px; white-space: nowrap; text-overflow: ellipsis; width: calc(100% - 36px); overflow: hidden;"></span>
			<em class="fa fa-folder-open"></em>
		</div>
	</r:wrap>
	 --%>
	 
	<r:file id="importFile" dataSource="${param['dataSource']}" filenameDataSource="filename" accept="${param['accept']}" multiple="true" required="true"/>
	
	<r:break height="8px"/>
	<c:set var="onClick" value=""/>
	<c:if test="${fn:startsWith(param['action'], 'javascript:')}">
		<c:set var="onClick" value="${fn:replace(param['action'], 'javascript:', '')}; return false;"/>
	</c:if>
	<r:button caption="${param['button']}" iconName="${param['icon']}" formSubmit="true" onClick="${onClick}"/>
	<r:button type="cancel" onClick="Roth.getParentDialog(this).hide();"/>
</r:form>