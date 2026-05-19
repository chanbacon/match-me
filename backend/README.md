## About
Backend for **Ride2gether**. Uses Hexagonal (Clean) architecture and can be run as docker container.

## Structure
- `application` - Application core. Pure stateless Java.
  - `port` - Contracts.
    - `in` - ... that define how application can be used.
    - `out` - ... that define what application uses itself.
  - `service` - Services that implement use cases.
- `domain` - Immutable domain entities.
- `infrastructure` - Side effects.
  - `adapter` - Implementations of `port/out` contracts.
  - `config` - Spring configuration.
  - `web` - REST Controllers. Use `port/in` contracts.
  - `websocket` - WebSocker Controllers. Use `port/in` contracts.

## Requirements
- Java 21+
- [docker + compose plugin](https://www.docker.com/get-started/)

## Profiles
- `dev` (default)
  - automatically launches database in a container
  - seeds test users
  - exposes endpoint for seeding/deleting users
  - enables GraphQL
  - creates/drops db every launch
- `container`
  - connects to Postgres database using env variables `POSTGRES_URL`, `POSTGRES_USER`, `POSTGRES_PASSWORD`
  - creates/drops db every launch
- `prod`
  - connects to Postgres database using env variables `POSTGRES_URL`, `POSTGRES_USER`, `POSTGRES_PASSWORD`
  - only updates database

## Run
To start the server, run:
```sh
  ./gradlew bootRun
```
For hot reload also run in another terminal
```sh
  ./gradlew classes -t
```
or as a single command
```sh
./gradlew classes -t & ./gradlew bootRun
```
Database will be launched inside docker container by Spring.

## Decisions
There are many bugs and questionable design desicions. Due to time constraints they were left as is. Some concerns are listed here
### Hexagonal architecture
- App is required to have REST, WebSocket and (later) GraphQL endpoints to use it, which already hints at abstraction of reusable core functionality
- Easy unit testing (although didn't have time to do it)
### Exception/Error handling
- Using exceptions for expected invalid state is wrong by definition but since Java doesn't have other ADTs except for `Optional`, project is a soup of `Optional<T>` and `throw`
- Given enough time, `application` layer should be pure ADTs without exceptions
### Mapstruct
- Should not have been used, does not work well with generics.
### Validation
- Is duplicated in REST controllers for value objects.
### Test
- Should have done more of them
- [REST Client](https://marketplace.visualstudio.com/items?itemName=humao.rest-client) instead of Postman
