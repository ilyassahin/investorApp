# 🚀 Uygulamayı Kurulum ve Başlatma

Bu kılavuz, InvestorApp uygulamasını yerel bilgisayarınızda nasıl kuracağınızı ve başlatacağınızı adım adım anlatır.

## 📋 Ön Gereksinimler

Projeyi çalıştırmadan önce aşağıdaki araçların bilgisayarınızda yüklü olduğundan emin olun:
1.  **Java JDK 21**: Backend için gereklidir.
2.  **Node.js 18+**: Frontend için gereklidir.
3.  **Git**: Projeyi klonlamak için.

*Not: Maven (Backend build aracı) proje içinde gömülü (`mvnw`) olarak geldiği için ayrıca yüklemenize gerek yoktur.*

## 🏁 Adım Adım Başlatma

Uygulamanın çalışması için **iki ayrı terminal** penceresi kullanacağız.

### 1️⃣ Backend'i Başlatma

Backend, iş mantığını ve veritabanını yöneten Spring Boot uygulamasıdır.

1.  Bir terminal açın ve projenin `backend` klasörüne gidin:
    ```bash
    cd backend
    ```

2.  Uygulamayı başlatın (Windows için):
    ```bash
    mvnw.cmd spring-boot:run
    ```
    *(Mac/Linux için: `./mvnw spring-boot:run`)*

3.  **Beklenen Çıktı**:
    Bir süre sonra loglarda `Started PortfoyTakipApplication in X.XX seconds` mesajını görmelisiniz.
    
    Backend şu anda **http://localhost:8080** adresinde çalışıyor.

### 2️⃣ Frontend'i Başlatma

Frontend, kullanıcı arayüzünü sağlayan React uygulamasıdır.

1.  **Yeni bir terminal** açın ve projenin `frontend` klasörüne gidin:
    ```bash
    cd frontend
    ```

2.  Bağımlılıkları yükleyin (Sadece ilk kurulumda gereklidir):
    ```bash
    npm install
    ```

3.  Geliştirme sunucusunu başlatın:
    ```bash
    npm run dev
    ```

4.  **Beklenen Çıktı**:
    Terminalde `Local: http://localhost:5173/` mesajını göreceksiniz.

### 3️⃣ Uygulamayı Kullanma

Her iki servis de çalışır durumdayken tarayıcınızı açın ve şu adrese gidin:

👉 **http://localhost:5173**

## ⚙️ Ekstra Bilgiler ve Erişimler

### Backend Linkleri
- **Swagger UI (API Dokümantasyonu)**: API endpoint'lerini test etmek ve görmek için:
  [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)
  
- **H2 Veritabanı Konsolu**: Veritabanı tablolarını ve verilerini doğrudan görmek için:
  [http://localhost:8080/h2-console](http://localhost:8080/h2-console)
  - **JDBC URL**: `jdbc:h2:file:./data/portfoytakip;DB_CLOSE_ON_EXIT=FALSE`
  - **User Name**: `sa`
  - **Password**: *(Boş bırakın)*

### Veri Kalıcılığı (Persistence)
Uygulama varsayılan olarak `H2` dosya tabanlı veritabanı kullanır. Veriler `backend/data` klasöründe saklanır, böylece uygulama yeniden başlatılsa bile verileriniz kaybolmaz.

### Varsayılan Veriler
Uygulama ilk açıldığında `data.sql` dosyasından otomatik olarak örnek yatırımcı ve yatırım verileri yüklenir.

## ⚠️ Sık Karşılaşılan Sorunlar

**Soru: Port 8080 dolu hatası alıyorum.**
**Çözüm**: Başka bir uygulama 8080 portunu kullanıyor olabilir. O uygulamayı kapatın veya `backend/src/main/resources/application.yml` dosyasından `server.port` değerini değiştirin (örn: 9090).

**Soru: Frontend'de "Network Error" görüyorum.**
**Çözüm**: Backend çalışmıyor olabilir. Backend terminalini kontrol edin ve `Started ...` mesajını gördüğünüzden emin olun.
