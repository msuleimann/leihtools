# LeihTools

[![Build](https://github.com/msuleimann/leihtools/actions/workflows/build.yml/badge.svg)](https://github.com/msuleimann/leihtools/actions/workflows/build.yml)

A tool-sharing application: people lend their tools to others for a few days, the other side books them, and the owner confirms the booking. Built with Java 17 and Spring Boot 3 as a study project at htw saar.

The application runs as an interactive command-line program (menus in German). The REST controllers are in the code, but the embedded web server is switched off in `LeihToolsApplication`.

## What it does

- **Accounts:** register and log in; passwords are hashed with BCrypt; roles `USER` and `ADMIN`
- **Tools:** add tools with category, location, condition and daily price; browse popular tools; search by name, category, location or a combination
- **Bookings:** availability check for the requested dates, total price from the daily price, and a fixed lifecycle `PENDING → CONFIRMED → ACTIVE → COMPLETED` (or `CANCELLED` / `EXPIRED`); invalid status changes are rejected
- **Admin area:** list users, statistics for users, tools and bookings, pending bookings, process expired bookings

## How it is built

```
src/main/java/com/leihtools
├── cli/          LeihToolsCLI — the interactive menus (runs on start-up via CommandLineRunner)
├── service/      business logic: UserService, ToolService, BookingService
├── repository/   Spring Data JPA repositories with custom queries
├── entity/       User, Tool, Booking, Payment, Review
├── dto/          data transfer objects and statistics
├── controller/   REST controllers (not served while the web server is off)
└── config/       Spring Security and application configuration
```

`BookingService` notifies observers when a booking changes state (for example to update the tool's availability), and tool recommendations use a replaceable strategy class that takes ratings into account. Data is stored in an H2 file database under `./data`.

## Run it

Requirements: Java 17 and Maven, or Docker.

```bash
# with Maven
mvn spring-boot:run

# or build a jar first
mvn package
java -jar target/leihtools-1.0.0.jar

# or with Docker (the container needs a terminal for the menus)
docker compose run --rm leihtools
```

The H2 console is enabled in development at `/h2-console`, but only once the web server is switched on.

More detail on the layers and the data model: [ARCHITECTURE.md](ARCHITECTURE.md).

## Not done yet

- No automated tests
- "Meine Werkzeuge verwalten" (edit your own tools) is a placeholder in the menu; editing, deactivating users and changing roles exist only in the services and REST controllers
- No menu for payments or writing reviews yet
- The JWT dependency and settings are present, but login works with Spring Security's HTTP Basic configuration
