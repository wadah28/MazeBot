## Building
```sh
mvn package
cp ./target/fhmazebot-*.jar ./FHMaze/Players/BestBot.jar
```


### Compiling and Running (on Linux)
```sh
mvn package && cp ./target/fhmazebot-1.0.jar ./FHMaze/Players/BestBot.jar && (cd ./FHMaze && bash ./linux-runner.sh)
```