package com.example;

import javafx.fxml.FXML;
import javafx.scene.control.TextField;
import javafx.scene.control.ListView;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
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

    @FXML
    private void ajouter() {
        try {
            String nom = nomField.getText().trim();
            String prenom = prenomField.getText().trim();
            String adresse = adresseField.getText().trim();
            int age = Integer.parseInt(ageField.getText().trim());
            
            if (nom.isEmpty() || prenom.isEmpty() || adresse.isEmpty()) {
                showAlert("Erreur", "Tous les champs doivent être remplis!");
                return;
            }
            
            Person person = new Person(nom, prenom, adresse, age);
            personDAO.addPerson(person);
            
            afficher();
            clearFields();
            showAlert("Succès", "Personne ajoutée avec succès!");
            
        } catch (NumberFormatException e) {
            showAlert("Erreur", "L'age doit être un nombre valide!");
        } catch (SQLException e) {
            showAlert("Erreur", "Erreur lors de l'ajout : " + e.getMessage());
        }
    }

    @FXML
    private void supprimer() {
        int index = personListView.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            try {
                Person person = personList.get(index);
                personDAO.deletePerson(person.getId());
                afficher();
                clearFields();
                showAlert("Succès", "Personne supprimée avec succès!");
            } catch (SQLException e) {
                showAlert("Erreur", "Erreur lors de la suppression : " + e.getMessage());
            }
        } else {
            showAlert("Erreur", "Veuillez sélectionner une personne à supprimer!");
        }
    }

    @FXML
    private void modifier() {
        int index = personListView.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            try {
                String nom = nomField.getText().trim();
                String prenom = prenomField.getText().trim();
                String adresse = adresseField.getText().trim();
                int age = Integer.parseInt(ageField.getText().trim());
                
                if (nom.isEmpty() || prenom.isEmpty() || adresse.isEmpty()) {
                    showAlert("Erreur", "Tous les champs doivent être remplis!");
                    return;
                }
                
                Person oldPerson = personList.get(index);
                Person newPerson = new Person(oldPerson.getId(), nom, prenom, adresse, age);
                personDAO.updatePerson(newPerson);
                
                afficher();
                clearFields();
                showAlert("Succès", "Personne modifiée avec succès!");
                
            } catch (NumberFormatException e) {
                showAlert("Erreur", "L'age doit être un nombre valide!");
            } catch (SQLException e) {
                showAlert("Erreur", "Erreur lors de la modification : " + e.getMessage());
            }
        } else {
            showAlert("Erreur", "Veuillez sélectionner une personne à modifier!");
        }
    }

    @FXML
    private void updateNomViaProcedure() {
        int index = personListView.getSelectionModel().getSelectedIndex();
        if (index >= 0) {
            try {
                String nouveauNom = nomField.getText().trim();
                
                if (nouveauNom.isEmpty()) {
                    showAlert("Erreur", "Le champ nom doit être rempli!");
                    return;
                }
                
                Person selectedPerson = personList.get(index);
                personDAO.updateNomByProcedure(selectedPerson.getId(), nouveauNom);
                
                afficher();
                clearFields();
                showAlert("Succès", "Nom mis à jour via procédure stockée!");
                
            } catch (SQLException e) {
                showAlert("Erreur", "Erreur lors de la mise à jour : " + e.getMessage());
            }
        } else {
            showAlert("Erreur", "Veuillez sélectionner une personne!");
        }
    }

    @FXML
    private void afficher() {
        try {
            personList.setAll(personDAO.getAllPersons());
            ObservableList<String> items = FXCollections.observableArrayList();
            for (Person person : personList) {
                items.add(person.toString());
            }
            personListView.setItems(items);
        } catch (SQLException e) {
            showAlert("Erreur", "Erreur lors du chargement des données : " + e.getMessage());
        }
    }
    
    private void clearFields() {
        nomField.clear();
        prenomField.clear();
        adresseField.clear();
        ageField.clear();
        personListView.getSelectionModel().clearSelection();
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    
    
    @FXML
    private void initialize() {
        afficher(); // Load data on startup
        personDAO.infobase();
        personListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                int index = personListView.getSelectionModel().getSelectedIndex();
                if (index >= 0) {
                    Person person = personList.get(index);
                    nomField.setText(person.getNom());
                    prenomField.setText(person.getPrenom());
                    adresseField.setText(person.getAdresse());
                    ageField.setText(String.valueOf(person.getAge()));
                }
            }
        });
    }
}
