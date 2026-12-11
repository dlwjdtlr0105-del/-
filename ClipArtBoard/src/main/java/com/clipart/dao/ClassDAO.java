package com.clipart.dao;

import java.sql.Connection;
import java.sql.PreparedStatement; 
import java.sql.ResultSet; 
import java.sql.SQLException; 
import java.util.ArrayList;
import java.util.List;

import com.clipart.util.DBConnection;
import com.clipart.model.ClassInfo;

//데이터베이스 접근
public class ClassDAO {

    public List<String> getClassNames() throws SQLException {

        // 1. 조회한 분류명을 저장할 리스트
        List<String> classNames = new ArrayList<>();

        // 2. 실행할 SQL
        String sql = "SELECT name FROM `class` ORDER BY no"; //예약어는 ``로 감싼다

        // 3. 데이터베이스 연결
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            // 4. 조회 결과를 리스트에 저장
            while (rs.next()) {
                String className = rs.getString("name"); 
                classNames.add(className);
            }
        }

        // 5. 조회 결과 반환
        return classNames;
    }
    
    public void addClass(String id, String className)
    		throws SQLException{
    	
    	String sql = 
    			"INSERT INTO `class` (id, name, count) VALUES (?,?,0)";
    	
    	try(Connection conn = DBConnection.getConnection();
    			PreparedStatement pstmt = conn.prepareStatement(sql)){
    		
    		pstmt.setString(1, id);
    		pstmt.setString(2, className);
    		
    		pstmt.executeUpdate();    	
    	}
    }
    
    public List<ClassInfo> getClassInfos() throws SQLException{
    	List<ClassInfo> classInfos = new ArrayList<>();
    	
    	String sql = "SELECT cl.no, cl.id, cl.name, COUNT(c.idx) AS count " +
    	"FROM `class` AS cl " +
    	"LEFT JOIN clipart AS c ON cl.no = c.class_no " +
    	"GROUP BY cl.no, cl.id, cl.name " +
    	"ORDER BY cl.no";
    	
    	try(Connection conn = DBConnection.getConnection();
    		PreparedStatement pstmt = conn.prepareStatement(sql);
    		ResultSet rs = pstmt.executeQuery()){
    		
    		while(rs.next()) {
    			
    			int no = rs.getInt("no");
    			String id = rs.getString("id");
    			String name = rs.getString("name");
    			int count = rs.getInt("count");
    			
    			ClassInfo info = new ClassInfo(no,id,name,count);
    			classInfos.add(info);
    		}
    	}
    	
    	return classInfos;
    }
    
    public ClassInfo getClassByNo(int no) throws SQLException{
    	
    	String sql = "SELECT cl.no, cl.id, cl.name, " +
    	        	 "COUNT(c.idx) AS count " +
    	        	 "FROM `class` AS cl " +
    	        	 "LEFT JOIN clipart AS c ON cl.no = c.class_no " +
    	        	 "WHERE cl.no = ? " +
    	        	 "GROUP BY cl.no, cl.id, cl.name";
    	
    	try(Connection conn = DBConnection.getConnection();
    		PreparedStatement pstmt = conn.prepareStatement(sql)){
    		
    		pstmt.setInt(1, no);
    		
    		try(ResultSet rs = pstmt.executeQuery()){
    			
    			if(rs.next()) {
    				
    				int classNo = rs.getInt("no");
    				String id = rs.getString("id");
    				String name = rs.getString("name");
    				int count = rs.getInt("count");
    				
    				return new ClassInfo(classNo,id,name,count);
    			}
    		}
    	}
    	
    	return null;
    }
    
    public int updateClass(int no, String id, String className)
    	throws SQLException{
    		
    	String sql = 
    		"UPDATE `class` SET id = ?, name = ? WHERE no = ?";
    	
    	try(Connection conn = DBConnection.getConnection();
    		PreparedStatement pstmt = conn.prepareStatement(sql)){
    		
    		pstmt.setString(1, id);
    		pstmt.setString(2, className);
    		pstmt.setInt(3, no);
    		
    		return pstmt.executeUpdate();
    	}
    }
    
    public int deleteClass(int no) throws SQLException{
    	
    	String sql = "DELETE FROM `class` WHERE no = ?";
    	
    	try(Connection conn = DBConnection.getConnection();
    		PreparedStatement pstmt = conn.prepareStatement(sql)){
    		
    		pstmt.setInt(1, no);
    		
    		return pstmt.executeUpdate();
    	}
    }
}