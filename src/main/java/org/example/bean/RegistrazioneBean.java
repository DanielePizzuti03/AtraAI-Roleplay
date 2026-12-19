package org.example.bean;

/**
 * Dati del form di registrazione, così come li ha inseriti l'utente.
 */
public class RegistrazioneBean {
    private String username = "";
    private String email = "";
    private String password = "";
    private String confermaPassword = "";
    private boolean maggiorenne;
    private boolean tosAccettati;

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username == null ? "" : username.strip(); }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email == null ? "" : email.strip(); }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password == null ? "" : password; }

    public String getConfermaPassword() { return confermaPassword; }
    public void setConfermaPassword(String confermaPassword) {
        this.confermaPassword = confermaPassword == null ? "" : confermaPassword;
    }

    public boolean isMaggiorenne() { return maggiorenne; }
    public void setMaggiorenne(boolean maggiorenne) { this.maggiorenne = maggiorenne; }

    public boolean isTosAccettati() { return tosAccettati; }
    public void setTosAccettati(boolean tosAccettati) { this.tosAccettati = tosAccettati; }
}
