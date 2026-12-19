package org.example.config;

public enum TipoPersistenza {
    MEMORIA, // Versione demo: tutto in RAM, chiudendo l'app i dati si perdono
    JDBC,    // Versione full: database SQLite
    FILE     // Versione full: un file .properties per ogni elemento salvato
}
