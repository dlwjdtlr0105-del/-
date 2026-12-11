package com.clipart.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.clipart.util.DBConnection;

public class UserDAO{
	
	public boolean addUser(String userId, String passwordHash) //passwordHash: 600000:salt값:해시값
		    throws SQLException{
		
		String sql = "INSERT INTO users (user_id, password_hash, role) " +
					 "VALUE (?, ?, 'USER')";
		
		try(Connection conn = DBConnection.getConnection();
			PreparedStatement pstmt = conn.prepareStatement(sql)){
			
			pstmt.setString(1, userId);
			pstmt.setString(2, passwordHash);
			
			int result = pstmt.executeUpdate();
			
			return result == 1;
		}
	}
	
	public String getPasswordHash(String userId) 
			throws SQLException {
		
		String sql = "SELECT password_hash FROM users WHERE user_id = ?";
		
		try(Connection conn = DBConnection.getConnection();
			PreparedStatement pstmt = conn.prepareStatement(sql)){
			
			pstmt.setString(1,userId);
			
			try(ResultSet rs = pstmt.executeQuery()){
				
				if(rs.next()) {
					return rs.getString("password_hash");
				}
			}
		}
		
		return null;
	}
	
	public String getUserRole(String userId) 
			throws SQLException {
		
		String sql = "SELECT role FROM users WHERE user_id = ?";
		
		try(Connection conn = DBConnection.getConnection();
			PreparedStatement pstmt = conn.prepareStatement(sql)){
			
			pstmt.setString(1, userId);
			
			try(ResultSet rs = pstmt.executeQuery()){
				
				if(rs.next()) {
					return rs.getString("role");
				}
			}
		}
			
		return null;
	}
}

