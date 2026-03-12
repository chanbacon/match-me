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
