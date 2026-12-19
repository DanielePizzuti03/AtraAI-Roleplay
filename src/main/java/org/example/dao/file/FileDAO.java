package org.example.dao.file;

import org.example.dao.CrudDAO;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;

import java.nio.file.Path;
import java.time.DateTimeException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/**
 * Base dei DAO su file system: ogni sottoclasse sa solo come convertire
 * la propria entità in Properties e viceversa.
 */
abstract class FileDAO<T> implements CrudDAO<T> {
    private final ArchivioFile archivio;
    private final ToIntFunction<T> estraiId;
    private final String descrizione;

    protected FileDAO(Path cartella, String descrizione, ToIntFunction<T> estraiId) {
        this.archivio = new ArchivioFile(cartella);
        this.descrizione = descrizione;
        this.estraiId = estraiId;
    }

    protected abstract Properties converti(T elemento);

    /**
     * Può lanciare PersistenzaException se servono altri dati salvati (es. il bot di una chat).
     */
    protected abstract T ricostruisci(Properties dati) throws DatiNonValidiException, PersistenzaException;

    @Override
    public int nuovoId() throws PersistenzaException {
        return archivio.nuovoId();
    }

    @Override
    public void salva(T elemento) throws PersistenzaException {
        archivio.scrivi(estraiId.applyAsInt(elemento), converti(elemento));
    }

    @Override
    public Optional<T> trova(int id) throws PersistenzaException {
        Optional<Properties> dati = archivio.leggi(id);
        return dati.isPresent() ? Optional.of(ricostruisciControllato(dati.get())) : Optional.empty();
    }

    @Override
    public void elimina(int id) throws PersistenzaException {
        archivio.elimina(id);
    }

    protected List<T> filtra(Predicate<T> condizione) throws PersistenzaException {
        List<T> risultati = new ArrayList<>();
        for (Properties dati : archivio.leggiTutti()) {
            T elemento = ricostruisciControllato(dati);
            if (condizione.test(elemento)) {
                risultati.add(elemento);
            }
        }
        return risultati;
    }

    /**
     * Come filtra, ma confronta un campo del file prima di ricostruire l'oggetto:
     * si ricostruiscono solo gli elementi che servono (es. le chat di un solo utente).
     */
    protected List<T> filtraPerCampo(String chiave, String valore) throws PersistenzaException {
        List<T> risultati = new ArrayList<>();
        for (Properties dati : archivio.leggiTutti()) {
            if (valore.equals(dati.getProperty(chiave))) {
                risultati.add(ricostruisciControllato(dati));
            }
        }
        return risultati;
    }

    /**
     * Un file modificato a mano o troncato diventa una PersistenzaException leggibile.
     */
    private T ricostruisciControllato(Properties dati) throws PersistenzaException {
        try {
            return ricostruisci(dati);
        } catch (DatiNonValidiException | IllegalArgumentException | DateTimeException e) {
            throw new PersistenzaException("File corrotto (" + descrizione + ", id " + dati.getProperty("id") + ").", e);
        }
    }

    // ==================== LETTURA CAMPI ====================

    static String valore(Properties dati, String chiave) {
        String valore = dati.getProperty(chiave);
        if (valore == null) {
            throw new IllegalArgumentException("Campo mancante: " + chiave);
        }
        return valore;
    }

    static int intero(Properties dati, String chiave) {
        return Integer.parseInt(valore(dati, chiave));
    }
}
