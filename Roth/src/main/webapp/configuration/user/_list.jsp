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
<%@taglib uri="jakarta.tags.functions" prefix="fn"%>
<%@taglib uri="jakarta.tags.core" prefix="c"%>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt"%>
<%@taglib uri="roth" prefix="r"%>
<%@taglib uri="roth-functions" prefix="rf"%>

<c:if test="${!rf:mobile(pageContext)}">
	<r:form action="/User/load" method="AJAX" onAjax="Roth.ajax.htmlCallback(request, 'userlist');">
	    <r:wrap label=""><r:break height="4"/>Filter:</r:wrap>
	    <c:if test="${rf:isUserInRole(pageContext, 'SecurityAdmin')}">
		    <r:select label="Domain" dataSource="fDomainId" optionsDataSource="${requestScope.domains}" nullable="true" value="${param['fDomainId']}" width="93px"
		              title="Limit list to users in the selected domain.  If no domain is selected, all available domains are shown."/>
	    </c:if>
	    <r:textBox label="User ID" dataSource="fUserid" style="width: 100px;" value="${param['fUserid']}" 
	               title="Show all users with a userid containing this value."
	               onKeyDown="var e = event || window.event; if (e.keyCode == 13) { submitForm(this); return false;}"/>
	    <r:textBox label="Name" dataSource="fName" style="width: 120px;" value="${param['fName']}"
	               title="Show all users with a name containing this value."
	               onKeyDown="var e = event || window.event; if (e.keyCode == 13) { submitForm(this); return false;}"/>
	    <style type="text/css">
	    	.toggle-input {
	    		display: inline-block;
	    		user-select: none;
	    		cursor: pointer;
	    		padding: 7px;
	    		border: 1px solid #ccc;
			    border-right: 1px solid #aaa;
			    border-bottom: 1px solid #aaa;
	    		border-radius: 4px;
	    	}
	    	
	    	#fActive input[value = 'Y'] + span { color: green; }
	    	#fActive input[value = 'Y'] + span + span { color: #ddd; }
	    	#fActive input[value = 'N'] + span { color: #ddd; }
	    	#fActive input[value = 'N'] + span + span { color: red;  }
	    	#fActive input[value = 'YN'] + span { color: green;  }
	    	#fActive input[value = 'YN'] + span + span { color: red;  }
	    	
	    	#fLocked input[value = 'N'] + span { color: green; }
	    	#fLocked input[value = 'N'] + span + span { color: #ddd; }
	    	#fLocked input[value = 'Y'] + span { color: #ddd; }
	    	#fLocked input[value = 'Y'] + span + span { color: red;  }
	    	#fLocked input[value = 'YN'] + span { color: green;  }
	    	#fLocked input[value = 'YN'] + span + span { color: red;  }
	    </style>
	    <r:wrap>
	    	<label for="fLocked">Locked</label>
	    	<br>
		    <div class="roth-input">
		    	<div class="toggle-input" id="fLocked" onclick="let input = _$('fLocked').firstElementChild; input.value = input.value == 'N' ? 'YN' : input.value == 'YN' ? 'Y' : 'N'; setTimeout(submitForm(this, ''));">
			    	<r:hidden dataSource="fLocked" value="${requestScope.fLocked}"/>
			    	<span><r:icon iconName="lock-open"/></span>
			    	<span><r:icon iconName="lock"/></span>
			    </div>
		    </div>
	    </r:wrap>
	    <r:wrap>
	    	<label for="fActive">Active</label>
	    	<br>
		    <div class="roth-input">
		    	<div class="toggle-input" id="fActive" onclick="let input = _$('fActive').firstElementChild; input.value = input.value == 'Y' ? 'YN' : input.value == 'YN' ? 'N' : 'Y'; setTimeout(submitForm(this, ''));">
			    	<r:hidden dataSource="fActive" value="${requestScope.fActive}"/>
			    	<span><r:icon iconName="person-running"/></span>
			    	<span><r:icon iconName="bed"/></span>
			    </div>
		    </div>
	    </r:wrap>
	    
	     <r:button type="ok" formSubmit="true" style="margin-bottom: 8px;"/>
	</r:form>
	
	<r:break/>
</c:if>

<style type="text/css">
	.expiredIcon {
		float: left; 
		margin: 0 0 -1px 6px; 
		background: #fffa; 
		padding: 1px 0 0 0; 
		border-radius: 0.6em;
		color: red;
	}
</style>

<c:set var="params">fDomainId=${requestScope.fDomainId}</c:set>
<c:set var="params">${params}&fUserid=${requestScope.userid}</c:set>
<c:set var="params">${params}&fName=${requestScope.fName}</c:set>
<c:set var="params">${params}&fLocked=${requestScope.fLocked}</c:set>
<c:set var="params">${params}&fActive=${requestScope.fActive}</c:set>
<r:dataGrid id="userListTable" dataSource="requestScope.users"
            containerId="userlist" action="/User/load?${params}" dialogCaption="User|User &amp;quot;{username}&amp;quot;"
            columnMoving="true" columnSizing="true" sorting="true" searching="true"
            rowSelect="true" height="calc(100% - ${rf:mobile(pageContext) ? 25 : 101}px)" width="100%" exporting="true">
    <r:column caption="Domain" dataSource="domainId" width="100px" key="true">
        <c:set var="domainId">${rowData.domainId}</c:set>
        ${requestScope.domains[domainId]}
    </r:column>
    <r:column caption="User ID" dataSource="userId" key="true" visible="false"/>
    <r:column caption="Username" dataSource="username" width="10em" key="true"/>
    <r:column caption="Alias" dataSource="alias" width="6em" />
    <r:column caption="Name" dataSource="name" width="11em"/>
    <r:column caption="Nickname" dataSource="nickname" width="6em"/>
    <r:column caption="Flags" dataSource="protect" width="80">
    	<span style="color: ${rowData.protect eq 'Y' ? 'blue' : 'dimgray'};">
    		<r:icon iconName="${rowData.protect eq 'Y' ? 'user-shield' : 'user'}"/>
    	</span>
    	<span style="color: ${rowData.locked eq 'Y' ? 'red' : 'green'};">
    		<r:icon iconName="${rowData.locked eq 'Y' ? 'lock' : 'lock-open'}"/>
    	</span>
    	<span style="color: ${rowData.active eq 'Y' ? 'green' : 'red'};">
    		<r:icon iconName="${rowData.active eq 'Y' ? 'person-running' : 'bed'}"/>
    	</span>
    </r:column>
    <r:column caption="Created By" dataSource="createdBy" width="14em"/>
    <r:column caption="Created" dataSource="createdDts" width="11em"/>
    <r:column caption="Updated By" dataSource="updatedBy" width="14em"/>
    <r:column caption="Updated" dataSource="updatedDts" width="11em" key="true"/>
    <r:column caption="Expires" dataSource="expireDts" width="13em" key="true">
        <div style="float: left;">${rf:formatDate(rowData.expireDts, sessionScope.formats['datetime'])}</div>
        <c:if test="${!empty rowData.expireDts && rowData.expireDts lt rf:now('LocalDateTime')}">
        	<div class="expiredIcon" title="Expired">
        		<c:set var="expired"><r:icon iconName="exclamation-circle"/></c:set>
        		${rowData.expireDts < rf:now('LocalDateTime') ? expired : ''}
           	</div>
        </c:if>
    </r:column>
    
    <r:button type="add" action="/User/edit?${params}"/>
    <r:button type="edit" action="/User/edit?${params}"/>
    <r:button type="delete" action="/User/delete?_method=AJAX&${params}"/>
</r:dataGrid>

<div class="jbreak"></div>
