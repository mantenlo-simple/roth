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
package com.roth.portal.model;

public class GroupRoleTreeNode extends GroupRoleExtBean implements DataGridTreeNodeOwner {
    private static final long serialVersionUID = 1L;

    private String parentName;
	private DataGridTreeNode<GroupRoleTreeNode> treeNode;
	
    public GroupRoleTreeNode(GroupRoleExtBean data) {
    	super();
		setGroupId(data.getGroupId());
		merge(data);
		treeNode = new DataGridTreeNode<>(this);
	}
    
    public String getParentName() { return parentName; }
	public void setParentName(String parentName) { this.parentName = parentName; }
	
	public DataGridTreeNode<GroupRoleTreeNode> getTreeNode() { return treeNode; }
    
    @Override
	public Long getNodeId() { return getGroupId(); }
	@Override
	public Long getParentNodeId() { return getParentGroupId(); }
	@Override
	public String getNodeLineage() { return getLineage(); }
}