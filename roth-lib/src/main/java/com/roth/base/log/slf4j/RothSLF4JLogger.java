package com.roth.base.log.slf4j;

import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.helpers.MessageFormatter;

import com.roth.base.log.Log;
import com.roth.base.log.LogLevel;
import com.roth.base.util.Data;

public class RothSLF4JLogger implements Logger {
	private String name;

	// Make scope package private.  This really shouldn't be instantiated any other way.
	RothSLF4JLogger(String name) {
		this.name = name;
	}
	
	/**
	 * Private method to shortcut MessageFormatter.format(String format, Object arg).getMessate();
	 * @param format
	 * @param arg
	 * @return
	 */
	private String message(String format, Object arg) {
		return MessageFormatter.format(format, arg).getMessage();
	}
	
	/**
	 * Private method to shortcut MessageFormatter.format(String format, Object arg1, Object arg2).getMessate();
	 * @param format
	 * @param arg1
	 * @param arg2
	 * @return
	 */
	private String message(String format, Object arg1, Object arg2) {
		return MessageFormatter.format(format, arg1, arg2).getMessage();
	}
	
	/**
	 * Private method to shortcut MessageFormatter.format(String format, Object... arguments).getMessate();
	 * @param format
	 * @param arguments
	 * @return
	 */
	private String message(String format, Object... arguments) {
		return MessageFormatter.format(format, arguments).getMessage();
	}
	
	@Override
	public String getName() {
		return name;
	}

	@Override
	public boolean isTraceEnabled() {
		return Log.getLogLevel().getLevel() >= LogLevel.TRACE.getLevel();
	}

	@Override
	public void trace(String msg) {
		Log.logTrace(msg, null);
	}

	@Override
	public void trace(String format, Object arg) { 
		Log.logTrace(message(format, arg), null);
	}

	@Override
	public void trace(String format, Object arg1, Object arg2) {
		Log.logTrace(message(format, arg1, arg2), null);
	}

	@Override
	public void trace(String format, Object... arguments) {
		Log.logTrace(message(format, arguments), null);
	}

	@Override
	public void trace(String msg, Throwable t) {
		Log.logTrace(msg, null);
	}

	@Override
	public boolean isTraceEnabled(Marker marker) {
		return isTraceEnabled() && Data.in(marker.getName(), Log.getLogCodes());
	}

	@Override
	public void trace(Marker marker, String msg) {
		Log.logTrace(msg, null, marker.getName());
	}

	@Override
	public void trace(Marker marker, String format, Object arg) {
		Log.logTrace(message(format, arg), null, marker.getName());
	}

	@Override
	public void trace(Marker marker, String format, Object arg1, Object arg2) {
		Log.logTrace(message(format, arg1, arg2), null, marker.getName());
	}

	@Override
	public void trace(Marker marker, String format, Object... argArray) { // <-- Way to be consistent, guys.
		Log.logTrace(message(format, argArray), null, marker.getName());
	}

	@Override
	public void trace(Marker marker, String msg, Throwable t) {
		Log.logTrace(msg, null, marker.getName());
	}

	@Override
	public boolean isDebugEnabled() {
		return Log.getLogLevel().getLevel() >= LogLevel.DEBUG.getLevel();
	}

	@Override
	public void debug(String msg) {
		Log.logDebug(msg, null);
	}

	@Override
	public void debug(String format, Object arg) {
		Log.logDebug(message(format, arg), null);
	}

	@Override
	public void debug(String format, Object arg1, Object arg2) {
		Log.logDebug(message(format, arg1, arg2), null);
	}

	@Override
	public void debug(String format, Object... arguments) {
		Log.logDebug(message(format, arguments), null);
	}

	@Override
	public void debug(String msg, Throwable t) {
		Log.logDebug(msg, null);
	}

	@Override
	public boolean isDebugEnabled(Marker marker) {
		return isDebugEnabled() && Data.in(marker.getName(), Log.getLogCodes());
	}

	@Override
	public void debug(Marker marker, String msg) {
		Log.logDebug(msg, null, marker.getName());
	}

	@Override
	public void debug(Marker marker, String format, Object arg) {
		Log.logDebug(message(format, arg), null, marker.getName());
	}

	@Override
	public void debug(Marker marker, String format, Object arg1, Object arg2) {
		Log.logDebug(message(format, arg1, arg2), null, marker.getName());
	}

	@Override
	public void debug(Marker marker, String format, Object... arguments) {
		Log.logDebug(message(format, arguments), null, marker.getName());
	}

	@Override
	public void debug(Marker marker, String msg, Throwable t) {
		Log.logDebug(msg, null, marker.getName());
	}

	@Override
	public boolean isInfoEnabled() {
		return Log.getLogLevel().getLevel() >= LogLevel.INFO.getLevel();
	}

	@Override
	public void info(String msg) {
		Log.logInfo(msg, null);
	}

	@Override
	public void info(String format, Object arg) {
		Log.logInfo(message(format, arg), null);
	}

	@Override
	public void info(String format, Object arg1, Object arg2) {
		Log.logInfo(message(format, arg1, arg2), null);
	}

	@Override
	public void info(String format, Object... arguments) {
		Log.logInfo(message(format, arguments), null);
	}

	@Override
	public void info(String msg, Throwable t) {
		Log.logInfo(msg, null);
	}

	@Override
	public boolean isInfoEnabled(Marker marker) {
		return isInfoEnabled() && Data.in(marker.getName(), Log.getLogCodes());
	}

	@Override
	public void info(Marker marker, String msg) {
		Log.logInfo(msg, null, marker.getName());
	}

	@Override
	public void info(Marker marker, String format, Object arg) {
		Log.logInfo(message(format, arg), null, marker.getName());
	}

	@Override
	public void info(Marker marker, String format, Object arg1, Object arg2) {
		Log.logInfo(message(format, arg1, arg2), null, marker.getName());
	}

	@Override
	public void info(Marker marker, String format, Object... arguments) {
		Log.logInfo(message(format, arguments), null, marker.getName());
	}

	@Override
	public void info(Marker marker, String msg, Throwable t) {
		Log.logInfo(msg, null, marker.getName());
	}

	@Override
	public boolean isWarnEnabled() {
		return Log.getLogLevel().getLevel() >= LogLevel.WARNING.getLevel();
	}

	@Override
	public void warn(String msg) {
		Log.logWarning(msg, null);
	}

	@Override
	public void warn(String format, Object arg) {
		Log.logWarning(message(format, arg), format);
	}

	@Override
	public void warn(String format, Object arg1, Object arg2) {
		Log.logWarning(message(format, arg1, arg2), format);
	}

	@Override
	public void warn(String format, Object... arguments) {
		Log.logWarning(message(format, arguments), format);
	}

	@Override
	public void warn(String msg, Throwable t) {
		Log.logWarning(msg, null);
	}

	@Override
	public boolean isWarnEnabled(Marker marker) {
		return isWarnEnabled() && Data.in(marker.getName(), Log.getLogCodes());
	}

	@Override
	public void warn(Marker marker, String msg) {
		Log.logWarning(msg, null, marker.getName());
	}

	@Override
	public void warn(Marker marker, String format, Object arg) {
		Log.logWarning(message(format, arg), null, marker.getName());
	}

	@Override
	public void warn(Marker marker, String format, Object arg1, Object arg2) {
		Log.logWarning(message(format, arg1, arg2), null, marker.getName());
	}

	@Override
	public void warn(Marker marker, String format, Object... arguments) {
		Log.logWarning(message(format, arguments), null, marker.getName());
	}

	@Override
	public void warn(Marker marker, String msg, Throwable t) {
		Log.logWarning(msg, null, marker.getName());
	}

	@Override
	public boolean isErrorEnabled() {
		return Log.getLogLevel().getLevel() >= LogLevel.ERROR.getLevel();
	}

	@Override
	public void error(String msg) {
		Log.logError(msg, null, null);
	}

	@Override
	public void error(String format, Object arg) {
		Log.logError(message(format, arg), null, null);
	}

	@Override
	public void error(String format, Object arg1, Object arg2) {
		Log.logError(message(format, arg1, arg2), null, null);
	}

	@Override
	public void error(String format, Object... arguments) {
		Log.logError(message(format, arguments), null, null);
	}

	@Override
	public void error(String msg, Throwable t) {
		Log.logError(msg, null, new RuntimeException("Throwable wrapped for logging.", t));
	}

	@Override
	public boolean isErrorEnabled(Marker marker) {
		return isErrorEnabled() && Data.in(marker.getName(), Log.getLogCodes());
	}

	@Override
	public void error(Marker marker, String msg) {
		Log.logError(msg, null, null, marker.getName());
	}

	@Override
	public void error(Marker marker, String format, Object arg) {
		Log.logError(message(format, arg), null, null, marker.getName());
	}

	@Override
	public void error(Marker marker, String format, Object arg1, Object arg2) {
		Log.logError(message(format, arg1, arg2), null, null, marker.getName());
	}

	@Override
	public void error(Marker marker, String format, Object... arguments) {
		Log.logError(message(format, arguments), null, null, marker.getName());
	}

	@Override
	public void error(Marker marker, String msg, Throwable t) {
		Log.logError(msg, null, new RuntimeException("Throwable wrapped for logging.", t), marker.getName());
	}

}
