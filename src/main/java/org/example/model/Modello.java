package org.example.model;

/**
 * I modelli IA messi a disposizione dal sistema (le "pizze"), eseguiti in locale con Ollama. Sono entrambi
 * Safe For Work: i limiti sui contenuti li mettono le regole che l'app aggiunge al prompt (regole.txt).
 * L'idOllama è il nome con cui il modello è stato creato in Ollama
 * (es. {@code ollama create margherita -f ollama/margherita.Modelfile}).
 * <p>
 * L'icona è il codice di un'icona del pacchetto Material Design 2 della libreria Ikonli (es. "mdi2p-pizza"):
 * la GUI la mostra accanto al nome del modello, la CLI non la usa.
 * <p>
 * La finestra di contesto e la risposta massima (token) sono i PARAMETER num_ctx e num_predict del Modelfile di ogni
 * pizza e vanno cambiate insieme a loro. La finestra è scelta con la misura del 01/11/2026 su RTX 5070 Ti Laptop
 * (12 GB): Margherita resta tutta sulla scheda video anche a 32K, Bufalina è più pesante e si ferma a 16K.
 */
public enum Modello {
    MARGHERITA("Margherita", "mdi2p-pizza", "margherita", new Token(32_768, 600),
            "Buon roleplay con un modello snello e veloce."),
    // Provata il 25/11/2026: ricorda i fatti della scena più di Margherita (18 su 18 contro 14)
    BUFALINA("Bufalina", "mdi2c-cow", "bufalina", new Token(16_384, 600),
            "Roleplay ricco di dettagli, che ricorda bene la scena. Modello grande ma veloce.");

    private final String nome;
    private final String icona;
    private final String idOllama;
    private final Token token;
    private final String descrizione; // Mostrata all'utente per aiutarlo a scegliere

    Modello(String nome, String icona, String idOllama, Token token, String descrizione) {
        this.nome = nome;
        this.icona = icona;
        this.idOllama = idOllama;
        this.token = token;
        this.descrizione = descrizione;
    }

    public String getNome() { return nome; }
    public String getIcona() { return icona; }
    public String getIdOllama() { return idOllama; }
    public int getFinestraToken() { return token.finestra(); }
    public int getRispostaToken() { return token.risposta(); }
    public String getDescrizione() { return descrizione; }

    /**
     * I token della pizza, uguali ai PARAMETER del suo Modelfile: num_ctx (quanta chat il modello può leggere)
     * e num_predict (quanto può essere lunga una risposta).
     */
    private record Token(int finestra, int risposta) { }
}
