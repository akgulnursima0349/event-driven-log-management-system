# 🚀 Hızlı Başlangıç Kılavuzu

Bu kılavuz, Event-Driven Log Management System'i 5 dakikada çalıştırmanızı sağlar.

## 📋 Ön Gereksinimler

- Docker ve Docker Compose kurulu olmalı
- Port'lar müsait olmalı: 8081, 8082, 8083, 9092, 9200, 5601

## 🎯 Adım Adım Kurulum

### 1. Servisleri Başlat

```bash
# Proje dizinine git
cd event-driven-log-system

# Tüm servisleri başlat
docker-compose up -d

# Logları izle (opsiyonel)
docker-compose logs -f
```

**Beklenen Çıktı:**
```
✓ zookeeper
✓ kafka
✓ elasticsearch
✓ kibana
✓ prometheus
✓ collector-service
✓ processor-service
✓ search-service
```

### 2. Servislerin Hazır Olup Olmadığını Kontrol Et

```bash
# Collector Service
curl http://localhost:8081/actuator/health

# Processor Service
curl http://localhost:8082/actuator/health

# Search Service
curl http://localhost:8083/actuator/health

# Elasticsearch
curl http://localhost:9200/_cluster/health
```

Tüm servisler `"status":"UP"` döndürmelidir.

### 3. İlk Logunu Gönder

```bash
curl -X POST http://localhost:8081/api/logs \
  -H "X-API-KEY: my-secret-api-key-12345" \
  -H "Content-Type: application/json" \
  -d '{
    "application": "test-app",
    "level": "ERROR",
    "message": "Test log message",
    "timestamp": "2025-10-20T12:00:00Z"
  }'
```

**Başarılı Yanıt:**
```json
{
  "success": true,
  "message": "Log accepted for processing",
  "data": "generated-log-id"
}
```

### 4. Giriş Yap ve Token Al

```bash
curl -X POST http://localhost:8083/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**Yanıttan token'ı kopyala:**
```json
{
  "success": true,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "username": "admin"
  }
}
```

### 5. Logları Ara

```bash
# TOKEN değişkenine yukarıdaki token'ı yapıştır
TOKEN="your-jwt-token-here"

curl -X GET "http://localhost:8083/api/search?level=ERROR" \
  -H "Authorization: Bearer $TOKEN"
```

## 🎉 Tebrikler!

Sisteminiz çalışıyor! Şimdi ne yapabilirsiniz:

### Test Verileri Gönder

```bash
# 50 adet örnek log gönder
chmod +x test-data/send-logs.sh
./test-data/send-logs.sh 50
```

### Kibana ile Görselleştir

1. http://localhost:5601 adresine git
2. **Management** → **Stack Management** → **Index Patterns**
3. "logs" pattern'ini oluştur
4. **Discover** sekmesinde logları görüntüle

### Prometheus ile Monitoring

1. http://localhost:9090 adresine git
2. **Status** → **Targets** - tüm servisler UP olmalı
3. Metrikler:
   - `jvm_memory_used_bytes`
   - `http_server_requests_seconds`
   - `kafka_consumer_records_consumed_total`

## 🔍 Örnek Sorgular

### ERROR Seviyesindeki Loglar
```bash
curl -X GET "http://localhost:8083/api/search?level=ERROR" \
  -H "Authorization: Bearer $TOKEN"
```

### Belirli Bir Uygulama
```bash
curl -X GET "http://localhost:8083/api/search?application=payment-service" \
  -H "Authorization: Bearer $TOKEN"
```

### Tarih Aralığı ile
```bash
curl -X POST http://localhost:8083/api/search \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "level": "ERROR",
    "startTime": "2025-10-20T00:00:00Z",
    "endTime": "2025-10-20T23:59:59Z",
    "page": 0,
    "size": 20
  }'
```

## 🛑 Durdurma

```bash
# Servisleri durdur
docker-compose down

# Veri dahil tamamen temizle
docker-compose down -v
```

## ❓ Sorun mu Var?

### Port Çakışması
```bash
# Port kullanımını kontrol et
netstat -an | grep 8081
netstat -an | grep 9092
```

### Servis Başlamadı
```bash
# Servislerin loglarını kontrol et
docker-compose logs collector-service
docker-compose logs processor-service
docker-compose logs search-service
```

### Elasticsearch Bağlantısı
```bash
# Elasticsearch'ü kontrol et
curl http://localhost:9200
docker-compose logs elasticsearch
```

## 📚 Detaylı Dokümantasyon

Daha fazla bilgi için [README.md](README.md) dosyasına bakın.

## 🎯 Sonraki Adımlar

1. ✅ [API Examples](test-data/api-examples.http) dosyasını incele
2. ✅ [Postman Collection](test-data/postman-collection.json) import et
3. ✅ Production için güvenlik ayarlarını güncelle
4. ✅ Kibana dashboard'ları oluştur
5. ✅ Prometheus alert'leri yapılandır

---

**İyi çalışmalar! 🚀**


