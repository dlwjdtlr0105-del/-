package com.clipart.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static Connection getConnection()
            throws SQLException {

    	String url = System.getenv("CLIPART_DB_URL");
    	String user = System.getenv("CLIPART_DB_USER");
    	String password = System.getenv("CLIPART_DB_PASSWORD");

    	if (url == null || user == null || password == null) {
    	    throw new IllegalStateException(
    	        "DB 접속 환경변수가 설정되지 않았습니다."
    	    );
    	}

        try {
        	Class.forName("org.mariadb.jdbc.Driver");
        }catch(ClassNotFoundException e) {
        	throw new SQLException("MariaDB 드라이버를 찾을 수 없습니다.", e);
        }
        return DriverManager.getConnection(url, user, password);
    }
}