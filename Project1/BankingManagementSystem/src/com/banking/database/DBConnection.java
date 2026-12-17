package com.banking.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class DBConnection {
		
		private static final Properties properties = new Properties();
		
		static {
			try (InputStream input = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
				if (input == null) {
					throw new RuntimeException("Could not load db.properties");
				}
				properties.load(input);
			} catch (IOException e) {
				// TODO Auto-generated catch block
				throw new RuntimeException("Could not load database " + e.getMessage());
			}
		}
		
		public static Connection getConnection() {
			String url = properties.getProperty("db.url");
	        String user = properties.getProperty("db.username");
	        String password = properties.getProperty("db.password");

	        try {
				Connection conn = DriverManager.getConnection( url, user, password );
				
				if (conn != null) {
					return conn;
				} else {
					System.out.println( "Incorrect credentials" );
					return null;
				}
			} catch ( SQLException e ) {
				throw new RuntimeException("Database connection failed: " + e.getMessage(), e);
			}
		}
}
