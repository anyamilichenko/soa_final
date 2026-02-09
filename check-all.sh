#!/bin/bash

echo "=== ПОЛНАЯ ПРОВЕРКА SOA ЛАБОРАТОРНОЙ ==="
echo ""

# 1. Проверка Consul
echo "1. Проверка Consul (Service Discovery)..."
curl -s -o /dev/null -w "%{http_code}" http://localhost:8500
if [ $? -eq 0 ]; then
    echo "   ✅ Consul доступен на http://localhost:8500"
    echo "   Зарегистрированные сервисы:"
    curl -s http://localhost:8500/v1/agent/services | python3 -m json.tool | grep "Service" || echo "   Нет зарегистрированных сервисов"
else
    echo "   ❌ Consul недоступен"
fi
echo ""

# 2. Проверка PostgreSQL
echo "2. Проверка PostgreSQL..."
docker-compose exec -T postgres pg_isready -U app -d appdb > /dev/null 2>&1
if [ $? -eq 0 ]; then
    echo "   ✅ PostgreSQL работает"
    echo "   Таблицы в базе данных:"
    sudo docker-compose exec -T postgres psql -U app -d appdb -c "\dt" 2>/dev/null || echo "   Не удалось подключиться к БД"
else
    echo "   ❌ PostgreSQL не работает"
fi
echo ""

# 3. Проверка HAProxy
echo "3. Проверка HAProxy..."
curl -s -o /dev/null -w "%{http_code}" http://localhost:8404
if [ $? -eq 0 ]; then
    echo "   ✅ HAProxy статистика доступна на http://localhost:8404 (admin/admin)"
else
    echo "   ❌ HAProxy недоступен"
fi
echo ""

# 4. Проверка Service A через HAProxy
echo "4. Проверка Service A (Dragons API)..."
RESPONSE=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8080/dragons)
if [ "$RESPONSE" = "200" ] || [ "$RESPONSE" = "404" ] || [ "$RESPONSE" = "401" ]; then
    echo "   ✅ Service A отвечает (HTTP код: $RESPONSE)"
    echo "   Попробуем получить список драконов:"
    curl -s http://localhost:8080/dragons | head -20
else
    echo "   ❌ Service A не отвечает (HTTP код: $RESPONSE)"
    echo "   Проверка прямого доступа к контейнерам:"
    sudo docker-compose exec service-a-1 curl -s http://localhost:8218/actuator/health || echo "   service-a-1 недоступен"
    sudo docker-compose exec service-a-2 curl -s http://localhost:8219/actuator/health || echo "   service-a-2 недоступен"
fi
echo ""

# 5. Проверка Service B через HAProxy
echo "5. Проверка Service B (Killer API)..."
RESPONSE_B=$(curl -s -o /dev/null -w "%{http_code}" http://localhost:8081/killer/)
if [ "$RESPONSE_B" = "200" ] || [ "$RESPONSE_B" = "404" ] || [ "$RESPONSE_B" = "401" ]; then
    echo "   ✅ Service B отвечает (HTTP код: $RESPONSE_B)"
    echo "   Тестовый запрос:"
    curl -s http://localhost:8081/killer/ | head -5
else
    echo "   ❌ Service B не отвечает (HTTP код: $RESPONSE_B)"
fi
echo ""

# 6. Проверка балансировки
echo "6. Проверка балансировки нагрузки..."
echo "   Сделаем 5 запросов к Service A:"
for i in {1..5}; do
    echo -n "   Запрос $i: "
    curl -s http://localhost:8080/dragons 2>/dev/null | grep -o "Service-A-[0-9]" | head -1 || echo "Нет ответа"
done
echo ""

# 7. Проверка EJB контейнеров
echo "7. Проверка EJB контейнеров..."
    docker-compose exec service-b-ejb-1 curl -s http://localhost:8080/ 2>/dev/null | head -1 && echo "   ✅ service-b-ejb-1 работает" || echo "   ❌ service-b-ejb-1 не отвечает"
    docker-compose exec service-b-ejb-2 curl -s http://localhost:8081/ 2>/dev/null | head -1 && echo "   ✅ service-b-ejb-2 работает" || echo "   ❌ service-b-ejb-2 не отвечает"
echo ""

# 8. Проверка веб-контейнеров
echo "8. Проверка веб-контейнеров..."
    docker-compose exec service-b-web-1 curl -s http://localhost:8082/ 2>/dev/null | head -1 && echo "   ✅ service-b-web-1 работает" || echo "   ❌ service-b-web-1 не отвечает"
    docker-compose exec service-b-web-2 curl -s http://localhost:8083/ 2>/dev/null | head -1 && echo "   ✅ service-b-web-2 работает" || echo "   ❌ service-b-web-2 не отвечает"
echo ""

echo "=== ИТОГОВАЯ СВОДКА ==="
echo "Если все пункты отмечены ✅ - лабораторная работает!"
echo ""
echo "Для дальнейшего тестирования:"
echo "1. Consul UI: http://localhost:8500"
echo "2. HAProxy Stats: http://localhost:8404 (admin/admin)"
echo "3. Service A API: http://localhost:8080/dragons"
echo "4. Service B API: http://localhost:8081/killer/"