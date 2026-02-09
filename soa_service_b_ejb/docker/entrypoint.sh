#!/usr/bin/env bash
set -euo pipefail

JBOSS_HOME="/opt/jboss/wildfly"

export JAVA_OPTS="${JAVA_OPTS:-} -Djboss.bind.address=0.0.0.0 -Djboss.bind.address.management=0.0.0.0"
export JAVA_OPTS="${JAVA_OPTS} -DSERVICE_A_URL=${SERVICE_A_URL:-http://haproxy:8080}"
export EJB_POOL_MAX_SIZE="${EJB_POOL_MAX_SIZE:-30}"

echo "[entrypoint] Creating EJB user for remote access..."
"$JBOSS_HOME/bin/add-user.sh" -a -u ejbuser -p ejbpass123 -s

echo "[entrypoint] Configuring WildFly EJB pool and settings..."

# Создаем CLI скрипт для настройки
cat > /tmp/configure-ejb-pool.cli <<'CLI_SCRIPT'
embed-server --std-out=echo --server-config=standalone.xml

# Создание настраиваемого пула для EJB
if (outcome != success) of /subsystem=ejb3/strict-max-bean-instance-pool=directory-pool:read-resource
  /subsystem=ejb3/strict-max-bean-instance-pool=directory-pool:add(max-pool-size=${env.EJB_POOL_MAX_SIZE:30}, timeout=5, timeout-unit=MINUTES)
end-if

# Настройка статистики EJB
/subsystem=ejb3:write-attribute(name=enable-statistics,value=true)

# Включение HTTP-invoker для remote EJB
if (outcome != success) of /subsystem=undertow/server=default-server/host=default-host/setting=http-invoker:read-resource
  /subsystem=undertow/server=default-server/host=default-host/setting=http-invoker:add()
end-if

# Настройка логирования
/subsystem=logging/console-handler=CONSOLE:write-attribute(name=level,value=INFO)

stop-embedded-server
CLI_SCRIPT

"$JBOSS_HOME/bin/jboss-cli.sh" --file=/tmp/configure-ejb-pool.cli
rm -f /tmp/configure-ejb-pool.cli

echo "[entrypoint] Starting WildFly with EJB support..."
exec "$JBOSS_HOME/bin/standalone.sh" -b 0.0.0.0 -bmanagement 0.0.0.0