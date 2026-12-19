# AtraAI

Applicazione desktop JavaFX per giocare di ruolo con bot guidati da un'intelligenza artificiale locale (Ollama).
Ogni utente crea i propri bot e le proprie persone; l'amministratore approva i bot prima che si possano usare in chat.

Le stesse funzioni sono disponibili in due interfacce, una grafica e una a riga di comando. I modelli sono due,
Margherita e Bufalina, entrambi Safe For Work. In chat si può scrivere, rigenerare o rinviare la risposta del bot
ed eliminare un messaggio.

## Requisiti

- JDK 26 (il progetto usa JavaFX 23 tramite Maven).
- Per la chat: [Ollama](https://ollama.com) con i due modelli delle "pizze", creati dalla cartella del progetto con
  `ollama create margherita -f ollama/margherita.Modelfile` e `ollama create bufalina -f ollama/bufalina.Modelfile`.
  I due file GGUF non sono nel progetto (8 e 16 GB): la riga `FROM` di ogni Modelfile indica dove si trovano.
  Di base l'app cerca Ollama su questo computer (`http://localhost:11434`), ma può usare anche quello di un altro
  computer: vedi [Ollama su un altro computer](#ollama-su-un-altro-computer).
  Senza Ollama l'applicazione funziona lo stesso, tranne la generazione delle risposte.

## Avvio

In IntelliJ usare le configurazioni già pronte (cartella `.run`), non la freccia verde accanto a `Main`:

| Configurazione | Argomenti | Dati |
|---|---|---|
| AtraAI Demo | *(nessuno)* | solo in memoria, persi alla chiusura |
| AtraAI Full (SQLite) | `--full` | database `dati/atraai.db` |
| AtraAI Full (File) | `--full --file` | file nella cartella `dati/file` |
| AtraAI CLI Demo / Full (SQLite) / Full (File) | come sopra, con la classe `org.example.cli.MainCli` | come sopra, da riga di comando e senza JavaFX |

### Da terminale (Windows, Linux, macOS)

Serve Maven con JDK 26. Dalla cartella del progetto, gli argomenti sono gli stessi della tabella sopra:

```bash
mvn javafx:run                                   # demo
mvn javafx:run "-Djavafx.args=--full"            # full su SQLite
mvn javafx:run "-Djavafx.args=--full --file"     # full su file
mvn -q javafx:run "-Djavafx.mainClass=AtraAi/org.example.cli.MainCli"   # riga di comando, demo
```

Le virgolette racchiudono tutto l'argomento `-D…`: scritto così funziona nel terminale di Linux e macOS, nel Prompt dei
comandi e in PowerShell (anche nel terminale di IntelliJ). PowerShell infatti spezzerebbe `-Djavafx.args="…"` sul punto.

I test automatici (JUnit 5) si lanciano con `mvn test`.

## Ollama su un altro computer

Le risposte del bot le genera Ollama, che ha bisogno di una scheda video. Se il computer su cui si prova l'app non ce
l'ha, può usare l'Ollama di un altro computer: basta indicarne l'indirizzo all'avvio, in uno di questi due modi.

- L'argomento `--ollama=indirizzo`, insieme agli altri. In IntelliJ va aggiunto agli argomenti della configurazione
  (*Run → Edit Configurations… → Program arguments*); da terminale, per esempio:
  `mvn javafx:run "-Djavafx.args=--full --ollama=100.64.0.5"`.
- La variabile d'ambiente `OLLAMA_HOST`, la stessa che usa Ollama. L'argomento, se c'è, ha la precedenza.

L'indirizzo si scrive come per Ollama: `192.168.1.20`, `100.64.0.5:11434` oppure `https://indirizzo-del-tunnel`.
Senza porta si usa la 11434. Ollama e i modelli servono solo sul computer che genera le risposte; sull'altro basta l'app.

Ollama non ha password: chiunque riesca a raggiungerlo può usare quel computer. Per questo sul computer che lo ospita
Ollama resta raggiungibile solo da sé stesso (l'impostazione predefinita, senza `OLLAMA_HOST`) e lo si condivide come
spiegato qui sotto, mai inoltrando la porta 11434 dal router verso Internet.

### Con Tailscale Serve (consigliato, da vicino o da lontano)

[Tailscale](https://tailscale.com), gratuito per uso personale, crea una rete privata e cifrata tra computer lontani,
senza aprire porte sul router. Con **Tailscale Serve** è Tailscale a ricevere le connessioni e a passarle a Ollama
dentro il computer: Ollama non si apre alla rete e non servono regole del firewall. Chi prova l'app raggiunge solo
il computer condiviso, nient'altro della rete di casa. Funziona allo stesso modo nella stessa casa o in città diverse.

Sul computer con Ollama (Windows):

1. Installa Tailscale e accedi: il computer riceve un indirizzo del tipo `100.x.y.z`
   (si legge dall'icona di Tailscale o con `tailscale ip -4`).
2. Lascia Ollama come installato, **senza** la variabile `OLLAMA_HOST`.
3. In PowerShell come amministratore accendi Serve, che resta attivo anche dopo il riavvio:
   ```powershell
   & "C:\Program Files\Tailscale\tailscale.exe" serve --bg --tcp=11434 tcp://localhost:11434
   ```
   `tailscale serve status` deve mostrare la porta 11434 inoltrata a `localhost:11434`, con *(tailnet only)*.
   Non usare `tailscale funnel`, che invece pubblicherebbe Ollama su Internet.
4. Nella console di Tailscale, *Machines → questo computer → Share*, invia l'invito a chi deve provare l'app.
5. Lascia il computer acceso, senza sospensione automatica, con Ollama avviato.

Chi prova l'app:

1. Installa Tailscale e accetta l'invito (su Linux: `curl -fsSL https://tailscale.com/install.sh | sh` e poi
   `sudo tailscale up`).
2. Controlla il collegamento: `curl http://100.x.y.z:11434` deve rispondere *Ollama is running*.
3. Avvia AtraAI con `--ollama=100.x.y.z`.
4. Il primo messaggio può richiedere fino a un minuto, perché il modello si carica nella scheda video;
   i successivi sono più rapidi.

Alla fine della prova, sul computer con Ollama: spegni Serve con `tailscale serve reset` e revoca la condivisione
nella console di Tailscale.

### A distanza senza installare nulla: tunnel Cloudflare (piano B)

Chi prova l'app non deve installare niente, ma l'indirizzo del tunnel è **pubblico e senza password**: chiunque lo
conosca può usare il computer con Ollama finché il tunnel resta acceso. Va acceso solo per la durata della prova,
mandato in privato e chiuso subito dopo.

Sul computer con Ollama (avviato normalmente, senza `OLLAMA_HOST`):

1. Installa `cloudflared`, per esempio con `winget install --id Cloudflare.cloudflared`.
2. Apri il tunnel:
   ```bash
   cloudflared tunnel --url http://localhost:11434 --http-host-header="localhost:11434"
   ```
3. Copia l'indirizzo `https://….trycloudflare.com` che compare e mandalo a chi prova l'app.
4. Alla fine chiudi il tunnel con *Ctrl+C*: l'indirizzo smette subito di funzionare.

Chi prova l'app: avvia AtraAI con `--ollama=https://….trycloudflare.com`.

Cloudflare interrompe le richieste che durano più di 100 secondi. Con il tunnel conviene usare il modello più veloce,
Margherita. Se la prima risposta va in errore mentre il modello si carica, basta riprovare dal menu dell'ultimo
messaggio con *Rinvia Msg* (nella riga di comando `/rinvia`): il modello è ormai caricato e la risposta arriva in fretta.

## Account di prova

Questi account vengono creati all'avvio se non esistono ancora (nella demo a ogni avvio).

| Ruolo | Username | Email | Password |
|---|---|---|---|
| Amministratore | `admin` | `admin@atraai.local` | `AtraAdmin1` |
| Utente generico | `user` | `email@atra.ai` | `UserProva1` |

L'utente generico ha già un bot approvato (Dante Alighieri) e una persona (Virgilio), per provare subito la chat.

### Come sono salvate le password

Le password non sono mai salvate in chiaro, né in `src/main/resources/org/example/dati-iniziali.properties`
né nel database o nei file della versione full: si salva solo il loro hash.
Al login la password scritta viene trasformata con lo stesso procedimento e confrontata con l'hash salvato.

L'hash è calcolato da `PasswordUtil` con PBKDF2-HMAC-SHA256: salt casuale di 16 byte, 600.000 iterazioni
(il valore raccomandato da OWASP) e confronto a tempo costante. Il formato salvato è
`pbkdf2-sha256:iterazioni:salt:hash`, con salt e hash in Base64.

Per cambiare una password iniziale si sostituisce l'hash nel file `.properties` con quello restituito da
`PasswordUtil.hash("nuovaPassword")`, e si aggiorna questa tabella.
