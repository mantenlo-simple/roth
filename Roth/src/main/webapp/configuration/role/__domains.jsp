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
<%@taglib uri="jakarta.tags.fmt" prefix="fmt"%>
<%@taglib uri="roth" prefix="r"%>

<r:form action="/Role/saveDomains" method="AJAX" onAjax="Roth.ajax.htmlCallback(request, 'roledomains')" autoComplete="off" onSubmit="Roth.getDialog('wait').wait('Please wait while your changes are saved...');">
    <r:dataGrid dataSource="requestScope.roleDomains" height="250" containerId="roledomains">
        <r:row onClick="clickGridCheckbox(event, this);"/>
        <r:column caption="" dataSource="roleId" width="43px">
            <r:checkBox dataSource="requestScope.roleDomains[${rowIndex}].roleId"
             			value="${!empty requestScope.roleDomains[rowIndex].roleId ? param['roleId'] : ''}"
             			boolValues="|${param['roleId']}"/>
   			<r:hidden dataSource="requestScope.roleDomains[${rowIndex}].domainRoleId"/>
            <r:hidden dataSource="requestScope.roleDomains[${rowIndex}].domainId"/>
            <r:hidden dataSource="requestScope.roleDomains[${rowIndex}].createdBy"/>
            <r:hidden dataSource="requestScope.roleDomains[${rowIndex}].createdDts"/>
        </r:column>
        <r:column caption="Domain Name" dataSource="domainName" width="13.5em"/>
        <r:column caption="Assigned By" dataSource="createdBy" width="11em"/>
        <r:column caption="Assigned On" dataSource="createdDts" width="11em"/>
        
        <r:button type="save" formSubmit="true"/>
        <r:button type="close" onClick="Roth.getParentDialog(this).hide();"/>
    </r:dataGrid>
    <input type="hidden" name="roleId" id="roleId" value="${param['roleId']}"/>
    <input type="hidden" name="roleName" id="roleName" value="${param['roleName']}"/>
</r:form>
<div class="jbreak"></div>