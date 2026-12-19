<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@taglib uri="jakarta.tags.core" prefix="c"%>
<%@taglib uri="jakarta.tags.fmt" prefix="fmt"%>
<%@taglib uri="jakarta.tags.functions" prefix="fn"%>
<%@taglib uri="roth" prefix="r"%>
<%@taglib uri="roth-functions" prefix="rf"%>

<%@page import="java.io.File" %>
<%@page import="java.io.FilenameFilter" %>
<%@page import="java.io.FileFilter" %>

<r:jspSecurity rolesAllowed="Authenticated"/>
<r:context/>

<r:style>
	#avatars {
		width: calc(90px * 6 + 6px * 5);
		display: grid;
		grid-gap: 6px;
		grid-template-columns: 90px 90px 90px 90px 90px 90px;
		user-select: none;
		
		> div {
			cursor: pointer;
			width: 90px;
			height: 98px;
			user-select: none;
			
			> img + div {
				display: none;
				opacity: 0.33;
				position: absolute;
				right: 0;
				bottom: 0;
				background: #fafafa;
				padding: 4px;
				border: 1px solid #e4e4e4;
				border-radius: 3px;
				box-shadow: 1px 1px 3px black;
			}
			
			&[title*="Profile"] > img + div {
				display: block;
			}
			
			&:hover {
				img {
					filter: brightness(1.3);
					+ div {
						opacity: 1;
					}
				}
			}
			
			&:active {
				img {
					filter: brightness(0.8);
				}
			}
		}
	}
	
	.pager {
		background: #ddd;
		padding: 4px 8px;
		margin: 0px -4px;
		vertical-align: 7px;
		user-select: none;
		
		#avatar-page {
			width: 2em;
			border: 1px solid transparent;
			border-radius: 4px;
			background: white;
			text-align: center;
			
			&:hover {
				border: 1px solid gray;
			}
		}
	}
</r:style>

<div id="avatars" data-page="0">
	<c:forEach var="i" begin="0" end="23">
		<div title="${requestScope.avatars[i]}" onclick="Avatar.select(this.title);">
			<img src="${portalRoot}/${requestScope.avatars[i]}"/>
			<div title="Delete" onclick="event.stopPropagation(); Avatar.delete(parentNode.getAttribute('title').split('=').pop());">
				<r:icon iconName="trash"/>
			</div>
		</div>
	</c:forEach>
</div>

<r:break height="8px"/>

<r:button iconName="caret-left" onClick="Avatar.shift(-1);"/>
<span class="pager">Page <input type="text" id="avatar-page" onkeyup="Roth.validate.validateNumber(event, 30, false);" onkeydown="return Roth.mask.numberMask(event, false, null, 30, true);" value="1" onchange="Avatar.setPage(parseInt(this.value) - 1);"/> of <span id="avatar-page-count"></span></span>
<r:button iconName="caret-right" onClick="Avatar.shift(1);"/>

<r:button caption="Upload" iconName="upload" style="margin-left: 16px;" title="Upload a custom avatar.  Suggest using a 90 x 98 png."
          onClick="Roth.getDialog('upload').file('Upload Custom Avatar', 'Upload', 'upload', 'PC:/Profile/upload', 'Avatar Image', 'avatar', 'image/*', null, 'Avatar.load(() => { Avatar.setPage(0); Avatar.closeDialog(); });');"/>
<r:wrap>
	<div style="position: absolute; width: 159px; top: -29px; font-size: 10px; line-height: 11px;">
		For best results use a 90 x 98 pixel image with alpha transparency, such as a png or webp format.
	</div>
</r:wrap>
<r:button type="cancel" onClick="Roth.getParentDialog(this).hide();" style="margin-left: 161px;"/>