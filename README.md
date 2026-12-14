# Diario allenamenti

Piccola API Java 21 con Spring Boot. Per compilare, eseguire i test e avviare l’API:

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
