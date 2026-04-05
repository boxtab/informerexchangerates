#!/bin/sh

docker run \
    --detach \
    --rm \
    --publish 55010:55010 \
    --volume ${PWD}:/home \
    --workdir /home \
    --interactive \
    --tty \
    --name informerexchangerates \
    openjdk:17 java -jar ./out/artifacts/InformerExchangeRates_jar/InformerExchangeRates.jar
