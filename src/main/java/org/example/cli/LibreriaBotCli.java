package org.example.cli;

import org.example.applicativo.GestioneBotController;
import org.example.bean.BotBean;
import org.example.exception.DatiNonValidiException;
import org.example.exception.PersistenzaException;
import org.example.model.LimiteTesto;

import java.util.List;

/**
 * Libreria Bot della CLI: un bot nuovo o modificato va all'amministratore per l'approvazione.
 */
final class LibreriaBotCli extends LibreriaCli<BotBean> {
    private final GestioneBotController gestione = new GestioneBotController();

    LibreriaBotCli(Terminale terminale) {
        super(terminale, "Libreria Bot");
    }

    @Override
    protected List<BotBean> elenca() throws PersistenzaException {
        return gestione.elencaBot();
    }

    @Override
    protected BotBean nuova() {
        return new BotBean();
    }

    @Override
    protected String descrivi(BotBean bot) {
        String motivazione = bot.getMotivazione().isEmpty() ? "" : " (" + bot.getMotivazione() + ")";
        return bot.getNome() + " - " + bot.getStato().getEtichetta() + motivazione;
    }

    @Override
    protected void compilaAltriCampi(BotBean bot) {
        bot.setScenario(chiedi(LimiteTesto.SCENARIO, bot.getScenario()));
        bot.setMsgBenvenuto(chiedi(LimiteTesto.BENVENUTO, bot.getMsgBenvenuto()));
        bot.setInfoSec(chiedi(LimiteTesto.ALTRE_INFO, bot.getInfoSec()));
        // Le dichiarazioni vanno accettate a ogni invio, anche in modifica
        boolean tos = terminale.conferma("Dichiaro di rispettare i TOS");
        boolean usoLecito = terminale.conferma("Dichiaro di non usare IA per scopi illegali, come diffusione CSAM");
        bot.setDichiarazioniAccettate(tos && usoLecito);
    }

    @Override
    protected void salva(BotBean bot) throws DatiNonValidiException, PersistenzaException {
        gestione.salvaBot(bot);
        terminale.scrivi("Bot inviato all'amministratore: resterà \"In Attesa\" finché non verrà approvato.");
    }

    @Override
    protected void elimina(int id) throws DatiNonValidiException, PersistenzaException {
        gestione.eliminaBot(id);
    }
}
