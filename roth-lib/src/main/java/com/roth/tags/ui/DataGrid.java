package com.roth.tags.ui;

public class DataGrid extends NewTagBase {
	private static final long serialVersionUID = 5489193610971324990L;

	private static final String TEMPLATE = """
			<div class="rgrd" %s>
				<div class="rgrdh">
					<div class="rscrh">
						<table class="rtbl">
							<colgroup>
								%s
							</colgroup>
							<tbody onselectstart="return false;">
								%s
							</tbody>
						</table>
					</div>
				</div>
				<div class="rgrdm">
					<div class="rscr">
						<table class="rtbl">
							<colgroup>
								%s
							</colgroup>
							<tbody onselectstart="return false;">
								%s
							</tbody>
						</table>
					</div>
				</div>
				<div class="rgrdf">
			 		<div style="padding-top: 0px; overflow: hidden;">
			 			<div class="rgrdp">
			 				%s
			 			</div>
			 		</div>
			 	</div>
			</div>
			""";
	private static final String COL_TEMPLATE = """
			<col style="width: %s;">
			""";
	private static final String HEADER_ROW_TEMPLATE = """
			<tr sort="%s" onmousedown="return Roth.table.column._onMouseDown(event);" onmousemove="_$rtrmmv(event);">
				%s
			</tr>
			""";
	private static final String HEADER_CELL_TEMPLATE = """
			<th class="%s" datasource="%s" title="%s">
				<div class="rtd">
					%s
				</div>
			</th>
			"""; // class may have "move", "resize", "sort" depending on column properties.  title is the tooltip for the header cell.  The div may also include the sort icon if sortable, and the sizer div if sizable.
	// There is no MOVE_TEMPLATE because that is toggled functionality in the header cell.
	private static final String SIZE_TEMPLATE = """
			<div class="rtdsizer" onmousedown="Roth.table.col.sizer.mousedown(event);" onmouseup="Roth.table.col.sizer.mouseup(event);">
				%s
			</div>
			""".formatted(Icon.getIcon("grip-vertical"));
	// There is no SORT_TEMPLATE because that is toggled functionality in the header cell.
	private static final String BODY_ROW_TEMPLATE = """
			<tr recordindex="%d" key="%s">
				%s
			</tr>
			""";
	private static final String BODY_CELL_TEMPLATE = """
			<td class="%s" datasource="%s" title="%s">
				<div class="rtd">
					%s
				</div>
			</td>
			""";
}



/*


<div class="rgrd" paramid="4b76e5d98ab6a22ac142caecae37c6c6" id="userListTable" containerid="userlist" action="/Roth/User/load?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=" fields="domainId|Domain|true,username|Username|true,name|Name|true,createdBy|Created By|true,createdDts|Created|true,updatedBy|Updated By|true,updatedDts|Last Updated|true,expireDts|Expires|true,userId|User ID|false" save="0" style="width: 100%; height: calc(100% - 101px); ">
	<div class="rgrdh">
		<div class="rscrh">
			<table class="rtbl">
				<colgroup>
					<col style="width: 100px;">
					<col style="width: 10em;">
					<col style="width: 11em;">
					<col style="width: 14em;">
					<col style="width: 11em;">
					<col style="width: 14em;">
					<col style="width: 11em;">
					<col style="width: 13em;">
					<col style="width: 40px;">
				</colgroup>
				<tbody onselectstart="return false;">
					<tr sort="true" onmousedown="return Roth.table.column._onMouseDown(event);" onmousemove="_$rtrmmv(event);">
						<th class="move resize sort" datasource="domainId">
							<div class="rtd">
								Domain
								<div class="rtdsizer" onmousedown="Roth.table.col.sizer.mousedown(event);" onmouseup="Roth.table.col.sizer.mouseup(event);">
									<svg class="svg-inline--fa fa-grip-vertical" data-prefix="fas" data-icon="grip-vertical" role="img" viewBox="0 0 320 512" aria-hidden="true" data-fa-i2svg="">
										<path fill="currentColor" d="M128 40c0-22.1-17.9-40-40-40L40 0C17.9 0 0 17.9 0 40L0 88c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zm0 192c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM0 424l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 40c0-22.1-17.9-40-40-40L232 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM192 232l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 424c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48z"></path>
									</svg>
									<!-- <i class="fas fa-grip-vertical"></i> Font Awesome fontawesome.com -->
								</div>
							</div>
						</th>
						<th class="move resize sort" datasource="username" title="">
							<div class="rtd">
								Username
								<div class="rtdsizer" onmousedown="Roth.table.col.sizer.mousedown(event);" onmouseup="Roth.table.col.sizer.mouseup(event);">
									<svg class="svg-inline--fa fa-grip-vertical" data-prefix="fas" data-icon="grip-vertical" role="img" viewBox="0 0 320 512" aria-hidden="true" data-fa-i2svg="">
										<path fill="currentColor" d="M128 40c0-22.1-17.9-40-40-40L40 0C17.9 0 0 17.9 0 40L0 88c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zm0 192c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM0 424l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 40c0-22.1-17.9-40-40-40L232 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM192 232l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 424c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48z"></path>
									</svg>
									<!-- <i class="fas fa-grip-vertical"></i> Font Awesome fontawesome.com -->
								</div>
							</div>
						</th>
						<th class="move resize sort" datasource="name" title="">
							<div class="rtd" title="">
								Name <svg class="svg-inline--fa fa-caret-up" data-prefix="fas" data-icon="caret-up" role="img" viewBox="0 0 384 512" aria-hidden="true" data-fa-i2svg=""><path fill="currentColor" d="M32 352c-12.9 0-24.6-7.8-29.6-19.8S.2 306.5 9.4 297.4l160-160c12.5-12.5 32.8-12.5 45.3 0l160 160c9.2 9.2 11.9 22.9 6.9 34.9S364.9 352 352 352L32 352z"></path></svg><!-- <i class="fas fa-caret-up"></i> Font Awesome fontawesome.com --><div class="rtdsizer" onmousedown="Roth.table.col.sizer.mousedown(event);" onmouseup="Roth.table.col.sizer.mouseup(event);"><svg class="svg-inline--fa fa-grip-vertical" data-prefix="fas" data-icon="grip-vertical" role="img" viewBox="0 0 320 512" aria-hidden="true" data-fa-i2svg=""><path fill="currentColor" d="M128 40c0-22.1-17.9-40-40-40L40 0C17.9 0 0 17.9 0 40L0 88c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zm0 192c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM0 424l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 40c0-22.1-17.9-40-40-40L232 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM192 232l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 424c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48z"></path></svg><!-- <i class="fas fa-grip-vertical"></i> Font Awesome fontawesome.com -->
</div></div></th><th class="move resize sort" datasource="createdBy" title=""><div class="rtd" title="">Created By<div class="rtdsizer" onmousedown="Roth.table.col.sizer.mousedown(event);" onmouseup="Roth.table.col.sizer.mouseup(event);"><svg class="svg-inline--fa fa-grip-vertical" data-prefix="fas" data-icon="grip-vertical" role="img" viewBox="0 0 320 512" aria-hidden="true" data-fa-i2svg=""><path fill="currentColor" d="M128 40c0-22.1-17.9-40-40-40L40 0C17.9 0 0 17.9 0 40L0 88c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zm0 192c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM0 424l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 40c0-22.1-17.9-40-40-40L232 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM192 232l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 424c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48z"></path></svg><!-- <i class="fas fa-grip-vertical"></i> Font Awesome fontawesome.com -->
</div></div></th><th class="move resize sort" datasource="createdDts"><div class="rtd">Created<div class="rtdsizer" onmousedown="Roth.table.col.sizer.mousedown(event);" onmouseup="Roth.table.col.sizer.mouseup(event);"><svg class="svg-inline--fa fa-grip-vertical" data-prefix="fas" data-icon="grip-vertical" role="img" viewBox="0 0 320 512" aria-hidden="true" data-fa-i2svg=""><path fill="currentColor" d="M128 40c0-22.1-17.9-40-40-40L40 0C17.9 0 0 17.9 0 40L0 88c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zm0 192c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM0 424l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 40c0-22.1-17.9-40-40-40L232 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM192 232l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 424c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48z"></path></svg><!-- <i class="fas fa-grip-vertical"></i> Font Awesome fontawesome.com -->
</div></div></th><th class="move resize sort" datasource="updatedBy"><div class="rtd">Updated By<div class="rtdsizer" onmousedown="Roth.table.col.sizer.mousedown(event);" onmouseup="Roth.table.col.sizer.mouseup(event);"><svg class="svg-inline--fa fa-grip-vertical" data-prefix="fas" data-icon="grip-vertical" role="img" viewBox="0 0 320 512" aria-hidden="true" data-fa-i2svg=""><path fill="currentColor" d="M128 40c0-22.1-17.9-40-40-40L40 0C17.9 0 0 17.9 0 40L0 88c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zm0 192c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM0 424l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 40c0-22.1-17.9-40-40-40L232 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM192 232l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 424c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48z"></path></svg><!-- <i class="fas fa-grip-vertical"></i> Font Awesome fontawesome.com -->
</div></div></th><th class="move resize sort" datasource="updatedDts" title=""><div class="rtd">Last Updated<div class="rtdsizer" onmousedown="Roth.table.col.sizer.mousedown(event);" onmouseup="Roth.table.col.sizer.mouseup(event);"><svg class="svg-inline--fa fa-grip-vertical" data-prefix="fas" data-icon="grip-vertical" role="img" viewBox="0 0 320 512" aria-hidden="true" data-fa-i2svg=""><path fill="currentColor" d="M128 40c0-22.1-17.9-40-40-40L40 0C17.9 0 0 17.9 0 40L0 88c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zm0 192c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM0 424l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 40c0-22.1-17.9-40-40-40L232 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM192 232l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 424c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48z"></path></svg><!-- <i class="fas fa-grip-vertical"></i> Font Awesome fontawesome.com -->
</div></div></th><th class="move resize sort" datasource="expireDts" title=""><div class="rtd" title="">Expires<div class="rtdsizer" onmousedown="Roth.table.col.sizer.mousedown(event);" onmouseup="Roth.table.col.sizer.mouseup(event);"><svg class="svg-inline--fa fa-grip-vertical" data-prefix="fas" data-icon="grip-vertical" role="img" viewBox="0 0 320 512" aria-hidden="true" data-fa-i2svg=""><path fill="currentColor" d="M128 40c0-22.1-17.9-40-40-40L40 0C17.9 0 0 17.9 0 40L0 88c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zm0 192c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM0 424l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 40c0-22.1-17.9-40-40-40L232 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48zM192 232l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40zM320 424c0-22.1-17.9-40-40-40l-48 0c-22.1 0-40 17.9-40 40l0 48c0 22.1 17.9 40 40 40l48 0c22.1 0 40-17.9 40-40l0-48z"></path></svg><!-- <i class="fas fa-grip-vertical"></i> Font Awesome fontawesome.com -->
</div></div></th><th></th></tr>
				</tbody>
			</table>
		</div>
	</div>

	<div class="rgrdm">
		<div class="rscr" onscroll="getChild(getPrevSibling(this.parentNode), 0).scrollLeft = this.scrollLeft;">
			<table class="rtbl" onmousedown="var e = event || window.event; var which = (e.target) ? e.target : e.srcElement; return (which.nodeName == 'INPUT') || (which.nodeName == 'SELECT') || (which.nodeName == 'TEXTAREA');">
				<colgroup>
					<col style="width: 100px;">
					<col style="width: 10em;">
					<col style="width: 11em;">
					<col style="width: 14em;">
					<col style="width: 11em;">
					<col style="width: 14em;">
					<col style="width: 11em;">
					<col style="width: 13em;">
				</colgroup>
				<tbody onselectstart="return false;">
					<tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="even " key="domainId=1&amp;username=admin&amp;updatedDts=2026-03-21 11:38:33&amp;expireDts=&amp;userId=1" recordindex="0"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">admin</div></td><td><div class="rtd">Administrator</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-03-21 11:38:33</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-03-21 11:38:33</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="odd " key="domainId=1&amp;username=bonnie.jones&amp;updatedDts=2018-03-21 10:43:35&amp;expireDts=&amp;userId=3" recordindex="1"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">bonnie.jones</div></td><td><div class="rtd">Bonnie Jones</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2018-03-21 10:43:35</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2018-03-21 10:43:35</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="even " key="domainId=1&amp;username=brent.allred&amp;updatedDts=2017-10-23 14:27:01&amp;expireDts=&amp;userId=4" recordindex="2"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">brent.allred</div></td><td><div class="rtd">Brent Allred</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2017-10-23 14:27:01</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2017-10-23 14:27:01</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="odd " key="domainId=1&amp;username=carol.semrow&amp;updatedDts=2026-03-20 23:41:32&amp;expireDts=&amp;userId=5" recordindex="3"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">carol.semrow</div></td><td><div class="rtd">Carol Semrow</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-03-20 23:41:32</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-03-20 23:41:32</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="even " key="domainId=1&amp;username=cary.schofield&amp;updatedDts=2026-04-19 20:55:43&amp;expireDts=&amp;userId=6" recordindex="4"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">cary.schofield</div></td><td><div class="rtd">Cary Schofield</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-04-19 20:55:43</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-04-19 20:55:43</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="odd " key="domainId=1&amp;username=cody.butterfield&amp;updatedDts=2022-04-12 09:47:06&amp;expireDts=&amp;userId=7" recordindex="5"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">cody.butterfield</div></td><td><div class="rtd">Cody Butterfield</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2022-04-12 09:47:06</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2022-04-12 09:47:06</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="even " key="domainId=1&amp;username=drew.bingham&amp;updatedDts=2019-03-19 08:10:48&amp;expireDts=&amp;userId=8" recordindex="6"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">drew.bingham</div></td><td><div class="rtd">Drew Bingham</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2019-03-19 08:10:48</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2019-03-19 08:10:48</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="odd " key="domainId=1&amp;username=heather.cuddeback&amp;updatedDts=2026-04-17 21:03:23&amp;expireDts=2026-07-16 20:57:21&amp;userId=9" recordindex="7"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">heather.cuddeback</div></td><td><div class="rtd">Heather Cuddeback</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-04-17 21:03:23</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-04-17 21:03:23</div></td><td><div class="rtd">
        <div style="float: left;">2026-07-16 20:57:21</div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="even " key="domainId=1&amp;username=holly.vanderwoude&amp;updatedDts=2018-07-06 12:17:36&amp;expireDts=&amp;userId=10" recordindex="8"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">holly.vanderwoude</div></td><td><div class="rtd">Holly Vanderwoude</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2018-07-06 12:17:36</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2018-07-06 12:17:36</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="odd " key="domainId=1&amp;username=james.payne&amp;updatedDts=2026-03-30 17:34:21&amp;expireDts=&amp;userId=11" recordindex="9"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">james.payne</div></td><td><div class="rtd">James Payne</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-03-30 17:34:21</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-03-30 17:34:21</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="even " key="domainId=1&amp;username=jpayne&amp;updatedDts=2017-07-11 11:43:48&amp;expireDts=&amp;userId=14" recordindex="10"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">jpayne</div></td><td><div class="rtd">James Payne</div></td><td><div class="rtd">admin@default</div></td><td><div class="rtd">2017-07-11 11:43:48</div></td><td><div class="rtd">admin@default</div></td><td><div class="rtd">2017-07-11 11:43:48</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="odd " key="domainId=1&amp;username=jason.hamner&amp;updatedDts=2026-03-13 19:16:53&amp;expireDts=2023-05-11 20:10:12&amp;userId=12" recordindex="11"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">jason.hamner</div></td><td><div class="rtd">Jason Hamner</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-03-13 19:16:53</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-03-13 19:16:53</div></td><td><div class="rtd">
        <div style="float: left;">2023-05-11 20:10:12</div>
        
        	<div class="expiredIcon" title="Expired">
        		
        		<svg class="svg-inline--fa fa-circle-exclamation" data-prefix="fas" data-icon="circle-exclamation" role="img" viewBox="0 0 512 512" aria-hidden="true" data-fa-i2svg=""><path fill="currentColor" d="M256 512a256 256 0 1 0 0-512 256 256 0 1 0 0 512zm0-376c13.3 0 24 10.7 24 24l0 112c0 13.3-10.7 24-24 24s-24-10.7-24-24l0-112c0-13.3 10.7-24 24-24zM229.3 352a26.7 26.7 0 1 1 53.3 0 26.7 26.7 0 1 1 -53.3 0z"></path></svg><!-- <i class="fas fa-exclamation-circle"></i> Font Awesome fontawesome.com -->
           	</div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="even " key="domainId=1&amp;username=jorge.aguinaga&amp;updatedDts=2024-01-05 14:58:32&amp;expireDts=2024-01-05 14:58:28&amp;userId=13" recordindex="12"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">jorge.aguinaga</div></td><td><div class="rtd">Jorge Aguinaga</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2024-01-05 14:58:32</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2024-01-05 14:58:32</div></td><td><div class="rtd">
        <div style="float: left;">2024-01-05 14:58:28</div>
        
        	<div class="expiredIcon" title="Expired">
        		
        		<svg class="svg-inline--fa fa-circle-exclamation" data-prefix="fas" data-icon="circle-exclamation" role="img" viewBox="0 0 512 512" aria-hidden="true" data-fa-i2svg=""><path fill="currentColor" d="M256 512a256 256 0 1 0 0-512 256 256 0 1 0 0 512zm0-376c13.3 0 24 10.7 24 24l0 112c0 13.3-10.7 24-24 24s-24-10.7-24-24l0-112c0-13.3 10.7-24 24-24zM229.3 352a26.7 26.7 0 1 1 53.3 0 26.7 26.7 0 1 1 -53.3 0z"></path></svg><!-- <i class="fas fa-exclamation-circle"></i> Font Awesome fontawesome.com -->
           	</div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="odd " key="domainId=1&amp;username=larry.merriman&amp;updatedDts=2022-04-12 09:46:16&amp;expireDts=&amp;userId=15" recordindex="13"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">larry.merriman</div></td><td><div class="rtd">Larry Merriman</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2022-04-12 09:46:16</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2022-04-12 09:46:16</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="even " key="domainId=1&amp;username=mariela.tinajero&amp;updatedDts=2024-11-11 22:03:51&amp;expireDts=&amp;userId=16" recordindex="14"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">mariela.tinajero</div></td><td><div class="rtd">Mariela Tinajero</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2019-02-05 09:33:45</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2024-11-11 22:03:51</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="odd " key="domainId=1&amp;username=miles.smith&amp;updatedDts=2024-01-05 22:21:48&amp;expireDts=2024-01-05 22:21:43&amp;userId=17" recordindex="15"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">miles.smith</div></td><td><div class="rtd">Miles Smith</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2024-01-05 22:21:48</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2024-01-05 22:21:48</div></td><td><div class="rtd">
        <div style="float: left;">2024-01-05 22:21:43</div>
        
        	<div class="expiredIcon" title="Expired">
        		
        		<svg class="svg-inline--fa fa-circle-exclamation" data-prefix="fas" data-icon="circle-exclamation" role="img" viewBox="0 0 512 512" aria-hidden="true" data-fa-i2svg=""><path fill="currentColor" d="M256 512a256 256 0 1 0 0-512 256 256 0 1 0 0 512zm0-376c13.3 0 24 10.7 24 24l0 112c0 13.3-10.7 24-24 24s-24-10.7-24-24l0-112c0-13.3 10.7-24 24-24zM229.3 352a26.7 26.7 0 1 1 53.3 0 26.7 26.7 0 1 1 -53.3 0z"></path></svg><!-- <i class="fas fa-exclamation-circle"></i> Font Awesome fontawesome.com -->
           	</div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="even " key="domainId=1&amp;username=nara.chhun&amp;updatedDts=2018-08-27 12:03:57&amp;expireDts=&amp;userId=18" recordindex="16"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">nara.chhun</div></td><td><div class="rtd">Nara Chhun</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2018-08-27 12:03:57</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2018-08-27 12:03:57</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="odd " key="domainId=1&amp;username=new&amp;updatedDts=2026-03-20 16:24:35&amp;expireDts=&amp;userId=25" recordindex="17"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">new</div></td><td><div class="rtd">new</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-03-20 16:24:35</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-03-20 16:24:35</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="even " key="domainId=1&amp;username=pam.rockwell&amp;updatedDts=2021-10-27 12:24:11&amp;expireDts=&amp;userId=19" recordindex="18"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">pam.rockwell</div></td><td><div class="rtd">Pam Rockwell</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2021-10-27 12:24:11</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2021-10-27 12:24:11</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="odd " key="domainId=1&amp;username=rachelle.hartle&amp;updatedDts=2019-03-08 10:53:53&amp;expireDts=&amp;userId=20" recordindex="19"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">rachelle.hartle</div></td><td><div class="rtd">Rachelle Hartle</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2019-03-08 10:53:53</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2019-03-08 10:53:53</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="even " key="domainId=1&amp;username=testuser&amp;updatedDts=2022-04-14 15:28:04&amp;expireDts=2022-04-14 15:28:02&amp;userId=21" recordindex="20"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">testuser</div></td><td><div class="rtd">Test User2</div></td><td><div class="rtd">jpayne@default</div></td><td><div class="rtd">2022-04-14 15:28:04</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2022-04-14 15:28:04</div></td><td><div class="rtd">
        <div style="float: left;">2022-04-14 15:28:02</div>
        
        	<div class="expiredIcon" title="Expired">
        		
        		<svg class="svg-inline--fa fa-circle-exclamation" data-prefix="fas" data-icon="circle-exclamation" role="img" viewBox="0 0 512 512" aria-hidden="true" data-fa-i2svg=""><path fill="currentColor" d="M256 512a256 256 0 1 0 0-512 256 256 0 1 0 0 512zm0-376c13.3 0 24 10.7 24 24l0 112c0 13.3-10.7 24-24 24s-24-10.7-24-24l0-112c0-13.3 10.7-24 24-24zM229.3 352a26.7 26.7 0 1 1 53.3 0 26.7 26.7 0 1 1 -53.3 0z"></path></svg><!-- <i class="fas fa-exclamation-circle"></i> Font Awesome fontawesome.com -->
           	</div>
        
    </div></td></tr><tr onclick="rowSelect(this, event); " ondblclick="Roth.table.open('userListTable', '/Roth/User/edit?fDomainId=&amp;fUserid=&amp;fName=&amp;fRoleName=', 'edit', 'User|User &amp;quot;{username}&amp;quot;'); return false;" class="odd " key="domainId=1&amp;username=test&amp;updatedDts=2026-03-31 21:16:36&amp;expireDts=&amp;userId=24" recordindex="21"><td><div class="rtd">
        
        default
    </div></td><td><div class="rtd">test</div></td><td><div class="rtd">testasdf</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-03-31 21:16:36</div></td><td><div class="rtd">james.payne@default</div></td><td><div class="rtd">2026-03-31 21:16:36</div></td><td><div class="rtd">
        <div style="float: left;"></div>
        
    </div></td></tr></tbody></table></div></div>
    <div class="rgrdf">
    	<div style="padding-top: 0px; overflow: hidden;">
    		<div class="rgrdp">
    			<svg class="svg-inline--fa fa-gear" title="Settings" onclick="Roth.table.config._onClick(window.event, this)" onmousedown="return false;" data-prefix="fas" data-icon="gear" role="img" viewBox="0 0 512 512" data-fa-i2svg="">
    				<path fill="currentColor" d="M195.1 9.5C198.1-5.3 211.2-16 226.4-16l59.8 0c15.2 0 28.3 10.7 31.3 25.5L332 79.5c14.1 6 27.3 13.7 39.3 22.8l67.8-22.5c14.4-4.8 30.2 1.2 37.8 14.4l29.9 51.8c7.6 13.2 4.9 29.8-6.5 39.9L447 233.3c.9 7.4 1.3 15 1.3 22.7s-.5 15.3-1.3 22.7l53.4 47.5c11.4 10.1 14 26.8 6.5 39.9l-29.9 51.8c-7.6 13.1-23.4 19.2-37.8 14.4l-67.8-22.5c-12.1 9.1-25.3 16.7-39.3 22.8l-14.4 69.9c-3.1 14.9-16.2 25.5-31.3 25.5l-59.8 0c-15.2 0-28.3-10.7-31.3-25.5l-14.4-69.9c-14.1-6-27.2-13.7-39.3-22.8L73.5 432.3c-14.4 4.8-30.2-1.2-37.8-14.4L5.8 366.1c-7.6-13.2-4.9-29.8 6.5-39.9l53.4-47.5c-.9-7.4-1.3-15-1.3-22.7s.5-15.3 1.3-22.7L12.3 185.8c-11.4-10.1-14-26.8-6.5-39.9L35.7 94.1c7.6-13.2 23.4-19.2 37.8-14.4l67.8 22.5c12.1-9.1 25.3-16.7 39.3-22.8L195.1 9.5zM256.3 336a80 80 0 1 0 -.6-160 80 80 0 1 0 .6 160z"></path>
    			</svg>
    			<!-- <i class="fas fa-cog" title="Settings" onclick="Roth.table.config._onClick(window.event, this)" onmousedown="return false;"></i> Font Awesome fontawesome.com -->
    			&nbsp;&nbsp;
    			|
    			&nbsp;&nbsp;
    			<svg class="svg-inline--fa fa-magnifying-glass" title="Search" onclick="Roth.table.search._onClick(window.event, this)" onmousedown="return false;" data-prefix="fas" data-icon="magnifying-glass" role="img" viewBox="0 0 512 512" data-fa-i2svg="">
    				<path fill="currentColor" d="M416 208c0 45.9-14.9 88.3-40 122.7L502.6 457.4c12.5 12.5 12.5 32.8 0 45.3s-32.8 12.5-45.3 0L330.7 376C296.3 401.1 253.9 416 208 416 93.1 416 0 322.9 0 208S93.1 0 208 0 416 93.1 416 208zM208 352a144 144 0 1 0 0-288 144 144 0 1 0 0 288z"></path>
    			</svg>
    			<!-- <i class="fas fa-search" title="Search" onclick="Roth.table.search._onClick(window.event, this)" onmousedown="return false;"></i> Font Awesome fontawesome.com -->
    			&nbsp;&nbsp;
    			|
    			&nbsp;&nbsp;
    			<svg class="svg-inline--fa fa-download" title="Export As CSV" onclick="Roth.table.exportData('userListTable', 'requestScope.users', 'csv')" onmousedown="return false;" data-prefix="fas" data-icon="download" role="img" viewBox="0 0 448 512" data-fa-i2svg="">
    				<path fill="currentColor" d="M256 32c0-17.7-14.3-32-32-32s-32 14.3-32 32l0 210.7-41.4-41.4c-12.5-12.5-32.8-12.5-45.3 0s-12.5 32.8 0 45.3l96 96c12.5 12.5 32.8 12.5 45.3 0l96-96c12.5-12.5 12.5-32.8 0-45.3s-32.8-12.5-45.3 0L256 242.7 256 32zM64 320c-35.3 0-64 28.7-64 64l0 32c0 35.3 28.7 64 64 64l320 0c35.3 0 64-28.7 64-64l0-32c0-35.3-28.7-64-64-64l-46.9 0-56.6 56.6c-31.2 31.2-81.9 31.2-113.1 0L110.9 320 64 320zm304 56a24 24 0 1 1 0 48 24 24 0 1 1 0-48z"></path>
    			</svg>
    			<!-- <i class="fas fa-download" title="Export As CSV" onclick="Roth.table.exportData('userListTable', 'requestScope.users', 'csv')" onmousedown="return false;"></i> Font Awesome fontawesome.com -->
    			&nbsp;
    		</div>
    	</div>
    <div>
</div>
</div>
</div>




*/