---
description: Yatırım Takip Uygulaması - Implementation Plan
---

# 💰 PortföyTakip - Yatırım Takip Uygulaması

## 📋 Proje Özeti

3 kişilik bir yatırımcı grubunun portföylerini takip eden, Borsa Istanbul, altın, gümüş ve döviz yatırımlarını izleyen full-stack web uygulaması.

## 🏗️ Teknoloji Stack

| Katman | Teknoloji | Versiyon |
|--------|-----------|----------|
| Backend | Spring Boot | 3.2.x |
| Java | OpenJDK | 21 |
| Frontend | React.js | 18.x |
| Build Tool | Vite | 5.x |
| Veritabanı | PostgreSQL | 16.x |
| HTTP Client | Axios | 1.x |
| Charts | Chart.js + react-chartjs-2 | 4.x |
| UI Components | Custom CSS + Modern Design | - |
| API Docs | Swagger/OpenAPI | 3.x |

## 📊 Varlık Türleri

1. **STOCK** - Borsa Istanbul Hisseleri
2. **GOLD** - Altın (Gram, Ons, Çeyrek, Yarım, Tam)
3. **SILVER** - Gümüş
4. **CURRENCY** - Döviz (USD, EUR, GBP)

## 🌐 API Kaynakları

| Veri | API | Endpoint Örneği |
|------|-----|-----------------|
| Döviz | frankfurter.app | `https://api.frankfurter.app/latest?from=TRY` |
| Altın/Gümüş | Collect API veya manuel | TBD |
| BIST Hisseler | Yahoo Finance (yfinance) | Symbol.IS formatı |
| Enflasyon | TCMB EVDS | Manuel güncelleme veya API |

## 🗄️ Veritabanı Şeması

### Tablolar

```sql
-- Yatırımcılar
CREATE TABLE investors (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150),
    phone VARCHAR(20),
    initial_capital DECIMAL(15,2) DEFAULT 0,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Para Hareketleri (Giriş/Çıkış)
CREATE TABLE cash_flows (
    id BIGSERIAL PRIMARY KEY,
    investor_id BIGINT REFERENCES investors(id),
    amount DECIMAL(15,2) NOT NULL,
    flow_type VARCHAR(20) NOT NULL, -- DEPOSIT, WITHDRAWAL
    transaction_date DATE NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Yatırımlar
CREATE TABLE investments (
    id BIGSERIAL PRIMARY KEY,
    investor_id BIGINT REFERENCES investors(id),
    asset_type VARCHAR(20) NOT NULL, -- STOCK, GOLD, SILVER, CURRENCY
    asset_code VARCHAR(20) NOT NULL, -- THYAO.IS, XAU, XAG, USD
    asset_name VARCHAR(100),
    quantity DECIMAL(15,6) NOT NULL,
    purchase_price DECIMAL(15,4) NOT NULL,
    purchase_price_currency VARCHAR(3) DEFAULT 'TRY',
    purchase_date DATE NOT NULL,
    notes TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    sold_price DECIMAL(15,4),
    sold_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Fiyat Geçmişi (Cache)
CREATE TABLE price_history (
    id BIGSERIAL PRIMARY KEY,
    asset_code VARCHAR(20) NOT NULL,
    asset_type VARCHAR(20) NOT NULL,
    price DECIMAL(15,4) NOT NULL,
    currency VARCHAR(3) DEFAULT 'TRY',
    recorded_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Enflasyon Verileri
CREATE TABLE inflation_data (
    id BIGSERIAL PRIMARY KEY,
    year_month VARCHAR(7) NOT NULL, -- 2024-01 formatı
    monthly_rate DECIMAL(6,2),
    yearly_rate DECIMAL(6,2),
    tufe_index DECIMAL(10,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

## 🔌 API Endpoints

### Investors
- `GET /api/investors` - Tüm yatırımcıları listele
- `GET /api/investors/{id}` - Yatırımcı detayı
- `POST /api/investors` - Yeni yatırımcı ekle
- `PUT /api/investors/{id}` - Yatırımcı güncelle
- `DELETE /api/investors/{id}` - Yatırımcı sil
- `GET /api/investors/{id}/dashboard` - Yatırımcı dashboard özeti

### Cash Flows
- `GET /api/investors/{id}/cash-flows` - Para hareketleri
- `POST /api/investors/{id}/cash-flows` - Para hareketi ekle
- `DELETE /api/cash-flows/{id}` - Para hareketi sil

### Investments
- `GET /api/investors/{id}/investments` - Yatırımları listele
- `POST /api/investors/{id}/investments` - Yatırım ekle
- `PUT /api/investments/{id}` - Yatırım güncelle
- `DELETE /api/investments/{id}` - Yatırım sil
- `POST /api/investments/{id}/sell` - Yatırım sat

### Market Data
- `GET /api/market/currencies` - Güncel döviz kurları
- `GET /api/market/gold` - Altın fiyatları
- `GET /api/market/silver` - Gümüş fiyatları
- `GET /api/market/stock/{symbol}` - Hisse fiyatı
- `GET /api/market/refresh` - Fiyatları güncelle

### Reports
- `GET /api/reports/portfolio/{investorId}` - Portföy raporu
- `GET /api/reports/performance/{investorId}` - Performans analizi
- `GET /api/reports/returns/{investorId}` - Getiri hesaplamaları

## 📁 Proje Yapısı

```
demo/
├── backend/
│   ├── src/main/java/com/portfoytakip/
│   │   ├── PortfoyTakipApplication.java
│   │   ├── config/
│   │   │   ├── CorsConfig.java
│   │   │   └── SwaggerConfig.java
│   │   ├── controller/
│   │   │   ├── InvestorController.java
│   │   │   ├── CashFlowController.java
│   │   │   ├── InvestmentController.java
│   │   │   └── MarketDataController.java
│   │   ├── service/
│   │   │   ├── InvestorService.java
│   │   │   ├── CashFlowService.java
│   │   │   ├── InvestmentService.java
│   │   │   ├── MarketDataService.java
│   │   │   └── ReturnsCalculationService.java
│   │   ├── repository/
│   │   │   ├── InvestorRepository.java
│   │   │   ├── CashFlowRepository.java
│   │   │   ├── InvestmentRepository.java
│   │   │   └── PriceHistoryRepository.java
│   │   ├── model/
│   │   │   ├── Investor.java
│   │   │   ├── CashFlow.java
│   │   │   ├── Investment.java
│   │   │   ├── PriceHistory.java
│   │   │   └── InflationData.java
│   │   ├── dto/
│   │   │   ├── InvestorDTO.java
│   │   │   ├── InvestmentDTO.java
│   │   │   ├── DashboardDTO.java
│   │   │   └── ReturnsDTO.java
│   │   └── external/
│   │       ├── CurrencyApiClient.java
│   │       ├── GoldApiClient.java
│   │       └── StockApiClient.java
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── data.sql
│   ├── pom.xml
│   └── README.md
│
├── frontend/
│   ├── src/
│   │   ├── components/
│   │   │   ├── common/
│   │   │   │   ├── Header.jsx
│   │   │   │   ├── Sidebar.jsx
│   │   │   │   └── Card.jsx
│   │   │   ├── investors/
│   │   │   │   ├── InvestorList.jsx
│   │   │   │   ├── InvestorCard.jsx
│   │   │   │   └── InvestorForm.jsx
│   │   │   ├── investments/
│   │   │   │   ├── InvestmentList.jsx
│   │   │   │   ├── InvestmentForm.jsx
│   │   │   │   └── InvestmentCard.jsx
│   │   │   ├── dashboard/
│   │   │   │   ├── Dashboard.jsx
│   │   │   │   ├── PortfolioChart.jsx
│   │   │   │   ├── ReturnsChart.jsx
│   │   │   │   └── AssetDistribution.jsx
│   │   │   └── cashflow/
│   │   │       ├── CashFlowList.jsx
│   │   │       └── CashFlowForm.jsx
│   │   ├── pages/
│   │   │   ├── HomePage.jsx
│   │   │   ├── InvestorPage.jsx
│   │   │   ├── InvestmentsPage.jsx
│   │   │   └── ReportsPage.jsx
│   │   ├── services/
│   │   │   ├── api.js
│   │   │   ├── investorService.js
│   │   │   ├── investmentService.js
│   │   │   └── marketService.js
│   │   ├── hooks/
│   │   │   └── useApi.js
│   │   ├── utils/
│   │   │   ├── formatters.js
│   │   │   └── calculations.js
│   │   ├── styles/
│   │   │   ├── index.css
│   │   │   ├── variables.css
│   │   │   └── components.css
│   │   ├── App.jsx
│   │   └── main.jsx
│   ├── index.html
│   ├── vite.config.js
│   └── package.json
│
└── README.md
```

## 📐 Getiri Hesaplama Formülleri

### 1. Nominal Getiri
```
Nominal Getiri (%) = ((Güncel Değer - Maliyet) / Maliyet) × 100
```

### 2. Reel Getiri (Enflasyona Göre)
```
Reel Getiri (%) = ((1 + Nominal Getiri) / (1 + Enflasyon Oranı) - 1) × 100
```

### 3. Döviz Bazlı Getiri
```
USD Bazlı Alış = Alış Fiyatı (TRY) / Alış Tarihindeki USD/TRY
USD Bazlı Güncel = Güncel Fiyat (TRY) / Güncel USD/TRY
USD Getiri (%) = ((USD Bazlı Güncel - USD Bazlı Alış) / USD Bazlı Alış) × 100
```

### 4. Yıllıklandırılmış Getiri (CAGR)
```
CAGR (%) = ((Güncel Değer / Maliyet) ^ (365 / Gün Sayısı) - 1) × 100
```

## 🚀 Geliştirme Aşamaları

### Faz 1: Proje Kurulumu ✅
- [x] Implementation plan oluştur
- [x] Spring Boot projesi oluştur
- [x] H2 veritabanı bağlantısı (development)
- [x] React projesi oluştur (Vite)
- [x] Temel proje yapısı

### Faz 2: Backend Temel (Core) ✅
- [x] Entity sınıfları (Investor, Investment, CashFlow, PriceHistory, InflationData)
- [x] Repository katmanı
- [x] Service katmanı (InvestorService, InvestmentService, CashFlowService, MarketDataService, DashboardService)
- [x] REST Controller'lar
- [x] CORS yapılandırması
- [x] Örnek veriler (data.sql)

### Faz 3: Piyasa Verileri Entegrasyonu ✅
- [x] Döviz API entegrasyonu (Frankfurter API)
- [x] Altın/Gümüş fiyat servisi (varsayılan değerler + manuel güncelleme)
- [x] BIST hisse fiyatları (varsayılan değerler + manuel güncelleme)
- [x] Fiyat cache mekanizması

### Faz 4: Frontend Temel ✅
- [x] React Router kurulumu
- [x] Axios API servisleri
- [x] Temel component'ler
- [x] CSS tasarım sistemi (modern dark theme)

### Faz 5: Dashboard & Görselleştirme ✅
- [x] Ana dashboard
- [x] Portföy grafikleri (Chart.js Doughnut)
- [x] Getiri hesaplamaları (nominal, USD bazlı, yıllıklandırılmış)
- [x] Varlık dağılımı

### Faz 6: Polish & Finalizasyon ✅
- [x] Error handling (GlobalExceptionHandler)
- [x] Loading states
- [x] Responsive tasarım
- [x] README dokümantasyonu

## 🎨 UI/UX Tasarım Notları

- **Tema**: Modern dark mode finans uygulaması
- **Renkler**: 
  - Primary: #6366f1 (Indigo)
  - Success: #10b981 (Yeşil - kar)
  - Danger: #ef4444 (Kırmızı - zarar)
  - Background: #0f172a (Koyu lacivert)
- **Font**: Inter veya Outfit
- **Grafikler**: Chart.js ile interaktif

## ⚙️ Çalıştırma Komutları

### Backend
```bash
cd backend
./mvnw spring-boot:run
# http://localhost:8080
```

### Frontend
```bash
cd frontend
npm install
npm run dev
# http://localhost:5173
```

### PostgreSQL
```bash
# Docker ile
docker run --name portfoy-db -e POSTGRES_PASSWORD=postgres -e POSTGRES_DB=portfoytakip -p 5432:5432 -d postgres:16

# Veya yerel PostgreSQL kurulumu
```
