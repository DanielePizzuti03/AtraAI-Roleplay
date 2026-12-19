package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import org.example.bean.EntitaBean;
import org.example.exception.DatiNonValidiException;
import org.example.model.LimiteTesto;
import org.example.model.Sesso;
import org.kordamp.ikonli.materialdesign2.MaterialDesignC;

import java.io.File;

/**
 * Parte comune dei form di creazione e modifica di un bot e di una Persona: i campi che hanno entrambi e la foto.
 * Ogni sottoclasse aggiunge i suoi campi e il salvataggio.
 */
public abstract class CreazioneEntitaController<B extends EntitaBean> {

    // Pulsanti
    @FXML private Button backButton;
    @FXML private Button fotoButton;
    @FXML private ImageView fotoAnteprima;

    // Campi di testo brevi
    @FXML private TextField nomeField;
    @FXML private TextField etaField;
    @FXML private TextField introField;

    // Gestione del sesso (la mutua esclusione la fa il ToggleGroup del file FXML)
    @FXML private ToggleButton btnMaschio;
    @FXML private ToggleButton btnFemmina;
    @FXML private ToggleButton btnNonBinario;

    // Aree di testo lunghe
    @FXML private TextArea aspettoField;
    @FXML private TextArea carattereField;

    private final String titoloFoto;
    private final double latoAnteprima;   // il riquadro tratteggiato del file FXML
    private int idInModifica = 0;         // 0 = nuova scheda
    private String percorsoFoto = "";

    protected CreazioneEntitaController(String titoloFoto, double latoAnteprima) {
        this.titoloFoto = titoloFoto;
        this.latoAnteprima = latoAnteprima;
    }

    /**
     * Limiti di caratteri di LimiteTesto: oltre non si scrive, e sotto i testi lunghi c'è il contatore.
     * Il controllo vero lo rifà il modello al salvataggio.
     */
    @FXML
    public void initialize() {
        ElementiGrafici.limitaCaratteri(nomeField, LimiteTesto.NOME.getMassimo());
        ElementiGrafici.limitaConContatore(introField, LimiteTesto.INTRODUZIONE.getMassimo());
        ElementiGrafici.limitaConContatore(aspettoField, LimiteTesto.ASPETTO_FISICO.getMassimo());
        ElementiGrafici.limitaConContatore(carattereField, LimiteTesto.CARATTERE.getMassimo());
    }

    /**
     * Chiamato dalla libreria con "Modifica": riempie il form con i dati salvati.
     */
    public void preparaModifica(B bean) {
        idInModifica = bean.getId();
        nomeField.setText(bean.getNome());
        etaField.setText(String.valueOf(bean.getEta()));
        introField.setText(bean.getIntroduzione());
        aspettoField.setText(bean.getAspettoFisico());
        carattereField.setText(bean.getCarattere());
        btnMaschio.setSelected(bean.getSesso() == Sesso.M);
        btnFemmina.setSelected(bean.getSesso() == Sesso.F);
        btnNonBinario.setSelected(bean.getSesso() == Sesso.N);
        impostaFoto(bean.getFoto());
    }

    @FXML
    protected void caricaFoto() {
        FileChooser scelta = new FileChooser();
        scelta.setTitle(titoloFoto);
        scelta.getExtensionFilters().add(new FileChooser.ExtensionFilter("Immagini JPG o PNG", "*.jpg", "*.jpeg", "*.png"));
        File file = scelta.showOpenDialog(fotoButton.getScene().getWindow());
        if (file != null) {
            impostaFoto(file.getAbsolutePath());
        }
    }

    protected void leggiCampi(B bean) throws DatiNonValidiException {
        bean.setId(idInModifica);
        bean.setNome(nomeField.getText());
        bean.setEta(etaField.getText());
        bean.setSesso(sessoSelezionato());
        bean.setIntroduzione(introField.getText());
        bean.setAspettoFisico(aspettoField.getText());
        bean.setCarattere(carattereField.getText());
        bean.setFoto(percorsoFoto);
    }

    // Torna alla libreria scartando i dati inseriti (estensione 5a del caso d'uso)
    protected void tornaA(String vista, String titolo) {
        Navigazione.vaiA(backButton, vista, titolo);
    }

    private Sesso sessoSelezionato() {
        if (btnMaschio.isSelected()) {
            return Sesso.M;
        }
        if (btnFemmina.isSelected()) {
            return Sesso.F;
        }
        return btnNonBinario.isSelected() ? Sesso.N : null;
    }

    private void impostaFoto(String percorso) {
        percorsoFoto = percorso;
        if (!percorso.isEmpty()) {
            Icona.su(fotoButton, MaterialDesignC.CHECK).setText(new File(percorso).getName());
        }
        // Se la foto non si legge l'anteprima resta nascosta e si vede il riquadro vuoto
        ElementiGrafici.mostraFoto(fotoAnteprima, percorso, latoAnteprima, latoAnteprima);
    }
}
