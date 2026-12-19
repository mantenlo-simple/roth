package com.roth.jdbc.model;

import java.time.LocalDateTime;

import com.roth.base.util.Data;
import com.roth.jdbc.annotation.OmitWhenNull;
import com.roth.realm.RothPrincipal;
import com.roth.servlet.ActionServlet;

/**
 * AuditBean is a base class that provides pre-defined audit columns to a model object.
 * This assumes that the model represents a database table record with the following fields:<br/>
 * Sub-audit records are those that are created, but never updated, which is the case with
 * cross-reference (xref) tables
 * <ul>
 * <li>created_by - a variable string (e.g., Oracle: VARCHAR2, MySQL: VARCHAR)</li>
 * <li>created_dts - a date-time (e.g., Oracle: DATE, MySQL: DATETIME)</li>
 * </ul>
 * created_by and created_dts are set when the record is inserted.<br/>
 * updated_by and updated_dts are set when the record is both inserted and updated.<br/>
 * <br/>
 * If using this with Roth's ActionServlet-based servlets, then created_by is 
 * automatically set with the domain username associated with the request.  Otherwise any
 * value set using setCreatedBy will be used, or if not then "Anonymous".
 */
public abstract class SubAuditBean {
	private String createdBy;
	private LocalDateTime createdDts;
	
	@OmitWhenNull
	public String getCreatedBy() { return createdBy; }
	public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

	@OmitWhenNull
	public LocalDateTime getCreatedDts() { return createdDts; }
	public void setCreatedDts(LocalDateTime createdDts) { this.createdDts = createdDts; }

	protected void setAudit(boolean isNew) { 
		RothPrincipal principal = ActionServlet.getThreadPrincipal();
		if (isNew) {
			createdBy = principal == null ? Data.nvl(createdBy, "Anonymous") : principal.getDomainUsername();
			createdDts = LocalDateTime.now();
		}
	}
}
