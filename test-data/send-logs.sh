#!/bin/bash

# Event-Driven Log Management System - Test Log Generator
# Bu script, sisteme örnek log verileri göndererek test etmenizi sağlar

API_KEY="my-secret-api-key-12345"
COLLECTOR_URL="http://localhost:8081/api/logs"

# Renkli output için
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo -e "${GREEN}========================================${NC}"
echo -e "${GREEN}Event-Driven Log System - Test Data${NC}"
echo -e "${GREEN}========================================${NC}\n"

# Collector service'in hazır olup olmadığını kontrol et
echo -e "${YELLOW}Checking collector service...${NC}"
if ! curl -s -f -H "X-API-KEY: $API_KEY" http://localhost:8081/actuator/health > /dev/null 2>&1; then
    echo -e "${RED}Error: Collector service is not running!${NC}"
    echo -e "${YELLOW}Please start services with: docker-compose up -d${NC}"
    exit 1
fi
echo -e "${GREEN}✓ Collector service is running${NC}\n"

# Test verileri
APPLICATIONS=("auth-service" "payment-service" "order-service" "notification-service" "inventory-service")
LEVELS=("INFO" "INFO" "INFO" "WARN" "WARN" "ERROR")  # INFO daha fazla
MESSAGES=(
  "Request processed successfully"
  "User authentication completed"
  "Payment transaction completed"
  "Order created successfully"
  "High response time detected"
  "Database connection slow"
  "API rate limit approaching"
  "Cache miss - fetching from database"
  "Database connection timeout"
  "Service unavailable"
  "Invalid request parameters"
  "External API call failed"
  "Memory usage high"
  "Disk space low warning"
)
ENVIRONMENTS=("production" "production" "production" "staging")

LOG_COUNT=${1:-50}  # Default 50 logs, parametre olarak verilebilir

echo -e "${YELLOW}Sending $LOG_COUNT log entries...${NC}\n"

SUCCESS_COUNT=0
FAIL_COUNT=0

for i in $(seq 1 $LOG_COUNT); do
  # Random değerler seç
  APP=${APPLICATIONS[$RANDOM % ${#APPLICATIONS[@]}]}
  LEVEL=${LEVELS[$RANDOM % ${#LEVELS[@]}]}
  MESSAGE=${MESSAGES[$RANDOM % ${#MESSAGES[@]}]}
  ENV=${ENVIRONMENTS[$RANDOM % ${#ENVIRONMENTS[@]}]}
  
  # Timestamp oluştur
  TIMESTAMP=$(date -u +"%Y-%m-%dT%H:%M:%SZ")
  
  # Log gönder
  RESPONSE=$(curl -s -w "\n%{http_code}" -X POST $COLLECTOR_URL \
    -H "X-API-KEY: $API_KEY" \
    -H "Content-Type: application/json" \
    -d "{
      \"application\": \"$APP\",
      \"level\": \"$LEVEL\",
      \"message\": \"$MESSAGE - Request #$i\",
      \"timestamp\": \"$TIMESTAMP\",
      \"traceId\": \"trace-$i\",
      \"host\": \"app-server-$(($RANDOM % 5 + 1))\",
      \"environment\": \"$ENV\",
      \"version\": \"1.0.$((RANDOM % 10))\"
    }")
  
  HTTP_CODE=$(echo "$RESPONSE" | tail -n 1)
  
  if [ "$HTTP_CODE" -eq 202 ]; then
    SUCCESS_COUNT=$((SUCCESS_COUNT + 1))
    echo -e "${GREEN}[$i/$LOG_COUNT]${NC} Sent: $APP | $LEVEL | $MESSAGE"
  else
    FAIL_COUNT=$((FAIL_COUNT + 1))
    echo -e "${RED}[$i/$LOG_COUNT]${NC} Failed: HTTP $HTTP_CODE"
  fi
  
  # Her 10 logda bir kısa pause
  if [ $((i % 10)) -eq 0 ]; then
    echo -e "${YELLOW}Progress: $i/$LOG_COUNT logs sent...${NC}"
    sleep 0.5
  fi
done

echo -e "\n${GREEN}========================================${NC}"
echo -e "${GREEN}Summary:${NC}"
echo -e "${GREEN}  ✓ Success: $SUCCESS_COUNT${NC}"
if [ $FAIL_COUNT -gt 0 ]; then
  echo -e "${RED}  ✗ Failed: $FAIL_COUNT${NC}"
fi
echo -e "${GREEN}========================================${NC}\n"

echo -e "${YELLOW}Tip: Wait a few seconds for processing, then search logs at:${NC}"
echo -e "${YELLOW}http://localhost:8083/api/search${NC}"
echo -e "${YELLOW}(Don't forget to login first!)${NC}\n"

# Processor'ın işlemesi için kısa bir bekleme
echo -e "${YELLOW}Waiting 5 seconds for log processing...${NC}"
sleep 5

# Elasticsearch'te log sayısını kontrol et
echo -e "${YELLOW}Checking Elasticsearch...${NC}"
ES_COUNT=$(curl -s http://localhost:9200/logs/_count | grep -o '"count":[0-9]*' | grep -o '[0-9]*')
if [ ! -z "$ES_COUNT" ]; then
  echo -e "${GREEN}✓ Total logs in Elasticsearch: $ES_COUNT${NC}\n"
else
  echo -e "${YELLOW}⚠ Could not retrieve log count from Elasticsearch${NC}\n"
fi

echo -e "${GREEN}Done!${NC}"


