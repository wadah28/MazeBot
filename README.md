## Building
```sh
mvn package
```


### Compiling and Running (on Linux)
```sh
mvn package && (cd ./FHMaze && bash ./linux-runner.sh)
```

### View Test Coverage
```sh
mvn test && firefox ./target/site/jacoco/index.html
```


The Pipeline uploads the latest coverage report [here](https://git.fh-muenster.de/swa1/softwareentwurf-2025/PG1_2/bot/-/jobs/artifacts/main/browse/target/site/jacoco/?job=verify).
