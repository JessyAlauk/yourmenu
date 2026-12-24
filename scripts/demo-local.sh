#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "${BASH_SOURCE[0]}")/.."
compose=(docker compose -p mesa-no-ponto-demo -f compose.demo.yml)
pids=()

cleanup() {
  for pid in "${pids[@]}"; do
    kill "$pid" 2>/dev/null || true
  done
  wait || true
}
trap cleanup EXIT
trap 'exit 130' INT
trap 'exit 143' TERM

for command in docker java npm curl; do
  command -v "$command" >/dev/null || { printf 'Ferramenta ausente: %s\n' "$command" >&2; exit 1; }
done

for port in 8081 8082 4200; do
  if (echo >/dev/tcp/127.0.0.1/"$port") 2>/dev/null; then
    printf 'Encerre o processo local na porta %s antes de iniciar a demonstração.\n' "$port" >&2
    exit 1
  fi
done

"${compose[@]}" up -d --wait --wait-timeout 180
for topic in yourmenu.kitchen.order-submitted.v2 yourmenu.kitchen.order-progress.v2; do
  for name in "$topic" "$topic.DLT"; do
    "${compose[@]}" exec -T broker /opt/kafka/bin/kafka-topics.sh \
      --bootstrap-server broker:29092 --create --if-not-exists \
      --topic "$name" --partitions 3 --replication-factor 1
  done
done

common=(env -i "PATH=$PATH" "HOME=$HOME"
  "JAVA_HOME=${JAVA_HOME:-}" "GRADLE_USER_HOME=${GRADLE_USER_HOME:-$HOME/.gradle}"
  SPRING_PROFILES_ACTIVE=api-docs KAFKA_BOOTSTRAP_SERVERS=127.0.0.1:19093
  KITCHEN_SERVICE_BEARER=mesa-demo-local-only)
(
  cd kitchen-service
  exec "${common[@]}" KITCHEN_DB_URL=jdbc:postgresql://127.0.0.1:15434/mesa_demo_kitchen \
    KITCHEN_DB_USER=mesa_demo KITCHEN_DB_PASSWORD=mesa_demo_local ./gradlew --no-daemon bootRun
) &
pids+=("$!")
(
  cd order-service
  exec "${common[@]}" ORDER_DB_URL=jdbc:postgresql://127.0.0.1:15433/mesa_demo_order \
    ORDER_DB_USER=mesa_demo ORDER_DB_PASSWORD=mesa_demo_local ./gradlew --no-daemon bootRun
) &
pids+=("$!")

for port in 8081 8082; do
  online=false
  for ((attempt = 0; attempt < 120; attempt++)); do
    if curl -fsS -o /dev/null --max-time 2 "http://127.0.0.1:$port/v3/api-docs"; then
      online=true
      break
    fi
    sleep 1
  done
  if [[ $online != true ]]; then
    printf 'A API local da porta %s não iniciou. Consulte o log acima.\n' "$port" >&2
    exit 1
  fi
done

"${compose[@]}" exec -T order-db psql -v ON_ERROR_STOP=1 -U mesa_demo -d mesa_demo_order < scripts/demo-data.sql
(
  cd frontend
  npm ci
  NG_CLI_ANALYTICS=false exec npm start -- --host 127.0.0.1
) &
pids+=("$!")
printf 'Demonstração local: http://localhost:4200\n'
wait -n "${pids[@]}"
