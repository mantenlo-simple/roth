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
package com.roth.test;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.roth.base.log.Log;
import com.roth.jdbc.meta.util.MetaUtil;

public class DbExportUtil extends MetaUtil {
	private static final long serialVersionUID = -5669171419156119063L;

	// We may need to run this as a stand-alone tool.  In that case there will not
	// be a jndiname to use, and we'll need @ConnectionParams to be defined. 
	public DbExportUtil() throws SQLException {
		super();
	}
	
	public DbExportUtil(String jndiname) throws SQLException {
		super(jndiname);
	}
	
	/**
	 * Pass in the statement (e.g., "SELECT * FROM table") and an instantiated formatter (e.g., ParquetFormatter)
	 * @param statement
	 * @param formatter
	 * @throws SQLException
	 */
	public void execQuery(String statement, DbExportFormatter formatter) throws SQLException {
        Connection conn = openConnection();
        PreparedStatement s = null;
        ResultSet rs = null;
                
        try {
        	useSchema(conn);
        	s = conn.prepareStatement(statement);
        	rs = s.executeQuery();
            formatter.parseMetadata(s.getMetaData());
            formatter.parseResultset(rs);
        }
        catch (SQLException e) {
            if (!isManaged()) conn.rollback();
            throw e;
        }
        catch (Exception e) { 
        	throw e;
        }
        finally {
        	restoreSchema(conn);
            try { if (rs != null) rs.close(); }
            catch (SQLException e) { Log.logException(e,null); }
            try { if (s != null) s.close(); }
            catch (SQLException e) { Log.logException(e,null); }
            closeConnection();
        }
    }
}
