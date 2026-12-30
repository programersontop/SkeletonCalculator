@echo off
where gradle >nul 2>nul || (echo Nainstaluj Gradle 8.10.2 a pridej ho do PATH.& pause & exit /b 1)
gradle build
pause
