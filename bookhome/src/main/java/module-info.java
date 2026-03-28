module com.bookhome {
    // JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;

    // Hibernate & JPA
    requires transitive org.hibernate.orm.core;
    requires jakarta.persistence;
    requires jakarta.transaction;

    // MySQL
    requires java.sql;

    // Logging
    requires org.slf4j;
    requires ch.qos.logback.core;
    requires ch.qos.logback.classic;
    requires jbcrypt;
    requires kernel;
    requires layout;
    requires io;
    requires java.desktop;
    requires java.prefs;


    // ✅ IMPORTANT : Ouvrir le package entity à Hibernate pour la réflexion
    opens com.example.bookhome.entity to org.hibernate.orm.core;
    opens com.example.bookhome.config to org.hibernate.orm.core;
    opens com.example.bookhome to javafx.fxml;
    opens com.example.bookhome.controller to javafx.fxml;
    opens com.example.bookhome.controller.modules to javafx.fxml;

    // Exporter les packages publics
    exports com.example.bookhome;
    exports com.example.bookhome.entity;
    exports com.example.bookhome.service;
}