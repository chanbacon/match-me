## Requirements
- java 21+
- [docker + compose](https://www.docker.com/get-started/)

## Run
Inside of `/backend` run
```sh
  ./gradlew bootRun
```
For development (hot reload) also run in another terminal
```sh
  ./gradlew classes -t
```
or as a single command
```sh
./gradlew classes -t & ./gradlew bootRun
```

- /auth/register
- /auth/login

- GET /users/{id}
- GET /users/{id}/profile
- GET /users/{id}/bio
- GET /users/{id}/preference


- POST /connections
- PATCH /connections
- DELETE /connections
