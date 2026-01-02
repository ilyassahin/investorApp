# 💎 InvestorApp - Yatırım Portföy Takip Uygulaması

Yatırımcı grupları için tasarlanmış, Borsa Istanbul, altın, gümüş ve döviz yatırımlarını detaylı analizlerle takip eden full-stack web uygulaması.

---

## 📚 Dökümantasyon

Proje hakkında detaylı bilgi için lütfen aşağıdaki dökümanları inceleyin:

| Döküman | İçerik |
|---------|--------|
| 📖 **[1. Kapsam ve Özellikler](docs/1-SCOPE.md)** | Projenin amacı, hedef kitle ve detaylı özellik listesi. |
| 🏗️ **[2. Mimari ve Veritabanı](docs/2-ARCHITECTURE_DB.md)** | Kullanılan teknolojiler, backend mimarisi ve veritabanı şeması (ERD). |
| 🚀 **[3. Kurulum ve Başlatma](docs/3-SETUP_RUN.md)** | Bilgisayarınıza kurulum ve çalıştırma talimatları. |

---

## ⚡ Hızlı Başlangıç

Uygulamayı hemen çalıştırmak için kısa özet:

### 1. Backend
```bash
cd backend
mvnw.cmd spring-boot:run
```
*(http://localhost:8080 adresinde başlar)*

### 2. Frontend (Yeni Terminalde)
```bash
cd frontend
npm run dev
```
*(http://localhost:5173 adresinde başlar)*

---

### Veritabanı & API
- **Swagger UI**: [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
- **H2 Console**: [http://localhost:8080/h2-console](http://localhost:8080/h2-console)

### Geliştiriciler
- **Backend**: Spring Boot 3.3, Java 21
- **Frontend**: React 18, Vite
- **Veritabanı**: H2 / PostgreSQL

MIT License © 2026
