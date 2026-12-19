package org.example.cli;

import org.example.applicativo.ModerazioneBotController;
import org.example.bean.BotBean;

/**
 * Pannello dell'amministratore nella CLI: la scheda di ogni bot in attesa, da approvare o rifiutare.
 */
final class ModerazioneCli {
    private final Terminale terminale;
    private final ModerazioneBotController moderazione = new ModerazioneBotController();

    ModerazioneCli(Terminale terminale) {
        this.terminale = terminale;
    }

    void apri() {
        Menu.ripeti(() -> {
            Menu menu = new Menu(terminale, "Moderazione Bot", "Indietro");
            terminale.calcola(moderazione::botInAttesa).ifPresent(bots -> {
                if (bots.isEmpty()) {
                    terminale.scrivi("Nessun bot in attesa di revisione.");
                }
                bots.forEach(bot -> menu.voce(bot.getNome() + " di " + bot.getProprietario(), () -> esamina(bot)));
            });
            return menu;
        });
    }

    private void esamina(BotBean bot) {
        terminale.titolo(bot.getNome() + " (" + bot.getEta() + " anni, " + bot.getSesso() + ")");
        terminale.campo("Creato da", bot.getProprietario());
        terminale.campo("Introduzione", bot.getIntroduzione());
        terminale.campo("Aspetto fisico", bot.getAspettoFisico());
        terminale.campo("Carattere", bot.getCarattere());
        terminale.campo("Scenario", bot.getScenario());
        terminale.campo("Messaggio di benvenuto", bot.getMsgBenvenuto());
        terminale.campo("Altre info", bot.getInfoSec());
        new Menu(terminale, "Decisione", "Indietro")
                .voce("Approva", () -> terminale.esegui(() -> moderazione.approva(bot.getId(),
                        terminale.chiedi("Motivazione (facoltativa)"))))
                .voce("Rifiuta", () -> terminale.esegui(() -> moderazione.rifiuta(bot.getId(),
                        terminale.chiedi("Motivazione (obbligatoria)"))))
                .mostra();
    }
}
