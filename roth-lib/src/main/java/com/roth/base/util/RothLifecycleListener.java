package com.roth.base.util;

import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import javax.naming.InitialContext;
import javax.naming.NamingException;

import org.apache.catalina.Lifecycle;
import org.apache.catalina.LifecycleEvent;
import org.apache.catalina.LifecycleListener;

import com.roth.base.log.Log;
import com.roth.base.util.Data.Pad;
import com.roth.file.util.DirectoryWatcher;
import com.roth.jdbc.meta.model.Manifest;
import com.roth.jdbc.meta.model.Table;
import com.roth.jdbc.meta.model.TableInfoBean;
import com.roth.jdbc.meta.model.Template;
import com.roth.jdbc.meta.util.MetaUtil;

public class RothLifecycleListener implements LifecycleListener {
	private static final String MESSAGE = "MESSAGE: ";
	private static final String SYSTEM = "[SYSTEM]";
	
	@Override
	public void lifecycleEvent(LifecycleEvent event) {
		String origin = "lifecycleEvent";
		if (Lifecycle.BEFORE_START_EVENT.equals(event.getType())) {
			// Open watcher for log configuration file.  If this listener is not in operation, the log configuration file watcher needs to be opened by manually elsewhere.
			logInit("Adding watcher for Roth Log configuration file.", origin);
			DirectoryWatcher.watch(Log.CONF_FILENAME, k -> Log.refreshConfig());
		} else if (Lifecycle.START_EVENT.equals(event.getType())) {
			// Metadata Update?
			checkRothMetadata();
		} else if (Lifecycle.AFTER_STOP_EVENT.equals(event.getType())) {
			// Gracefully close all watchers.  If this listener is not in operation all watchers will close at JVM termination.
			logClose("Closing all watchers.", origin);
			DirectoryWatcher.cancel();
		}
	}
	
	private static void logInit(String message, String origin) {
		logInit(message, origin, false);
	}
	
	private static void logInit(String message, String origin, boolean error) {
		Log.log("INIT: ", message, "%s.%s".formatted(RothLifecycleListener.class.getCanonicalName(), origin), SYSTEM, error, null);
	}
	
	private static void logClose(String message, String origin) {
		Log.log("CLOSE: ", message, "%s.%s".formatted(RothLifecycleListener.class.getCanonicalName(), origin), SYSTEM, false, null);
	}
	
	private static final String RESOURCE_METADATA_PATH = "/com/roth/resource/metadata";
	private static Map<String,Template> templates;
	static {
		templates = new ConcurrentHashMap<>();
	}
	
	/**
	 * Check to see if the named jndi resource exists. 
	 * @param jndiName
	 * @return
	 * @throws NamingException
	 */
	private static boolean dataSourceExists(String jndiName) {
		InitialContext ctx = null;
		// WebLogic & GlassFish don't require the prefix, so we'll try that first.
		try { ctx = new InitialContext(); return ctx.lookup(jndiName) != null; }
		// Tomcat and JBoss do require the prefix, so we'll do that next.
		catch (NamingException e) {
			try { return ctx != null && ctx.lookup("java:/" + jndiName) != null;}
			catch (NamingException e2) {
				try { return ctx != null && ctx.lookup("java:/comp/env/" + jndiName) != null; }
				catch (NamingException e3) { return false; }
			} 
		}
	}
	

	/**
	 * Check if the metadata used by the Roth framework can be loaded.  If the "roth" data source
	 * is not defined, then this will not do anything, as that means the library is being used by
	 * another framework or application.
	 */
	private static void checkRothMetadata() {
		FileHandler handler = new FileHandler(RothLifecycleListener.class);
		checkMetadata(handler, RESOURCE_METADATA_PATH);
	}
	
	/**
	 * Check if the metadata used by the Roth framework can be loaded.  If the "roth" data source
	 * is not defined, then this will not do anything, as that means the library is being used by
	 * another framework or application.
	 */
	public static void checkMetadata(FileHandler handler, String resourceMetadataPath) {
		String origin = "checkMetadata";
		String templatePath = "%s/template".formatted(resourceMetadataPath);
		String tablePath = "%s/table".formatted(resourceMetadataPath);
		logInit("Processing database schema metadata.", origin);
		try {
			Manifest manifest = handler.readJsonObject("%s/_manifest.json".formatted(tablePath), Manifest.class);
			if (manifest == null || !dataSourceExists(manifest.getJndiName())) {
				String message = manifest == null 
							   ? "No manifest was found at path %s.".formatted(tablePath)
							   : "No jndi data source exists with the name %s.".formatted(manifest.getJndiName());
				logInit("%s  Exiting.".formatted(message), origin, true);
				return;
			}
			processTemplates(handler, templatePath);
			processTables(handler, tablePath);
			logInit("Database schema metadata processed and initized successfully.", origin);
		} catch (Exception e) {
			logInit("Database schema metadata failed to process or failed to initize.", origin, true);
			Log.logException(e, null);
		}
	}
	
	/**
	 * Loads all templates found at the specified filepath using the supplied file handler..
	 * @param handler
	 * @param filepath
	 */
	public static void processTemplates(FileHandler handler, String filepath) {
		String origin = "processTemplates";
		logInit("Processing table templates for path %s.".formatted(filepath), origin);
		Set<String> templateFiles = handler.listFiles(filepath);
		if (templateFiles != null)
			for (String templateFile : templateFiles) {
				Template template = handler.readJsonObject("%s/%s".formatted(filepath, templateFile), Template.class);
				templates.put(template.getName(), template);
			}
		logInit("Table templates processed successfully.", origin);
	}
	
	/**
	 * <strong>IMPORTANT:</strong> If using templates, run the processTemplates method before running this method.<br/>
	 * <br/>
	 * Loads all tables listed in the _manifest.json file found at the filepath.  The purpose of the manifest is to
	 * ensure that all tables are created in the order designated in the manifest.  This ensures that table dependencies
	 * are accounted for (i.e., foreign key constraints).  Note that this method will look for initialization scripts
	 * for each table in an init folder patterned on filepath (e.g., if Filepath = "/com/example/metadata/table", the
	 * init folder will be assumed to be "/com/example/metadata/init".
	 * @param handler
	 * @param filepath
	 */
	public static void processTables(FileHandler handler, String filepath) {
		String origin = "processTables";
		logInit("Processing tables for path %s.".formatted(filepath), origin);
		Manifest manifest = handler.readJsonObject("%s/_manifest.json".formatted(filepath), Manifest.class);
		if (manifest == null)
			return;
		try {
			MetaUtil util = new MetaUtil(manifest.getJndiName()); 
			// Gather table metadata for the schema represented by the manifest from the database.
			// This is used to compare the manifest to determine if tables need to be created or updated.
			Map<String,TableInfoBean> tables = mapTables(util.getTables(manifest.getSchema()));
			// Process any drops first
			if (manifest.getDrops() != null)
				for (String tableName : manifest.getDrops())
					if (tables.get(tableName) != null) {
						util.dropTable(tableName, true);
						Log.log(MESSAGE, String.format("	Table dropped [%s].", tableName), origin, SYSTEM, false, null);
					}
			// Process tables
			if (manifest.getTables() != null)
				for (String tableName : manifest.getTables()) {
					// Open JSON file for tableName (if it exists) and...
					String filename = String.format("%s.json", tableName);
					try {
						Table table = handler.readJsonObject("%s/%s".formatted(filepath, filename), Table.class);
						//   - Check to see if it references a template
						if (table.getTemplate() != null)
							table.getColumns().addAll(templates.get(table.getTemplate()).getColumns());
						//   - if not exists, create table (easy)
						if (tables.get(tableName) == null) {
							util.createMetaTable(table);
							String initMsg = "";
							// Why the quiet method?  Because not every table needs an init script, so logging an exception every time
							// there isn't one would be erroneous.  The message below will contain the "and initialized" phrase if a file
							// was found and processed.  If you're diagnosing why a table didn't initialize when you thought it would,
							// then that phrase is your key.
							//String init = handler.readTextFileQuiet("%s/%s".formatted(filepath, filename.replace("json", "sql")));
							
							String initFilename = filename.replace("json", "sql");
							String initFilepath = filepath.replace("table", "init");
							String fullpath = "%s/%s".formatted(initFilepath, initFilename);
							String init = handler.readTextFileQuiet(fullpath);
							if (init != null) {
								util.initTable(init);
								initMsg = "  (+ init) ";
							}
							logInit("	Table created [ %s ].".formatted(Data.pad(tableName + initMsg, ' ', 40, Pad.RIGHT)), origin);
						}
						//   - if exists, alter table (complicated)
						else {
							// Check metadata to see if the table is different
							//  - if so, then alter the table and log an update
							// Log.log(MESSAGE, String.format("Meta table updated [%s].", tableName), origin, SYSTEM, false);
						}
					}
					catch (Exception e) {
						if (e instanceof IOException)
							Log.logError("IOException thrown when locating file: %s".formatted(filename), null, e);
						else if (e instanceof NullPointerException)
							Log.logError("NullPointerException thrown when processing table from file: %s".formatted(filename), null, e);
						else
							Log.logException(e, null);
					}
				}
			logInit("Tables processed successfully.", origin);
		}
		catch (SQLException e) {
			logInit("Tables failed to processed.", origin, true);
			Log.logException(e, null);
		}
	}
	
	/**
	 * Creates a map of TableInfoBean from the tables list using tableName as the key.
	 * @param tables
	 * @return
	 */
	private static Map<String,TableInfoBean> mapTables(List<TableInfoBean> tables) {
		Map<String,TableInfoBean> result = new HashMap<>();
		if (tables != null)
			for (TableInfoBean table : tables)
				result.put(table.getTableName(), table);
		return result;
	}
}
