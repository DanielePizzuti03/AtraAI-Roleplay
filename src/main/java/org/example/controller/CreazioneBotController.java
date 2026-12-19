package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.CheckBox;
import javafx.scene.control.TextArea;
import org.example.applicativo.GestioneBotController;
import org.example.bean.BotBean;
import org.example.exception.DatiNonValidiException;
import org.example.model.LimiteTesto;

/**
 * Form di creazione e modifica di un bot. Raccoglie i campi in un BotBean:
 * la validazione vera la fanno il bean (sintassi) e le entità (regole).
 */
public class CreazioneBotController extends CreazioneEntitaController<BotBean> {

    private static final double LATO_ANTEPRIMA = 80;

    @FXML private TextArea scenarioField;
    @FXML private TextArea msgBenvenutoField;
    @FXML private TextArea altreInfoField;

    // Checkbox legali
    @FXML private CheckBox tosCheck;
    @FXML private CheckBox csamCheck;

    private final GestioneBotController gestione = new GestioneBotController();

    public CreazioneBotController() {
        super("Scegli la foto del bot", LATO_ANTEPRIMA);
    }

    @Override
    public void initialize() {
        super.initialize();
        ElementiGrafici.limitaConContatore(scenarioField, LimiteTesto.SCENARIO.getMassimo());
        ElementiGrafici.limitaConContatore(msgBenvenutoField, LimiteTesto.BENVENUTO.getMassimo());
        ElementiGrafici.limitaConContatore(altreInfoField, LimiteTesto.ALTRE_INFO.getMassimo());
    }

    /**
     * Le dichiarazioni legali vanno accettate di nuovo.
     */
    @Override
    public void preparaModifica(BotBean bot) {
        super.preparaModifica(bot);
        scenarioField.setText(bot.getScenario());
        msgBenvenutoField.setText(bot.getMsgBenvenuto());
        altreInfoField.setText(bot.getInfoSec());
    }

    @FXML
    protected void goBack() {
        tornaA("LibreriaBot.fxml", "Libreria Bot");
    }

    @FXML
    protected void salvaBot() {
        if (Avvisi.esegui(() -> gestione.salvaBot(leggiForm()))) {
            Avvisi.info("Bot inviato all'amministratore: resterà \"In Attesa\" finché non verrà approvato.");
            goBack();
        }
    }

    private BotBean leggiForm() throws DatiNonValidiException {
        BotBean bot = new BotBean();
        leggiCampi(bot);
        bot.setScenario(scenarioField.getText());
        bot.setMsgBenvenuto(msgBenvenutoField.getText());
        bot.setInfoSec(altreInfoField.getText());
        bot.setDichiarazioniAccettate(tosCheck.isSelected() && csamCheck.isSelected());
        return bot;
    }
}
