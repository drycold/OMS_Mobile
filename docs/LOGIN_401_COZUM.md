# Giriş ekranında HTTP 401

## Ne anlama geliyor?

**401 = Unauthorized (yetkisiz)**. Telefon isteği sunucuya ulaşıyor; sunucu giriş isteğini **kabul etmiyor**.
Bu genelde **yanlış e-posta/şifre** veya **Spring Security’nin login adresini kilitlemesi** demektir.
---
## 1) En sık sebep: Spring Security login’i engelliyor

Spring Boot’ta `spring-boot-starter-security` varsa, varsayılan olarak **tüm adresler şifre ister**.Mobil uygulama henüz token göndermediği için `POST /api/auth/login` → **401** döner.
### Çözüm

`SecurityFilterChain` bean’i ekleyin; login yolunu serbest bırakın:
```java@Configuration@EnableWebSecuritypublic class SecurityConfig {
    @Bean    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {        http            .csrf(csrf -> csrf.disable())            .authorizeHttpRequests(auth -> auth                .requestMatchers("/auth/login").permitAll()                .anyRequest().authenticated()            )            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS));        return http.build();    }}```
**Not:** `application.properties` içinde `server.servlet.context-path=/api` ise controller yolu `/auth/login` olur; tam URL: `http://localhost:8080/api/auth/login`.
---
## 2) Yanlış e-posta veya şifre

Masaüstü OMS ile **aynı** `user` tablosu kullanılmalı:
```sqlSELECT id, name, mail, password FROM user;```
- Tablo adı: `user` (çoğu kurulumda `users` değil)- Şifre masaüstünde **düz metin** saklanıyorsa backend de düz karşılaştırmalı
Masaüstü uygulamada giriş yapabildiğiniz mail/şifreyi mobilde deneyin.
---
## 3) Yanlış API adresi

Mobil varsayılan: `http://10.0.2.2:8080/api/` (sadece **emulator**).
Postman’den bilgisayarda test:
```httpPOST http://localhost:8080/api/auth/loginContent-Type: application/json
{"mail":"SIZIN_MAIL","password":"SIZIN_SIFRE"}```
- Postman’de de **401** → backend/security veya şifre sorunu- Postman’de **200** ama mobilde 401 → emulator IP veya istek gövdesi (mail/password alanları)
---
## 4) Login cevabı formatı

Başarılı cevap örneği (mobil bunu bekler):
```json{  "token": "herhangi-bir-jwt-veya-uuid",  "user": {    "id": 1,    "name": "Admin",    "mail": "admin@example.com"  }}```
`token` veya `user` eksikse mobil “Geçersiz sunucu yanıtı” der (401 değil).
---
## Hızlı kontrol listesi

1. Backend IntelliJ’de çalışıyor mu? (`Started ...Application`)2. Postman ile `POST localhost:8080/api/auth/login` → 200 mü?3. Security’de `/auth/login` → `permitAll` var mı?4. Veritabanında `user` tablosunda kayıt ve doğru şifre var mı?5. Masaüstü OMS ile aynı mail/şifre denendi mi?