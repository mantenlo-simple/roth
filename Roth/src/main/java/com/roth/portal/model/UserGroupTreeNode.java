package com.roth.portal.model;

public class UserGroupTreeNode extends UserGroupExtBean implements DataGridTreeNodeOwner {
	private static final long serialVersionUID = -2537066229827275356L;

	private String parentName;
	private DataGridTreeNode<UserGroupTreeNode> treeNode;
	
	public UserGroupTreeNode(UserGroupExtBean data) {
		super();
		setUserGroupId(data.getUserGroupId());
		merge(data);
		treeNode = new DataGridTreeNode<>(this);
	}
	
	public String getParentName() { return parentName; }
	public void setParentName(String parentName) { this.parentName = parentName; }
	
	public DataGridTreeNode<UserGroupTreeNode> getTreeNode() { return treeNode; }

	@Override
	public Long getNodeId() { return getGroupId(); }
	@Override
	public Long getParentNodeId() { return getParentGroupId(); }
	@Override
	public String getNodeLineage() { return getLineage(); }
}
