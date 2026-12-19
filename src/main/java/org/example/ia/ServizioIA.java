package org.example.ia;

import org.example.exception.ModelloNonDisponibileException;
import org.example.model.Modello;

/**
 * Chi genera le risposte del bot. L'applicazione usa OllamaService;
 * nei test si può passare un'implementazione finta che risponde subito.
 */
@FunctionalInterface
public interface ServizioIA {

    /**
     * @param modello la pizza scelta nella chat
     * @return il testo della risposta del bot
     */
    String genera(Modello modello, ContestoIA contesto) throws ModelloNonDisponibileException;
}
