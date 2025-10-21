#!/bin/bash

# Event-Driven Log Management System - cURL Examples
# Bu script, tüm API endpoint'lerini test etmek için örnek cURL komutlarını içerir

echo "================================================"
echo "Event-Driven Log System - cURL Test Examples"
echo "================================================"
echo ""

# Renkli output
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

# ========================================
# 1. COLLECTOR SERVICE TESTS
# ========================================

echo -e "${GREEN}[1] Testing Collector Service - Health Check${NC}"
curl -X GET http://localhost:8081/actuator/health
echo -e "\n"

echo -e "${GREEN}[2] Sending Log - INFO Level${NC}"
curl -X POST http://localhost:8081/api/logs \
  -H "X-API-KEY: my-secret-api-key-12345" \
  -H "Content-Type: application/json" \
  -d '{
    "application": "auth-service",
    "level": "INFO",
    "message": "User login successful",
    "timestamp": "2025-10-20T12:00:00Z",
    "traceId": "trace-001"
  }'
echo -e "\n"

echo -e "${GREEN}[3] Sending Log - ERROR Level${NC}"
curl -X POST http://localhost:8081/api/logs \
  -H "X-API-KEY: my-secret-api-key-12345" \
  -H "Content-Type: application/json" \
  -d '{
    "application": "payment-service",
    "level": "ERROR",
    "message": "Payment processing failed - timeout",
    "timestamp": "2025-10-20T12:05:00Z",
    "traceId": "trace-002",
    "environment": "production"
  }'
echo -e "\n"

# ========================================
# 2. SEARCH SERVICE - AUTHENTICATION
# ========================================

echo -e "${GREEN}[4] Registering New User${NC}"
curl -X POST http://localhost:8083/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "test123"
  }'
echo -e "\n"

echo -e "${GREEN}[5] Login - Getting JWT Token${NC}"
LOGIN_RESPONSE=$(curl -s -X POST http://localhost:8083/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }')
echo $LOGIN_RESPONSE
echo -e "\n"

# Token'ı extract et (jq varsa)
if command -v jq &> /dev/null; then
  TOKEN=$(echo $LOGIN_RESPONSE | jq -r '.data.token')
  echo -e "${YELLOW}JWT Token extracted: $TOKEN${NC}"
  echo -e "\n"
else
  echo -e "${YELLOW}Warning: jq not found. Install jq to auto-extract token${NC}"
  echo -e "${YELLOW}Please extract token manually from above response${NC}"
  echo -e "\n"
  
  # Manual token input
  echo -e "${YELLOW}Enter JWT token manually:${NC}"
  read TOKEN
fi

# ========================================
# 3. SEARCH SERVICE - LOG SEARCH
# ========================================

echo -e "${GREEN}[6] Waiting 5 seconds for log processing...${NC}"
sleep 5
echo -e "\n"

echo -e "${GREEN}[7] Search All Logs${NC}"
curl -X GET "http://localhost:8083/api/search?page=0&size=10" \
  -H "Authorization: Bearer $TOKEN"
echo -e "\n"

echo -e "${GREEN}[8] Search by Application${NC}"
curl -X GET "http://localhost:8083/api/search?application=payment-service" \
  -H "Authorization: Bearer $TOKEN"
echo -e "\n"

echo -e "${GREEN}[9] Search by Level (ERROR)${NC}"
curl -X GET "http://localhost:8083/api/search?level=ERROR" \
  -H "Authorization: Bearer $TOKEN"
echo -e "\n"

echo -e "${GREEN}[10] Search by Application and Level${NC}"
curl -X GET "http://localhost:8083/api/search?application=payment-service&level=ERROR" \
  -H "Authorization: Bearer $TOKEN"
echo -e "\n"

echo -e "${GREEN}[11] Advanced Search with POST${NC}"
curl -X POST http://localhost:8083/api/search \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "application": "payment-service",
    "level": "ERROR",
    "environment": "production",
    "page": 0,
    "size": 20
  }'
echo -e "\n"

# ========================================
# 4. ELASTICSEARCH DIRECT
# ========================================

echo -e "${GREEN}[12] Elasticsearch Health${NC}"
curl -X GET http://localhost:9200/_cluster/health
echo -e "\n"

echo -e "${GREEN}[13] Count Logs in Elasticsearch${NC}"
curl -X GET http://localhost:9200/logs/_count
echo -e "\n"

# ========================================
# 5. MONITORING
# ========================================

echo -e "${GREEN}[14] Processor Service Health${NC}"
curl -X GET http://localhost:8082/actuator/health
echo -e "\n"

echo -e "${GREEN}[15] Collector Service Metrics${NC}"
curl -X GET http://localhost:8081/actuator/metrics
echo -e "\n"

echo "================================================"
echo "All tests completed!"
echo "================================================"


