# Docker Quickstart (Local Dev)

> **Goal:** jalanin Postgres di container + (opsional) containerize aplikasimu. Paling simpel dulu.

---

## 0) Pastikan aplikasi sudah bisa jalan lokal
- `application.yml` pakai env vars supaya fleksibel (lihat snippet di bawah).
- Jalankan app lokal (tanpa Docker) untuk sanity check.

**Snippet `application.yml` yang direkomendasikan:**
```yaml
server:
  port: 8080

spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST:localhost}:${DB_PORT:5432}/${DB_NAME:upsell_db}
    username: ${DB_USER:upsell}
    password: ${DB_PASSWORD:upsell}
  jpa:
    hibernate:
      ddl-auto: validate
    properties:
      hibernate.format_sql: true
      hibernate.jdbc.time_zone: Asia/Jakarta
  flyway:
    enabled: true
    locations: classpath:db/migration

management:
  endpoints:
    web:
      exposure:
        include: health,info

springdoc:
  api-docs.path: /api-docs
  swagger-ui.path: /swagger
```

---

## 1) Jalankan hanya **Postgres** di Docker (app tetap lokal)
Di root project (selevel `pom.xml`), simpan `docker-compose.yml` ini lalu:
```bash
docker compose up -d postgres
```
- Cek status: `docker ps` (service `upsell_pg` harus `healthy`)
- App lokalmu bisa konek ke DB container pakai host `localhost:5432` (default)

**Kalau Flyway kamu punya `CREATE EXTENSION pgcrypto;` dan gagal:**
- Pastikan user DB yang dipakai app adalah superuser **atau** bikin extension pakai superuser sekali saja.

---

## 2) Containerize aplikasimu (opsional)
Buat **Dockerfile** di root project. Lalu build & run:
```bash
# Build image
docker build -t upsell-app:dev .

# Jalankan app saja (tanpa compose)
docker run --rm -p 8080:8080   -e DB_HOST=host.docker.internal   -e DB_PORT=5432   -e DB_NAME=upsell_db   -e DB_USER=upsell   -e DB_PASSWORD=upsell   upsell-app:dev
```
> Di Windows/Mac, `host.docker.internal` mengarah ke host (di mana Postgres lokal/compose berjalan).

---

## 3) Jalankan **app + Postgres** bareng dengan Compose
Pastikan struktur:
```
.
├─ pom.xml
├─ Dockerfile
└─ docker-compose.yml
```
Lalu:
```bash
docker compose up --build -d
```
- Buka Swagger: http://localhost:8080/swagger
- Cek health: `curl http://localhost:8080/actuator/health`

---

## 4) Troubleshooting cepat
- **Port 5432 sudah dipakai** → ubah mapping `- "15432:5432"` di compose, dan sesuaikan `DB_PORT` kalau appmu jalan di host.
- **"relation products does not exist"** → Flyway belum jalan atau schema kosong; cek logs app dan lihat apakah migration `V1__init.sql` dieksekusi.
- **"permission denied to create extension pgcrypto"** → jalankan perintah ini sekali sebagai superuser:
  ```sql
  CREATE EXTENSION IF NOT EXISTS pgcrypto;
  ```
- **App gagal start menunggu DB** → pastikan `depends_on.condition: service_healthy` seperti contoh compose.
- **Swagger 404** → dependency `springdoc-openapi-starter-webmvc-ui:2.x` wajib ada, dan app harus hidup di 8080.

---

## 5) Perintah berguna
```bash
# Lihat log service tertentu
docker compose logs -f app
docker compose logs -f postgres

# Masuk ke psql di container
docker exec -it upsell_pg psql -U upsell -d upsell_db

# Restart hanya app
docker compose restart app

# Stop & hapus semua container + network (data volume tetap)
docker compose down

# Hapus juga volume (data ikut hilang)
docker compose down -v
```
