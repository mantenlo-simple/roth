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
package com.roth.jdbc.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Defines minimum table metadata to associate a model class to a database table. 
 */
@Inherited
@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.TYPE})
public @interface JdbcTable {
	/**
	 * The schema or database name (depending on DBMS).  This is not required if using the default schema of the connection.
	 * @return
	 */
	String schema() default "";
	/**
	 * The table name.
	 * @return
	 */
	String name();
	/**
	 * The columns that comprise the primary key.
	 * @return
	 */
	String[] primaryKeyColumns() default {};
	/**
	 * Whether the table contains a LOB column (such as BLOB or CLOB).
	 * If true, TableUtil/JdbcUtil will use a JdbcStatement-based method for selecting, inserting, 
	 * or updating records, otherwise it will default to a String based method. 
	 * @return
	 */
	boolean hasLob() default false;
	/**
	 * The column that represents a foreign key reference to a parent table.
	 * @return
	 */
	String parentKeyColumn() default "";
	/**
	 * The columns that comprise a secondary unique key or index.
	 * @return
	 */
	String[] alternateKeyColumns() default {};
}
