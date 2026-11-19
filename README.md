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
