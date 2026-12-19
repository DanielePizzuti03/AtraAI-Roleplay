package org.example.bean;

/**
 * Dati inseriti nella schermata di login (GUI o CLI).
 */
public class CredenzialiBean {
    private final String username;
    private final String password;

    public CredenzialiBean(String username, String password) {
        this.username = username == null ? "" : username.strip();
        this.password = password == null ? "" : password;
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
}
