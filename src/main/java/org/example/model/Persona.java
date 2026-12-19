package org.example.model;

import org.example.exception.DatiNonValidiException;

import java.time.LocalDate;

/**
 * Identità interpretata dall'utente durante il roleplay (es. Virgilio).
 */
public class Persona extends Entita {
    private String gustiPiace = "";
    private String gustiNonPiace = "";

    public Persona(int id, int idProprietario, String nome, int eta, Sesso sesso, LocalDate dataCreazione)
            throws DatiNonValidiException {
        super(id, idProprietario, nome, eta, sesso, dataCreazione);
    }

    @Override
    public void verificaLunghezze() throws DatiNonValidiException {
        super.verificaLunghezze();
        LimiteTesto.GUSTI_PIACE.verifica(gustiPiace);
        LimiteTesto.GUSTI_NON_PIACE.verifica(gustiNonPiace);
    }

    public String getGustiPiace() { return gustiPiace; }
    public void setGustiPiace(String gustiPiace) { this.gustiPiace = testoOVuoto(gustiPiace); }

    public String getGustiNonPiace() { return gustiNonPiace; }
    public void setGustiNonPiace(String gustiNonPiace) { this.gustiNonPiace = testoOVuoto(gustiNonPiace); }
}
