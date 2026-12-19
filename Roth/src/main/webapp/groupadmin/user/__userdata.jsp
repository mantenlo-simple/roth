<%--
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
 --%>
<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<META HTTP-EQUIV="Pragma" CONTENT="no-cache">
<%@taglib uri="jakarta.tags.core" prefix="c"%>
<%@taglib uri="roth" prefix="r"%>
<%@taglib uri="roth-functions" prefix="rf"%>

<r:jspSecurity rolesAllowed="GroupAdmin"/>

<style type="text/css">
	<jsp:include page="../../configuration/user/_user.css"/>
</style>

<r:form action="/GroupAdmin/save" method="AJAX" 
        onAjax="let state = Roth.grid.getState('daUserTable');
        		Roth.ajax.htmlCallback(request, 'dauserlist', function() { 
        			if (${empty requestScope.user.updatedDts}) 
        				Roth.execDialog({
        				    id: 'editdaUserTable',
        				    url: '/Roth/GroupAdmin/edit',
        				    params: 'userId=' + _$v('dauserId') + '&domainId=' + _$v('dadomainId'),
        				    caption: 'Edit',
        				    img: 'edit'
        				}); 
        			});
        		Roth.grid.setState('daUserTable', state, 'key');" 
        autoComplete="off" onSubmit="Roth.getDialog('wait').wait('Please wait while your changes are saved...');">
    <r:hidden id="dauserId" dataSource="requestScope.user.userId" value="${requestScope.userId}"/>
    <r:hidden id="dadomainId" dataSource="requestScope.user.domainId" value="${requestScope.domainId}"/>

    <r:break/>
    
    <r:textBox label="Username" id="username" dataSource="requestScope.user.username" required="${empty requestScope.user.userId}"  
               readOnly="${!empty requestScope.user.userId}" width="${rf:mobile(pageContext) ? '100%' : '14.8em'}"/>
    <c:if test="${rf:mobile(pageContext)}">
		<r:break/>
	</c:if>
    <r:textBox label="Name" id="name" dataSource="requestScope.user.name" width="${rf:mobile(pageContext) ? '100%' : '14.8em'}" 
             autoComplete="off" readOnly="true" style="color: black !important;" 
		               onFocus="this.removeAttribute('readonly');" onBlur="this.setAttribute('readonly','');"/>
    
    <r:break/>
    
    <c:if test="${empty requestScope.user.updatedDts}">
	    <r:textBox label="Password" id="password" dataSource="passwordNew" password="true" width="${rf:mobile(pageContext) ? '100%' : '14.8em'}"
	               required="${empty requestScope.user.userId}" onKeyUp="Roth.compValidate('password', '_password');"/>
	    <c:if test="${rf:mobile(pageContext)}">
			<r:break/>
		</c:if>
	    <r:textBox label="Verify Password" id="_password" dataSource="_password" password="true" width="${rf:mobile(pageContext) ? '100%' : '14.8em'}"
	               required="${empty requestScope.user.userId}" onKeyUp="Roth.compValidate('password', '_password');"/>
    </c:if>
    
    <r:break/>
    
    <r:wrap type="input" label="Profile" style="width: 100%; margin-right: 0;">
        <r:hidden dataSource="requestScope.user.userImage"/>
        
		<div class="user-profile-grid">
			<div>
		        <r:textBox label="Work Email" dataSource="requestScope.user.emailWork" width="${rf:mobile(pageContext) ? '100%' : '355px'}"/>
		        <r:break/>
		        <r:textBox label="Work Phone" dataSource="requestScope.user.phoneWork" width="${rf:mobile(pageContext) ? '100%' : '172px'}"/>
		        <r:textBox label="Cell Phone" dataSource="requestScope.user.phoneCell" width="${rf:mobile(pageContext) ? '100%' : '172px'}"/>
			</div>
			<div>
		        <r:textBox label="Alias" dataSource="requestScope.user.alias" width="${rf:mobile(pageContext) ? '100%' : '14.8em'}" title="The alias must be completely unique in the system.  It is an alternate username to use when logging in.  Note that if it conflicts with an actual username in the default domain, the username in the default domain wins."/>
		        <r:break/>
		        <r:textBox label="Nickname" dataSource="requestScope.user.nickname" width="${rf:mobile(pageContext) ? '100%' : '14.8em'}" title="A nickname that will be used in place of the user's first name, if set."/>
			</div>
		</div>
        
        <r:break/>
    </r:wrap>
    
    <r:hidden dataSource="requestScope.user.createdBy"/>
    <r:hidden dataSource="requestScope.user.createdDts"/>
    <r:hidden dataSource="requestScope.user.updatedBy"/>
    <r:hidden dataSource="requestScope.user.updatedDts"/>
    
    <r:break/>
    
    <r:button type="save" formSubmit="true" onClick="if (_$v('userid') == '') { Roth.getDialog('pwderror').error('User ID cannot be empty.'); return false; } if (_$('password') && ${empty param['userid']}) { if (!Roth.compValidate('password', '_password')) { Roth.getDialog('pwderror').error('Passwords do not match.'); return false; } if (_$v('password') == '') { Roth.getDialog('pwderror').error('Password cannot be empty.'); return false; } }"/>
    <r:button type="close" onClick="Roth.getParentDialog(this).hide();"/>
</r:form>
<r:break/>