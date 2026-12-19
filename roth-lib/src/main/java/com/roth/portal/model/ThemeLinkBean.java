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

import java.io.Serializable;

import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.model.AuditBean;
import com.roth.jdbc.model.StateBean;

@JdbcTable(name = "theme_link",
           primaryKeyColumns = {"theme_link_id"})
public class ThemeLinkBean extends AuditBean implements Serializable, StateBean {
    private static final long serialVersionUID = 1L;

    private Long themeLinkId;
    private Long themeId;
    private Long sequence;
    private String linkTitle;
    private String linkUri;
    private String target;

    public Long getThemeLinkId() { return themeLinkId; }
	public void setThemeLinkId(Long themeLinkId) { this.themeLinkId = themeLinkId; }
	
	public Long getThemeId() { return themeId; }
    public void setThemeId(Long themeId) { this.themeId = themeId; }

    public Long getSequence() { return sequence; }
    public void setSequence(Long sequence) { this.sequence = sequence; }

    public String getLinkTitle() { return linkTitle; }
    public void setLinkTitle(String linkTitle) { this.linkTitle = linkTitle; }

    public String getLinkUri() { return linkUri; }
    public void setLinkUri(String linkUri) { this.linkUri = linkUri; }

    public String getTarget() { return target; }
    public void setTarget(String target) { this.target = target; }
    
    @Override
    public boolean isNew() { 
    	boolean result = themeLinkId == null;
    	setAudit(result);
    	return result; 
    }
}