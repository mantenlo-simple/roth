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
<c:set var="mobi" value="${rf:mobile(pageContext)}"/>

<c:set var="params" value="userId=${param['userId']}"/>
<r:tabset>
    <r:option caption="User" value="users" pageId="dauserdata" iconName="user" selected="true" />
    <c:if test="${!empty param['userId']}">
        <r:option caption="Groups" value="groups" pageId="dausergroups" iconName="users" action="/GroupAdmin/loadGroups?${params}"/>
    </c:if>
</r:tabset> 

<c:if test="${!rf:mobile(pageContext)}">
	<div class="jbreak" style="height: 6px;"></div>
</c:if>

<div id="dauserdata" style="width: ${mobi ? '100%' : '592px'}; height: ${mobi ? 'calc(100% - 2.7em)' : 'auto'};">
    <jsp:include page="__userdata.jsp"/>
</div>

<div id="dausergroups" style="width: ${mobi ? '100%' : '655px'}; height: ${mobi ? 'calc(100% - 6.4em)' : 'auto'}; display: none;">
    Loading user groups...
</div>

<div class="jbreak"></div>