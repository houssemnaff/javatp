package com.example;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PersonDAO {

    public void addPerson(Person person) throws SQLException {
        String sql = "INSERT INTO person(nom, prenom, adresse, age) VALUES(?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, person.getNom());
            pstmt.setString(2, person.getPrenom());
            pstmt.setString(3, person.getAdresse());
            pstmt.setInt(4, person.getAge());
            pstmt.executeUpdate();
        }
    }

    public List<Person> getAllPersons() throws SQLException {
        List<Person> persons = new ArrayList<>();
        String sql = "SELECT * FROM person";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                persons.add(new Person(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getString("adresse"),
                        rs.getInt("age")
                ));
            }
        }
        return persons;
    }
    public void infobase() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            DatabaseMetaData metaData = conn.getMetaData();
            System.out.println("--- Informations sur la Base de Données ---");
            System.out.println("Nom du Produit: " + metaData.getDatabaseProductName());
            System.out.println("Version du Produit: " + metaData.getDatabaseProductVersion());
            System.out.println("Nom du Driver: " + metaData.getDriverName());
            System.out.println("Version du Driver: " + metaData.getDriverVersion());

            System.out.println("\n--- Liste des Tables ---");
            try (ResultSet rs = metaData.getTables(null, null, "%", new String[]{"TABLE"})) {
                while (rs.next()) {
                    System.out.println("- Table : " + rs.getString("TABLE_NAME"));
                }
            }

            System.out.println("\n--- Contenu de la table 'person' ---");
            List<Person> persons = getAllPersons();
            if (persons.isEmpty()) {
                System.out.println("La table est vide.");
            } else {
                for (Person p : persons) {
                    System.out.println(p);
                }
            }
        } catch (SQLException e) {
            System.err.println("Erreur lors de la récupération des informations : " + e.getMessage());
        }
    }
   

    public void updatePerson(Person person) throws SQLException {
        String sql = "UPDATE person SET nom = ?, prenom = ?, adresse = ?, age = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, person.getNom());
            pstmt.setString(2, person.getPrenom());
            pstmt.setString(3, person.getAdresse());
            pstmt.setInt(4, person.getAge());
            pstmt.setInt(5, person.getId());
            pstmt.executeUpdate();
        }
    }
   
    public void deletePerson(int id) throws SQLException {
        String sql = "DELETE FROM person WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        }
    }

    /**
     * Met à jour le nom d'une personne en utilisant une procédure stockée simulée
     * @param id L'identifiant de la personne
     * @param nouveauNom Le nouveau nom à définir
     * @throws SQLException En cas d'erreur SQL
     */
    public void updateNomByProcedure(int id, String nouveauNom) throws SQLException {
        // Simulation d'un appel à une procédure stockée pour SQLite
        // SQLite ne supporte pas les procédures stockées natives, donc on utilise une requête préparée
        String sql = "UPDATE person SET nom = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, nouveauNom);
            pstmt.setInt(2, id);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected == 0) {
                throw new SQLException("Aucune personne trouvée avec l'ID: " + id);
            }
            
            System.out.println("Procédure exécutée: Nom mis à jour pour l'ID " + id);
        }
    }
}
