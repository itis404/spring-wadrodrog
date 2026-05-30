[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/Knv-_QWg)

# Hungry Feed

Simple web RSS reader

## Features

- Multiple accounts
- Multiple profiles for each accounts
- Subscribe to RSS/Atom feeds
- Fetch additional data for specific feeds using API (currently implemented for Hacker News)

## Build

Prerequisites:
- Java 25+
- Maven 3
- Git
- Docker Compose (optional)

1. Clone repository
2. Run `mvn clean package -DskipTests`
3. JAR file will be in `target/` directory

To run application, you need running PostgreSQL and Redis/Valkey instances.

## Environment variables

|         Key         |             Description             |    Default    |
|:-------------------:|:-----------------------------------:|:-------------:|
|    `SERVER_PORT`    |      Application instance port      |    `8080`     |
|   `POSTGRES_HOST`   |      PostgreSQL instance host       |  `localhost`  |
|   `POSTGRES_PORT`   |      PostgreSQL instance port       |    `5432`     |
| `POSTGRES_DATABASE` |      PostgreSQL database name       | `hungry_feed` |
| `POSTGRES_USERNAME` |           PostgreSQL user           |  `postgres`   |
| `POSTGRES_PASSWORD` |         PostgreSQL password         |  `postgres`   |
|    `REDIS_HOST`     |     Redis/Valkey instance host      |  `localhost`  |
|    `REDIS_PORT`     |     Redis/Valkey instance port      |    `6379`     |
|  `SESSION_TIMEOUT`  | Invalidate session after inactivity |     `14d`     |
|     `LOG_LEVEL`     |        Application log level        |    `INFO`     |

## Tech Stack

- Java 25
- Spring Boot 4 (Security, Data JPA, etc.)
- Maven
- Plain HTML (Thymeleaf), CSS, JS (AJAX)
- OpenAPI
- [Yaak](https://yaak.app) API client
- Docker Compose
- PostgreSQL
- Redis/Valkey for caching and session storage
- OkHttp3
- [ROME](https://rometools.github.io/rome/index.html) for feed parsing

## Credits and license

[GNU Affero General Public License v3.0](https://choosealicense.com/licenses/agpl-3.0/).

[Material Icons by Google](https://fonts.google.com/icons), license: [Apache 2.0](https://www.apache.org/licenses/LICENSE-2.0.html).

Inspired by [RSS Guard](https://github.com/martinrotter/rssguard), [FreshRSS](https://github.com/FreshRSS/FreshRSS) and [TinyTinyRSS](https://github.com/tt-rss/tt-rss).
