<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c"%>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt"%>
<%@taglib uri="jakarta.tags.functions" prefix="fn"%>
<%@taglib uri="roth" prefix="r"%>
<%@taglib uri="roth-functions" prefix="rf"%>

<r:jspSecurity rolesAllowed="Authenticated"/>

<r:portlet servletPath="/Test/prototype">
	<r:style>
		.proto-tree {
			.inherited {
				color: #888;
				&:after {
					content: "(inherited)";
				}
			}
			.grid {
				display: grid;
				grid-template-columns: 10em 20em 15em;
			}
		}
	</r:style>
	
	<div class="proto-tree">
		<div class="grid">
			<div>
				Blue
			</div>
			
			<div class="inherited">
				Green
			</div>
		</div>
	</div>
	
	<script type="text/javascript">
		addEvent(window, 'load', async function() {
			initHugeRTEEditors();
			initCodeMirrorEditors();
		});
	</script>
	<r:form action="/Test/testEdit" method="AJAX" onAjax="Roth.ajax.messageCallback(request, null, 'Message', 'message');">
	
		<br/><br/><br/>
		<c:set var="test">
SELECT SUM(age) AS total_age,
       first_name,
       last_name
  FROM person
 WHERE last_name > 'P';
		</c:set>
		

		<r:hugeRteEditor id="test-editor3" label="Automatic Try" dataSource="sun2" width="60em" height="30em" value="kaboom"
			charCounter="true" wordCounter="true" 
			onChange="alert('boo')"/>

		<r:codeMirror id="test-editor4" label="Automatic Try" dataSource="code" width="60em" height="30em" value="${test}" language="sql" onChange="alert('boo')"/>
		
		
		<r:button type="save" formSubmit="true"/>
	</r:form>
	<div style="height: 50px;"></div>

</r:portlet>