package org.example.bean;

import org.example.exception.DatiNonValidiException;
import org.example.model.Sesso;

import java.util.Locale;

/**
 * Campi comuni dei form di Bot e Persona. Il bean fa solo i controlli sintattici
 * (es. l'età è un numero); le regole del dominio le applicano le entità.
 */
public abstract class EntitaBean {
    private int id;                    // 0 = non ancora salvata
    private String nome = "";
    private int eta;
    private Sesso sesso;
    private String introduzione = "";
    private String aspettoFisico = "";
    private String carattere = "";
    private String foto = "";          // Percorso del file .jpg

    public boolean isNuova() {
        return id == 0;
    }

    /**
     * Conversione dal campo di testo della GUI o dalla riga letta dalla CLI.
     */
    public void setEta(String testo) throws DatiNonValidiException {
        if (testo == null || testo.isBlank()) {
            throw new DatiNonValidiException("Inserisci l'età.");
        }
        try {
            this.eta = Integer.parseInt(testo.strip());
        } catch (NumberFormatException _) {
            throw new DatiNonValidiException("L'età deve essere un numero intero.");
        }
    }

    public void setSesso(String sigla) throws DatiNonValidiException {
        if (sigla == null || sigla.isBlank()) {
            this.sesso = null;
            return;
        }
        try {
            this.sesso = Sesso.valueOf(sigla.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException _) {
            throw new DatiNonValidiException("Il sesso deve essere M, F oppure N.");
        }
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = testo(nome); }

    public int getEta() { return eta; }
    public void setEta(int eta) { this.eta = eta; }

    public Sesso getSesso() { return sesso; }
    public void setSesso(Sesso sesso) { this.sesso = sesso; }

    public String getIntroduzione() { return introduzione; }
    public void setIntroduzione(String introduzione) { this.introduzione = testo(introduzione); }

    public String getAspettoFisico() { return aspettoFisico; }
    public void setAspettoFisico(String aspettoFisico) { this.aspettoFisico = testo(aspettoFisico); }

    public String getCarattere() { return carattere; }
    public void setCarattere(String carattere) { this.carattere = testo(carattere); }

    public String getFoto() { return foto; }
    public void setFoto(String foto) { this.foto = testo(foto); }

    protected static String testo(String valore) {
        return valore == null ? "" : valore.strip();
    }
}
