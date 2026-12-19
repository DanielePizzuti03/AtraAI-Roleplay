package org.example.cli;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

/**
 * Un menu numerato della riga di comando: ogni voce ha la sua azione, lo 0 torna indietro.
 */
final class Menu {
    private record Voce(String etichetta, Runnable azione) {
    }

    private final Terminale terminale;
    private final String titolo;
    private final String uscita;
    private final List<Voce> voci = new ArrayList<>();

    Menu(Terminale terminale, String titolo, String uscita) {
        this.terminale = terminale;
        this.titolo = titolo;
        this.uscita = uscita;
    }

    Menu voce(String etichetta, Runnable azione) {
        voci.add(new Voce(etichetta, azione));
        return this;
    }

    /**
     * Mostra il menu una volta ed esegue la voce scelta.
     *
     * @return false se l'utente ha scelto di uscire dal menu
     */
    boolean mostra() {
        terminale.titolo(titolo);
        for (int i = 0; i < voci.size(); i++) {
            terminale.scrivi("  " + (i + 1) + ") " + voci.get(i).etichetta());
        }
        terminale.scrivi("  0) " + uscita);
        int scelta = terminale.chiediNumero("Scelta", voci.size());
        if (scelta == 0) {
            return false;
        }
        voci.get(scelta - 1).azione().run();
        return true;
    }

    /**
     * Ripropone il menu, ricostruito ogni volta con i dati aggiornati, finché l'utente non esce
     * o la condizione non vale più (es. l'account è stato eliminato).
     */
    static void ripeti(Supplier<Menu> menu, BooleanSupplier condizione) {
        boolean continua = condizione.getAsBoolean();
        while (continua) {
            continua = menu.get().mostra() && condizione.getAsBoolean();
        }
    }

    static void ripeti(Supplier<Menu> menu) {
        ripeti(menu, () -> true);
    }
}
