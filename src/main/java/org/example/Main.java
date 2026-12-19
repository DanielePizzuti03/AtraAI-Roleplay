package org.example;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.applicativo.DatiIniziali;
import org.example.config.Configurazione;
import org.example.controller.Avvisi;
import org.example.controller.Navigazione;
import org.example.exception.PersistenzaException;
import org.example.ia.RegolePrompt;

import java.io.IOException;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Avvio: senza argomenti parte la versione demo (tutto in memoria);
 * con --full i dati vanno su SQLite, con --full --file su file system.
 * Con --ollama=indirizzo si usa un Ollama su un altro computer.
 */
public class Main extends Application {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    @Override
    public void start(Stage primaryStage) throws IOException {
        try {
            Configurazione.inizializza(getParameters().getRaw());
        } catch (IllegalArgumentException e) {
            Avvisi.errore(e.getMessage()
                    + "\nScrivilo come 192.168.1.20, 100.64.0.5:11434 o https://indirizzo-del-tunnel.");
            Platform.exit();
            return;
        }
        try {
            // Senza regole il modello non deve mai rispondere: regole.txt si controlla subito, non alla prima chat
            RegolePrompt.dellApp();
        } catch (IllegalStateException e) {
            LOGGER.log(Level.SEVERE, "Regole del prompt non valide", e);
            Avvisi.errore(e.getMessage());
            Platform.exit();
            return;
        }
        try {
            DatiIniziali.creaAccountIniziali(Configurazione.getDAOFactory());
        } catch (PersistenzaException e) {
            LOGGER.log(Level.SEVERE, "Avvio non riuscito", e);
            Avvisi.errore("Impossibile preparare i dati dell'applicazione:\n" + e.getMessage());
            Platform.exit();
            return;
        }

        // Il Login, a finestra ingrandita; le altre schermate useranno la stessa scena
        FXMLLoader fxmlLoader = new FXMLLoader(Navigazione.vista("Login.fxml"));
        Scene scene = Navigazione.scenaPrincipale(fxmlLoader.load());

        primaryStage.setTitle(Navigazione.titolo("Login"));
        primaryStage.setScene(scene);
        primaryStage.setMaximized(true);
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
