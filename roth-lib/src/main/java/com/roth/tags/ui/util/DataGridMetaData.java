package com.roth.tags.ui.util;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class DataGridMetaData implements Serializable {
	private static final long serialVersionUID = -6185033309228627739L;
	
	public record SortColumn(String name, String direction) {}
	
	// Paging
	private boolean defaultPaging;
	private boolean paging;
	private int recordCount;
	private int pageCount;
	private int pageIndex;
	private int pageSize;

	// Sorting
	private boolean doSort;
	private int hashCode;
	private List<SortColumn> sortColumns;
	
	// Searching
	private String searchColumn;
	private String searchValue;
	private String searchFlag;
	private int searchRowIndex;
	
	// Visible Columns
	private String[] visibleColumns;
	private String[] columnOrder;
	private String[] columnSizes;
	
	// Metrics
	private Integer height;
	private Integer width;
	
	// User Properties
	private int save;
	private boolean doSave;
	private boolean doDelete;

	// Data Grid Column Data
	private List<ColumnData> columnData;
	
	public DataGridMetaData() {
		sortColumns = new ArrayList<>();
		columnData = new ArrayList<>();
		pageSize = 20;
		pageIndex = 1;
	}
	
	protected void reset() {
		save = 0;
		height = null;
		width = null;
		paging = defaultPaging;
		visibleColumns = null;
		columnOrder = null;
		columnSizes = null;
		searchColumn = null;
		searchValue = null;
		searchFlag = null;
		searchRowIndex = 0;
	}
}
