# OMS Mobile (Java)

Order Management System'in Android mobil istemcisi. **Java**, **MVVM**, **Retrofit** ve **Material Design** ile geliştirilmiştir. Uygulama doğrudan MySQL'e bağlanmaz; Spring Boot REST API ile haberleşir.
## Mimari

```textAndroid (Java + MVVM)    → Retrofit / HTTPS (geliştirmede HTTP)    → Backend REST API (Spring Boot önerilir)    → MySQL```
## Gereksinimler

- Android Studio Hedgehog veya üzeri- JDK 17- Çalışan backend API (`http://localhost:8080/api/`)
## API adresi

| Ortam | URL ||--------|-----|| Emulator | `http://10.0.2.2:8080/api/` (varsayılan) || Fiziksel cihaz | `app/build.gradle` içinde `API_BASE_URL` → bilgisayarınızın yerel IP'si |
Örnek fiziksel cihaz:
```gradlebuildConfigField "String", "API_BASE_URL", "\"http://192.168.1.25:8080/api/\""```
## Proje yapısı

```textapp/src/main/java/com/oms/mobile/├── data/          # ApiService, DTO, Repository├── domain/        # İş modelleri├── ui/            # Activity, Fragment, ViewModel, Adapter└── util/          # Resource, hata yardımcıları```
## Ekranlar (MVP)

| Ekran | Açıklama ||--------|----------|| Login | E-posta / şifre, JWT token şifreli saklama || Müşteriler | Liste, filtre, CRUD || Ürünler | Liste, filtre, CRUD, sepete ekleme || Sepet | Liste, toplam, temizle, sipariş oluştur || Siparişler | Oluşturulan siparişlerin listesi |
## Çalıştırma

1. Backend API'yi `8080` portunda başlatın.2. Android Studio'da `OMS_Mobile` klasörünü açın.3. Gradle sync yapın.4. Emulator veya fiziksel cihazda **Run** edin.
## Güvenlik

- Token `EncryptedSharedPreferences` ile saklanır.- Şifre cihazda kalıcı tutulmaz.- Üretimde HTTPS ve `network_security_config` içinde cleartext kapatılmalıdır.
## Backend

Bu repo yalnızca Android istemcisini içerir. Rehberdeki endpoint'ler (`/api/auth/login`, `/api/customers`, vb.) için ayrı bir **Spring Boot** projesi gerekir. Backend hazır olmadan uygulama giriş ve listelerde bağlantı hatası gösterir.
## Test kontrol listesi

- [ ] Doğru bilgilerle login- [ ] Ürün / müşteri CRUD- [ ] Sepete ekleme ve sipariş oluşturma- [ ] Silme onay dialogu- [ ] Boş liste ve loading durumları