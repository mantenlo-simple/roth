package com.roth.test;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;

public interface DbExportFormatter {
	void parseMetadata(ResultSetMetaData metadata);
	void parseResultset(ResultSet resultset);
}
