# SKInstructor - Booking Service

## Domena
Mikrostoritev skrbi za jedrno poslovno logiko rezervacij terminov smučarskih učiteljev. Preverja zasedenost terminov in upravlja s statusi rezervacij (PENDING, CONFIRMED, CANCELLED). Vsebuje lastno podatkovno bazo za hrambo podatkov o rezervacijah.

## Člani in lastništvo
* **Lastništvo:** Ekipa za zaledne sisteme (Backend / Booking)
* **Člani:** Tijchy (odgovorna za implementacijo mikrostoritve)

## Tehnologije
* Java 17, Spring Boot 3.5
* OpenAPI spec-first (OpenAPI Generator)
* Maven
* PostgreSQL (predvideno, trenutno izklopljeno)

## Build in zagon

Predpogoja: Java 17 ali novejša in Maven.

1. Generiranje vmesnikov in modelov iz `openapi.yaml` ter prevajanje:
   ```bash
   mvn clean compile
   ```
   Zgenerirana koda nastane v `target/generated-sources/openapi/` in se ne shranjuje v git.

2. Zagon aplikacije:
   ```bash
   mvn spring-boot:run
   ```
   Aplikacija teče na `http://localhost:8080`.

3. Testi:
   ```bash
   mvn test
   ```

## Dokumentacija API-ja
* Specifikacija: `src/main/resources/openapi.yaml`
* Swagger UI (ko aplikacija teče): `http://localhost:8080/swagger-ui.html`
* Health check: `http://localhost:8080/actuator/health`

## Endpointi

| Metoda | Pot | Opis |
|--------|-----|------|
| POST | `/bookings` | Ustvari novo rezervacijo (201, 400, 409) |
| GET | `/bookings/{id}` | Pridobi rezervacijo po ID-ju (200, 404) |
| GET | `/bookings/user/{userId}?status=` | Rezervacije uporabnika, neobvezen filter po statusu |
| GET | `/bookings/teacher/{teacherId}?date=` | Rezervacije učitelja na določen dan |
| PATCH | `/bookings/{id}/status` | Spremeni status rezervacije (200, 400, 404) |