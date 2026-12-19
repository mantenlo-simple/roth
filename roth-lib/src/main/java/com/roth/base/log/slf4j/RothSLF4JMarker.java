package com.roth.base.log.slf4j;

import java.util.Iterator;

import org.slf4j.Marker;

public class RothSLF4JMarker implements Marker {
	private static final long serialVersionUID = 5200862163197951336L;

	private String name;
	
	RothSLF4JMarker(String name) {
		this.name = name;
	}
	
	@Override
	public String getName() {
		return name;
	}

	@Override
	public void add(Marker reference) {
		// TODO Auto-generated method stub

	}

	@Override
	public boolean remove(Marker reference) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean hasChildren() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean hasReferences() {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public Iterator<Marker> iterator() {
		// TODO Auto-generated method stub
		return null;
	}

	@Override
	public boolean contains(Marker other) {
		// TODO Auto-generated method stub
		return false;
	}

	@Override
	public boolean contains(String name) {
		// TODO Auto-generated method stub
		return false;
	}

}
