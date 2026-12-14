# Diario allenamenti

Piccola API Java 21 con Spring Boot per registrare ed elencare allenamenti.

## Orientarsi nel progetto

Il codice applicativo si trova in [`src/main/java/it/univaq/diario/`](src/main/java/it/univaq/diario/),
i test in [`src/test/java/it/univaq/diario/`](src/test/java/it/univaq/diario/).
Per seguire il percorso di una richiesta, leggi i file in questo ordine:

1. **Avvio:** [`DiarioApp.java`](src/main/java/it/univaq/diario/DiarioApp.java)
   avvia Spring Boot, che individua i componenti dell'applicazione.
2. **API:** [`AllenamentiController.java`](src/main/java/it/univaq/diario/AllenamentiController.java)
   definisce `GET /allenamenti` e `POST /allenamenti`, le risposte HTTP e le
   annotazioni usate da Swagger.
3. **Modello e regole:** [`Allenamento.java`](src/main/java/it/univaq/diario/Allenamento.java)
   rappresenta i dati da registrare e rifiuta durate non positive;
   [`Sessione.java`](src/main/java/it/univaq/diario/Sessione.java) rappresenta
   una sessione salvata, con il suo identificativo.
4. **Persistenza:** [`ArchivioAllenamenti.java`](src/main/java/it/univaq/diario/ArchivioAllenamenti.java)
   è l'interfaccia usata dal controller. La sua implementazione predefinita,
   [`ArchivioJson.java`](src/main/java/it/univaq/diario/ArchivioJson.java),
   legge e scrive un file JSON. Con il profilo `postgres` viene invece usato
   [`ArchivioPostgres.java`](src/main/java/it/univaq/diario/ArchivioPostgres.java),
   che crea la tabella e accede al database tramite JDBC.
5. **Test:** [`AllenamentoTest.java`](src/test/java/it/univaq/diario/AllenamentoTest.java)
   verifica la regola sulla durata;
   [`ArchivioJsonTest.java`](src/test/java/it/univaq/diario/ArchivioJsonTest.java)
   verifica il salvataggio e la riapertura del file;
   [`AllenamentiControllerTest.java`](src/test/java/it/univaq/diario/AllenamentiControllerTest.java)
   prova le richieste HTTP con MockMvc.

Per esempio, una POST attraversa il controller, costruisce un `Allenamento` e,
se la durata è valida, chiama `salva` sull'archivio. L'archivio restituisce una
`Sessione` con id, che il controller invia come risposta HTTP 201. Una durata
non valida produce invece HTTP 400. La GET chiede all'archivio l'elenco delle
sessioni.

### Altri file utili

| Percorso | A cosa serve |
| --- | --- |
| [`pom.xml`](pom.xml) | Versione di Java, dipendenze e configurazione Maven. |
| [`mvnw`](mvnw), [`mvnw.cmd`](mvnw.cmd) | Maven Wrapper per eseguire il progetto senza installare Maven separatamente. |
| [`application.properties`](src/main/resources/application.properties) | Configurazione generale di Spring Boot. |
| [`Dockerfile`](Dockerfile) | Crea l'immagine a partire dal JAR già compilato in `target/`. |
| [`compose.yaml`](compose.yaml) | Avvia l'API con un volume per l'archivio JSON. |
| [`compose.postgres.yaml`](compose.postgres.yaml) | Avvia API e PostgreSQL, attivando il profilo `postgres`. |
| [`.github/workflows/ci.yml`](.github/workflows/ci.yml) | Esegue build e test nelle pull request e sui push a `main`. |
| [`.github/workflows/dockerhub.yml`](.github/workflows/dockerhub.yml) | Compila, verifica e pubblica l'immagine Docker nelle condizioni configurate. |
| [`Jenkinsfile`](Jenkinsfile) | Esempio di pipeline Jenkins per build e test. |

## Compilare e provare l'API

Servono Java 21 e una connessione per scaricare le dipendenze Maven al primo
utilizzo. Dalla radice del progetto:

```sh
./mvnw verify
java -jar target/diario-allenamenti.jar
```

```sh
curl -i -X POST http://localhost:8080/allenamenti \
  -H 'Content-Type: application/json' \
  -d '{"tipo":"corsa","durataMinuti":30}'
curl -i http://localhost:8080/allenamenti
```

La POST restituisce HTTP 201 se la durata è positiva e HTTP 400 se è zero o negativa.

## Guida per la demo

**Lezione 1.** Dai tag l1-01-java e l1-02-maven passa ai test rossi/verdi, alla demo-gradle e al POM Spring Boot di l1-06-api. A l1-07-json compila, avvia, invia una POST e leggi dati/allenamenti.json. Riavvia nella stessa directory e confronta la GET.

**Lezione 2.** Su GitHub configura origin verso un repository di prova con Actions attive. Pubblica i checkpoint e apri una PR da demo-regressione verso base-lezione-2.

    git push origin l2-01-actions:refs/heads/base-lezione-2
    git push origin l2-02-regressione:refs/heads/demo-regressione

Dopo i due fallimenti invia la correzione sulla stessa PR.

    git push origin l2-03-fix:refs/heads/demo-regressione

**Lezione 3.** Usa i tag l3-02-docker, l3-03-compose, l3-04-postgres e l3-05-dockerhub. Per cambiare checkpoint usa git switch --detach NOME_TAG e ricompila con ./mvnw clean verify. La configurazione Compose predefinita monta il volume JSON. Ferma lo stack con docker compose down prima di passare a PostgreSQL.

    export DB_PASSWORD=$(openssl rand -hex 16)
    docker compose -f compose.postgres.yaml up --build -d
    docker compose -f compose.postgres.yaml ps
    # Invia la POST descritta sopra, poi controlla la tabella
    docker compose -f compose.postgres.yaml exec db psql -U diario -c 'TABLE allenamenti'
    docker compose -f compose.postgres.yaml down

Conserva la stessa password quando riusi il volume del database. Per la pubblicazione crea su Docker Hub il repository pubblico diario-allenamenti e un PAT con scadenza e permessi Read & Write. Su GitHub apri Settings → Environments → New environment e crea dockerhub. In Environment variables inserisci DOCKERHUB_USERNAME. In Environment secrets inserisci DOCKERHUB_TOKEN. Limita l’environment ai branch/tag di rilascio autorizzati. Evita di mostrare o stampare il token e revocalo a fine laboratorio.

    git tag release-aula-1 l3-05-dockerhub
    git push origin release-aula-1

Apri il workflow Pubblica immagine del diario. Dopo il successo, recupera da Docker Hub il tag sha- seguito dallo SHA completo e usa docker pull e docker run sull’immagine. La build assembla un’immagine linux/amd64. Per usare Docker Desktop su Apple Silicon puoi specificare --platform linux/amd64.

**Demo facoltativa.** In Render scegli New → Web Service → Existing Image, inserisci l’immagine pubblica con tag completo, scegli Free e imposta SERVER_PORT=10000. Usa /allenamenti come health check e il profilo JSON predefinito. Il file è effimero; usa dati dimostrativi. Elimina il servizio al termine. In alternativa mostra il Jenkinsfile al tag l3-06-jenkins.

## Fine della prima lezione · Swagger UI

    git switch --detach l1-08-swagger
    ./mvnw clean verify
    java -jar target/diario-allenamenti.jar

Apri http://localhost:8080/swagger-ui.html e confronta le operazioni con
http://localhost:8080/v3/api-docs. Espandi POST /allenamenti, scegli Try it out,
inserisci {"tipo":"corsa","durataMinuti":30} e premi Execute. Cerca l’id della
risposta 201 nella GET. Ripeti con durata 0 e confronta la risposta 400 con
la GET successiva. Il checkpoint Gradle con wrapper è l1-05-gradle-wrapper.
