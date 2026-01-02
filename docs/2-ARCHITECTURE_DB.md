# 🏗️ Mimari ve Veritabanı Modeli

Bu döküman, InvestorApp projesinin teknik mimarisini, teknoloji yığınını ve veritabanı şemasını açıklar.

## 🛠️ Teknoloji Yığını (Tech Stack)

| Katman | Teknoloji | Versiyon | Açıklama |
|--------|-----------|----------|----------|
| **Backend** | Java | 21 | Ana programlama dili |
| | Spring Boot | 3.3.0 | Web framework, DI, AOP |
| | Spring Data JPA | - | ORM ve veri erişimi |
| | H2 Database | - | Geliştirme ortamı için in-memory veritabanı |
| | PostgreSQL | - | Prodüksiyon veritabanı (Opsiyonel) |
| | Lombok | 1.18.34 | Boilerplate kod azaltıcı |
| | OpenAPI (Swagger) | 2.3.0 | API dokümantasyonu |
| **Frontend** | React | 18 | UI kütüphanesi |
| | Vite | 5.x | Build aracı ve dev server |
| | Axios | - | HTTP istemcisi |
| | Chart.js | - | Grafik ve veri görselleştirme |
| | CSS Modules | - | Modern ve izole stillendirme |

## 📐 Yazılım Mimarisi (Backend)

Proje, klasik **Katmanlı Mimari (Layered Architecture)** yapısına sahiptir:

1.  **Controller Layer (`com.portfoytakip.controller`)**: REST API endpoint'lerini dışarı açar. HTTP isteklerini karşılar ve servislere yönlendirir.
2.  **Service Layer (`com.portfoytakip.service`)**: İş mantığının (Business Logic) bulunduğu katmandır. Hesaplamalar, validasyonlar ve veri işleme burada yapılır.
3.  **Repository Layer (`com.portfoytakip.repository`)**: Veritabanı ile iletişimi sağlar. Spring Data JPA arayüzlerini kullanır.
4.  **Domain/Model Layer (`com.portfoytakip.model`)**: Veritabanı tablolarına karşılık gelen Entity sınıflarıdır.

### Önemli Servisler
- `MarketDataService`: Dış API'lerden (USD/EUR) kur bilgilerini çeker, fiyatları önbelleğe alır ve `@Scheduled` ile periyodik güncelleme yapar.
- `InvestmentService`: Yatırım işlemlerini yönetir ve nominal/CAGR/USD bazlı getiri hesaplamalarını yapar.

## 🗄️ Veritabanı Modeli (ERD)

Aşağıda veritabanı tabloları ve aralarındaki ilişkiler açıklanmıştır.

### 1. `investors` (Yatırımcılar)
Sistemin merkezindeki tablodur.
- `id` (PK): Benzersiz kimlik.
- `name`: Yatırımcı adı.
- `initial_capital`: Başlangıç sermayesi (opsiyonel).
- `created_at`: Kayıt tarihi.

### 2. `cash_flows` (Para Hareketleri)
Yatırımcının sisteme para girişi veya çıkışını tutar.
- `id` (PK)
- `investor_id` (FK -> investors): Hangi yatırımcıya ait.
- `amount`: Tutar.
- `flow_type`: İşlem tipi (`DEPOSIT` veya `WITHDRAWAL`).
- `transaction_date`: İşlem tarihi.

### 3. `investments` (Yatırımlar)
Satın alınan varlıkların detaylarını tutar.
- `id` (PK)
- `investor_id` (FK -> investors): Sahibi.
- `asset_type`: Varlık türü (`STOCK`, `GOLD`, `SILVER`, `CURRENCY`, `OTHER`).
- `asset_code`: Varlık kodu (örn. `THYAO`, `XAU`).
- `quantity`: Miktar.
- `purchase_price`: Alış birimiyatı.
- `purchase_date`: Alış tarihi.
- `is_active`: Yatırım hala elde mi (Satıldıysa `false`).
- `sold_price` / `sold_date`: Satış bilgileri (Eğer satıldıysa).

### 4. `price_history` (Fiyat Geçmişi / Cache)
Piyasa verilerinin anlık veya geçmiş değerlerini saklar. Sistem fiyat sorgularında önce buraya bakar.
- `id` (PK)
- `asset_code`: Varlık kodu.
- `asset_type`: Varlık türü.
- `price`: Fiyat.
- `recorded_at`: Kayıt zamanı.

### 5. `inflation_data` (Enflasyon Verileri)
Reel getiri hesaplaması için TÜFE verilerini tutar.
- `year_month`: Yıl-Ay (örn. `2024-01`).
- `tufe_index`: TÜFE endeksi.
- `monthly_rate` / `yearly_rate`: Enflasyon oranları.

## 🔄 İlişkiler
*   Bir **Yatırımcı**'nın birden çok **Para Hareketi** olabilir (`1-to-Many`).
*   Bir **Yatırımcı**'nın birden çok **Yatırımı** olabilir (`1-to-Many`).
*   **Fiyat Geçmişi** tablosu bağımsızdır, varlık kodları üzerinden yatırımlarla mantıksal ilişki kurulur.

## 📡 API Yapısı
Tüm API'ler `/api` prefix'i ile başlar.
- `/api/investors`: Yatırımcı CRUD.
- `/api/investments`: Yatırım ekleme/listeleme.
- `/api/cash-flows`: Para hareketi yönetimi.
- `/api/market`: Piyasa verileri ve tetikleyiciler.
