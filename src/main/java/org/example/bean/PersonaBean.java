package org.example.bean;

public class PersonaBean extends EntitaBean {
    private String gustiPiace = "";
    private String gustiNonPiace = "";

    public String getGustiPiace() { return gustiPiace; }
    public void setGustiPiace(String gustiPiace) { this.gustiPiace = testo(gustiPiace); }

    public String getGustiNonPiace() { return gustiNonPiace; }
    public void setGustiNonPiace(String gustiNonPiace) { this.gustiNonPiace = testo(gustiNonPiace); }
}
