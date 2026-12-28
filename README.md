# Otel Rezervasyon ve Konaklama Yönetim Sistemi

Üniversite **Veritabanı Yönetim Sistemleri (VTYS)** dersi kapsamında geliştirilmiş, **3NF** uyumlu, **Trigger / Stored Procedure / View / Transaction / Indexing** destekli tam yığın (Full-Stack) otel rezervasyon ve konaklama yönetim uygulamasıdır.

> **Not:** GitHub depo adındaki yazım (`Rezavasyon`) korunmuştur; proje içeriğinde ve dokümantasyonda doğru yazım (`Rezervasyon`) kullanılmıştır.

---

## Grup Üyeleri

| Ad Soyad | Öğrenci No | Sorumluluk |
| :--- | :--- | :--- |
| *(Muhammed Eren Damat)* | *(455095)* | Veritabanı Şeması, Trigger, Stored Procedure & View |
| *(Mertcan Yağız Albayrak)* | *(455088)* | Spring Boot Backend, JWT Güvenlik & REST API |
| *(Muhammed Eren Damat)* | *(455095)* | Frontend Arayüzü, Dokümantasyon & Test Senaryoları |

---

## Kullanılan Teknolojiler

- **Backend:** Java 21, Spring Boot `4.2.1`, Spring Data JPA (Hibernate 7), Spring Security, JJWT `0.13.0`, Jakarta Bean Validation
- **Veritabanı:** MySQL `8.0.30` (`InnoDB`, `utf8mb4_unicode_ci`)
- **API Dokümantasyonu:** Springdoc OpenAPI / Swagger UI `3.3.1` + Postman Koleksiyonu
- **Frontend:** HTML5, CSS3, Vanilla JavaScript (Fetch API + JWT) & Chart.js `4.4` (doğrudan Spring Boot tarafından sunulur, ek Node/npm kurulumu gerekmez)

---

## Proje Klasör Yapısı

```text
├── database/
│   ├── 01_schema.sql          # 13 adet 3NF tablo + FK + CHECK + UNIQUE kısıtları
│   ├── 02_indexes.sql         # İndeksler + EXPLAIN ANALYZE karşılaştırma senaryoları
│   ├── 03_triggers.sql        # 11 trigger (çakışma engeli, check-in/out, IslemLog)
│   ├── 04_procedures.sql      # 4 stored procedure (boş oda, tutar, aylık rapor, check-out TX)
│   ├── 05_views.sql           # 3 view (bugün giriş/çıkış, oda durum/temizlik, aktif konaklama)
│   └── 06_sample_data.sql     # 5 oda tipi, 24 oda, 60 misafir, 281 çakışmasız rezervasyon
├── docs/
│   ├── ER_DIAGRAM_AND_TESTS.md # Mermaid ER diyagramı & video demo test senaryoları
│   └── postman_collection.json # Hazır Postman koleksiyonu (JWT otomatik kaydetmeli)
├── src/main/
│   ├── java/com/otel/yonetim/ # Katmanlı mimari (config, security, entity, repository, dto, service, controller, exception)
│   └── resources/
│       ├── application.properties
│       └── static/            # Modern, responsive Web Arayüzü (index.html, css/, js/)
├── pom.xml
└── README.md
```

---

## Kurulum ve Çalıştırma (Sıralı Adımlar)

### 1. Veritabanını Kurun (MySQL 8.0.30)
MySQL Workbench veya CLI üzerinden aşağıdaki betikleri **sırayla** çalıştırın:

```powershell
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "source database/01_schema.sql"
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "source database/02_indexes.sql"
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "source database/03_triggers.sql"
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "source database/04_procedures.sql"
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "source database/05_views.sql"
& "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe" -u root -p -e "source database/06_sample_data.sql"
```

### 2. Veritabanı Bağlantısını Ayarlayın
[src/main/resources/application.properties](src/main/resources/application.properties) dosyasındaki kullanıcı adı ve şifreyi kendi MySQL bilginize göre güncelleyin (veya `DB_USERNAME` / `DB_PASSWORD` ortam değişkeni tanımlayın):

```properties
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD:root}
```

### 3. Spring Boot Uygulamasını Başlatın
IntelliJ IDEA / VS Code ile `OtelYonetimApplication.java` dosyasını çalıştırın veya terminalde Maven ile:

```powershell
mvn spring-boot:run
```

*(İlk açılışta `DataInitializer`, `06_sample_data.sql` içindeki şablon BCrypt hash'ini gerçek `Password123!` hash'i ile otomatik günceller.)*

### 4. Erişim Adresleri
- **Web Arayüzü (Frontend):** http://localhost:8080/
- **Swagger UI (OpenAPI 3):** http://localhost:8080/swagger-ui.html
- **OpenAPI JSON Şeması:** http://localhost:8080/v3/api-docs

---

## Demo Test Hesapları

Tüm demo hesapların başlangıç şifresi: **`Password123!`**

| Rol | E-posta | Kullanıcı Adı | Yetkiler |
| :--- | :--- | :--- | :--- |
| **Yönetici** | `ahmet.yilmaz@otel.com` | `ahmet.yilmaz` | Tüm CRUD, aylık rapor (SP), `IslemLog`, resepsiyon ekranları |
| **Resepsiyon** | `mehmet.demir@otel.com` | `mehmet.demir` | Günlük giriş/çıkış (VIEW), check-in/out (TX), ek hizmet, ödeme, oda/temizlik |
| **Misafir** | `misafir1@otel.com` | `misafir1` | Boş oda arama (SP), rezervasyon oluşturma/iptal, geçmiş konaklama ve fatura |

---

## Veritabanı Nesneleri Özeti

- **13 Tablo (3NF):** `OdaTipi`, `Oda`, `SezonFiyati`, `Misafir`, `Personel`, `Kullanici`, `Rezervasyon`, `Konaklama`, `EkHizmet`, `KonaklamaHizmeti`, `Odeme`, `TemizlikKaydi`, `IslemLog`
- **Trigger'lar (`03_triggers.sql`):**
  - `trg_rezervasyon_cakisma_insert` / `update` (çakışan tarih ve kapasite engeli — `SQLSTATE '45000'`)
  - `trg_konaklama_checkin_kontrol` / `trg_konaklama_checkin_oda_durum` / `trg_konaklama_checkout_oda_durum`
  - `trg_rezervasyon_log_*` ve `trg_odeme_log_*` (`IslemLog` otomatik denetim kaydı)
- **Stored Procedure'ler (`04_procedures.sql`):**
  - `sp_bos_odalari_getir` → `GET /api/raporlar/bos-odalar`
  - `sp_konaklama_tutar_hesapla` → `GET /api/raporlar/konaklama-tutar/{konaklamaId}`
  - `sp_aylik_doluluk_ve_gelir_raporu` → `GET /api/raporlar/aylik-rapor?yil=2026&ay=12`
  - `sp_checkout_yap` (**Transaction + ROLLBACK**) → `POST /api/raporlar/check-out`
- **View'lar (`05_views.sql`):**
  - `vw_bugun_giris_cikis` → `GET /api/raporlar/bugun-giris-cikis`
  - `vw_oda_durum_ve_son_temizlik` → `GET /api/raporlar/oda-durum-temizlik`
  - `vw_aktif_konaklamalar` → `GET /api/raporlar/aktif-konaklamalar`

---

## ER Diyagramı, Video Test Senaryoları ve Postman

- ER diyagramı (Mermaid) ve video demosu için adım adım test senaryoları: [docs/ER_DIAGRAM_AND_TESTS.md](docs/ER_DIAGRAM_AND_TESTS.md)
- Postman koleksiyonu: [docs/postman_collection.json](docs/postman_collection.json)
