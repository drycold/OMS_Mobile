# OMS_Backend — Tam API Oluşturma Rehberi (Cursor)

Bu belge, **OMS_Mobile** Android uygulaması ile birebir uyumlu **Spring Boot REST API** projesini sıfırdan oluşturmak içindir.
Cursor’da yeni `OMS_Backend` klasörünü açtığınızda bu dosyayı referans alın veya şu komutu verin:
> “`docs/OMS_BACKEND_TAM_REHBER.md` dosyasındaki yapıya göre tüm Spring Boot backend’i oluştur.”
---
## 1. Amaç ve mimari

```textOMS_Mobile (Android, Java)    │  HTTP + JSON    │  Base URL: http://10.0.2.2:8080/api/  (emulator)    ▼OMS_Backend (Spring Boot 3, Java 17)    │  JDBC / JPA    ▼MySQL: order_management_system```
**Kurallar:**
- Port: `8080`- Context path: `/api` → mobildeki `API_BASE_URL` ile uyumlu- Login dışındaki endpoint’ler: `Authorization: Bearer <token>` (mobil gönderir)- Mevcut MySQL tablolarını kullan (`ddl-auto=none`, tablo oluşturma yok)- Masaüstü `OrderManagementSystem` DAO mantığı referans alınır; SQL injection için **parametreli sorgu** kullanın (masaüstündeki string birleştirme kopyalanmamalı)
---
## 2. Mevcut veritabanı (masaüstü OMS ile aynı)

`Patika/OrderManagementSystem/src/core/Database.java`:
| Ayar | Değer ||------|--------|| Veritabanı | `order_management_system` || Host | `localhost:3306` || Kullanıcı (örnek) | `root` || Şifre (örnek) | boş `""` |
### Tablolar ve sütunlar

#### `user` (giriş — önemli)

Login sorgusu masaüstünde:
```sqlSELECT * FROM user WHERE mail = ? AND password = ?```
| Sütun | Tip | Not ||--------|-----|-----|| id | INT PK | || name | VARCHAR | || mail | VARCHAR | Mobil `LoginRequest.mail` || password | VARCHAR | Düz metin (masaüstü ile aynı) |
> `UserDao.findAll()` `users` tablosunu kullanıyor; login **`user`** tablosunu kullanıyor. Backend login için **`user`** tablosunu kullanın.
#### `customer`

| Sütun | Tip ||--------|-----|| id | INT PK AI || name | VARCHAR || type | VARCHAR | `PERSON` veya `COMPANY` || phone | VARCHAR || mail | VARCHAR || address | VARCHAR |
#### `product`

| Sütun | Tip ||--------|-----|| id | INT PK AI || name | VARCHAR || code | VARCHAR || price | INT || stock | INT |
#### `basket`

| Sütun | Tip ||--------|-----|| id | INT PK AI || product_id | INT FK → product.id |
> Masaüstünde sepet **kullanıcı bazlı değil** (global sepet). Mobil de aynı mantıkla çalışır.
#### `cart` (mobilde “Order” / sipariş)

| Sütun | Tip ||--------|-----|| id | INT PK AI || customer_id | INT || product_id | INT || price | INT || date | DATE || note | VARCHAR |
---
## 3. Spring Boot proje ayarları

### 3.1 start.spring.io ile oluşturma

| Alan | Değer ||------|--------|| Project | Maven || Language | Java || Spring Boot | 3.2.x veya 3.3.x || Java | 17 || Group | `com.oms` || Artifact | `backend` || Name | `OMS Backend` || Package | `com.oms.backend` |
**Dependencies:**
- Spring Web- Spring Data JPA- MySQL Driver- Spring Security- Validation (isteğe bağlı)
### 3.2 `pom.xml` ek bağımlılık (JWT)

```xml<dependency>    <groupId>io.jsonwebtoken</groupId>    <artifactId>jjwt-api</artifactId>    <version>0.12.5</version></dependency><dependency>    <groupId>io.jsonwebtoken</groupId>    <artifactId>jjwt-impl</artifactId>    <version>0.12.5</version>    <scope>runtime</scope></dependency><dependency>    <groupId>io.jsonwebtoken</groupId>    <artifactId>jjwt-jackson</artifactId>    <version>0.12.5</version>    <scope>runtime</scope></dependency>```
### 3.3 `application.properties` (şablon)

```propertiesserver.port=8080server.servlet.context-path=/api
spring.datasource.url=jdbc:mysql://localhost:3306/order_management_system?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Europe/Istanbulspring.datasource.username=rootspring.datasource.password=
spring.jpa.hibernate.ddl-auto=nonespring.jpa.show-sql=truespring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
# JWT (geliştirme için sabit secret; üretimde env variable kullanın)
oms.jwt.secret=ChangeThisSecretKeyForProduction_Min32Chars!!oms.jwt.expiration-ms=86400000```
Kendi MySQL şifrenizi `spring.datasource.password` alanına yazın.
---
## 4. Paket yapısı (oluşturulacak tüm dosyalar)

```textsrc/main/java/com/oms/backend/├── OmsBackendApplication.java├── config/│   ├── SecurityConfig.java│   └── JwtAuthenticationFilter.java├── security/│   ├── JwtService.java│   └── AuthUserDetails.java (isteğe bağlı)├── entity/                    # JPA @Entity → mevcut tablolar│   ├── UserEntity.java       # @Table(name = "user")│   ├── CustomerEntity.java   # @Table(name = "customer")│   ├── ProductEntity.java│   ├── BasketEntity.java│   └── CartEntity.java       # @Table(name = "cart")├── repository/│   ├── UserRepository.java│   ├── CustomerRepository.java│   ├── ProductRepository.java│   ├── BasketRepository.java│   └── CartRepository.java├── dto/                      # Mobil Gson ile BİREBİR alan adları│   ├── LoginRequest.java│   ├── LoginResponse.java│   ├── UserDto.java│   ├── CustomerDto.java│   ├── ProductDto.java│   ├── BasketDto.java│   ├── AddBasketRequest.java│   ├── OrderDto.java           # cart satırı + nested customer/product│   ├── CreateOrderRequest.java│   └── OrderItemRequest.java├── service/│   ├── AuthService.java│   ├── CustomerService.java│   ├── ProductService.java│   ├── BasketService.java│   └── OrderService.java├── controller/│   ├── AuthController.java│   ├── CustomerController.java│   ├── ProductController.java│   ├── BasketController.java│   └── OrderController.java└── exception/    ├── ApiException.java    └── GlobalExceptionHandler.java```
---
## 5. Mobil ile birebir DTO sözleşmesi

Android `com.oms.mobile.data.model` paketi ile **aynı JSON alan adları** kullanın (camelCase).
### LoginRequest

```json{ "mail": "admin@example.com", "password": "1234" }```
```javapublic class LoginRequest {    private String mail;    private String password;    // getter/setter}```
### LoginResponse

```json{  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",  "user": { "id": 1, "name": "Admin", "mail": "admin@example.com" }}```
Şifre **asla** dönülmez.
### UserDto

`id`, `name`, `mail`
### CustomerDto

`id`, `name`, `mail`, `phone`, `address`, `type` (`"PERSON"` | `"COMPANY"`)
### ProductDto

`id`, `name`, `code`, `price`, `stock` (hepsi sayısal alanlar int)
### BasketDto

`id`, `productId`, `product` (nested ProductDto, liste ekranı için)
### AddBasketRequest

```json{ "productId": 5 }```
### CreateOrderRequest

```json{  "customerId": 3,  "items": [    { "productId": 5, "price": 250 }  ],  "date": "2026-06-03",  "note": "Mobil sipariş"}```
- `date` formatı: **`yyyy-MM-dd`** (mobil `CreateOrderActivity` böyle gönderir)- Masaüstü `dd.MM.yyyy` kullanır; backend her iki formatı parse edebilir ama mobil için `yyyy-MM-dd` yeterli
### OrderDto (cart satırı)

`id`, `customerId`, `productId`, `price`, `date` (String, örn. `"2026-06-03"`), `note`, `customer`, `product`
---
## 6. REST API endpoint listesi (tam)

Tüm yollar `context-path=/api` sonrasıdır. Controller’da `@RequestMapping` **prefix kullanmayın** veya tutarlı olun.
Örnek: `@RestController` + `@RequestMapping("/auth")` → tam yol `/api/auth/login`
| # | Metot | Tam yol | Auth | Açıklama ||---|--------|---------|------|----------|| 1 | POST | `/api/auth/login` | Hayır | Login, token döner || 2 | GET | `/api/customers` | Evet | Liste; query: `name`, `type` || 3 | GET | `/api/customers/{id}` | Evet | Tek kayıt || 4 | POST | `/api/customers` | Evet | Oluştur || 5 | PUT | `/api/customers/{id}` | Evet | Güncelle || 6 | DELETE | `/api/customers/{id}` | Evet | Sil || 7 | GET | `/api/products` | Evet | Liste; query: `name`, `code`, `stockStatus` || 8 | GET | `/api/products/{id}` | Evet | Tek kayıt || 9 | POST | `/api/products` | Evet | Oluştur || 10 | PUT | `/api/products/{id}` | Evet | Güncelle || 11 | DELETE | `/api/products/{id}` | Evet | Sil || 12 | GET | `/api/basket` | Evet | Sepet listesi || 13 | POST | `/api/basket` | Evet | Sepete ürün ekle || 14 | DELETE | `/api/basket` | Evet | Sepeti temizle || 15 | GET | `/api/orders` | Evet | Sipariş (cart) listesi || 16 | POST | `/api/orders` | Evet | Sipariş oluştur |
### HTTP durum kodları

| Kod | Ne zaman ||-----|----------|| 200 | Başarılı GET/PUT || 201 | Başarılı POST (oluşturma) || 204 | Başarılı DELETE (body yok) || 400 | Validasyon hatası || 401 | Login başarısız veya token geçersiz || 404 | Kayıt yok |
**401 önleme:** `SecurityConfig` içinde `.requestMatchers("/auth/login").permitAll()` zorunlu.
---
## 7. İş kuralları (masaüstü OMS’ten)

### 7.1 AuthService.login

1. `user` tablosunda `mail` + `password` eşleşmesi (düz metin, masaüstü ile aynı)2. Bulunamazsa → `401` + mesaj3. Bulunursa → JWT üret, `LoginResponse` dön
```java// Örnek repository metoduOptional<UserEntity> findByMailAndPassword(String mail, String password);```
### 7.2 CustomerService filtre

Query parametreleri null/boş ise yok say.
| Parametre | SQL mantığı (parametreli) ||-----------|---------------------------|| `name` | `name LIKE %?%` || `type` | `type = ?` (`PERSON` / `COMPANY`) |
### 7.3 ProductService filtre

| Parametre | SQL mantığı ||-----------|-------------|| `name` | `name LIKE %?%` || `code` | `code LIKE %?%` || `stockStatus` | `IN_STOCK` → `stock > 0`, `OUT_OF_STOCK` → `stock <= 0` |
### 7.4 BasketService

| İşlem | SQL (masaüstü BasketDao) ||--------|---------------------------|| Liste | `SELECT * FROM basket` + her satır için product join/load || Ekle | `INSERT INTO basket (product_id) VALUES (?)` || Temizle | `DELETE FROM basket` |
### 7.5 OrderService.createOrder (kritik — CartUI mantığı)

Mobil tek istekte birden fazla `items` gönderebilir. Masaüstü `CartUI` döngüsü:
Her sepet ürünü için:
1. `stock <= 0` ise **atla**2. `INSERT INTO cart (customer_id, product_id, price, date, note)`3. `product.stock = stock - 1` → `UPDATE product`4. Tüm başarılı işlemlerden sonra **`DELETE FROM basket`** (sepeti temizle)
**Transaction:** `@Transactional` ile tüm adımlar tek transaction’da; hata olursa rollback.
**Cevap:** Mobil `Call<OrderDto>` bekliyor — ilk oluşturulan siparişi veya özet bir `OrderDto` dönebilirsiniz.
**Tarih parse:**
```javaLocalDate.parse(request.getDate(), DateTimeFormatter.ISO_LOCAL_DATE); // yyyy-MM-dd```
### 7.6 OrderService.getOrders

`SELECT * FROM cart` → her satır için `customer` ve `product` nesnelerini doldur (mobil liste kartında gösterilir).
---
## 8. Security yapılandırması (401 çözümü)

### SecurityConfig.java (zorunlu iskelet)

```java@Configuration@EnableWebSecuritypublic class SecurityConfig {
    private final JwtAuthenticationFilter jwtAuthFilter;
    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {        this.jwtAuthFilter = jwtAuthFilter;    }
    @Bean    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {        http            .csrf(csrf -> csrf.disable())            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))            .authorizeHttpRequests(auth -> auth                .requestMatchers("/auth/login").permitAll()                .requestMatchers("/error").permitAll()                .anyRequest().authenticated()            )            .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);        return http.build();    }
    @Bean    public PasswordEncoder passwordEncoder() {        return NoOpPasswordEncoder.getInstance(); // Masaüstü düz metin şifre için        // İleride BCrypt'e geçilebilir    }}```
> `NoOpPasswordEncoder` sadece mevcut DB düz metin şifre içindir. Üretimde hash’e geçin.
### JwtAuthenticationFilter

1. `Authorization` header oku: `Bearer <token>`2. Token geçerliyse `SecurityContext`’e kullanıcı koy3. Geçersizse sonraki filtre 401 döner
### JwtService

- `generateToken(UserEntity user)` → subject: user id veya mail- `extractUserId(String token)` / `isTokenValid(...)`
Secret: `application.properties` → `oms.jwt.secret`
---
## 9. Controller örnekleri (imza düzeyi)

### AuthController

```java@RestController@RequestMapping("/auth")public class AuthController {    @PostMapping("/login")    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {        return ResponseEntity.ok(authService.login(request));    }}```
### CustomerController

```java@RestController@RequestMapping("/customers")public class CustomerController {    @GetMapping    public List<CustomerDto> list(            @RequestParam(required = false) String name,            @RequestParam(required = false) String type) { ... }
    @GetMapping("/{id}")    public CustomerDto get(@PathVariable int id) { ... }
    @PostMapping    public CustomerDto create(@RequestBody CustomerDto dto) { ... }
    @PutMapping("/{id}")    public CustomerDto update(@PathVariable int id, @RequestBody CustomerDto dto) { ... }
    @DeleteMapping("/{id}")    @ResponseStatus(HttpStatus.NO_CONTENT)    public void delete(@PathVariable int id) { ... }}```
### ProductController, BasketController, OrderController

Aynı kalıp; yollar mobil `ApiService.java` ile birebir:
- `ProductController` → `/products`- `BasketController` → `/basket`- `OrderController` → `/orders`
---
## 10. JPA Entity örnekleri

### UserEntity

```java@Entity@Table(name = "user")public class UserEntity {    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)    private Integer id;    private String name;    private String mail;    private String password;}```
### BasketEntity

```java@Entity@Table(name = "basket")public class BasketEntity {    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)    private Integer id;
    @Column(name = "product_id")    private Integer productId;
    @ManyToOne(fetch = FetchType.EAGER)    @JoinColumn(name = "product_id", insertable = false, updatable = false)    private ProductEntity product;}```
### CartEntity

```java@Entity@Table(name = "cart")public class CartEntity {    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)    private Integer id;
    @Column(name = "customer_id")    private Integer customerId;
    @Column(name = "product_id")    private Integer productId;
    private Integer price;    private LocalDate date;    private String note;}```
`CustomerEntity.type` → String veya `@Enumerated(EnumType.STRING)` ile `PERSON` / `COMPANY`
---
## 11. Test planı (Postman / curl)

Backend çalışırken (`http://localhost:8080`):
### 11.1 Login

```httpPOST http://localhost:8080/api/auth/loginContent-Type: application/json
{  "mail": "VERITABANINDAKI_MAIL",  "password": "VERITABANINDAKI_SIFRE"}```
Beklenen: `200`, gövdede `token` + `user`
### 11.2 Ürünler (token ile)

```httpGET http://localhost:8080/api/productsAuthorization: Bearer <token>```
### 11.3 Sepete ekle

```httpPOST http://localhost:8080/api/basketAuthorization: Bearer <token>Content-Type: application/json
{ "productId": 1 }```
### 11.4 Sipariş oluştur

```httpPOST http://localhost:8080/api/ordersAuthorization: Bearer <token>Content-Type: application/json
{  "customerId": 1,  "items": [{ "productId": 1, "price": 100 }],  "date": "2026-06-03",  "note": "test"}```
Kontrol: `cart` tablosunda kayıt, `basket` boş, `product.stock` 1 azalmış
---
## 12. Android ile entegrasyon kontrol listesi

| Kontrol | Değer ||---------|--------|| Backend port | 8080 || Context path | `/api` || Login path | `/api/auth/login` || JSON login alanları | `mail`, `password` || Auth header | `Authorization: Bearer ...` || Emulator base URL | `http://10.0.2.2:8080/api/` || Fiziksel cihaz | PC IP + `network_security_config` |
---
## 13. Cursor’a verilecek örnek prompt

`OMS_Backend` klasörünü açtıktan sonra:
```textBu workspace için Spring Boot 3 + Java 17 backend oluştur.
Kaynak spesifikasyon: OMS_Mobile projesindeki docs/OMS_BACKEND_TAM_REHBER.md(veya bu dosyanın kopyası OMS_Backend/CURSOR_BACKEND_SPEC.md)
Zorunlular:- com.oms.backend paketi- server.port=8080, context-path=/api- MySQL order_management_system, ddl-auto=none- Tüm endpoint'ler mobil ApiService ile birebir- DTO JSON alan adları mobil ile aynı (mail, password, productId, customerId, ...)- Security: /auth/login permitAll, diğerleri JWT Bearer- Login: user tablosu, düz metin şifre (NoOpPasswordEncoder)- Order create: cart insert + stock-1 + basket clear, @Transactional- Filtreler parametreli sorgu (SQL injection yok)
Tüm controller, service, repository, entity, dto, config, jwt dosyalarını oluştur.application.properties şablonunu ekle.Kısa README.md: nasıl çalıştırılır, Postman testleri.```
---
## 14. Sık hatalar

| Hata | Sebep | Çözüm ||------|--------|--------|| Mobil 401 login | `/auth/login` kilitli | `permitAll()` || Mobil 401 diğer | Token yok/hatalı | Login cevabındaki token’ı header’a ekle || 404 | Yanlış path | `/api` prefix + controller yolu || Gson parse | Alan adı farklı | `mail` değil `email` kullanma || Sipariş sonra sepet dolu | `clear basket` unutulmuş | OrderService son adım DELETE basket || Tarih hatası | Format | Mobil `yyyy-MM-dd` parse et || Tablo bulunamadı | Yanlış DB adı | `order_management_system` |
---
## 15. Dosya oluşturma sırası (önerilen)

1. `application.properties`2. Entity + Repository3. DTO sınıfları4. JwtService + JwtAuthenticationFilter + SecurityConfig5. AuthService + AuthController → **Postman login test**6. ProductService + ProductController7. CustomerService + CustomerController8. BasketService + BasketController9. OrderService + OrderController10. GlobalExceptionHandler11. README
Her adımda derleme: `mvn spring-boot:run` veya IntelliJ Run.
---
## 16. Referans dosyalar (mobil tarafta)

Cursor’da mobil projeyi de açık tutarsanız şu dosyalara bakın:
| Dosya | Amaç ||--------|------|| `OMS_Mobile/.../data/remote/ApiService.java` | Endpoint listesi || `OMS_Mobile/.../data/model/*.java` | JSON DTO alanları || `OMS_Mobile/.../data/remote/RetrofitClient.java` | Bearer token header || `Patika/OrderManagementSystem/src/dao/*.java` | SQL mantığı || `Patika/OrderManagementSystem/src/core/Database.java` | DB adı ve bağlantı |
---
## 17. Sonuç

Bu rehberi takip ederek oluşturulacak `OMS_Backend`:
- Mevcut **MySQL** veritabanını değiştirmeden kullanır- **OMS_Mobile** ile tam uyumlu 16 endpoint sunar- **401 login** sorununu Security `permitAll` ile önler- Masaüstü OMS ile **aynı iş kurallarını** API üzerinden tekrarlar
`OMS_Backend` köküne bu dosyayı `CURSOR_BACKEND_SPEC.md` adıyla kopyalayıp Cursor’da “bu spec’e göre projeyi oluştur” demeniz yeterlidir.