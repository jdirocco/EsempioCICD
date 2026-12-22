# Diario allenamenti · Continuous Integration and Delivery

Materiale delle tre lezioni di laboratorio su build, test, integrazione continua
e container. Lavoriamo su una piccola API Java 21 con Spring Boot che registra
ed elenca allenamenti (`POST /allenamenti` e `GET /allenamenti`).

Il repository è una **sequenza di checkpoint**: ogni passo visto a lezione
corrisponde a un tag Git (`l1-01-java`, `l1-02-maven`, …). Per rifare un
esercizio porti il tuo working tree su quel tag, compili e osservi.
L'ordine dei tag è l'ordine delle slide.

| Lezione | Argomento | Tag |
| --- | --- | --- |
| [1](#lezione-1--dalla-build-manuale-a-unapi-documentata) | Java, Maven, JUnit, Gradle, Spring Boot, JSON, Swagger UI | `l1-01` → `l1-08` |
| [2](#lezione-2--integrazione-continua-con-github-actions) | GitHub Actions, pull request, artefatti, copertura con JaCoCo | `l2-01` → `l2-07` |
| [3](#lezione-3--docker-compose-e-docker-hub) | Docker, Compose, PostgreSQL, Docker Hub, Jenkins | `l3-02` → `l3-06` |

Le slide sono nel file [`Diario-Docente.pptx`](Diario-Docente.pptx).

---

## Prima di iniziare

### Cosa installare

| Strumento | Serve per | Verifica |
| --- | --- | --- |
| Git | tutte le lezioni | `git --version` |
| JDK 21 (per esempio Temurin) | tutte le lezioni | `java -version` e `javac -version` |
| curl | provare l'API dal terminale | `curl --version` |
| Account GitHub | lezioni 2 e 3 | |
| Docker Desktop (o Docker Engine con Compose v2) | lezione 3 | `docker version` e `docker compose version` |
| Account Docker Hub | lezione 3, pubblicazione | |

Maven e Gradle **non** vanno installati: il repository contiene i wrapper
(`./mvnw`, `./gradlew`) che scaricano la versione giusta al primo avvio. Serve
quindi una connessione a Internet la prima volta.

> **Windows.** I comandi sono scritti per un terminale macOS/Linux. Su Windows
> usa Git Bash o WSL, oppure sostituisci `./mvnw` con `mvnw.cmd` e `./gradlew`
> con `gradlew.bat`.

### Clonare il repository

```sh
git clone https://github.com/jdirocco/EsempioCICD.git
cd EsempioCICD
git tag -n          # elenco dei checkpoint con la loro descrizione
```

### Come muoversi tra i checkpoint

```sh
git switch --detach l1-04-tdd-verde   # porta i file allo stato di quel passo
./mvnw clean verify                   # ricompila e riesegui i test
git diff l1-03-tdd-rosso l1-04-tdd-verde   # che cosa è cambiato tra due passi
git switch main                       # torna alla versione finale
```

Prima di cambiare tag:

- **ferma l'applicazione** in esecuzione (`Ctrl+C`, oppure `docker compose down`
  nella lezione 3), altrimenti la porta 8080 resta occupata;
- **metti da parte le tue modifiche** con `git stash`, oppure annullale con
  `git restore .`. Git rifiuta il cambio di tag se ci sono file modificati in
  conflitto.

> **Suggerimento.** Quando cambi tag cambia anche il `README.md` locale, perché
> ogni checkpoint ha il suo. Tieni questa guida aperta su GitHub mentre lavori.

### La mappa dei tag

```text
l1-01 ─ l1-02 ─ l1-03 ─ l1-04 ─ l1-05 ─ l1-06 ─ l1-07 ─ l1-08 ─ l2-01 ─ l2-02 ─ l2-03 ─┬─ l3-02 ─ l3-03 ─ l3-04 ─ l3-05 ─ l3-06 ─ main
                                   └─ l1-05-gradle-wrapper                                └─ l2-04 ─ l2-05 ─ l2-06 ─ l2-07
```

Due rami laterali servono solo come demo e non confluiscono in `main`:

- `l1-05-gradle-wrapper` aggiunge il wrapper Gradle;
- da `l2-04` a `l2-07` ci sono cache, artefatti e JaCoCo. Per questo la lezione 3,
  e quindi `main`, riparte da `l2-03-fix` e non contiene la soglia di copertura
  né l'endpoint `/allenamenti/riepilogo`.

---

## Lezione 1 · Dalla build manuale a un'API documentata

Obiettivo: costruire lo stesso programma prima a mano, poi con Maven e Gradle,
scrivere un test che fissa una regola, trasformare il programma in un'API web
che salva su file e documentarla con OpenAPI.

### 1.1 · Compilare a mano: `l1-01-java`

```sh
git switch --detach l1-01-java
mkdir -p target/classes
javac -d target/classes src/main/java/it/univaq/diario/*.java
java -cp target/classes it.univaq.diario.DiarioApp
# → corsa: 30 minuti
```

**Osserva:** `Allenamento` è un `record` con due campi. `javac` produce i
file `.class`, poi la JVM cerca il `main` nel classpath indicato con `-cp`.
Il costruttore accetta ancora qualsiasi durata, anche zero.

### 1.2 · Automatizzare la build con Maven: `l1-02-maven`

```sh
git switch --detach l1-02-maven
./mvnw clean verify
java -jar target/diario-allenamenti.jar
```

**Osserva:**
- in [`.mvn/wrapper/maven-wrapper.properties`](.mvn/wrapper/maven-wrapper.properties)
  trovi la versione di Maven fissata nel repository;
- nel `pom.xml` trovi `artifactId`, `version`, la release Java (21) e il nome del JAR;
- prova `./mvnw test`, `./mvnw package` e `./mvnw verify`, e guarda quali fasi
  attraversa ciascun comando. `verify` le comprende tutte: è quello che useremo
  in CI.

**Esercizio:** aggiungi al POM l'`exec-maven-plugin` (`org.codehaus.mojo`)
con `mainClass` impostato a `it.univaq.diario.DiarioApp`, poi avvia il programma
con `./mvnw exec:java`.

### 1.3 · Test rosso con JUnit: `l1-03-tdd-rosso`

```sh
git switch --detach l1-03-tdd-rosso
./mvnw test
# Tests run: 3, Failures: 2, Errors: 0
```

**Osserva:** in [`AllenamentoTest.java`](src/test/java/it/univaq/diario/AllenamentoTest.java)
la regola "la durata deve essere positiva" è scritta come test prima di essere
implementata. I casi `rifiutaDurataZero` e `rifiutaDurataNegativa` falliscono,
quello con un minuto passa. I dettagli sono in `target/surefire-reports/`.

**Esercizio:** prima di passare al tag successivo, scrivi tu la condizione
minima nel costruttore di `Allenamento` che fa passare i tre test.

### 1.4 · Test verde: `l1-04-tdd-verde`

```sh
git switch --detach l1-04-tdd-verde
git diff l1-03-tdd-rosso l1-04-tdd-verde
./mvnw clean verify
```

**Osserva:** la validazione `if (durataMinuti <= 0)` si trova nel costruttore
compatto del record, quindi vale per ogni `new Allenamento(...)`. Ora i tre
test passano e Maven produce il JAR. Confronta la soluzione con la tua.

### 1.5 · La stessa build con Gradle: `l1-05-gradle-wrapper`

```sh
git switch --detach l1-05-gradle-wrapper
./gradlew test
./gradlew build
./gradlew run
```

**Osserva:** `build.gradle` usa gli stessi sorgenti e gli stessi test JUnit
(`useJUnitPlatform()`). Il JAR finisce in `build/libs/` invece che in `target/`.
Da qui in avanti torniamo a Maven.

### 1.6 · Spring Boot e il JAR eseguibile: `l1-06-api`

```sh
git switch --detach l1-06-api
git diff l1-04-tdd-verde l1-06-api -- pom.xml
./mvnw dependency:tree -Dincludes=com.fasterxml.jackson.core:jackson-databind
./mvnw clean package
jar tf target/diario-allenamenti.jar | grep BOOT-INF/lib | head
java -jar target/diario-allenamenti.jar
```

In un **secondo terminale**:

```sh
curl -i -X POST localhost:8080/allenamenti \
  -H "Content-Type: application/json" \
  -d '{"tipo":"corsa","durataMinuti":30}'
curl -i localhost:8080/allenamenti
```

**Osserva:**
- il POM ora ha il parent `spring-boot-starter-parent`, lo starter web e il
  `spring-boot-maven-plugin`. Il parent sceglie le versioni delle librerie;
- `dependency:tree` mostra da dove arriva Jackson come dipendenza transitiva;
- nel JAR, `BOOT-INF/classes` contiene il nostro codice e `BOOT-INF/lib` le dipendenze;
- la POST risponde **201** con un `id`, la GET risponde **200** con la lista.
  Ripeti la POST con `"durataMinuti":0` e otterrai **400**. Il controller
  ([`AllenamentiController.java`](src/main/java/it/univaq/diario/AllenamentiController.java))
  traduce in HTTP l'eccezione sollevata dal modello.

I dati per ora vivono in memoria: se fermi il processo li perdi.

### 1.7 · Salvare su file JSON: `l1-07-json`

```sh
git switch --detach l1-07-json
./mvnw clean verify
java -jar target/diario-allenamenti.jar
# da un altro terminale: ripeti POST e GET
cat dati/allenamenti.json
```

**Osserva:** dopo ogni POST
[`ArchivioJson.java`](src/main/java/it/univaq/diario/ArchivioJson.java) scrive
l'intera lista su un file temporaneo e poi sostituisce `dati/allenamenti.json`.
Ferma il processo e riavvialo **dalla stessa cartella**: la GET rilegge il file
e restituisce le sessioni con gli stessi `id`.

**Esercizio:** registra una corsa e un nuoto e confronta gli `id` prima e dopo
il riavvio. Poi leggi
[`ArchivioJsonTest.java`](src/test/java/it/univaq/diario/ArchivioJsonTest.java):
come fa il test a non toccare i tuoi dati?

### 1.8 · Documentare l'API con Swagger UI: `l1-08-swagger`

```sh
git switch --detach l1-08-swagger
git diff l1-07-json l1-08-swagger -- pom.xml
./mvnw clean verify
java -jar target/diario-allenamenti.jar
```

Apri nel browser:

- <http://localhost:8080/v3/api-docs>, il contratto OpenAPI in JSON;
- <http://localhost:8080/swagger-ui.html>, l'interfaccia che legge quel contratto.

**Prova:**
1. Espandi `POST /allenamenti`, scegli **Try it out**, inserisci
   `{"tipo":"corsa","durataMinuti":30}` e premi **Execute**. Annota il codice
   HTTP e l'`id` restituito.
2. Esegui `GET /allenamenti` e ritrova la sessione con quell'`id`.
3. Ripeti la POST con `"durataMinuti": 0`. Ottieni 400? La lista cambia?
4. Nel documento `/v3/api-docs` cerca `/allenamenti`, poi `post` e
   `requestBody`, e confrontalo con lo schema mostrato da Swagger UI.
5. Trova nel codice la condizione che spiega il 400 e il test che la verifica.

---

## Lezione 2 · Integrazione continua con GitHub Actions

Obiettivo: far eseguire `./mvnw verify` da GitHub su ogni pull request, vedere
una regressione bloccata **prima del merge**, conservare gli artefatti della
build e aggiungere un cancello sulla copertura dei test.

### 2.0 · Preparare il tuo repository di prova

Per vedere partire le Actions ti serve un repository GitHub tuo in cui puoi
fare push.

1. Su GitHub crea un **nuovo repository pubblico e vuoto**, senza README,
   `.gitignore` né licenza. Per esempio `diario-cicd`. Pubblico perché le
   Actions sono gratuite senza limiti di minuti e perché le regole di
   protezione dei branch (passo 2.8) sui repository privati richiedono un
   piano a pagamento.
2. Collegalo al tuo clone come secondo remote, che qui chiamiamo `mio`:

   ```sh
   git remote add mio https://github.com/TUO-UTENTE/diario-cicd.git
   git remote -v
   ```

3. Nella scheda **Actions** del nuovo repository verifica che i workflow siano
   abilitati.

> Tutte le pull request di questa lezione si aprono **dentro il tuo repository**:
> sia `base` sia `compare` devono essere branch di `TUO-UTENTE/diario-cicd`.

### 2.1 · Leggere il workflow: `l2-01-actions`

```sh
git switch --detach l2-01-actions
cat .github/workflows/ci.yml
```

| Chiave | Significato |
| --- | --- |
| `name: CI Java` | nome mostrato nella scheda Actions |
| `on: pull_request` e `push: branches: [main]` | quando parte: su ogni PR e sui push a `main` |
| `permissions: contents: read` | il job può solo leggere il repository |
| `runs-on: ubuntu-latest` | una macchina Linux pulita fornita da GitHub |
| `actions/checkout`, `actions/setup-java` | scaricano i sorgenti e installano il JDK 21 |
| `run: ./mvnw -B verify` | il comando che decide se il check è ✓ o ✗ |

Il **workflow** è il file YAML, versionato con il codice. Una **run** è una
singola esecuzione, con il suo log e il suo esito.

**Domanda:** un push su un branch che non è `main` avvia la CI? Riguarda i
filtri di `on:` e chiediti che cosa cambia se per quel branch c'è una PR aperta.

### 2.2 · Una regressione nella pull request: `l2-02-regressione`

```sh
git diff l2-01-actions l2-02-regressione
#  -  if (durataMinuti <= 0) {
#  +  if (durataMinuti < 0) {

git push mio l2-01-actions:refs/heads/base-lezione-2
git push mio l2-02-regressione:refs/heads/demo-regressione
```

Su GitHub apri una **pull request** con base `base-lezione-2` e compare
`demo-regressione`. Prima di guardare il risultato, prova a prevedere quali
test falliranno.

**Osserva:** apri **Checks → build → lo step Maven** e cerca il primo errore utile:

```text
Tests run: 6, Failures: 2, Errors: 0
AllenamentoTest.rifiutaDurataZero
Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
```

Fallisce anche il test HTTP in
[`AllenamentiControllerTest.java`](src/test/java/it/univaq/diario/AllenamentiControllerTest.java),
perché la POST con durata zero ora restituisce 201 invece di 400. Il runner
funziona correttamente: l'errore è nel codice. Per riprodurlo in locale esegui
`git switch --detach l2-02-regressione` e poi `./mvnw test`.

### 2.3 · Correggere la stessa PR: `l2-03-fix`

```sh
git switch --detach l2-03-fix
./mvnw clean verify
git push mio l2-03-fix:refs/heads/demo-regressione
```

**Osserva:** il push aggiorna la PR e avvia una **nuova run**, che passa con
sei test. La run rossa resta consultabile in **Actions**: confronta i due commit.

### 2.4 · Cache e artefatti: `l2-04-artifact`

```sh
git diff l2-03-fix l2-04-artifact
git push mio l2-04-artifact:refs/heads/demo-artifact
```

Apri una PR da `demo-artifact` verso `base-lezione-2`. Senza una PR il push su
questo branch non avvia la CI: ricordi la domanda del passo 2.1?

**Osserva:**
- `cache: maven` in `setup-java` conserva le dipendenze tra una run e l'altra.
  Confronta la durata della prima e della seconda run;
- lo step **Report dei test** ha `if: always()`, quindi il report viene caricato
  anche quando Maven fallisce, cioè proprio quando serve. Il JAR invece viene
  caricato solo se la build è verde;
- nella pagina della run, sotto **Artifacts**, scarica `diario-allenamenti-jar`
  e avvialo:

  ```sh
  unzip diario-allenamenti-jar.zip
  java -jar diario-allenamenti.jar
  ```

  Questo è il JAR costruito dal runner per quel commit, non quello del tuo
  portatile. Resta disponibile per 7 giorni (`retention-days`).

### 2.5 · Misurare la copertura con JaCoCo: `l2-05-jacoco`

```sh
git switch --detach l2-05-jacoco
git diff l2-04-artifact l2-05-jacoco -- pom.xml
./mvnw verify
open target/site/jacoco/index.html     # su Linux: xdg-open
```

**Osserva:** `prepare-agent` strumenta la JVM dei test. Nella fase `verify`,
`report` scrive il report HTML e `check` confronta la copertura delle righe
con la soglia minima di **0.80**. Il progetto è circa all'85%. Quali righe sono
rosse nel report?

### 2.6 · Test verdi, build rossa: `l2-06-copertura-rossa`

```sh
git push mio l2-05-jacoco:refs/heads/base-copertura
git push mio l2-06-copertura-rossa:refs/heads/demo-copertura
```

Apri una PR con base `base-copertura` e compare `demo-copertura`.

```text
Tests run: 6, Failures: 0, Errors: 0
Rule violated for bundle diario-allenamenti:
lines covered ratio is 0.68, but expected minimum is 0.80
```

**Osserva:** il commit aggiunge `Riepilogo` e `GET /allenamenti/riepilogo`
**senza test**. Nessun test fallisce, ma il cancello sulla copertura blocca la
pipeline, e il JAR non viene caricato.

### 2.7 · Rientrare nella soglia: `l2-07-copertura-verde`

```sh
git push mio l2-07-copertura-verde:refs/heads/demo-copertura
```

**Osserva:** con `RiepilogoTest` i test diventano 9 e compare
*All coverage checks met*. Rifletti però su un limite: se togli
gli `assertEquals` da un test la copertura non cambia. La soglia misura le
righe eseguite, non la qualità delle verifiche.

### 2.8 · Rendere il check obbligatorio

Nel tuo repository apri **Settings → Rules → Rulesets → New branch ruleset**:

- Target: il branch di base delle tue PR, per esempio `base-lezione-2`;
- ✓ *Require a pull request before merging*;
- ✓ *Require status checks to pass*, poi aggiungi `build` (il job di *CI Java*);
- ✓ *Block force pushes*.

Torna sulla PR rossa: il pulsante di merge è disabilitato. Per mostrare lo stato
della build in un README puoi aggiungere il badge:

```markdown
![CI](https://github.com/TUO-UTENTE/diario-cicd/actions/workflows/ci.yml/badge.svg)
```

### Esercizio di diagnosi

Per ciascun caso indica quale file o log apriresti per primo e quale prova
faresti per confermare la diagnosi.

| Caso | Sintomo |
| --- | --- |
| A | Nessuna run dopo un push su un branch `feature` |
| B | Errore nello step `setup-java` |
| C | `Failures: 1` nello step Maven |
| D | `Tests run: 9, Failures: 0`, ma il job è rosso |

---

## Lezione 3 · Docker, Compose e Docker Hub

Obiettivo: impacchettare il JAR con il suo runtime in un'immagine, conservare i
dati in un volume, collegare l'API a PostgreSQL e pubblicare l'immagine su
Docker Hub da GitHub Actions.

Concetti di base:

```text
Dockerfile  -- docker build -->  immagine    (pacchetto in sola lettura: runtime + JAR + comando)
immagine    -- docker run   -->  container   (processo isolato che esegue l'immagine)
immagine    -- docker push  -->  registry    (archivio di immagini, per esempio Docker Hub)
```

Comandi Docker utili: `docker images`, `docker ps -a`, `docker logs -f NOME`,
`docker exec -it NOME sh`, `docker stop NOME`.
Comandi Compose utili: `docker compose up --build -d`, `docker compose ps`,
`docker compose logs -f api`, `docker compose down`. Attenzione:
`docker compose down -v` elimina **anche i volumi**, cioè i dati.

### 3.1 · Il diario in un container: `l3-02-docker`

```sh
git switch --detach l3-02-docker
cat Dockerfile .dockerignore
./mvnw clean verify                       # il Dockerfile copia il JAR già compilato
docker build -t diario-allenamenti .
docker run --rm -p 8080:8080 diario-allenamenti
```

Da un altro terminale ripeti POST e GET (i comandi `curl` del passo 1.6).

**Osserva:**
- in `-p 8080:8080` il primo numero è la porta del tuo computer, il secondo
  quella del processo Java nel container;
- l'immagine parte da `eclipse-temurin:21-jre`, che contiene solo il runtime.
  Il JDK ti serve sul portatile per compilare;
- se fermi il container (`Ctrl+C`) e lo riavvii, la lista è vuota: il file
  JSON viveva dentro il container, che `--rm` ha eliminato.

### 3.2 · Un volume per i dati: `l3-03-compose`

```sh
git switch --detach l3-03-compose
./mvnw clean verify
docker compose up --build -d
docker compose ps
```

Dopo l'avvio registra una sessione con la POST, poi fai la **prova di persistenza**:

```sh
curl -s localhost:8080/allenamenti
docker compose exec api cat /dati/allenamenti.json
docker compose down          # senza -v
docker compose up -d
# attendi qualche secondo che l'API sia pronta
curl -s localhost:8080/allenamenti
```

**Osserva:** in [`compose.yaml`](compose.yaml) la variabile
`DIARIO_FILE: /dati/allenamenti.json` dice all'app dove scrivere, e
`diario:/dati` monta il volume nominato `diario` su quella cartella. Compose
ricrea il container ma riusa il volume, quindi ritrovi lo stesso `id`.

Ferma lo stack con `docker compose down` prima di passare al punto successivo.

### 3.3 · API e PostgreSQL sulla stessa rete: `l3-04-postgres`

```sh
git switch --detach l3-04-postgres
./mvnw clean verify
export DB_PASSWORD=$(openssl rand -hex 16)
F=compose.postgres.yaml
docker compose -f "$F" up --build -d
docker compose -f "$F" ps
# invia una POST, poi controlla la tabella:
docker compose -f "$F" exec db psql -U diario -c "TABLE allenamenti"
docker compose -f "$F" down
```

**Osserva:**
- in [`compose.postgres.yaml`](compose.postgres.yaml) l'API raggiunge il
  database all'indirizzo `jdbc:postgresql://db:5432/diario`. `db` è il **nome
  del servizio**, risolto dal DNS della rete Compose;
- solo l'API pubblica una porta sul tuo computer, il database è raggiungibile
  solo dentro la rete;
- `depends_on` con `condition: service_healthy` fa partire l'API solo quando
  `pg_isready` risponde;
- il profilo Spring `postgres` sostituisce `ArchivioJson` con
  [`ArchivioPostgres.java`](src/main/java/it/univaq/diario/ArchivioPostgres.java).
  La riga restituita da `psql` deve avere lo stesso `id` della risposta HTTP.

> La password viene scritta nel volume del database al primo avvio. Se riavvii
> in un nuovo terminale devi riusare **la stessa** `DB_PASSWORD`. Per ripartire
> da zero usa `docker compose -f "$F" down -v`, che però cancella i dati.

### 3.4 · Pubblicare l'immagine su Docker Hub: `l3-05-dockerhub`

Il workflow [`dockerhub.yml`](.github/workflows/dockerhub.yml), chiamato
*Pubblica immagine del diario*, esegue `./mvnw -B clean verify`, fa il login a
Docker Hub e costruisce e pubblica l'immagine con il tag
`UTENTE/diario-allenamenti:sha-<commit>`. Se un test fallisce, il job si ferma
prima del login. Parte sui push a `main` e sui tag `release-*`.

**1. Prepara le credenziali (una volta sola)**

1. Su Docker Hub crea un repository **pubblico** chiamato `diario-allenamenti`.
2. Su Docker Hub apri **Account settings → Personal access tokens → Generate new
   token**. Dagli una **scadenza** e i permessi **Read & Write**.
3. Nel tuo repository GitHub apri **Settings → Environments → New environment** e
   chiamalo `dockerhub`:
   - in *Environment variables* aggiungi `DOCKERHUB_USERNAME` con il tuo nome
     utente Docker Hub;
   - in *Environment secrets* aggiungi `DOCKERHUB_TOKEN` con il token;
   - in *Deployment branches and tags* limita l'environment ai tag `release-*`.

> **Il token è una password.** Non scriverlo in file del repository, non
> stamparlo nei log e non mostrarlo a schermo. Revocalo su Docker Hub quando
> hai finito il laboratorio.

**2. Avvia la pubblicazione con un tag di rilascio**

```sh
git tag release-1 l3-05-dockerhub
git push mio release-1
```

Segui la run in **Actions → Pubblica immagine del diario**.

**3. Avvia proprio l'immagine pubblicata**

```sh
UTENTE=tuo-utente-dockerhub
SHA=$(git rev-parse l3-05-dockerhub)
IMG="$UTENTE/diario-allenamenti:sha-$SHA"
docker pull "$IMG"
docker run --rm -p 8080:8080 "$IMG"
# da un altro terminale
curl -i localhost:8080/allenamenti
```

**Osserva:** per avviarla non servono né il codice sorgente né Java, perché sono
già nell'immagine. Il tag `sha-…` identifica esattamente il commit da cui è
stata costruita.

> **Mac con Apple Silicon.** Il runner costruisce un'immagine `linux/amd64`. Se
> Docker si lamenta della piattaforma aggiungi `--platform linux/amd64` a
> `docker pull` e `docker run`.

### 3.5 · Facoltativo: deploy temporaneo su Render

Su [Render](https://render.com) scegli **New → Web Service → Existing Image**,
inserisci `docker.io/UTENTE/diario-allenamenti:sha-…` (con il tag completo),
scegli il piano **Free** e imposta la variabile d'ambiente `SERVER_PORT=10000`.
Come health check usa `/allenamenti`. Poi prova
`https://<servizio>.onrender.com/allenamenti`.

Il filesystem del piano gratuito è effimero, quindi usa solo dati di prova.
Il servizio va in pausa dopo un periodo di inattività. **Elimina il servizio**
quando hai finito.

Domanda: questo è *Continuous Delivery* o *Continuous Deployment*?

### 3.6 · Lo stesso verify su Jenkins: `l3-06-jenkins`

```sh
git show l3-06-jenkins:Jenkinsfile
```

Confronta il [`Jenkinsfile`](Jenkinsfile) con `ci.yml`: `agent` corrisponde a
`runs-on` e `sh` a `run`. POM, wrapper e test restano identici: cambia solo lo
strumento che esegue `./mvnw -B verify`.

### Verifica finale, a coppie

Raccogliete le prove come le mostrereste a un revisore:

1. Indicate il commit che accetta durata zero (collegate il diff).
2. Individuate il test che lo segnala (riportate il messaggio di JUnit).
3. Mostrate la run della correzione (il check verde).
4. Registrate una sessione e ritrovatela dopo aver ricreato i container
   (riportate le due risposte HTTP con lo stesso `id`).

---

## Problemi frequenti

| Sintomo | Causa probabile e soluzione |
| --- | --- |
| `./mvnw: Permission denied` | Rendi eseguibile il wrapper con `chmod +x mvnw`, oppure usa `sh mvnw`. |
| `Port 8080 was already in use` / `port is already allocated` | Un'altra istanza è ancora attiva. Fermala con `Ctrl+C`, `docker ps` + `docker stop`, oppure `docker compose down`. Con `lsof -i :8080` trovi chi occupa la porta. |
| `git switch` rifiuta il cambio di tag | Hai file modificati. Usa `git stash` oppure `git restore .`. |
| Dopo il riavvio (1.7) la GET è vuota | L'app cerca `./dati/allenamenti.json` relativo alla cartella da cui la avvii. Riavviala dalla radice del progetto. |
| `docker build`: `target/diario-allenamenti.jar: not found` | Il Dockerfile copia un JAR già compilato. Esegui prima `./mvnw clean verify`. |
| `Imposta DB_PASSWORD` | Esporta la variabile: `export DB_PASSWORD=...`. |
| L'API non si connette a PostgreSQL (`password authentication failed`) | Il volume è stato creato con un'altra password. Riusa quella o azzera con `down -v`. |
| Nessuna run in Actions | Le Actions sono disabilitate, oppure hai fatto push su un branch diverso da `main` senza una PR aperta, oppure la PR punta a un altro repository. |
| *Pubblica immagine del diario* fallisce al login | L'environment `dockerhub`, la variabile o il secret mancano o sono scritti in modo diverso, oppure il token è scaduto o revocato. |
| `no matching manifest for linux/arm64` | Aggiungi `--platform linux/amd64` (vedi 3.4). |

---

## Riferimento: com'è fatto il progetto (versione finale, `main`)

Il codice applicativo si trova in [`src/main/java/it/univaq/diario/`](src/main/java/it/univaq/diario/),
i test in [`src/test/java/it/univaq/diario/`](src/test/java/it/univaq/diario/).
Per seguire il percorso di una richiesta, leggi i file in questo ordine:

1. **Avvio:** [`DiarioApp.java`](src/main/java/it/univaq/diario/DiarioApp.java)
   avvia Spring Boot.
2. **API:** [`AllenamentiController.java`](src/main/java/it/univaq/diario/AllenamentiController.java)
   definisce `GET /allenamenti` e `POST /allenamenti`, le risposte HTTP e le
   annotazioni usate da Swagger.
3. **Modello e regole:** [`Allenamento.java`](src/main/java/it/univaq/diario/Allenamento.java)
   rappresenta i dati da registrare e rifiuta le durate non positive.
   [`Sessione.java`](src/main/java/it/univaq/diario/Sessione.java) è una sessione
   salvata, con il suo identificativo.
4. **Persistenza:** [`ArchivioAllenamenti.java`](src/main/java/it/univaq/diario/ArchivioAllenamenti.java)
   è l'interfaccia usata dal controller. L'implementazione predefinita,
   [`ArchivioJson.java`](src/main/java/it/univaq/diario/ArchivioJson.java),
   legge e scrive un file JSON. Con il profilo `postgres` viene usata invece
   [`ArchivioPostgres.java`](src/main/java/it/univaq/diario/ArchivioPostgres.java),
   che crea la tabella e accede al database tramite JDBC.
5. **Test:** [`AllenamentoTest.java`](src/test/java/it/univaq/diario/AllenamentoTest.java)
   verifica la regola sulla durata,
   [`ArchivioJsonTest.java`](src/test/java/it/univaq/diario/ArchivioJsonTest.java)
   il salvataggio e la riapertura del file,
   [`AllenamentiControllerTest.java`](src/test/java/it/univaq/diario/AllenamentiControllerTest.java)
   le richieste HTTP con MockMvc.

Una POST attraversa il controller, costruisce un `Allenamento` e, se la durata
è valida, chiama `salva` sull'archivio. L'archivio restituisce una `Sessione`
con `id`, che il controller invia con HTTP 201. Una durata non valida produce
HTTP 400. La GET chiede all'archivio l'elenco delle sessioni.

| Percorso | A cosa serve |
| --- | --- |
| [`pom.xml`](pom.xml) | Versione di Java, dipendenze e configurazione Maven. |
| [`mvnw`](mvnw), [`mvnw.cmd`](mvnw.cmd) | Maven Wrapper: esegue il progetto senza installare Maven. |
| [`application.properties`](src/main/resources/application.properties) | Configurazione generale di Spring Boot. |
| [`Dockerfile`](Dockerfile) | Crea l'immagine a partire dal JAR già compilato in `target/`. |
| [`compose.yaml`](compose.yaml) | Avvia l'API con un volume per l'archivio JSON. |
| [`compose.postgres.yaml`](compose.postgres.yaml) | Avvia API e PostgreSQL, attivando il profilo `postgres`. |
| [`.github/workflows/ci.yml`](.github/workflows/ci.yml) | Build e test sulle pull request e sui push a `main`. |
| [`.github/workflows/dockerhub.yml`](.github/workflows/dockerhub.yml) | Compila, verifica e pubblica l'immagine su Docker Hub. |
| [`Jenkinsfile`](Jenkinsfile) | La stessa build e gli stessi test come pipeline Jenkins. |

## Guide da consultare durante gli esercizi

- [Maven: il ciclo di vita](https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html), cioè le fasi eseguite da `test`, `package` e `verify`
- [Maven: la struttura del POM](https://maven.apache.org/guides/introduction/introduction-to-the-pom.html), con coordinate, dipendenze e plugin
- [GitHub Actions: build e test di un progetto Java con Maven](https://docs.github.com/en/actions/tutorials/build-and-test-code/java-with-maven)
- [GitHub Actions: leggere il log di un job](https://docs.github.com/en/actions/how-tos/monitor-workflows/view-job-logs)
- [Docker: concetti di base](https://docs.docker.com/get-started/docker-concepts/the-basics/what-is-a-container/) e [Compose](https://docs.docker.com/compose/)
- [Spring Boot: creare un servizio REST](https://spring.io/guides/gs/rest-service)
