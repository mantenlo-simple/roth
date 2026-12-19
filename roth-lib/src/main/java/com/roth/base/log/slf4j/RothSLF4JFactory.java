package com.roth.base.log.slf4j;

import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;

public class RothSLF4JFactory implements ILoggerFactory {
	// Make scope package private.  This really shouldn't be instantiated any other way.
	RothSLF4JFactory() {}
	
	@Override
	public Logger getLogger(String name) {
		return new RothSLF4JLogger(name);
	}
}
