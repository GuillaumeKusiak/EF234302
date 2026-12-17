@echo off
if "%1"=="" (set PORT=5555) else (set PORT=%1)
java -jar target\quizarena.jar server %PORT% quizarena.db
