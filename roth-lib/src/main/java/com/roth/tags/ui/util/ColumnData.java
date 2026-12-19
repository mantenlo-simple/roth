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
package com.roth.tags.ui.util;

import java.io.Serializable;

import com.roth.base.util.Data;

public class ColumnData implements Serializable {
	private static final long serialVersionUID = -2723332866986704623L;

	private String caption;        // The caption of the column, shown in the header.
	private Object dataMap;
	private String dataSource;
	private boolean filterable;    // Whether this column is filterable by the user.  This is used for rendering, but the actual filtering must be handled by the developer.
	private String filter;		   // The filter value for this column, used when filtering is enabled.  This is used for rendering, but the actual filtering must be handled by the developer.
	private String formatName;
	private boolean key;           // Whether this column is a key column.  This is used for identifying a record when editing or deleting, but is not used for rendering.
	private boolean movable;       // Whether this column is movable by the user (i.e., column order).
	private String pattern;
	private boolean sizable;       // Whether this column is sizable by the user.
	private boolean sortable;      // Whether this column is sortable by the user.  This is used for rendering, but the actual sorting must be handled by the developer.
	private Integer sortDirection; // -1 descending, 0 = none, 1 = ascending
	private Integer sortIndex;     // The index of this column in the sort order, if multiple columns are sorted.
	private boolean visible;       // Whether this column is visible to the user.
	private String width;          // The width of the column.
	
	public ColumnData(Boolean filterable, Boolean movable, Boolean sizable, Boolean sortable) {
		visible = true;
		if (filterable != null) this.filterable = filterable;
		if (movable != null) this.movable = movable;
		if (sizable != null) this.sizable = sizable;
		if (sortable != null) this.sortable = sortable;
		width = "6em";
	}
	
	public String getCaption() { return caption; }
	public void setCaption(String caption) { this.caption = caption; }
	
	public Object getDataMap() { return dataMap; }
	public void setDataMap(Object dataMap) { this.dataMap = dataMap; }

	public String getDataSource() { return dataSource; }
	public void setDataSource(String dataSource) { this.dataSource = dataSource; }
	
	public boolean getFilterable() { return filterable; }
	public void setFilterable(boolean filterable) { this.filterable = filterable; }
	
	public String getFilter() { return filter; }
	public void setFilter(String filter) { this.filter = filter; }
	
	public String getFormatName() { return formatName; }
	public void setFormatName(String formatName) { this.formatName = formatName; }

	public boolean getKey() { return key; }
	public void setKey(boolean key) { this.key = key; }
	
	public boolean getMovable() { return movable; }
	public void setMovable(boolean movable) { this.movable = movable; }
	
	public String getPattern() { return pattern; }
	public void setPattern(String pattern) { this.pattern = pattern; }

	public boolean getSizable() { return sizable; }
	public void setSizable(boolean sizable) { this.sizable = sizable; }
	
	public boolean getSortable() { return sortable; }
	public void setSortable(boolean sortable) { this.sortable = sortable; }
	
	public Integer getSortDirection() { return sortDirection; }
	public void setSortDirection(Integer sortDirection) { this.sortDirection = sortDirection; }

	public Integer getSortIndex() { return sortIndex; }
	public void setSortIndex(Integer sortIndex) { this.sortIndex = sortIndex; }

	public boolean getVisible() { return visible; }
	public void setVisible(boolean visible) { this.visible = visible; }
	
	public String getWidth() { return width == null ? null : width + (Data.isNumeric(width) ? "px" : ""); }
	public void setWidth(String width) { this.width = width; }
}
