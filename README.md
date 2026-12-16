# SKInstructor - Booking Service

## Domena
Mikrostoritev skrbi za jedrno poslovno logiko rezervacij terminov smučarskih učiteljev. Preverja zasedenost terminov in upravlja s statusi rezervacij (PENDING, CONFIRMED, CANCELLED). Vsebuje lastno podatkovno bazo za hrambo podatkov o rezervacijah.

## Člani in lastništvo
* **Lastništvo:** Ekipa za zaledne sisteme (Backend / Booking)
* **Člani:** Tijchy (odgovorna za implementacijo mikrostoritve)

## Tehnologije
* Java 17, Spring Boot 3.5
* OpenAPI spec-first (OpenAPI Generator)
* Maven (večmodulni projekt)
* PostgreSQL 16 (Docker), Spring Data JPA (Hibernate), Liquibase
* JUnit 5, Mockito, AssertJ
* GitHub Actions (CI)

## Moduli

| Modul | Vsebina |
|-------|---------|
| `booking-rest` | REST kontroler, zagonska točka aplikacije, `openapi.yaml`, konfiguracija |
| `booking-business` | Poslovna logika (`BookingService`), vmesnik `BookingRepository`, iz OpenAPI generirani modeli, unit testi |
| `booking-persistence` | JPA entitete, Liquibase changelogi, implementacija `BookingRepository` s Spring Data JPA |

Odvisnosti: `booking-rest` → `booking-business` in `booking-persistence`; `booking-persistence` → `booking-business`.

## Predpogoji
* Java 17 ali novejša
* Maven 3.9+
* Docker in Docker Compose (za podatkovno bazo)

## Podatkovna baza

Mikrostoritev uporablja PostgreSQL, ki ga lokalno zaženemo z Dockerjem:

```bash
docker compose up -d      # zagon baze
docker compose down       # ustavitev (podatki ostanejo v volumnu)
docker compose down -v    # ustavitev in brisanje podatkov
```

Privzeti podatki za povezavo (samo za lokalni razvoj):

| Nastavitev | Vrednost |
|------------|----------|
| Gostitelj | `localhost` |
| Vrata | `5432` |
| Baza | `booking` |
| Uporabnik | `booking` |
| Geslo | `booking` |

Struktura tabel je definirana z Liquibase (`booking-persistence/src/main/resources/db/changelog/`). Migracije se izvedejo samodejno ob zagonu aplikacije, Hibernate pa sheme ne spreminja (`ddl-auto=validate`).

## Build in zagon

1. Zagon baze:
   ```bash
   docker compose up -d
   ```

2. Generiranje vmesnikov in modelov iz `openapi.yaml`, prevajanje in namestitev modulov:
   ```bash
   mvn clean install -DskipTests
   ```
   Zgenerirana koda nastane v `target/generated-sources/openapi/` posameznega modula in se ne shranjuje v git.

3. Zagon aplikacije:
   ```bash
   mvn -pl booking-rest spring-boot:run
   ```
   Aplikacija teče na `http://localhost:8080`.

## Testi

```bash
mvn test
```

Unit testi (JUnit 5 + Mockito) za poslovno logiko so v `booking-business/src/test/java`. Repozitorij v njih nadomestimo z mockom, zato testi ne potrebujejo podatkovne baze.

## Neprekinjena integracija (CI)

GitHub Actions workflow `.github/workflows/ci.yml` ob vsakem pull requestu in pushu na `main` zažene `mvn -B verify` (JDK 17). Veja `main` je zaščitena: pull request je mogoče združiti šele, ko je preverjanje **Build and test** uspešno.

## Dokumentacija API-ja
* Specifikacija: `booking-rest/src/main/resources/openapi.yaml`
* Swagger UI (ko aplikacija teče): `http://localhost:8080/swagger-ui.html`

## Endpointi

| Metoda | Pot | Opis |
|--------|-----|------|
| POST | `/bookings` | Ustvari novo rezervacijo (201, 400, 409) |
| GET | `/bookings/{id}` | Pridobi rezervacijo po ID-ju (200, 404) |
| GET | `/bookings/user/{userId}?status=` | Rezervacije uporabnika, neobvezen filter po statusu |
| GET | `/bookings/teacher/{teacherId}?date=` | Rezervacije učitelja na določen dan |
| PATCH | `/bookings/{id}/status` | Spremeni status rezervacije (200, 400, 404) |

## Arhitekturne odločitve
* [ADR-001](docs/ADR-001.md) – multi-repo arhitektura in OpenAPI spec-first pristop
* [ADR-002](docs/ADR-002.md) – Spring Data JPA, Liquibase in PostgreSQL za podatkovni nivo
* [C4 kontekst](docs/C4-kontekst.md)