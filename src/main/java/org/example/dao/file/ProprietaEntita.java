package org.example.dao.file;

import org.example.model.Entita;
import org.example.model.Sesso;

import java.time.LocalDate;
import java.util.Properties;

/**
 * Chiavi e conversione dei campi comuni a Bot e Persona nei file .properties.
 */
final class ProprietaEntita {
    private static final String ID = "id";
    private static final String PROPRIETARIO = "idProprietario";
    private static final String NOME = "nome";
    private static final String ETA = "eta";
    private static final String SESSO = "sesso";
    private static final String DATA_CREAZIONE = "dataCreazione";
    private static final String ASPETTO = "aspettoFisico";
    private static final String CARATTERE = "carattere";
    private static final String FOTO = "foto";
    private static final String INTRODUZIONE = "introduzione";

    private ProprietaEntita() {
    }

    static Properties scrivi(Entita entita) {
        Properties dati = new Properties();
        dati.setProperty(ID, String.valueOf(entita.getId()));
        dati.setProperty(PROPRIETARIO, String.valueOf(entita.getIdProprietario()));
        dati.setProperty(NOME, entita.getNome());
        dati.setProperty(ETA, String.valueOf(entita.getEta()));
        dati.setProperty(SESSO, entita.getSesso().name());
        dati.setProperty(ASPETTO, entita.getAspettoFisico());
        dati.setProperty(CARATTERE, entita.getCarattere());
        dati.setProperty(FOTO, entita.getFoto());
        dati.setProperty(INTRODUZIONE, entita.getIntroduzione());
        dati.setProperty(DATA_CREAZIONE, entita.getDataCreazione().toString());
        return dati;
    }

    static int leggiId(Properties dati) {
        return FileDAO.intero(dati, ID);
    }

    static int leggiProprietario(Properties dati) {
        return FileDAO.intero(dati, PROPRIETARIO);
    }

    static String leggiNome(Properties dati) {
        return FileDAO.valore(dati, NOME);
    }

    static int leggiEta(Properties dati) {
        return FileDAO.intero(dati, ETA);
    }

    static Sesso leggiSesso(Properties dati) {
        return Sesso.valueOf(FileDAO.valore(dati, SESSO));
    }

    static LocalDate leggiDataCreazione(Properties dati) {
        return LocalDate.parse(FileDAO.valore(dati, DATA_CREAZIONE));
    }

    /**
     * Legge i campi descrittivi; quelli obbligatori vanno passati al costruttore.
     */
    static void leggi(Properties dati, Entita entita) {
        entita.setAspettoFisico(dati.getProperty(ASPETTO, ""));
        entita.setCarattere(dati.getProperty(CARATTERE, ""));
        entita.setFoto(dati.getProperty(FOTO, ""));
        entita.setIntroduzione(dati.getProperty(INTRODUZIONE, ""));
    }
}
