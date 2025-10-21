# 🔨 Build Kılavuzu

Event-Driven Log Management System için detaylı build ve deployment rehberi.

## 📋 Sistem Gereksinimleri

- **Java**: 17 veya üzeri
- **Maven**: 3.6+ (veya Maven Wrapper kullanın)
- **Docker**: 20.10+ (opsiyonel)
- **Docker Compose**: 2.0+ (opsiyonel)
- **RAM**: Minimum 8GB (Docker kullanımı için 16GB önerilir)
- **Disk**: Minimum 10GB boş alan

## 🛠️ Adım Adım Build

### 1. Repository'yi Klonlayın veya İndirin

```bash
git clone <repository-url>
cd event-driven-log-system
```

### 2. Maven Wrapper'ı Hazır Hale Getirin (Gerekirse)

Windows:
```cmd
mvnw.cmd --version
```

Linux/Mac:
```bash
chmod +x mvnw
./mvnw --version
```

### 3. Tüm Projeyi Build Edin

```bash
# Windows
mvnw.cmd clean install

# Linux/Mac
./mvnw clean install
```

**Beklenen Çıktı:**
```
[INFO] Reactor Summary:
[INFO] 
[INFO] Event-Driven Log Management System ........ SUCCESS
[INFO] Common Library ............................ SUCCESS
[INFO] Collector Service ......................... SUCCESS
[INFO] Processor Service ......................... SUCCESS
[INFO] Search Service ............................ SUCCESS
[INFO] BUILD SUCCESS
```

### 4. Sadece Belirli Bir Modülü Build Etme

```bash
# Sadece common-lib
./mvnw clean install -pl common-lib

# Sadece collector-service (common-lib'e bağımlı)
./mvnw clean install -pl common-lib,collector-service -am

# Test'leri atlayarak build
./mvnw clean install -DskipTests
```

## 🐳 Docker ile Build

### Docker Image'larını Oluşturma

```bash
# Tüm servisleri build et
docker-compose build

# Sadece bir servisi build et
docker-compose build collector-service
```

### Servisleri Başlatma

```bash
# Tüm servisleri başlat (infrastructure + uygulamalar)
docker-compose up -d

# Sadece infrastructure servisleri başlat
docker-compose up -d zookeeper kafka elasticsearch kibana

# Logları izle
docker-compose logs -f

# Sadece bir servisin logunu izle
docker-compose logs -f collector-service
```

### Servisleri Durdurma ve Temizleme

```bash
# Servisleri durdur
docker-compose stop

# Servisleri durdur ve container'ları sil
docker-compose down

# Servisleri durdur ve volume'leri de sil (VERİLER SİLİNİR!)
docker-compose down -v

# Build cache'i temizle
docker-compose build --no-cache
```

## 🚀 Manuel Çalıştırma (Docker Olmadan)

### 1. Infrastructure Servisleri

Yerel olarak çalışan Kafka, Zookeeper ve Elasticsearch gerekir.

#### Docker ile Infrastructure

```bash
# Sadece infrastructure servisleri başlat
docker-compose up -d zookeeper kafka elasticsearch kibana prometheus
```

#### Manuel Kurulum

**Kafka & Zookeeper:**
1. Apache Kafka indir: https://kafka.apache.org/downloads
2. Zookeeper'ı başlat: `bin/zookeeper-server-start.sh config/zookeeper.properties`
3. Kafka'yı başlat: `bin/kafka-server-start.sh config/server.properties`

**Elasticsearch:**
1. Elasticsearch indir: https://www.elastic.co/downloads/elasticsearch
2. Başlat: `bin/elasticsearch`

### 2. Spring Boot Uygulamalarını Başlatma

**Terminal 1 - Collector Service:**
```bash
cd collector-service
../mvnw spring-boot:run
```

**Terminal 2 - Processor Service:**
```bash
cd processor-service
../mvnw spring-boot:run
```

**Terminal 3 - Search Service:**
```bash
cd search-service
../mvnw spring-boot:run
```

### 3. Environment Variables

Gerekirse environment variable'lar set edin:

**Linux/Mac:**
```bash
export KAFKA_BOOTSTRAP_SERVERS=localhost:9092
export ELASTICSEARCH_URIS=http://localhost:9200
export API_KEY=my-secret-api-key-12345
export JWT_SECRET=mySecretKeyForJWTTokenGenerationMustBeLongEnough12345
```

**Windows (CMD):**
```cmd
set KAFKA_BOOTSTRAP_SERVERS=localhost:9092
set ELASTICSEARCH_URIS=http://localhost:9200
set API_KEY=my-secret-api-key-12345
set JWT_SECRET=mySecretKeyForJWTTokenGenerationMustBeLongEnough12345
```

**Windows (PowerShell):**
```powershell
$env:KAFKA_BOOTSTRAP_SERVERS="localhost:9092"
$env:ELASTICSEARCH_URIS="http://localhost:9200"
$env:API_KEY="my-secret-api-key-12345"
$env:JWT_SECRET="mySecretKeyForJWTTokenGenerationMustBeLongEnough12345"
```

## 🧪 Test Etme

### Unit Test'leri Çalıştırma

```bash
# Tüm test'ler
./mvnw test

# Belirli bir modülün test'leri
./mvnw test -pl collector-service

# Belirli bir test sınıfı
./mvnw test -Dtest=CollectorServiceApplicationTests
```

### Integration Test'leri Çalıştırma

```bash
# Integration test'ler (infrastructure gerekir)
./mvnw verify
```

### Manuel Test

```bash
# Servislerin health check'i
curl http://localhost:8081/actuator/health  # Collector
curl http://localhost:8082/actuator/health  # Processor
curl http://localhost:8083/actuator/health  # Search

# Log gönder
curl -X POST http://localhost:8081/api/logs \
  -H "X-API-KEY: my-secret-api-key-12345" \
  -H "Content-Type: application/json" \
  -d '{"application":"test","level":"INFO","message":"Test log","timestamp":"2025-10-20T12:00:00Z"}'
```

## 🔧 Sorun Giderme

### Build Hataları

**Problem:** "Cannot resolve symbol"
```bash
# Solution: Clean ve rebuild
./mvnw clean install -U
```

**Problem:** "Tests failed"
```bash
# Solution: Test'leri atla
./mvnw clean install -DskipTests
```

**Problem:** "Port already in use"
```bash
# Windows - Port'u kullanan process'i bul ve kapat
netstat -ano | findstr :8081
taskkill /PID <process_id> /F

# Linux/Mac
lsof -i :8081
kill -9 <process_id>
```

### Docker Hataları

**Problem:** "Cannot connect to Docker daemon"
```bash
# Solution: Docker Desktop'ı başlat
# Windows: Docker Desktop'ı çalıştır
# Linux: sudo systemctl start docker
```

**Problem:** "Not enough memory"
```bash
# Solution: Docker Desktop -> Settings -> Resources
# Minimum 4GB RAM ayırın
```

**Problem:** "Container health check failed"
```bash
# Solution: Logları kontrol et
docker-compose logs <service-name>

# Container'ı yeniden başlat
docker-compose restart <service-name>
```

### Runtime Hataları

**Problem:** "Connection refused to Kafka"
```bash
# Solution: Kafka'nın çalıştığından emin olun
docker-compose ps kafka
docker-compose logs kafka
```

**Problem:** "Elasticsearch connection timeout"
```bash
# Solution: Elasticsearch'ün hazır olmasını bekleyin
curl http://localhost:9200/_cluster/health
```

**Problem:** "API Key invalid"
```bash
# Solution: Doğru API key kullandığınızdan emin olun
# Varsayılan: my-secret-api-key-12345
```

## 📊 Performance Tuning

### JVM Heap Size Ayarlama

```bash
# Daha fazla memory ayır
export JAVA_OPTS="-Xms512m -Xmx2048m"
./mvnw spring-boot:run
```

### Docker Resource Limits

`docker-compose.yml` içinde:
```yaml
services:
  collector-service:
    deploy:
      resources:
        limits:
          memory: 1G
        reservations:
          memory: 512M
```

### Kafka Tuning

`application.yml` içinde:
```yaml
spring:
  kafka:
    producer:
      batch-size: 32768
      buffer-memory: 67108864
```

## 📝 Deployment Checklist

- [ ] Tüm test'ler başarılı
- [ ] Environment variables production'a uygun
- [ ] API keys ve secrets güvenli
- [ ] Health check'ler çalışıyor
- [ ] Logging seviyeleri uygun (production'da INFO veya WARN)
- [ ] Monitoring aktif (Prometheus, Kibana)
- [ ] Backup stratejisi hazır
- [ ] Resource limits ayarlanmış

## 🌐 Production Build

Production için optimized build:

```bash
# Production profile ile build
./mvnw clean package -Pproduction -DskipTests

# Docker production build
docker-compose -f docker-compose.yml -f docker-compose.prod.yml build

# Production ortamında başlatma
docker-compose -f docker-compose.yml -f docker-compose.prod.yml up -d
```

## 🆘 Yardım

Sorun yaşıyorsanız:

1. [README.md](README.md) - Genel dokümantasyon
2. [QUICKSTART.md](QUICKSTART.md) - Hızlı başlangıç
3. [test-data/](test-data/) - Test örnekleri
4. GitHub Issues - Bug bildirimi

---

**Build başarılar! 🚀**


