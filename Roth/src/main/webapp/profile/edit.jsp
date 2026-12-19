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
<%@taglib uri="jakarta.tags.core" prefix="c"%>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt"%>
<%@taglib uri="jakarta.tags.functions" prefix="fn"%>
<%@taglib uri="roth" prefix="r"%>
<%@taglib uri="roth-functions" prefix="rf"%>

<r:jspSecurity rolesAllowed="Authenticated"/>

<r:style>
	<jsp:include page="../configuration/user/_user.css"/>
	
	.avatar {
		border: 1px solid #999;
		border-radius: 5px;
		padding: 6px;
		
		img {
			width: 90px;
		}
		
		div {
			display: none;
			position: absolute;
		}
		
		&:hover {
			div {
				display: block;
				cursor: pointer;
			}
		}
		
		.browse {
			top: 0;
			left: 0;
			width: 100%;
			height: 100%;
			background: #fff3;
			z-index: 1;
			text-align: center;
			padding-top: calc(50% - 1em);
			color: white;
			text-shadow: 0 0 5px black;
			user-select: none;
			
			&:active {
				background: #fff5;
			}
		}

	}
</r:style>

<div style="position: absolute; left: 128px; top: -24px;">[ ${requestScope.userFullName} ]</div>
<r:break height="8"/>
<r:form action="/Profile/save" method="AJAX" onAjax="Roth.ajax.messageCallback(request, function() { _$('avatarImage').src = _$('avatarImg').src; Roth.getDialog('editProfile').hide(); }, null, null, 3000);">
    <r:hidden dataSource="requestScope.profile.userId"/>
    <r:hidden id="userImage" dataSource="requestScope.profile.userImage"/>
    
    <div style="display: grid; grid-template-columns: fit-content(0) fit-content(0); grid-gap: 8px;">
    	<div>
		    <r:textBox label="Email" dataSource="requestScope.profile.emailWork" placeholder="example@domain.com" width="${rf:mobile(pageContext) ? '100%' : '319px'}"/>
		    <r:break/>
		    <r:textBox label="Work Phone" dataSource="requestScope.profile.phoneWork" placeholder="000-000-0000" width="${rf:mobile(pageContext) ? '100%' : '11em'}"/>
		    <r:textBox label="Cell Phone" dataSource="requestScope.profile.phoneCell" placeholder="000-000-0000" width="${rf:mobile(pageContext) ? '100%' : '11em'}"/>
		    <r:break/>
		    <r:textBox label="Alias" subLabel="alternate login id" dataSource="requestScope.profile.alias" width="${rf:mobile(pageContext) ? '100%' : '11em'}"
		               title="The alias must be completely unique in the system.  It is an alternate username to use when logging in."/>
		    <r:textBox label="Nickname" subLabel="alternate name" dataSource="requestScope.profile.nickname" width="${rf:mobile(pageContext) ? '100%' : '11em'}"
		               title="A nickname that will be used in place of the user's first name, if set."/>
		</div>
		<div>
			<r:wrap label="Avatar">
				<div class="avatar">
					<img id="avatarImg" width="90px" src="/Roth/${rf:nvl(requestScope.profile.userImage, '0000.png')}">
					<div class="browse" onclick="Avatar.change();">Change<br/>Avatar</div>
				</div>
			</r:wrap>
		</div>
	</div>
	
    <r:break height="8"/>
    
    <r:button type="save" formSubmit="true" onClick="Roth.getDialog('wait').wait('${rf:valuex(pageContext, 'com/jp/html/resource/common', 'pleaseWaitMessage')}');"/>
    <r:button type="cancel" onClick="Roth.getParentDialog(this).hide();"/>
    
    <c:if test="${requestScope.domain.pwdAllowReset eq 'Y'}">
        <r:wrap> &nbsp; &nbsp; </r:wrap>
        <r:button caption="Password Reset" iconName="key"
                  title="Configure password reset information." 
                  onClick="Roth.execDialog('resetInfo', portalRoot + '/Profile/getResetInfo', null, 'Password Reset Info', 'key', 'pin')"/>
    </c:if>
</r:form>
<r:break/>