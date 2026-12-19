package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.TextArea;
import org.example.applicativo.GestionePersonaController;
import org.example.bean.PersonaBean;
import org.example.exception.DatiNonValidiException;
import org.example.model.LimiteTesto;

/**
 * Form di creazione e modifica di una Persona.
 */
public class CreazionePersonaController extends CreazioneEntitaController<PersonaBean> {

    private static final double LATO_ANTEPRIMA = 60;

    @FXML private TextArea piaceField;
    @FXML private TextArea nonPiaceField;

    private final GestionePersonaController gestione = new GestionePersonaController();

    public CreazionePersonaController() {
        super("Scegli la foto della persona", LATO_ANTEPRIMA);
    }

    @Override
    public void initialize() {
        super.initialize();
        ElementiGrafici.limitaConContatore(piaceField, LimiteTesto.GUSTI_PIACE.getMassimo());
        ElementiGrafici.limitaConContatore(nonPiaceField, LimiteTesto.GUSTI_NON_PIACE.getMassimo());
    }

    @Override
    public void preparaModifica(PersonaBean persona) {
        super.preparaModifica(persona);
        piaceField.setText(persona.getGustiPiace());
        nonPiaceField.setText(persona.getGustiNonPiace());
    }

    @FXML
    protected void annulla() {
        tornaA("LibreriaPersona.fxml", "Le Tue Identità");
    }

    @FXML
    protected void salvaPersona() {
        if (Avvisi.esegui(() -> gestione.salvaPersona(leggiForm()))) {
            annulla();
        }
    }

    private PersonaBean leggiForm() throws DatiNonValidiException {
        PersonaBean persona = new PersonaBean();
        leggiCampi(persona);
        persona.setGustiPiace(piaceField.getText());
        persona.setGustiNonPiace(nonPiaceField.getText());
        return persona;
    }
}
