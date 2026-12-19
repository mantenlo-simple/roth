package com.roth.base.log.slf4j;

import org.slf4j.ILoggerFactory;
import org.slf4j.IMarkerFactory;
import org.slf4j.spi.MDCAdapter;
import org.slf4j.spi.SLF4JServiceProvider;

/**
 * Create a file named <code style="color: aqua">org.slf4j.spi.SLF4JServiceProvider</code> in your<br/>
 * project's <code style="color: aqua">src/main/resources/META-INF/services/</code> folder.  The<br/>
 * content of this file should be the full canonical name of this class:<br/>
 * <code style="color: aqua">com.roth.base.log.slf4j.SLF4JServiceProvider</code> 
 */
public class RothSLF4JProvider implements SLF4JServiceProvider {

	@Override
	public ILoggerFactory getLoggerFactory() {
		return new RothSLF4JFactory();
	}

	@Override
	public IMarkerFactory getMarkerFactory() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public MDCAdapter getMDCAdapter() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public String getRequestedApiVersion() {
		return "2.0";
	}

	@Override
	public void initialize() {
		// Do nothing.  The Roth Log class handles everything statically, so there's nothing to do here.
	}

}
