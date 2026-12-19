package com.roth.jdbc.model;

import java.time.LocalDateTime;

import com.roth.base.util.Data;
import com.roth.jdbc.annotation.OmitWhenNull;
import com.roth.realm.RothPrincipal;
import com.roth.servlet.ActionServlet;

/**
 * AuditBean is a base class that provides pre-defined audit columns to a model object.
 * This assumes that the model represents a database table record with the following fields:<br/>
 * <ul>
 * <li>created_by - a variable string (e.g., Oracle: VARCHAR2, MySQL: VARCHAR)</li>
 * <li>created_dts - a date-time (e.g., Oracle: DATE, MySQL: DATETIME)</li>
 * <li>updated_by - a variable string</li>
 * <li>updated_dts - a date-time</li>
 * </ul>
 * created_by and created_dts are set when the record is inserted.<br/>
 * updated_by and updated_dts are set when the record is both inserted and updated.<br/>
 * <br/>
 * If using this with Roth's ActionServlet-based servlets, then created_by/updated_by are 
 * automatically set with the domain username associated with the request.  Otherwise any
 * value set using setUpdatedBy will be used, or if not then "Anonymous".
 */
public abstract class AuditBean {
	private String createdBy;
	private LocalDateTime createdDts;
	private String updatedBy;
	private LocalDateTime updatedDts;
	
	@OmitWhenNull
	public String getCreatedBy() { return createdBy; }
	public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

	@OmitWhenNull
	public LocalDateTime getCreatedDts() { return createdDts; }
	public void setCreatedDts(LocalDateTime createdDts) { this.createdDts = createdDts; }

	@OmitWhenNull
	public String getUpdatedBy() { return updatedBy; }
	public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

	@OmitWhenNull
	public LocalDateTime getUpdatedDts() { return updatedDts; }
	public void setUpdatedDts(LocalDateTime updatedDts) { this.updatedDts = updatedDts; }

	protected void setAudit(boolean isNew) { 
		RothPrincipal principal = ActionServlet.getThreadPrincipal();
		updatedBy = principal == null ? Data.nvl(updatedBy, "Anonymous") : principal.getDomainUsername();
		updatedDts = LocalDateTime.now();
		if (isNew || createdBy == null) {
			createdBy = updatedBy;
			createdDts = updatedDts;
		}
	}
}
