package com.roth.portal.model;

public interface DataGridTreeNodeOwner {
	Long getNodeId();
    Long getParentNodeId();
    String getNodeLineage();
}
