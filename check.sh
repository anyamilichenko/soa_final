#!/bin/bash
echo "=== ПРАВИЛЬНАЯ ПРОВЕРКА ==="

echo "1. Статусы контейнеров:"
sudo docker ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"

echo ""
echo "2. Проверка health endpoints:"
echo "Service A через HAProxy:"
curl -s -o /dev/null -w "HTTP код: %{http_code}\n" http://localhost:8080/actuator/health

echo ""
echo "Service B через HAProxy:"
curl -s -o /dev/null -w "HTTP код: %{http_code}\n" http://localhost:8081/actuator/health

echo ""
echo "3. Проверка напрямую в контейнерах:"
echo "service-a-1: $(sudo docker exec service-a-1 curl -s http://localhost:8080/actuator/health 2>/dev/null | grep -o '"status":"[^"]*"' || echo 'недоступен')"
echo "service-a-2: $(sudo docker exec service-a-2 curl -s http://localhost:8082/actuator/health 2>/dev/null | grep -o '"status":"[^"]*"' || echo 'недоступен')"
echo "service-b-web-1: $(sudo docker exec service-b-web-1 curl -s http://localhost:8081/actuator/health 2>/dev/null | grep -o '"status":"[^"]*"' || echo 'недоступен')"
echo "service-b-web-2: $(sudo docker exec service-b-web-2 curl -s http://localhost:8081/actuator/health 2>/dev/null | grep -o '"status":"[^"]*"' || echo 'недоступен')"

echo ""
echo "4. Проверка Consul:"
curl -s http://localhost:8500/v1/agent/services | jq '.[].Service' | sort | uniq -c

echo ""
echo "5. Проверка HAProxy статуса серверов:"
echo "Откройте в браузере: http://localhost:8404/stats"