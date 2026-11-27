#!/usr/bin/env bash
# Inicia los tres microservicios en segundo plano (requiere Maven y JDK 17+).  Uso: ./iniciar-servicios.sh [mysql]
set -e
cd "$(dirname "$0")"
PERFIL=${1:-default}
mvn -q -DskipTests install
mkdir -p logs
for svc in usuarios-service eventos-service oportunidades-service; do
  echo "Iniciando $svc..."
  (cd "$svc" && mvn -q spring-boot:run -Dspring-boot.run.profiles="$PERFIL" > "../logs/$svc.log" 2>&1 &)
done
echo "Puertos: usuarios 8081 | eventos 8082 | oportunidades 8083. Logs en ./logs"
