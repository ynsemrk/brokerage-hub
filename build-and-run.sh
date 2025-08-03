#!/bin/sh
docker build -t brokerage-app .
docker run --rm -p 8080:8080 brokerage-app
