@echo off
REM Inicia los tres microservicios, cada uno en su ventana (requiere Maven y JDK 17+).
cd /d "%~dp0"
call mvn -q -DskipTests install
start "usuarios-service (8081)" cmd /k "cd usuarios-service && mvn spring-boot:run"
start "eventos-service (8082)" cmd /k "cd eventos-service && mvn spring-boot:run"
start "oportunidades-service (8083)" cmd /k "cd oportunidades-service && mvn spring-boot:run"
