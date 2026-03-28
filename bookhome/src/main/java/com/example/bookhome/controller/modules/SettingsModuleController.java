package com.example.bookhome.controller.modules;

import com.example.bookhome.entity.Utilisateur;
import com.example.bookhome.service.UtilisateurService;
import com.example.bookhome.util.PasswordUtil;
import com.example.bookhome.util.SessionManager;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.paint.Color;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.Desktop;
import java.net.URI;
import java.util.prefs.Preferences;

public class SettingsModuleController {

    private static final Logger logger = LoggerFactory.getLogger(SettingsModuleController.class);

    // ===== ONGLET COMPTE =====
    @FXML
    private TextField nomField, prenomField, emailField;
    @FXML
    private PasswordField oldPasswordField, newPasswordField, confirmPasswordField;
    @FXML
    private Label passwordStrengthLabel;

    // ===== ONGLET PRÉFÉRENCES =====
    @FXML
    private ComboBox<String> themeCombo, languageCombo;
    @FXML
    private CheckBox notifyOvertimeCheckBox, notifyBorrowCheckBox, notifyReturnCheckBox;

    // ===== ONGLET À PROPOS =====
    @FXML
    private Hyperlink websiteLink, emailLink;

    private UtilisateurService utilisateurService;
    private Utilisateur utilisateurConnecte;
    private Preferences preferences;

    // Constantes pour les préférences
    private static final String PREF_THEME = "app_theme";
    private static final String PREF_LANGUAGE = "app_language";
    private static final String PREF_NOTIFY_OVERTIME = "notify_overtime";
    private static final String PREF_NOTIFY_BORROW = "notify_borrow";
    private static final String PREF_NOTIFY_RETURN = "notify_return";

    @FXML
    public void initialize() {
        try {
            utilisateurService = new UtilisateurService();
            utilisateurConnecte = SessionManager.getInstance().getUtilisateurConnecte();
            preferences = Preferences.userNodeForPackage(SettingsModuleController.class);

            if (utilisateurConnecte != null) {
                // Charger les informations utilisateur
                chargerInformationsUtilisateur();

                // Charger les préférences
                chargerPreferences();

                // Configurer les listeners
                configurerListeners();

                logger.info("✅ SettingsModuleController initialisé");
            }
        } catch (Exception e) {
            logger.error("❌ Erreur lors de l'initialisation des paramètres", e);
        }
    }

    /**
     * Charge les informations de l'utilisateur connecté
     */
    private void chargerInformationsUtilisateur() {
        try {
            nomField.setText(utilisateurConnecte.getNom());
            prenomField.setText(utilisateurConnecte.getPrenom());
            emailField.setText(utilisateurConnecte.getEmail() != null ? utilisateurConnecte.getEmail() : "");
            logger.info("✅ Informations de l'utilisateur chargées");
        } catch (Exception e) {
            logger.error("❌ Erreur lors du chargement des informations", e);
        }
    }

    /**
     * Charge les préférences sauvegardées
     */
    private void chargerPreferences() {
        try {
            // Charger le thème
            String theme = preferences.get(PREF_THEME, "Clair");
            themeCombo.setValue(theme);

            // Charger la langue
            String language = preferences.get(PREF_LANGUAGE, "Français");
            languageCombo.setValue(language);

            // Charger les notifications
            boolean notifyOvertime = preferences.getBoolean(PREF_NOTIFY_OVERTIME, true);
            boolean notifyBorrow = preferences.getBoolean(PREF_NOTIFY_BORROW, true);
            boolean notifyReturn = preferences.getBoolean(PREF_NOTIFY_RETURN, true);

            notifyOvertimeCheckBox.setSelected(notifyOvertime);
            notifyBorrowCheckBox.setSelected(notifyBorrow);
            notifyReturnCheckBox.setSelected(notifyReturn);

            logger.info("✅ Préférences chargées");
        } catch (Exception e) {
            logger.error("❌ Erreur lors du chargement des préférences", e);
        }
    }

    /**
     * Configure les listeners pour la validation en temps réel
     */
    private void configurerListeners() {
        // Listener pour la force du mot de passe
        newPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
            updatePasswordStrength(newVal);
        });

        // Listener pour la validation des mots de passe correspondants
        confirmPasswordField.textProperty().addListener((obs, oldVal, newVal) -> {
            validationMotsDePasseCorrespondants();
        });

        // Listener pour le thème
        themeCombo.setOnAction(e -> {
            String selectedTheme = themeCombo.getValue();
            preferences.put(PREF_THEME, selectedTheme);
            appliquerTheme(selectedTheme);
            logger.info("✅ Thème changé: " + selectedTheme);
        });

        // Listener pour la langue
        languageCombo.setOnAction(e -> {
            String selectedLanguage = languageCombo.getValue();
            preferences.put(PREF_LANGUAGE, selectedLanguage);
            logger.info("✅ Langue changée: " + selectedLanguage);
        });
    }

    /**
     * Mets à jour l'indicateur de force du mot de passe
     */
    private void updatePasswordStrength(String password) {
        if (password.isEmpty()) {
            passwordStrengthLabel.setText("Force du mot de passe: -");
            passwordStrengthLabel.setStyle("-fx-text-fill: #666666;");
        } else {
            PasswordUtil.PasswordStrength strength = PasswordUtil.validatePasswordStrength(password);
            passwordStrengthLabel.setText("Force du mot de passe: " + strength.getLabel());

            // Changer la couleur selon la force
            switch (strength) {
                case FAIBLE -> passwordStrengthLabel.setStyle("-fx-text-fill: #dc3545;");
                case MOYEN -> passwordStrengthLabel.setStyle("-fx-text-fill: #ffc107;");
                case BON -> passwordStrengthLabel.setStyle("-fx-text-fill: #17a2b8;");
                case TRES_BON -> passwordStrengthLabel.setStyle("-fx-text-fill: #28a745;");
            }
        }
    }

    /**
     * Valide que les mots de passe correspondent
     */
    private void validationMotsDePasseCorrespondants() {
        String nouveau = newPasswordField.getText();
        String confirm = confirmPasswordField.getText();

        if (!nouveau.isEmpty() && !confirm.isEmpty()) {
            if (nouveau.equals(confirm)) {
                confirmPasswordField.setStyle("-fx-border-color: #28a745; -fx-border-width: 2;");
            } else {
                confirmPasswordField.setStyle("-fx-border-color: #dc3545; -fx-border-width: 2;");
            }
        } else {
            confirmPasswordField.setStyle("");
        }
    }

    /**
     * Change le mot de passe de l'utilisateur
     */
    @FXML
    private void changerMotDePasse() {
        try {
            String ancienMdp = oldPasswordField.getText();
            String nouveauMdp = newPasswordField.getText();
            String confirmMdp = confirmPasswordField.getText();

            // ===== VALIDATIONS =====
            if (ancienMdp.isEmpty() || nouveauMdp.isEmpty() || confirmMdp.isEmpty()) {
                afficherAlerte(Alert.AlertType.WARNING, "Erreur", "Veuillez remplir tous les champs");
                return;
            }

            if (!nouveauMdp.equals(confirmMdp)) {
                afficherAlerte(Alert.AlertType.WARNING, "Erreur", "Les mots de passe ne correspondent pas");
                return;
            }

            if (nouveauMdp.length() < 8) {
                afficherAlerte(Alert.AlertType.WARNING, "Erreur", "Le mot de passe doit contenir au moins 8 caractères");
                return;
            }

            if (ancienMdp.equals(nouveauMdp)) {
                afficherAlerte(Alert.AlertType.WARNING, "Erreur", "Le nouveau mot de passe doit être différent de l'ancien");
                return;
            }

            // ===== CHANGER LE MOT DE PASSE =====
            utilisateurService.changerMotDePasse(utilisateurConnecte.getId(), ancienMdp, nouveauMdp);

            // ===== AFFICHER LE SUCCÈS =====
            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "Mot de passe changé avec succès!");

            // ===== EFFACER LES CHAMPS =====
            oldPasswordField.clear();
            newPasswordField.clear();
            confirmPasswordField.clear();
            confirmPasswordField.setStyle("");
            passwordStrengthLabel.setText("Force du mot de passe: -");

            logger.info("✅ Mot de passe changé pour: " + utilisateurConnecte.getLogin());

        } catch (Exception e) {
            logger.error("❌ Erreur lors du changement du mot de passe", e);
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "❌ " + e.getMessage());
        }
    }

    /**
     * Annule la modification du mot de passe
     */
    @FXML
    private void annulerMotDePasse() {
        oldPasswordField.clear();
        newPasswordField.clear();
        confirmPasswordField.clear();
        confirmPasswordField.setStyle("");
        passwordStrengthLabel.setText("Force du mot de passe: -");
        logger.info("✅ Modification du mot de passe annulée");
    }

    /**
     * Enregistre les préférences
     */
    @FXML
    private void enregistrerPreferences() {
        try {
            // Sauvegarder les notifications
            preferences.putBoolean(PREF_NOTIFY_OVERTIME, notifyOvertimeCheckBox.isSelected());
            preferences.putBoolean(PREF_NOTIFY_BORROW, notifyBorrowCheckBox.isSelected());
            preferences.putBoolean(PREF_NOTIFY_RETURN, notifyReturnCheckBox.isSelected());

            // Synchroniser les préférences
            preferences.sync();

            afficherAlerte(Alert.AlertType.INFORMATION, "Succès", "✅ Préférences enregistrées avec succès!");
            logger.info("✅ Préférences enregistrées");

        } catch (Exception e) {
            logger.error("❌ Erreur lors de l'enregistrement des préférences", e);
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "❌ Erreur: " + e.getMessage());
        }
    }

    /**
     * Applique le thème sélectionné
     */
    private void appliquerTheme(String theme) {
        try {
            if ("Sombre".equals(theme)) {
                // TODO: Appliquer le thème sombre
                logger.info("🌙 Thème sombre appliqué");
            } else {
                // TODO: Appliquer le thème clair
                logger.info("☀️ Thème clair appliqué");
            }
        } catch (Exception e) {
            logger.error("❌ Erreur lors de l'application du thème", e);
        }
    }

    /**
     * Ouvre le site web
     */
    @FXML
    private void ouvrirSite() {
        try {
            String url = "https://www.bookhome.local";
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
                logger.info("✅ Site web ouvert: " + url);
            } else {
                logger.warn("⚠️ Desktop non supporté");
                afficherAlerte(Alert.AlertType.INFORMATION, "Info", "Visitez: " + url);
            }
        } catch (Exception e) {
            logger.error("❌ Erreur lors de l'ouverture du site", e);
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir le site web");
        }
    }

    /**
     * Envoie un email de support
     */
    @FXML
    private void envoyerEmail() {
        try {
            String email = "support@bookhome.local";
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().mail(new URI("mailto:" + email));
                logger.info("✅ Email lancé: " + email);
            } else {
                logger.warn("⚠️ Desktop non supporté");
                afficherAlerte(Alert.AlertType.INFORMATION, "Info", "Email: " + email);
            }
        } catch (Exception e) {
            logger.error("❌ Erreur lors de l'envoi d'email", e);
            afficherAlerte(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir le client email");
        }
    }

    /**
     * Affiche une alerte
     */
    private void afficherAlerte(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}