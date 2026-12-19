package org.example.applicativo;

import org.example.bean.MessaggioBean;
import org.example.bean.ModelloBean;
import org.example.bean.RoleplayBean;
import org.example.config.Configurazione;
import org.example.dao.BotDAO;
import org.example.dao.DAOFactory;
import org.example.dao.PersonaDAO;
import org.example.dao.RolePlayDAO;
import org.example.exception.DatiNonValidiException;
import org.example.exception.ModelloNonDisponibileException;
import org.example.exception.PersistenzaException;
import org.example.ia.ContestoIA;
import org.example.ia.CostruttoreContesto;
import org.example.ia.OllamaService;
import org.example.ia.ServizioIA;
import org.example.model.Bot;
import org.example.model.Conversazione;
import org.example.model.LimiteTesto;
import org.example.model.Messaggio;
import org.example.model.Mittente;
import org.example.model.Modello;
import org.example.model.Persona;
import org.example.model.RolePlay;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Casi d'uso del roleplay: creare una chat accoppiando bot, persona e modello,
 * scrivere, ricevere le risposte dell'IA e gestire i messaggi.
 * <p>
 * L'invio è diviso in due passi: {@link #scriviMessaggio} salva subito il testo dell'utente,
 * {@link #generaRisposta} chiede la risposta al modello (lenta, va eseguita fuori dal thread grafico).
 * <p>
 * Per accedere al DAO il meno possibile, il controller tiene in memoria l'ultima chat su cui ha lavorato.
 * La schermata della chat ne usa uno suo per tutta la durata, quindi la chat si legge dal DAO una volta sola,
 * all'apertura; dopo si va al DAO solo per salvare le modifiche. Ogni schermata crea il proprio controller,
 * quindi la copia in memoria non sopravvive alla schermata e non resta indietro rispetto ai dati salvati.
 */
public class GestioneRoleplayController {
    /**
     * Quanto può essere lungo un messaggio (le interfacce lo mostrano all'utente).
     */
    public static final int LUNGHEZZA_MASSIMA_MESSAGGIO = LimiteTesto.MESSAGGIO.getMassimo();

    // Prima le chat usate più di recente
    private static final Comparator<RolePlay> ORDINE_CHAT =
            Comparator.comparing(RolePlay::getUltimaAttivita).reversed();

    private final RolePlayDAO rolePlayDAO;
    private final BotDAO botDAO;
    private final PersonaDAO personaDAO;
    private final ServizioIA servizioIA;
    private final CostruttoreContesto costruttoreContesto = new CostruttoreContesto();

    // Usata anche dal thread che genera le risposte: la toccano solo blocchi synchronized, mai durante la generazione
    private RolePlay chatInMemoria;

    public GestioneRoleplayController() {
        this(Configurazione.getDAOFactory(), new OllamaService(Configurazione.getIndirizzoOllama()));
    }

    public GestioneRoleplayController(DAOFactory factory, ServizioIA servizioIA) {
        this.rolePlayDAO = factory.getRolePlayDAO();
        this.botDAO = factory.getBotDAO();
        this.personaDAO = factory.getPersonaDAO();
        this.servizioIA = servizioIA;
    }

    /**
     * Le "pizze" nell'ordine in cui vanno proposte: prima la più leggera.
     */
    public List<ModelloBean> elencaModelli() {
        return Arrays.stream(Modello.values())
                .map(Conversioni::daModello)
                .toList();
    }

    // ==================== CHAT ====================

    public List<RoleplayBean> elencaRoleplay() throws PersistenzaException {
        return rolePlayDAO.trovaPerProprietario(idUtente()).stream()
                .sorted(ORDINE_CHAT)
                .map(Conversioni::daRoleplay)
                .toList();
    }

    public synchronized RoleplayBean caricaRoleplay(int idRoleplay)
            throws DatiNonValidiException, PersistenzaException {
        return Conversioni.daRoleplay(trovaRoleplayDelUtente(idRoleplay));
    }

    public synchronized RoleplayBean creaRoleplay(int idBot, int idPersona, String codiceModello)
            throws DatiNonValidiException, PersistenzaException {
        Bot bot = trovaBotUtilizzabile(idBot);
        Persona persona = trovaPersonaDelUtente(idPersona);
        RolePlay roleplay = RolePlay.avvia(rolePlayDAO.nuovoId(), idUtente(), bot, persona, modello(codiceModello));
        salva(roleplay);
        chatInMemoria = roleplay;
        return Conversioni.daRoleplay(roleplay);
    }

    public synchronized void eliminaRoleplay(int idRoleplay) throws DatiNonValidiException, PersistenzaException {
        rolePlayDAO.elimina(trovaRoleplayDelUtente(idRoleplay).getId());
        chatInMemoria = null;
    }

    // ==================== MESSAGGI ====================

    public synchronized List<MessaggioBean> elencaMessaggi(int idRoleplay)
            throws DatiNonValidiException, PersistenzaException {
        return trovaRoleplayDelUtente(idRoleplay).getConversazione().getMessaggi().stream()
                .map(Conversioni::daMessaggio)
                .toList();
    }

    /**
     * Primo passo dell'invio: salva il messaggio dell'utente (veloce).
     */
    public synchronized MessaggioBean scriviMessaggio(int idRoleplay, String testo)
            throws DatiNonValidiException, PersistenzaException {
        if (testo == null || testo.isBlank()) {
            throw new DatiNonValidiException("Scrivi qualcosa prima di inviare.");
        }
        LimiteTesto.MESSAGGIO.verifica(testo.strip());
        RolePlay roleplay = trovaRoleplayDelUtente(idRoleplay);
        verificaBotUtilizzabile(roleplay);
        Messaggio messaggio = roleplay.getConversazione().aggiungi(testo.strip(), Mittente.UTENTE);
        salva(roleplay);
        return Conversioni.daMessaggio(messaggio);
    }

    /**
     * Secondo passo dell'invio (o "Rinvia Msg"): il modello scrive la risposta del bot.
     * Può richiedere molti secondi, quindi va chiamato in background.
     */
    public MessaggioBean generaRisposta(int idRoleplay)
            throws DatiNonValidiException, PersistenzaException, ModelloNonDisponibileException {
        return rispondi(idRoleplay, false);
    }

    /**
     * Sostituisce l'ultima risposta del bot con una nuova. La precedente resta nella chat finché
     * la nuova non è pronta: se il modello non risponde non si perde nulla.
     */
    public MessaggioBean rigeneraRisposta(int idRoleplay)
            throws DatiNonValidiException, PersistenzaException, ModelloNonDisponibileException {
        return rispondi(idRoleplay, true);
    }

    private MessaggioBean rispondi(int idRoleplay, boolean sostituisci)
            throws DatiNonValidiException, PersistenzaException, ModelloNonDisponibileException {
        Modello modello;
        ContestoIA contesto;
        synchronized (this) {
            RolePlay roleplay = trovaRoleplayDelUtente(idRoleplay);
            verificaBotUtilizzabile(roleplay);
            modello = roleplay.getModello();
            contesto = sostituisci ? contestoSenzaUltimaRisposta(roleplay) : costruttoreContesto.costruisci(roleplay);
        }
        // Il contesto è una copia: il modello lavora senza tenere bloccato il controller
        String testo = servizioIA.genera(modello, contesto);
        synchronized (this) {
            RolePlay roleplay = trovaRoleplayDelUtente(idRoleplay);
            Conversazione conversazione = roleplay.getConversazione();
            if (sostituisci) {
                conversazione.ultimaRispostaBot().ifPresent(conversazione::elimina);
            }
            Messaggio risposta = conversazione.aggiungi(testo, Mittente.BOT);
            salva(roleplay);
            return Conversioni.daMessaggio(risposta);
        }
    }

    /**
     * Il contesto come se l'ultima risposta del bot non ci fosse, perché il modello ne deve scrivere un'altra.
     * La risposta viene tolta solo il tempo di costruire il contesto.
     */
    private ContestoIA contestoSenzaUltimaRisposta(RolePlay roleplay) {
        Conversazione conversazione = roleplay.getConversazione();
        Optional<Messaggio> precedente = conversazione.ultimaRispostaBot();
        precedente.ifPresent(conversazione::elimina);
        try {
            return costruttoreContesto.costruisci(roleplay);
        } finally {
            precedente.ifPresent(conversazione::carica);
        }
    }

    public synchronized void eliminaMessaggio(int idRoleplay, int idMessaggio)
            throws DatiNonValidiException, PersistenzaException {
        RolePlay roleplay = trovaRoleplayDelUtente(idRoleplay);
        Conversazione conversazione = roleplay.getConversazione();
        conversazione.elimina(conversazione.trova(idMessaggio)
                .orElseThrow(() -> new DatiNonValidiException("Il messaggio non esiste più.")));
        salva(roleplay);
    }

    // ==================== CHAT IN MEMORIA ====================

    /**
     * La chat in memoria se è quella richiesta; altrimenti si legge dal DAO e diventa lei la chat in memoria.
     */
    private RolePlay trovaRoleplayDelUtente(int idRoleplay) throws DatiNonValidiException, PersistenzaException {
        RolePlay roleplay = chatInMemoria != null && chatInMemoria.getId() == idRoleplay
                ? chatInMemoria
                : rolePlayDAO.trova(idRoleplay)
                        .orElseThrow(() -> new DatiNonValidiException("La chat richiesta non esiste più."));
        if (roleplay.getIdProprietario() != idUtente()) {
            throw new DatiNonValidiException("La chat richiesta non appartiene al tuo account.");
        }
        chatInMemoria = roleplay;
        return roleplay;
    }

    /**
     * Se il salvataggio fallisce, la chat in memoria non è più uguale a quella salvata: si scarta,
     * così l'operazione successiva rilegge dal DAO lo stato vero.
     */
    private void salva(RolePlay roleplay) throws PersistenzaException {
        try {
            rolePlayDAO.salva(roleplay);
        } catch (PersistenzaException e) {
            chatInMemoria = null;
            throw e;
        }
    }

    // ==================== CONTROLLI ====================

    private Bot trovaBotUtilizzabile(int idBot) throws DatiNonValidiException, PersistenzaException {
        Bot bot = botDAO.trova(idBot)
                .filter(b -> b.getIdProprietario() == idUtente())
                .orElseThrow(() -> new DatiNonValidiException("Il bot scelto non esiste più."));
        if (!bot.isUtilizzabile()) {
            throw new DatiNonValidiException("Il bot '" + bot.getNome() + "' non è ancora stato approvato.");
        }
        return bot;
    }

    private Persona trovaPersonaDelUtente(int idPersona) throws DatiNonValidiException, PersistenzaException {
        return personaDAO.trova(idPersona)
                .filter(p -> p.getIdProprietario() == idUtente())
                .orElseThrow(() -> new DatiNonValidiException("La persona scelta non esiste più."));
    }

    /**
     * Se il proprietario modifica il bot, questo torna "In Attesa": la chat resta, ma si riprende dopo l'approvazione.
     */
    private static void verificaBotUtilizzabile(RolePlay roleplay) throws DatiNonValidiException {
        Bot bot = roleplay.getBot();
        if (!bot.isUtilizzabile()) {
            throw new DatiNonValidiException("Il bot '" + bot.getNome() + "' è stato modificato ed è in attesa "
                    + "di approvazione: potrai continuare la chat quando l'amministratore lo approverà.");
        }
    }

    private static Modello modello(String codice) throws DatiNonValidiException {
        if (codice == null) {
            throw new DatiNonValidiException("Scegli un modello IA.");
        }
        try {
            return Modello.valueOf(codice);
        } catch (IllegalArgumentException _) {
            throw new DatiNonValidiException("Il modello IA scelto non esiste.");
        }
    }

    private static int idUtente() {
        return Sessione.getInstance().getUtente().getId();
    }
}
