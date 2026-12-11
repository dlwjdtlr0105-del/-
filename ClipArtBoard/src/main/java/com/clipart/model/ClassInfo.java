package com.clipart.model;

public class ClassInfo {
	
	private int no;
	private String id;
	private String name;
	private int count;
	
	public ClassInfo(int no, String id, String name, int count) {
		this.no = no;
		this.id = id;
		this.name = name;
		this.count = count;
	}
	
	public int getNo() {
		return no;
	}
	
	public String getId() {
		return id;
	}
	
	public String getName() {
		return name;
	}
	
	public int getCount() {
		return count;
	}
}
