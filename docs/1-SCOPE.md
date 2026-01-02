# 🎯 Proje Kapsamı ve Özellikler

Bu döküman, **InvestorApp (Portföy Takip)** uygulamasının amacını, kapsamını ve sunduğu temel özellikleri detaylandırmaktadır.

## 📌 Proje Amacı
Uygulamanın ana amacı, **3 kişilik özel bir yatırımcı grubunun** finansal portföylerini tek bir merkezden detaylı bir şekilde takip etmelerini sağlamaktır. Kullanıcılar, yaptıkları yatırımların (Hisse Senedi, Altın, Döviz vb.) performansını, maliyetlerini ve getirilerini (Nominal, Reel, USD bazlı) anlık olarak izleyebilirler.

## 👥 Hedef Kitle
- Bireysel yatırımcılar
- Küçük yatırım grupları (Aile veya arkadaş grupları)
- Portföy performansını detaylı analiz etmek isteyenler

## ✨ Temel Özellikler

### 1. Yatırımcı Yönetimi
- **Profil Oluşturma**: Sınırsız sayıda yatırımcı eklenebilir.
- **Detaylı Takip**: Her yatırımcının adı, iletişim bilgileri ve notları saklanır.
- **Portföy Özeti**: Her yatırımcı için özel dashboard sayfası.

### 2. Para Hareketleri (Nakit Akışı)
- **Giriş/Çıkış Takibi**: Portföye eklenen nakit (Deposit) ve çekilen nakit (Withdrawal) işlemlerinin kaydı.
- **Net Sermaye Hesabı**: Toplam yatırılan ve çekilen tutarların otomatik hesaplanması.
- **Sermaye Takibi**: "Ne kadar para koydum?" sorusunun net cevabı.

### 3. Yatırım Yönetimi (Varlıklar)
Aşağıdaki varlık türleri desteklenmektedir:
- **📈 BIST Hisseleri**: Borsa İstanbul'daki hisse senetleri (örn. THYAO, GARAN).
- **🥇 Altın**: Çeşitli tiplerde altın takibi (Gram, Ons, Çeyrek, Yarım, Tam).
- **🥈 Gümüş**: Gram gümüş takibi.
- **💱 Döviz**: Yabancı para birimleri (USD, EUR, GBP).

Her yatırım kaydı için şu detaylar tutulur:
- Miktar ve Alış Fiyatı
- Alış Tarihi
- Varlık Türü ve Kodu

### 4. Gelişmiş Getiri Hesaplamaları
Sistem, yatırımların performansını farklı açılardan analiz eder:
- **💰 Nominal Getiri**: `(Güncel Değer - Maliyet)` - Basit kar/zarar hesabı.
- **📊 Yüzdesel Getiri**: Kar/zararın maliyete oranı.
- **💵 USD Bazlı Getiri**: Yatırımın yapıldığı tarihteki kur ile bugünkü kur karşılaştırılarak, dolar bazında kazanç/kayıp hesabı.
- **📅 Yıllıklandırılmış Getiri (CAGR)**: Yatırımın tutulduğu süreye göre yıllık ortalama getiri oranı.

### 5. Piyasa Verileri ve Otomasyon
- **Otomatik Kur Takibi**: USD ve EUR kurları API üzerinden (Frankfurter API) düzenli olarak güncellenir.
- **Fiyat Önbellekleme (Caching)**: Piyasa verileri 15 dakikada bir güncellenerek veritabanında tarihçesiyle saklanır.
- **Manuel Fiyat Girişi**: API'de bulunmayan varlıklar için manuel fiyat güncelleme imkanı.

### 6. Raporlama ve Dashboard
- **Genel Bakış**: Tüm portföyün toplam değeri ve dağılımı.
- **Varlık Dağılımı**: Pasta grafiği ile portföyün varlık bazında dağılımı.
- **En İyi/En Kötü Performans**: Kar ve zarar liderlerinin listelenmesi.

## 🗺️ Gelecek Planları (Roadmap)
- [ ] Enflasyon (TÜFE) verisi entegrasyonu ile **Reel Getiri** hesabı.
- [ ] BIST hisse fiyatlarının canlı API entegrasyonu.
- [ ] Kullanıcı kimlik doğrulama (Login/Security) sistemi.
- [ ] Çoklu dil desteği.
