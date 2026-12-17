#!/bin/sh
java -jar target/quizarena.jar server "${1:-5555}" "${2:-quizarena.db}"
