package com.example.bookhome.controller.modules;

import com.example.bookhome.entity.Livre;
import com.example.bookhome.entity.Categorie;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class  AddBookDialogController {

    private static final Logger logger = LoggerFactory.getLogger(AddBookDialogController.class);

    @FXML
    private TextField isbnField, titreField, auteurField, anneeField;
    @FXML
    private ComboBox<Categorie> categorieComboBox;
    @FXML
    private Spinner<Integer> exemplairesSpinner, disponibleSpinner;
    @FXML
    private TextArea descriptionArea;
    @FXML
    private Label errorLabel;

    private Livre livreActuel = null;

    @FXML
    public void initialize() {
        // Initialiser les spinners
        SpinnerValueFactory<Integer> exemplairesFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 999, 1);
        exemplairesSpinner.setValueFactory(exemplairesFactory);

        SpinnerValueFactory<Integer> disponibleFactory = new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 999, 1);
        disponibleSpinner.setValueFactory(disponibleFactory);

        logger.info("✅ AddBookDialogController initialisé");
    }

    public void setCategories(List<Categorie> categories) {
        categorieComboBox.getItems().addAll(categories);
        if (!categories.isEmpty()) {
            categorieComboBox.getSelectionModel().selectFirst();
        }
    }

    public void setLivre(Livre livre) {
        this.livreActuel = livre;

        isbnField.setText(livre.getIsbn());
        isbnField.setEditable(false);
        isbnField.setStyle(isbnField.getStyle() + "; -fx-text-fill: #999999;");

        titreField.setText(livre.getTitre());
        auteurField.setText(livre.getAuteur());
        anneeField.setText(livre.getAnneePublication() != null ? livre.getAnneePublication().toString() : "");

        if (livre.getCategorie() != null) {
            categorieComboBox.getSelectionModel().select(livre.getCategorie());
        }

        exemplairesSpinner.getValueFactory().setValue(livre.getNombreExemplaires());
        disponibleSpinner.getValueFactory().setValue(livre.getDisponible());
        descriptionArea.setText(livre.getDescription() != null ? livre.getDescription() : "");
    }

    public boolean validateForm() {
        errorLabel.setText("");

        if (titreField.getText().trim().isEmpty()) {
            afficherErreur("Le titre est obligatoire");
            return false;
        }

        if (auteurField.getText().trim().isEmpty()) {
            afficherErreur("L'auteur est obligatoire");
            return false;
        }

        if (isbnField.getText().trim().isEmpty()) {
            afficherErreur("L'ISBN est obligatoire");
            return false;
        }

        String isbn = isbnField.getText().trim();
        if (!isbn.matches("[0-9\\-]{10,20}")) {
            afficherErreur("L'ISBN n'est pas valide (format: 978-2-07-074456-2)");
            return false;
        }

        if (anneeField.getText().trim().isEmpty()) {
            afficherErreur("L'année de publication est obligatoire");
            return false;
        }

        try {
            Integer.parseInt(anneeField.getText().trim());
        } catch (NumberFormatException e) {
            afficherErreur("L'année doit être un nombre valide");
            return false;
        }

        if (categorieComboBox.getValue() == null) {
            afficherErreur("Veuillez sélectionner une catégorie");
            return false;
        }

        if (exemplairesSpinner.getValue() < 1) {
            afficherErreur("Le nombre d'exemplaires doit être au moins 1");
            return false;
        }

        if (disponibleSpinner.getValue() > exemplairesSpinner.getValue()) {
            afficherErreur("Le nombre d'exemplaires disponibles ne peut pas dépasser le total");
            return false;
        }

        return true;
    }

    private void afficherErreur(String message) {
        errorLabel.setText("⚠️ " + message);
        logger.warn("❌ Erreur de validation: " + message);
    }

    // Getters
    public String getIsbn() {
        return isbnField.getText().trim();
    }

    public String getTitre() {
        return titreField.getText().trim();
    }

    public String getAuteur() {
        return auteurField.getText().trim();
    }

    public Integer getAnnee() {
        return Integer.parseInt(anneeField.getText().trim());
    }

    public Categorie getCategorie() {
        return categorieComboBox.getValue();
    }

    public Integer getNombreExemplaires() {
        return exemplairesSpinner.getValue();
    }

    public Integer getDisponible() {
        return disponibleSpinner.getValue();
    }

    public String getDescription() {
        return descriptionArea.getText().trim();
    }

    public Livre getLivreActuel() {
        return livreActuel;
    }
}