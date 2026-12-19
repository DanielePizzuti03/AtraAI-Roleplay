module AtraAi {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.logging;
    requires java.sql;
    requires java.net.http;
    requires com.google.gson;
    // Icone della GUI (Ikonli, pacchetto Material Design 2)
    requires org.kordamp.ikonli.javafx;
    requires org.kordamp.ikonli.materialdesign2;

    // Permette a JavaFX di accedere al tuo package per leggere l'interfaccia
    opens org.example to javafx.fxml;
    exports org.example;
    exports org.example.controller;
    opens org.example.controller to javafx.fxml;
}