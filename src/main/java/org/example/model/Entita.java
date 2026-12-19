package org.example.model;

import org.example.exception.DatiNonValidiException;

import java.time.LocalDate;

/**
 * Parte comune di Bot e Persona: la "scheda" di un personaggio.
 * Il costruttore riceve solo i dati obbligatori; i campi descrittivi
 * si impostano con i setter, così non serve un costruttore con 10+ parametri.
 */
public abstract class Entita {
    private static final int ETA_MINIMA = 18;

    private final int id;
    private final int idProprietario;   // ID dell'User che l'ha creata (bot e persona sono privati)
    private String nome;
    private int eta;
    private Sesso sesso;
    private String aspettoFisico = "";
    private String carattere = "";
    private String foto = "";             // Percorso del file .jpg o .png
    private String introduzione = "";     // Breve descrizione per la libreria (non letta dall'IA)
    private final LocalDate dataCreazione;

    protected Entita(int id, int idProprietario, String nome, int eta, Sesso sesso, LocalDate dataCreazione)
            throws DatiNonValidiException {
        this.id = id;
        this.idProprietario = idProprietario;
        this.nome = validaNome(nome);
        this.eta = validaEta(eta);
        this.sesso = validaSesso(sesso);
        this.dataCreazione = dataCreazione;
    }

    // ==================== VALIDAZIONE ====================

    private static String validaNome(String nome) throws DatiNonValidiException {
        if (nome == null || nome.isBlank()) {
            throw new DatiNonValidiException("Il nome è obbligatorio.");
        }
        return nome.strip();
    }

    private static int validaEta(int eta) throws DatiNonValidiException {
        if (eta < ETA_MINIMA) {
            throw new DatiNonValidiException("L'età deve essere di almeno " + ETA_MINIMA + " anni.");
        }
        return eta;
    }

    private static Sesso validaSesso(Sesso sesso) throws DatiNonValidiException {
        if (sesso == null) {
            throw new DatiNonValidiException("Seleziona il sesso.");
        }
        return sesso;
    }

    /**
     * Controlla che i testi non superino i limiti di {@link LimiteTesto}. Lo chiamano i casi d'uso prima di salvare,
     * non i setter: così i DAO ricaricano sempre i dati già salvati, anche se scritti prima dei limiti.
     */
    public void verificaLunghezze() throws DatiNonValidiException {
        LimiteTesto.NOME.verifica(nome);
        LimiteTesto.INTRODUZIONE.verifica(introduzione);
        LimiteTesto.ASPETTO_FISICO.verifica(aspettoFisico);
        LimiteTesto.CARATTERE.verifica(carattere);
    }

    /**
     * Normalizza i campi di testo facoltativi: null diventa stringa vuota.
     */
    protected static String testoOVuoto(String testo) {
        return testo == null ? "" : testo.strip();
    }

    // ==================== GETTER E SETTER ====================

    public int getId() { return id; }
    public int getIdProprietario() { return idProprietario; }
    public LocalDate getDataCreazione() { return dataCreazione; }

    public String getNome() { return nome; }
    public void setNome(String nome) throws DatiNonValidiException { this.nome = validaNome(nome); }

    public int getEta() { return eta; }
    public void setEta(int eta) throws DatiNonValidiException { this.eta = validaEta(eta); }

    public Sesso getSesso() { return sesso; }
    public void setSesso(Sesso sesso) throws DatiNonValidiException { this.sesso = validaSesso(sesso); }

    public String getAspettoFisico() { return aspettoFisico; }
    public void setAspettoFisico(String aspettoFisico) { this.aspettoFisico = testoOVuoto(aspettoFisico); }

    public String getCarattere() { return carattere; }
    public void setCarattere(String carattere) { this.carattere = testoOVuoto(carattere); }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = testoOVuoto(foto); }

    public String getIntroduzione() { return introduzione; }
    public void setIntroduzione(String introduzione) { this.introduzione = testoOVuoto(introduzione); }
}
