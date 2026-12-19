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

import com.roth.base.util.Data;
import com.roth.jdbc.annotation.JdbcTable;
import com.roth.jdbc.annotation.OmitWhenNull;
import com.roth.jdbc.annotation.PermissiveBinding;
import com.roth.jdbc.model.StateBean;

@JdbcTable(name = "user",
           primaryKeyColumns = {"user_id"})
@PermissiveBinding(suppressWarnings = true)
public class UserProfileBean implements Serializable, StateBean {
    private static final long serialVersionUID = 6372691013268643282L;
    
    private String alias;
	private String emailWork;
	private String nickname;
    private String phoneCell;
    private String phoneWork;
    private Long userId;
    private String userImage;

    public String getAlias() { return alias; }
    public void setAlias(String alias) { this.alias = alias; }
    
	public String getEmailWork() { return emailWork; }
    public void setEmailWork(String emailWork) { this.emailWork = emailWork; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    
    public String getPhoneCell() { return phoneCell; }
    public void setPhoneCell(String phoneCell) { this.phoneCell = phoneCell; }

    public String getPhoneWork() { return phoneWork; }
    public void setPhoneWork(String phoneWork) { this.phoneWork = phoneWork; }

    @OmitWhenNull
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }

    public String getUserImage() { return Data.nvl(userImage, "/images/avatars/0000.webp"); }
    public void setUserImage(String userImage) { this.userImage = userImage; }
    
	@Override
	public boolean isNew() {
		return false;
	}
}