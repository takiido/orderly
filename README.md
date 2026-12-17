# orderly
Order and payment system built with Java

```bash
./mvnw test                   # test
./mvnw verify                 # full check
./mvnw package -DskipTest     # build without test
./mvnw clean verify           # wipe target/ first

./mvnw spotless:apply         # reformat the code
./mvnw spotless:check         # fail if anything is unformatted

./mvnw -pl order-service test # test one module
```
