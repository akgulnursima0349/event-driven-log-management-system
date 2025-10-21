# Event-Driven Log Management System

Event-driven mimaride çalışan, üretim seviyesinde bir Spring Boot log yönetim sistemi. Kafka, Elasticsearch ve JWT tabanlı güvenlik ile tam çalışır durumda.

## 🏗️ Mimari

Bu proje **event-driven (olay güdümlü)** bir mimari kullanır:

```
Log Kaynakları → Collector Service → Kafka → Processor Service → Elasticsearch
                                                                        ↓
                                               Search Service ← Elasticsearch
```

## 📦 Modüller

### 1. **common-lib**
- Ortak DTO'lar (LogEntryDto, ApiResponse, SearchRequest, vb.)
- Sabitler (KafkaConstants, LogLevel enum)
- Exception sınıfları (ValidationException, UnauthorizedException)

### 2. **collector-service** (Port: 8081)
- REST API ile log kayıtlarını JSON formatında alır
- API Key tabanlı güvenlik (X-API-KEY header)
- Logları Kafka'ya asenkron olarak gönderir
- Spring Boot Actuator ile monitoring

### 3. **processor-service** (Port: 8082)
- Kafka consumer olarak `logs-topic`'i dinler
- DEBUG ve TRACE seviyesindeki logları filtreler
- Logları Elasticsearch'e kaydeder
- Asenkron işleme

### 4. **search-service** (Port: 8083)
- Elasticsearch'te log arama API'si
- JWT tabanlı kimlik doğrulama
- `/auth/login` ve `/auth/register` endpoint'leri
- Gelişmiş arama filtreleri

## 🛠️ Teknoloji Yığını

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Kafka** - Event streaming
- **Spring Data Elasticsearch** - Log storage ve arama
- **Spring Security** - API Key ve JWT güvenliği
- **Spring Actuator** - Health checks ve metrics
- **Micrometer + Prometheus** - Monitoring
- **Lombok** - Boilerplate kod azaltma
- **Docker & Docker Compose** - Containerization
- **Elasticsearch 8.11.0** - Log storage
- **Kibana 8.11.0** - Log görselleştirme
- **Kafka 7.5.0** - Message broker

## 🚀 Kurulum ve Çalıştırma

### Ön Gereksinimler

- Java 17 veya üzeri
- Maven 3.6+
- Docker ve Docker Compose

### 1. Projeyi Klonlayın

```bash
git clone <repository-url>
cd event-driven-log-system
```

### 2. Tüm Servisleri Başlatın (Docker Compose)

```bash
# Tüm infrastructure ve uygulamaları başlat
docker-compose up -d

# Logları izle
docker-compose logs -f

# Servislerin durumunu kontrol et
docker-compose ps
```

**Başlatılan Servisler:**
- Zookeeper (Port: 2181)
- Kafka (Port: 9092)
- Elasticsearch (Port: 9200)
- Kibana (Port: 5601)
- Prometheus (Port: 9090)
- Collector Service (Port: 8081)
- Processor Service (Port: 8082)
- Search Service (Port: 8083)

### 3. Manuel Çalıştırma (Alternatif)

Infrastructure servislerini başlatın:

```bash
docker-compose up -d zookeeper kafka elasticsearch kibana
```

Spring Boot uygulamalarını manuel olarak çalıştırın:

```bash
# Terminal 1 - Common lib'i yükle
mvn clean install -pl common-lib

# Terminal 2 - Collector Service
cd collector-service
mvn spring-boot:run

# Terminal 3 - Processor Service
cd processor-service
mvn spring-boot:run

# Terminal 4 - Search Service
cd search-service
mvn spring-boot:run
```

## 📝 API Kullanımı

### Collector Service - Log Gönderme

**Endpoint:** `POST http://localhost:8081/api/logs`

**Headers:**
```
X-API-KEY: my-secret-api-key-12345
Content-Type: application/json
```

**Request Body:**
```json
{
  "application": "auth-service",
  "level": "ERROR",
  "message": "User authentication failed - invalid credentials",
  "timestamp": "2025-10-20T12:34:56Z",
  "traceId": "trace-123456",
  "host": "app-server-01",
  "environment": "production"
}
```

**Response (202 Accepted):**
```json
{
  "success": true,
  "message": "Log accepted for processing",
  "data": "generated-log-id",
  "timestamp": "2025-10-20T12:34:56"
}
```

### Search Service - Kullanıcı Kaydı

**Endpoint:** `POST http://localhost:8083/auth/register`

**Request Body:**
```json
{
  "username": "testuser",
  "password": "test123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Registration successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "type": "Bearer",
    "username": "testuser",
    "expiresIn": 86400
  }
}
```

### Search Service - Giriş

**Endpoint:** `POST http://localhost:8083/auth/login`

**Request Body:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Varsayılan Kullanıcılar:**
- Username: `admin`, Password: `admin123`
- Username: `user`, Password: `user123`

### Search Service - Log Arama

**Endpoint:** `GET http://localhost:8083/api/search`

**Headers:**
```
Authorization: Bearer <jwt-token>
```

**Query Parameters:**
```
application=auth-service
level=ERROR
page=0
size=20
```

**Tam Örnek:**
```bash
curl -X GET "http://localhost:8083/api/search?application=auth-service&level=ERROR&page=0&size=10" \
  -H "Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
```

**Response:**
```json
{
  "success": true,
  "data": {
    "logs": [
      {
        "id": "log-id-123",
        "application": "auth-service",
        "level": "ERROR",
        "message": "User authentication failed",
        "timestamp": "2025-10-20T12:34:56",
        "traceId": "trace-123456"
      }
    ],
    "totalElements": 45,
    "totalPages": 5,
    "currentPage": 0,
    "pageSize": 10
  }
}
```

**Gelişmiş Arama (POST):**

```bash
curl -X POST http://localhost:8083/api/search \
  -H "Authorization: Bearer <token>" \
  -H "Content-Type: application/json" \
  -d '{
    "application": "auth-service",
    "level": "ERROR",
    "startTime": "2025-10-20T00:00:00Z",
    "endTime": "2025-10-20T23:59:59Z",
    "environment": "production",
    "page": 0,
    "size": 20
  }'
```

## 🧪 Test Senaryoları

### 1. Tam Sistem Testi

```bash
# 1. Login ve token al
TOKEN=$(curl -s -X POST http://localhost:8083/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | jq -r '.data.token')

# 2. Log gönder
curl -X POST http://localhost:8081/api/logs \
  -H "X-API-KEY: my-secret-api-key-12345" \
  -H "Content-Type: application/json" \
  -d '{
    "application": "payment-service",
    "level": "ERROR",
    "message": "Payment processing failed - timeout",
    "timestamp": "2025-10-20T15:30:00Z",
    "traceId": "pay-trace-001",
    "environment": "production"
  }'

# 3. Birkaç saniye bekle (processing için)
sleep 5

# 4. Logu ara
curl -X GET "http://localhost:8083/api/search?application=payment-service&level=ERROR" \
  -H "Authorization: Bearer $TOKEN"
```

### 2. Bulk Log Gönderme Scripti

`test-data/send-logs.sh` dosyasını oluşturun:

```bash
#!/bin/bash

API_KEY="my-secret-api-key-12345"
COLLECTOR_URL="http://localhost:8081/api/logs"

APPLICATIONS=("auth-service" "payment-service" "order-service" "notification-service")
LEVELS=("INFO" "WARN" "ERROR")
MESSAGES=(
  "Request processed successfully"
  "High response time detected"
  "Database connection timeout"
  "Invalid request parameters"
  "Service unavailable"
)

for i in {1..50}; do
  APP=${APPLICATIONS[$RANDOM % ${#APPLICATIONS[@]}]}
  LEVEL=${LEVELS[$RANDOM % ${#LEVELS[@]}]}
  MESSAGE=${MESSAGES[$RANDOM % ${#MESSAGES[@]}]}
  
  curl -X POST $COLLECTOR_URL \
    -H "X-API-KEY: $API_KEY" \
    -H "Content-Type: application/json" \
    -d "{
      \"application\": \"$APP\",
      \"level\": \"$LEVEL\",
      \"message\": \"$MESSAGE - Request #$i\",
      \"timestamp\": \"$(date -u +%Y-%m-%dT%H:%M:%SZ)\",
      \"traceId\": \"trace-$i\",
      \"environment\": \"production\"
    }" &
  
  if [ $((i % 10)) -eq 0 ]; then
    wait
    echo "Sent $i logs..."
  fi
done

wait
echo "All logs sent!"
```

Çalıştırın:
```bash
chmod +x test-data/send-logs.sh
./test-data/send-logs.sh
```

## 📊 Monitoring

### Actuator Endpoints

**Collector Service:**
- Health: http://localhost:8081/actuator/health
- Metrics: http://localhost:8081/actuator/metrics
- Prometheus: http://localhost:8081/actuator/prometheus

**Processor Service:**
- Health: http://localhost:8082/actuator/health
- Metrics: http://localhost:8082/actuator/metrics
- Prometheus: http://localhost:8082/actuator/prometheus

**Search Service:**
- Health: http://localhost:8083/actuator/health
- Metrics: http://localhost:8083/actuator/metrics
- Prometheus: http://localhost:8083/actuator/prometheus

### Prometheus

Prometheus Dashboard: http://localhost:9090

### Kibana

Kibana Dashboard: http://localhost:5601

**Elasticsearch'te log index'ini görüntüle:**
1. Kibana'ya giriş yap
2. Management → Stack Management → Index Patterns
3. "logs" index'ini oluştur
4. Discover sekmesinde logları görüntüle

### Kafka Topics

Kafka topic'lerini kontrol et:

```bash
docker exec -it kafka kafka-topics --list --bootstrap-server localhost:9092
```

Topic içeriğini görüntüle:

```bash
docker exec -it kafka kafka-console-consumer \
  --bootstrap-server localhost:9092 \
  --topic logs-topic \
  --from-beginning
```

## 🔒 Güvenlik

### Collector Service - API Key

API Key header ile korunur:
```
X-API-KEY: my-secret-api-key-12345
```

**Yeni API Key ayarlama:**
```yaml
# collector-service/src/main/resources/application.yml
api:
  security:
    api-key: your-new-secret-api-key
```

### Search Service - JWT

JWT token tabanlı kimlik doğrulama kullanır.

**JWT Secret değiştirme:**
```yaml
# search-service/src/main/resources/application.yml
jwt:
  secret: your-very-long-secret-key-min-256-bits
  expiration: 86400000  # 24 saat
```

## 🐛 Sorun Giderme

### Kafka Connection Hatası

```bash
# Kafka'nın çalıştığından emin olun
docker-compose ps kafka

# Kafka loglarını kontrol edin
docker-compose logs kafka
```

### Elasticsearch Connection Hatası

```bash
# Elasticsearch'ün çalıştığından emin olun
curl http://localhost:9200

# Health check
curl http://localhost:9200/_cluster/health
```

### Servisleri Yeniden Başlatma

```bash
# Tüm servisleri durdur ve temizle
docker-compose down -v

# Yeniden başlat
docker-compose up -d
```

### Log Seviyesini Artırma

```yaml
# application.yml
logging:
  level:
    com.eventdriven.log: DEBUG
    org.springframework.kafka: DEBUG
    org.elasticsearch: DEBUG
```

## 📁 Proje Yapısı

```
event-driven-log-system/
├── common-lib/                 # Ortak kütüphane
│   └── src/main/java/com/eventdriven/log/common/
│       ├── dto/               # DTO'lar
│       ├── constants/         # Sabitler
│       └── exception/         # Exception sınıfları
├── collector-service/          # Log toplama servisi
│   └── src/main/java/com/eventdriven/log/collector/
│       ├── config/            # Konfigürasyonlar
│       ├── controller/        # REST Controllers
│       ├── service/           # Business logic
│       ├── security/          # API Key filter
│       └── exception/         # Exception handlers
├── processor-service/          # Log işleme servisi
│   └── src/main/java/com/eventdriven/log/processor/
│       ├── config/            # Kafka & Elasticsearch config
│       ├── model/             # Domain models
│       ├── repository/        # Elasticsearch repository
│       ├── service/           # Processing logic
│       └── listener/          # Kafka listeners
├── search-service/            # Log arama servisi
│   └── src/main/java/com/eventdriven/log/search/
│       ├── config/            # Security & Elasticsearch config
│       ├── controller/        # REST Controllers
│       ├── service/           # Business logic
│       ├── repository/        # Elasticsearch repository
│       ├── model/             # Domain models
│       ├── security/          # JWT implementation
│       └── exception/         # Exception handlers
├── docker-compose.yml          # Docker orchestration
├── prometheus.yml              # Prometheus config
└── README.md                   # Bu dosya
```

## 🎯 Özellikler

✅ **Event-Driven Architecture** - Kafka ile asenkron mesajlaşma  
✅ **Multi-Module Maven** - Modüler ve yeniden kullanılabilir yapı  
✅ **API Key Authentication** - Collector service için güvenlik  
✅ **JWT Authentication** - Search service için token tabanlı güvenlik  
✅ **Elasticsearch Integration** - Yüksek performanslı log storage  
✅ **Kafka Streaming** - Ölçeklenebilir event streaming  
✅ **Log Filtering** - DEBUG/TRACE seviyesinde otomatik filtreleme  
✅ **Monitoring** - Actuator + Prometheus + Kibana  
✅ **Docker Support** - Tam containerized ortam  
✅ **Production Ready** - Hata yönetimi, validation, logging  
✅ **RESTful API** - Standart HTTP/JSON endpoint'ler  
✅ **Health Checks** - Tüm servislerde health endpoint'ler  

## 📚 Ek Kaynaklar

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [Apache Kafka Documentation](https://kafka.apache.org/documentation/)
- [Elasticsearch Guide](https://www.elastic.co/guide/en/elasticsearch/reference/current/index.html)
- [Spring Security](https://spring.io/projects/spring-security)

## 📄 Lisans

Bu proje MIT lisansı altında lisanslanmıştır.

## 👥 Katkıda Bulunma

1. Fork edin
2. Feature branch oluşturun (`git checkout -b feature/amazing-feature`)
3. Commit edin (`git commit -m 'Add some amazing feature'`)
4. Push edin (`git push origin feature/amazing-feature`)
5. Pull Request oluşturun

---

**Geliştirici:** Event-Driven Log Management System  
**Versiyon:** 1.0.0  
**Son Güncelleme:** Ekim 2025


