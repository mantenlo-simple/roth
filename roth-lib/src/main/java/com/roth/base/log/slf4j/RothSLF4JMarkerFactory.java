package com.roth.base.log.slf4j;

import org.slf4j.IMarkerFactory;
import org.slf4j.Marker;

public class RothSLF4JMarkerFactory implements IMarkerFactory {

	@Override
	public Marker getMarker(String name) {
		return new RothSLF4JMarker(name);
	}

	@Override
	public boolean exists(String name) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean detachMarker(String name) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public Marker getDetachedMarker(String name) {
		// TODO Auto-generated method stub
		return null;
	}

}
