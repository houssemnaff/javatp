package com.example;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.sql.RowSetListener;
import javax.sql.RowSetEvent;
import javax.sql.rowset.JdbcRowSet;
import javax.sql.rowset.RowSetProvider;

public class PersonDAO {

    private JdbcRowSet createRowSet() throws SQLException {

        JdbcRowSet rowSet = RowSetProvider.newFactory().createJdbcRowSet();

        rowSet.setUrl("jdbc:mysql://localhost:3306/persons?useSSL=false&serverTimezone=UTC");
        rowSet.setUsername("root");
        rowSet.setPassword("");

        // IMPORTANT pour permettre update/delete
        rowSet.setType(ResultSet.TYPE_SCROLL_INSENSITIVE);
        rowSet.setConcurrency(ResultSet.CONCUR_UPDATABLE);

        rowSet.setCommand("SELECT id, nom, prenom, adresse, age FROM person");

        rowSet.execute();

        rowSet.addRowSetListener(new RowSetListener() {
            @Override
            public void cursorMoved(RowSetEvent event) {
                System.out.println("Curseur déplacé");
            }

            @Override
            public void rowChanged(RowSetEvent event) {
                System.out.println("Ligne modifiée");
            }

            @Override
            public void rowSetChanged(RowSetEvent event) {
                System.out.println("RowSet changé");
            }
        });

        return rowSet;
    }

    // ================= CREATE =================
    public void addPerson(Person person) throws SQLException {

        try (JdbcRowSet rowSet = createRowSet()) {

            rowSet.moveToInsertRow();

            rowSet.updateString("nom", person.getNom());
            rowSet.updateString("prenom", person.getPrenom());
            rowSet.updateString("adresse", person.getAdresse());
            rowSet.updateInt("age", person.getAge());

            rowSet.insertRow();
            rowSet.moveToCurrentRow();
        }
    }

    // ================= READ =================
    public List<Person> getAllPersons() throws SQLException {

        List<Person> list = new ArrayList<>();

        try (JdbcRowSet rowSet = createRowSet()) {

            while (rowSet.next()) {
                list.add(new Person(
                        rowSet.getInt("id"),
                        rowSet.getString("nom"),
                        rowSet.getString("prenom"),
                        rowSet.getString("adresse"),
                        rowSet.getInt("age")
                ));
            }
        }

        return list;
    }

    // ================= UPDATE =================
    public void updatePerson(Person person) throws SQLException {

        try (JdbcRowSet rowSet = createRowSet()) {

            while (rowSet.next()) {
                if (rowSet.getInt("id") == person.getId()) {

                    rowSet.updateString("nom", person.getNom());
                    rowSet.updateString("prenom", person.getPrenom());
                    rowSet.updateString("adresse", person.getAdresse());
                    rowSet.updateInt("age", person.getAge());

                    rowSet.updateRow();
                    break;
                }
            }
        }
    }

    // ================= DELETE =================
    public void deletePerson(int id) throws SQLException {

        try (JdbcRowSet rowSet = createRowSet()) {

            while (rowSet.next()) {
                if (rowSet.getInt("id") == id) {
                    rowSet.deleteRow();
                    break;
                }
            }
        }
    }
}