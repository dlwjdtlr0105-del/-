package com.clipart.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

import java.util.ArrayList;
import java.util.List;

import com.clipart.util.DBConnection;
import com.clipart.model.ClipArt;

public class ClipArtDAO {
	
	public ClipArt getClipArtByIdx(int idx) throws SQLException{
		
		String sql = 
			"SELECT c.idx, c.name, cl.name AS className, " +
			"c.search, c.originalFileName, c.savedFileName, " +
			"c.modified_time " +
			"FROM clipart AS c " +
			"JOIN `class` AS cl ON c.class_no = cl.no " + 
			"WHERE c.idx = ?";
		
		try(Connection conn = DBConnection.getConnection();
			PreparedStatement pstmt = conn.prepareStatement(sql)){
			
			pstmt.setInt(1, idx);
			
			try(ResultSet rs = pstmt.executeQuery()){
				
				if(rs.next()) {
					
					int clipArtIdx = rs.getInt("idx");
					String name = rs.getString("name");
					String className = rs.getString("className");
					String search = rs.getString("search");
					
					String originalFileName = rs.getString("originalFileName");
					String savedFileName = rs.getString("savedFileName");
					
					Timestamp modifiedTime = rs.getTimestamp("modified_time");
					
					return new ClipArt(
						clipArtIdx,
						name,
						className,
						search,
						originalFileName,
						savedFileName,
						modifiedTime
					);				
				}
			}	
		}
			
		return null;
	}
	
	public int addClipArt(
			String name,
			int classNo,
			String search,
			String originalFileName,
			String savedFileName) throws SQLException{
		
		String sql = 
			"INSERT INTO clipart " +
		    "(name, class_no, search, originalFileName, savedFileName) "+
			"VALUES (?, ?, ?, ?, ?)";
		
		try(Connection conn = DBConnection.getConnection();
			PreparedStatement pstmt = conn.prepareStatement(sql)){
			
			pstmt.setString(1, name);
			pstmt.setInt(2, classNo);
			pstmt.setString(3, search);
			pstmt.setString(4, originalFileName);
			pstmt.setString(5, savedFileName);
			
			return pstmt.executeUpdate();
		}
	}
	

	public int updateClipArt(
			int idx,
			String name,
			int classNo,
			String search,
			String originalFileName,
       		String savedFileName) throws SQLException {

		String sql =
			"UPDATE clipart SET name = ?, class_no = ?, search = ?, " +
	        "originalFileName = COALESCE(?, originalFileName), " + //인자 중에 null이 아닌 첫 번째 값을 반환, null이면 두번째 값
	        "savedFileName = COALESCE(?, savedFileName), " +
	        "modified_time = CURRENT_TIMESTAMP " + "WHERE idx = ?";
	        

	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement pstmt = conn.prepareStatement(sql)) {
	
	        pstmt.setString(1, name);
	        pstmt.setInt(2, classNo);
	        pstmt.setString(3, search);
	        pstmt.setString(4, originalFileName);
	        pstmt.setString(5, savedFileName);
	        pstmt.setInt(6, idx);

	        return pstmt.executeUpdate();
    }    
}
	
	public int deleteClipArt(int idx) throws SQLException{
		
		String sql = "DELETE FROM clipart WHERE idx = ?";
		
		try(Connection conn = DBConnection.getConnection();
			PreparedStatement pstmt = conn.prepareStatement(sql)){
			
			pstmt.setInt(1, idx);
			
			return pstmt.executeUpdate();
		}
	}
	
	public int countBySavedFileName(String savedFileName)
			throws SQLException{
		
		String sql = "SELECT COUNT(*) FROM clipart WHERE savedFileName = ?";
		
		try(Connection conn = DBConnection.getConnection();
			PreparedStatement pstmt = conn.prepareStatement(sql)){
			
			pstmt.setString(1, savedFileName);
			
			try(ResultSet rs = pstmt.executeQuery()){ //rs는 처음엔 어떤 행도 가리키지 않음
				rs.next(); //첫번째 행으로 이동 
				return rs.getInt(1); //첫번째 열의 값을 가져옴. JDBC의 열번호는 1부터 시작
			}
		}
	}

	
	public List<ClipArt> getClipArtPage(int classNo, int page, int pageSize)
	        throws SQLException {

	    List<ClipArt> clipArts = new ArrayList<>();

	    int offset = (page - 1) * pageSize;

	    String sql =
	        "SELECT idx, name, savedFileName " +
	        "FROM clipart " +
	        "WHERE class_no = ? " +
	        "ORDER BY idx LIMIT ? OFFSET ?";

	    try (Connection conn = DBConnection.getConnection();
	         PreparedStatement pstmt = conn.prepareStatement(sql)) {

	        pstmt.setInt(1, classNo);
	        pstmt.setInt(2, pageSize);
	        pstmt.setInt(3, offset);

	        try (ResultSet rs = pstmt.executeQuery()) {

	            while (rs.next()) {
	                clipArts.add(new ClipArt(
	                    rs.getInt("idx"),
	                    rs.getString("name"),
	                    rs.getString("savedFileName")
	                ));
	            }
	        }
	    }

	    return clipArts;
	}
	
	public int countClipArts(int classNo) throws SQLException{
		
		String sql = "SELECT COUNT(*) FROM clipart WHERE class_no = ?";
		
		try(Connection conn = DBConnection.getConnection();
			PreparedStatement pstmt = conn.prepareStatement(sql)){
			
			pstmt.setInt(1, classNo);
			
			try(ResultSet rs = pstmt.executeQuery()){
				
				if(rs.next()) {
					return rs.getInt(1);
				}
			}
		}
		
		return 0;
	}
	
	public List<ClipArt> searchClipArtPage(String keyword, int page, int pageSize)
		throws SQLException {
		
		List<ClipArt> clipArts = new ArrayList<>();
		
		int offset = (page - 1) * pageSize;
		
		String sql = "SELECT c.idx, c.name, c.savedFileName FROM clipart AS c "+
					 "JOIN `class` AS cl ON c.class_no = cl.no "+
					 "WHERE c.name LIKE ? ESCAPE '!' "+
					 "OR c.search LIKE ? ESCAPE '!' " +
					 "OR cl.name LIKE ? ESCAPE '!' " +
					 "ORDER BY c.idx DESC LIMIT ? OFFSET ?";
		
		String pattern = createLikePattern(keyword);
		
		try(Connection conn = DBConnection.getConnection();
			PreparedStatement pstmt = conn.prepareStatement(sql)){
			
			pstmt.setString(1, pattern);
			pstmt.setString(2, pattern);
			pstmt.setString(3, pattern);
			pstmt.setInt(4, pageSize);
			pstmt.setInt(5, offset);
			
			try(ResultSet rs = pstmt.executeQuery()){
				
				while(rs.next()) {
					
					ClipArt clipArt = new ClipArt(rs.getInt("idx"),
							 rs.getString("name"),rs.getString("savedFileName"));
					
					clipArts.add(clipArt);
				}
			}
		}
				
		return clipArts;
	}
	
	public int countSearchResults(String keyword)
		throws SQLException {
		
		String sql = "SELECT COUNT(*) FROM clipart AS c " +
					 "JOIN `class` AS cl ON c.class_no = cl.no "+
					 "WHERE c.name LIKE ? ESCAPE '!' "+
					 "OR c.search LIKE ? ESCAPE '!' "+
					 "OR cl.name LIKE ? ESCAPE '!'";
		
		String pattern = createLikePattern(keyword);
		
		try(Connection conn = DBConnection.getConnection();
				PreparedStatement pstmt = conn.prepareStatement(sql)){
				
				pstmt.setString(1, pattern);
				pstmt.setString(2, pattern);
				pstmt.setString(3, pattern);
				
				try(ResultSet rs = pstmt.executeQuery()){
					
					if(rs.next()) {
						return rs.getInt(1);
					}
				}
			}	
		
		return 0;
		
		}
	
	private String createLikePattern(String keyword) {
		
		String escapedKeyword = keyword.replace("!","!!").replace("%", "!%").replace("_", "!_");
		return "%" + escapedKeyword + "%";
	}
}
