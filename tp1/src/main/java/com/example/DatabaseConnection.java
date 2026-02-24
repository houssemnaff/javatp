package com.example;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/persons?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void initDatabase() {
        String sql = "CREATE TABLE IF NOT EXISTS person (" +
                     "id INT AUTO_INCREMENT PRIMARY KEY," +
                     "nom VARCHAR(100) NOT NULL," +
                     "prenom VARCHAR(100) NOT NULL," +
                     "adresse VARCHAR(255)," +
                     "age INT" +
                     ");";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (SQLException e) {
            System.err.println("Erreur d'initialisation de la base de données: " + e.getMessage());
        }
    }
}
