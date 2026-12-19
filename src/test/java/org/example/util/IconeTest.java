package org.example.util;

import org.example.model.Modello;
import org.junit.jupiter.api.Test;
import org.kordamp.ikonli.IkonResolver;
import org.kordamp.ikonli.IkonResolverProvider;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Test delle icone della GUI: ogni codice usato dai modelli e dalle viste FXML esiste nel pacchetto
 * Material Design 2 di Ikonli (un codice sbagliato si scoprirebbe solo aprendo quella schermata).
 * <p>
 * Responsabile: Daniele Pizzuti
 */
class IconeTest {

    private static final Path RISORSE = Path.of("src", "main", "resources", "org", "example");
    private static final Pattern ICONA_FXML = Pattern.compile("iconLiteral=\"([^\"]+)\"");
    // Il font delle icone serve solo per disegnarle: qui basta trovarle nel catalogo
    private static final IkonResolver CATALOGO = IkonResolverProvider.getInstance(_ -> { });

    @Test
    void ogniModelloHaUnIconaEsistente() {
        for (Modello modello : Modello.values()) {
            assertDoesNotThrow(() -> risolvi(modello.getIcona()), modello.name());
        }
    }

    @Test
    void leIconeDelleVisteEsistono() throws IOException {
        List<String> codici = codiciNelleViste();

        assertFalse(codici.isEmpty(), "le viste devono contenere icone");
        codici.forEach(codice -> assertDoesNotThrow(() -> risolvi(codice), codice));
    }

    private static void risolvi(String codice) {
        CATALOGO.resolve(codice).resolve(codice);
    }

    private static List<String> codiciNelleViste() throws IOException {
        List<String> codici = new ArrayList<>();
        try (Stream<Path> file = Files.list(RISORSE)) {
            for (Path vista : file.filter(percorso -> percorso.toString().endsWith(".fxml")).toList()) {
                Matcher icone = ICONA_FXML.matcher(Files.readString(vista, StandardCharsets.UTF_8));
                while (icone.find()) {
                    codici.add(icone.group(1));
                }
            }
        }
        return codici;
    }
}
