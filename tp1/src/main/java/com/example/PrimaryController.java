package com.example;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.sql.SQLException;

public class PrimaryController {

    @FXML
    private TextField nomField;

    @FXML
    private TextField prenomField;

    @FXML
    private TextField adresseField;

    @FXML
    private TextField ageField;

    @FXML
    private ListView<String> personListView;

    private PersonDAO personDAO = new PersonDAO();
    private ObservableList<Person> personList = FXCollections.observableArrayList();

    // ================= INITIALIZATION =================
    @FXML
    private void initialize() {
        afficher();

        personListView.getSelectionModel().selectedIndexProperty().addListener((obs, oldVal, newVal) -> {
            int index = newVal.intValue();
            if (index >= 0) {
                Person person = personList.get(index);
                nomField.setText(person.getNom());
                prenomField.setText(person.getPrenom());
                adresseField.setText(person.getAdresse());
                ageField.setText(String.valueOf(person.getAge()));
            }
        });
    }
    
    

    // ================= CREATE =================
    @FXML
    private void ajouter() {
        try {

            if (!validateFields()) return;

            Person person = new Person(
                    nomField.getText().trim(),
                    prenomField.getText().trim(),
                    adresseField.getText().trim(),
                    Integer.parseInt(ageField.getText().trim())
            );

            personDAO.addPerson(person);

            afficher();
            clearFields();

            showAlert(Alert.AlertType.INFORMATION, "Succès", "Personne ajoutée avec succès !");

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "L'âge doit être un nombre !");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur SQL", e.getMessage());
        }
    }

    // ================= UPDATE =================
    @FXML
    private void modifier() {
        int index = personListView.getSelectionModel().getSelectedIndex();

        if (index < 0) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Sélectionnez une personne !");
            return;
        }

        try {

            if (!validateFields()) return;

            Person oldPerson = personList.get(index);

            Person updatedPerson = new Person(
                    oldPerson.getId(),
                    nomField.getText().trim(),
                    prenomField.getText().trim(),
                    adresseField.getText().trim(),
                    Integer.parseInt(ageField.getText().trim())
            );

            personDAO.updatePerson(updatedPerson);

            afficher();
            clearFields();

            showAlert(Alert.AlertType.INFORMATION, "Succès", "Personne modifiée avec succès !");

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "L'âge doit être un nombre !");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur SQL", e.getMessage());
        }
    }

    // ================= DELETE =================
    @FXML
    private void supprimer() {
        int index = personListView.getSelectionModel().getSelectedIndex();

        if (index < 0) {
            showAlert(Alert.AlertType.WARNING, "Attention", "Sélectionnez une personne !");
            return;
        }

        try {

            Person person = personList.get(index);
            personDAO.deletePerson(person.getId());

            afficher();
            clearFields();

            showAlert(Alert.AlertType.INFORMATION, "Succès", "Personne supprimée !");

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur SQL", e.getMessage());
        }
    }

    // ================= READ =================
    @FXML
    private void afficher() {
        try {

            personList.setAll(personDAO.getAllPersons());

            ObservableList<String> displayList = FXCollections.observableArrayList();

            for (Person p : personList) {
                displayList.add(p.toString());
            }

            personListView.setItems(displayList);

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger les données.");
        }
    }

    // ================= UTILITIES =================
    private boolean validateFields() {

        if (nomField.getText().trim().isEmpty()
                || prenomField.getText().trim().isEmpty()
                || adresseField.getText().trim().isEmpty()
                || ageField.getText().trim().isEmpty()) {

            showAlert(Alert.AlertType.WARNING, "Attention", "Tous les champs sont obligatoires !");
            return false;
        }

        return true;
    }

    private void clearFields() {
        nomField.clear();
        prenomField.clear();
        adresseField.clear();
        ageField.clear();
        personListView.getSelectionModel().clearSelection();
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}