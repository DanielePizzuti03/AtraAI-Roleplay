package org.example.model;

import org.example.exception.DatiNonValidiException;

import java.time.LocalDate;

/**
 * Personaggio interpretato dall'IA. È privato del suo proprietario e
 * può essere usato in un roleplay solo dopo l'approvazione dell'amministratore.
 */
public class Bot extends Entita {
    private String scenario = "";
    private String infoSec = "";          // Campo "Altre Info"
    private String msgBenvenuto = "";     // Prima frase del bot aprendo la chat
    private StatoBot stato = StatoBot.IN_ATTESA;
    private String motivazione = "";      // Motivazione dell'ultima decisione dell'amministratore

    public Bot(int id, int idProprietario, String nome, int eta, Sesso sesso, LocalDate dataCreazione)
            throws DatiNonValidiException {
        super(id, idProprietario, nome, eta, sesso, dataCreazione);
    }

    @Override
    public void verificaLunghezze() throws DatiNonValidiException {
        super.verificaLunghezze();
        LimiteTesto.SCENARIO.verifica(scenario);
        LimiteTesto.ALTRE_INFO.verifica(infoSec);
        LimiteTesto.BENVENUTO.verifica(msgBenvenuto);
    }

    // ==================== MODERAZIONE (diagramma di stato) ====================

    public void approva(String motivazione) {
        verificaInAttesa();
        this.stato = StatoBot.APPROVATO;
        this.motivazione = testoOVuoto(motivazione);
    }

    public void rifiuta(String motivazione) throws DatiNonValidiException {
        verificaInAttesa();
        if (motivazione == null || motivazione.isBlank()) {
            throw new DatiNonValidiException("Per rifiutare un bot è obbligatorio indicare una motivazione.");
        }
        this.stato = StatoBot.RIFIUTATO;
        this.motivazione = motivazione.strip();
    }

    /**
     * Usato dai DAO per ricaricare lo stato di moderazione salvato.
     */
    public void ripristinaModerazione(StatoBot stato, String motivazione) {
        this.stato = stato;
        this.motivazione = testoOVuoto(motivazione);
    }

    public boolean isUtilizzabile() {
        return stato == StatoBot.APPROVATO;
    }

    private void verificaInAttesa() {
        if (stato != StatoBot.IN_ATTESA) {
            throw new IllegalStateException("Il bot '" + getNome() + "' non è in attesa di moderazione.");
        }
    }

    // ==================== GETTER E SETTER ====================

    public StatoBot getStato() { return stato; }
    public String getMotivazione() { return motivazione; }

    public String getScenario() { return scenario; }
    public void setScenario(String scenario) { this.scenario = testoOVuoto(scenario); }

    public String getInfoSec() { return infoSec; }
    public void setInfoSec(String infoSec) { this.infoSec = testoOVuoto(infoSec); }

    public String getMsgBenvenuto() { return msgBenvenuto; }
    public void setMsgBenvenuto(String msgBenvenuto) { this.msgBenvenuto = testoOVuoto(msgBenvenuto); }
}
