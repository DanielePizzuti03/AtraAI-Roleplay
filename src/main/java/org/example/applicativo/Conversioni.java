package org.example.applicativo;

import org.example.bean.BotBean;
import org.example.bean.EntitaBean;
import org.example.bean.MessaggioBean;
import org.example.bean.ModelloBean;
import org.example.bean.NotificaBean;
import org.example.bean.PersonaBean;
import org.example.bean.RoleplayBean;
import org.example.bean.UtenteBean;
import org.example.model.Bot;
import org.example.model.Entita;
import org.example.model.Messaggio;
import org.example.model.Modello;
import org.example.model.Notifica;
import org.example.model.Persona;
import org.example.model.RolePlay;
import org.example.model.User;

import java.util.List;

/**
 * Passaggio dati tra entità e bean: le interfacce non vedono mai le entità.
 */
final class Conversioni {

    private Conversioni() {
    }

    static UtenteBean daUtente(User utente) {
        return new UtenteBean(utente.getId(), utente.getUsername(), utente.getEmail(),
                utente.isAmministratore(), utente.getDataReg());
    }

    static NotificaBean daNotifica(Notifica notifica) {
        return new NotificaBean(notifica.getTipo(), notifica.getTesto(), notifica.getData(), notifica.isLetta());
    }

    static ModelloBean daModello(Modello modello) {
        return new ModelloBean(modello.name(), modello.getNome(), modello.getIcona(), modello.getDescrizione());
    }

    static MessaggioBean daMessaggio(Messaggio messaggio) {
        return new MessaggioBean(messaggio.getId(), messaggio.getTesto(), messaggio.getData(),
                messaggio.isDelBot());
    }

    static RoleplayBean daRoleplay(RolePlay roleplay) {
        Bot bot = roleplay.getBot();
        List<Messaggio> messaggi = roleplay.getConversazione().getMessaggi();
        return new RoleplayBean(roleplay.getId(), bot.getId(), bot.getNome(), bot.getFoto(), bot.isUtilizzabile(),
                roleplay.getPersona().getNome(), daModello(roleplay.getModello()), messaggi.isEmpty() ? "" : messaggi.getLast().getTesto(), roleplay.getUltimaAttivita());
    }

    static BotBean daBot(Bot bot) {
        BotBean bean = new BotBean();
        copiaSuBean(bot, bean);
        bean.setScenario(bot.getScenario());
        bean.setInfoSec(bot.getInfoSec());
        bean.setMsgBenvenuto(bot.getMsgBenvenuto());
        bean.setStato(bot.getStato());
        bean.setMotivazione(bot.getMotivazione());
        return bean;
    }

    static PersonaBean daPersona(Persona persona) {
        PersonaBean bean = new PersonaBean();
        copiaSuBean(persona, bean);
        bean.setGustiPiace(persona.getGustiPiace());
        bean.setGustiNonPiace(persona.getGustiNonPiace());
        return bean;
    }

    /**
     * Copia sul bot i campi facoltativi del form; nome, età e sesso passano dal costruttore.
     */
    static void applicaSuBot(BotBean bean, Bot bot) {
        applicaSuEntita(bean, bot);
        bot.setScenario(bean.getScenario());
        bot.setInfoSec(bean.getInfoSec());
        bot.setMsgBenvenuto(bean.getMsgBenvenuto());
    }

    static void applicaSuPersona(PersonaBean bean, Persona persona) {
        applicaSuEntita(bean, persona);
        persona.setGustiPiace(bean.getGustiPiace());
        persona.setGustiNonPiace(bean.getGustiNonPiace());
    }

    private static void applicaSuEntita(EntitaBean bean, Entita entita) {
        entita.setIntroduzione(bean.getIntroduzione());
        entita.setAspettoFisico(bean.getAspettoFisico());
        entita.setCarattere(bean.getCarattere());
        entita.setFoto(bean.getFoto());
    }

    private static void copiaSuBean(Entita entita, EntitaBean bean) {
        bean.setId(entita.getId());
        bean.setNome(entita.getNome());
        bean.setEta(entita.getEta());
        bean.setSesso(entita.getSesso());
        bean.setIntroduzione(entita.getIntroduzione());
        bean.setAspettoFisico(entita.getAspettoFisico());
        bean.setCarattere(entita.getCarattere());
        bean.setFoto(entita.getFoto());
    }
}
