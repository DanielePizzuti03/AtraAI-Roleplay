package org.example.cli;

import org.example.bean.EntitaBean;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.LimiteTesto;

import java.util.List;

/**
 * Elenco, modulo e azioni di una libreria (Template Method): bot e identità si gestiscono allo stesso modo,
 * e le sottoclassi dicono solo quali controller applicativi chiamare e quali campi hanno in più.
 */
abstract class LibreriaCli<T extends EntitaBean> {
    protected final Terminale terminale;
    private final String titolo;

    protected LibreriaCli(Terminale terminale, String titolo) {
        this.terminale = terminale;
        this.titolo = titolo;
    }

    // ==================== PARTE SPECIFICA ====================

    protected abstract List<T> elenca() throws PersistenzaException;

    protected abstract T nuova();

    protected abstract String descrivi(T scheda);

    /**
     * I campi che ha solo questo tipo di scheda.
     */
    protected abstract void compilaAltriCampi(T scheda);

    protected abstract void salva(T scheda) throws DatiNonValidiException, PersistenzaException;

    protected abstract void elimina(int id) throws DatiNonValidiException, PersistenzaException;

    // ==================== PARTE COMUNE ====================

    void apri() {
        Menu.ripeti(this::elenco);
    }

    private Menu elenco() {
        Menu menu = new Menu(terminale, titolo, "Indietro").voce("+ Crea", () -> modulo(nuova()));
        terminale.calcola(this::elenca).ifPresent(schede -> schede.forEach(
                scheda -> menu.voce(descrivi(scheda), () -> azioni(scheda).mostra())));
        return menu;
    }

    private Menu azioni(T scheda) {
        int id = scheda.getId();
        return new Menu(terminale, scheda.getNome(), "Indietro")
                .voce("Modifica", () -> modulo(scheda))
                .voce("Elimina", () -> {
                    if (terminale.conferma("Vuoi davvero eliminare '" + scheda.getNome() + "'?")) {
                        terminale.esegui(() -> elimina(id));
                    }
                });
    }

    /**
     * Se i dati non sono validi la scheda non si perde: si può correggere ripartendo dai valori già scritti.
     */
    private void modulo(T scheda) {
        terminale.scrivi("Invio lascia il valore tra parentesi, " + Terminale.SVUOTA + " lo cancella.");
        boolean riprova = true;
        while (riprova) {
            compila(scheda);
            riprova = terminale.conferma("Salvare la scheda?") && !terminale.esegui(() -> salva(scheda))
                    && terminale.conferma("Vuoi correggere i dati?");
        }
    }

    private void compila(T scheda) {
        scheda.setNome(chiedi(LimiteTesto.NOME, scheda.getNome()));
        String eta = scheda.getEta() == 0 ? "" : String.valueOf(scheda.getEta());
        chiediFinoAValido(() -> scheda.setEta(terminale.chiedi("Età (almeno 18)", eta)));
        String sesso = scheda.getSesso() == null ? "" : scheda.getSesso().name();
        chiediFinoAValido(() -> scheda.setSesso(terminale.chiedi("Sesso (M, F o N)", sesso)));
        scheda.setIntroduzione(chiedi(LimiteTesto.INTRODUZIONE, scheda.getIntroduzione()));
        scheda.setAspettoFisico(chiedi(LimiteTesto.ASPETTO_FISICO, scheda.getAspettoFisico()));
        scheda.setCarattere(chiedi(LimiteTesto.CARATTERE, scheda.getCarattere()));
        compilaAltriCampi(scheda);
        scheda.setFoto(terminale.chiedi("Foto (percorso di un file .jpg o .png)", scheda.getFoto()));
    }

    protected String chiedi(LimiteTesto campo, String attuale) {
        return terminale.chiedi(campo.getCampo() + " (max " + campo.getMassimo() + " caratteri)", attuale);
    }

    private void chiediFinoAValido(Terminale.Azione domanda) {
        boolean valido = false;
        while (!valido) {
            valido = terminale.esegui(domanda);
        }
    }
}
