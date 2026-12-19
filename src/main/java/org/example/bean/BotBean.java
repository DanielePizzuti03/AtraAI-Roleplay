package org.example.bean;

import org.example.model.StatoBot;

public class BotBean extends EntitaBean {
    private String scenario = "";
    private String infoSec = "";
    private String msgBenvenuto = "";
    private boolean dichiarazioniAccettate; // TOS + divieto di usi illegali, obbligatorie in creazione

    // Valori in sola lettura, compilati dal controller applicativo
    private StatoBot stato = StatoBot.IN_ATTESA;
    private String motivazione = "";
    private String proprietario = "";

    public String getScenario() { return scenario; }
    public void setScenario(String scenario) { this.scenario = testo(scenario); }

    public String getInfoSec() { return infoSec; }
    public void setInfoSec(String infoSec) { this.infoSec = testo(infoSec); }

    public String getMsgBenvenuto() { return msgBenvenuto; }
    public void setMsgBenvenuto(String msgBenvenuto) { this.msgBenvenuto = testo(msgBenvenuto); }

    public boolean isDichiarazioniAccettate() { return dichiarazioniAccettate; }
    public void setDichiarazioniAccettate(boolean accettate) { this.dichiarazioniAccettate = accettate; }

    public StatoBot getStato() { return stato; }
    public void setStato(StatoBot stato) { this.stato = stato; }

    public String getMotivazione() { return motivazione; }
    public void setMotivazione(String motivazione) { this.motivazione = testo(motivazione); }

    public String getProprietario() { return proprietario; }
    public void setProprietario(String proprietario) { this.proprietario = testo(proprietario); }
}
