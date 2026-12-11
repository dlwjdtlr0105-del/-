package com.clipart.model;

import java.sql.Timestamp;

public class ClipArt {
	private int idx;
	private String name;
	private String className;
	private String search;
	private String originalFileName;
	private String savedFileName;
	private Timestamp modifiedTime;
	
	public ClipArt(int idx, String name, String savedFileName) {
		this.idx = idx;
		this.name = name;
		this.savedFileName = savedFileName;
	}
	
	public ClipArt(int idx, String name, String className,
				   String search, String originalFileName,
				   String savedFileName, Timestamp modifiedTime) {
		
		this.idx = idx;
		this.name = name;
		this.className = className;
		this.search = search;
		this.originalFileName = originalFileName;
		this.savedFileName = savedFileName;
		this.modifiedTime = modifiedTime;
	}
	
	public int getIdx() {
		return idx;
	}
	
	public String getName() {
		return name;
	}
	
	public String getClassName() {
		return className;
	}
	
	public String getSearch() {
		return search;
	}
	
	public String getOriginalFileName() {
		return originalFileName;
	}

	public String getSavedFileName() {
		return savedFileName;
	}
	
	public Timestamp getModifiedTime() {
		return modifiedTime;
	}
}
