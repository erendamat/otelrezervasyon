# ER Diyagramı, Normalizasyon ve Video Demo Test Senaryoları

## 1. Mermaid ER Diyagramı (Rapora Eklenmeye Hazır)

```mermaid
erDiagram
    OdaTipi ||--o{ Oda : "kategorisi"
    OdaTipi ||--o{ SezonFiyati : "fiyatlanir"
    Misafir ||--o| Kullanici : "girisi"
    Personel ||--o| Kullanici : "girisi"
    Misafir ||--o{ Rezervasyon : "yapar"
    Oda ||--o{ Rezervasyon : "rezerve_edilir"
    Rezervasyon ||--o| Konaklama : "check_in"
    Personel ||--o{ Konaklama : "giris_islemi"
    Personel ||--o{ Konaklama : "cikis_islemi"
    Konaklama ||--o{ KonaklamaHizmeti : "icerir"
    EkHizmet ||--o{ KonaklamaHizmeti : "secilir"
    Konaklama ||--o{ Odeme : "tahsilat"
    Oda ||--o{ TemizlikKaydi : "temizlenir"
    Personel ||--o{ TemizlikKaydi : "temizler"

    OdaTipi {
        int oda_tipi_id PK
        varchar tip_adi UK
        tinyint kapasite
        text aciklama
        decimal temel_fiyat
    }
    Oda {
        int oda_id PK
        varchar oda_no UK
        tinyint kat
        int oda_tipi_id FK
        enum durum
    }
    SezonFiyati {
        int sezon_fiyati_id PK
        int oda_tipi_id FK
        varchar sezon_adi
        date baslangic_tarihi
        date bitis_tarihi
        decimal gecelik_fiyat
    }
    Misafir {
        int misafir_id PK
        varchar ad
        varchar soyad
        varchar tc_pasaport_no UK
        varchar telefon
        varchar eposta UK
        date dogum_tarihi
    }
    Personel {
        int personel_id PK
        varchar ad
        varchar soyad
        enum gorev
        date ise_giris_tarihi
        boolean aktif_mi
    }
    Kullanici {
        int kullanici_id PK
        varchar kullanici_adi UK
        varchar eposta UK
        varchar sifre_hash
        enum rol
        int misafir_id FK_UK
        int personel_id FK_UK
        datetime olusturma_tarihi
    }
    Rezervasyon {
        int rezervasyon_id PK
        int misafir_id FK
        int oda_id FK
        date giris_tarihi
        date cikis_tarihi
        tinyint kisi_sayisi
        enum durum
        datetime olusturma_tarihi
    }
    Konaklama {
        int konaklama_id PK
        int rezervasyon_id FK_UK
        datetime gercek_giris_zamani
        datetime gercek_cikis_zamani
        int giris_personel_id FK
        int cikis_personel_id FK
    }
    EkHizmet {
        int ek_hizmet_id PK
        varchar hizmet_adi UK
        decimal birim_fiyat
    }
    KonaklamaHizmeti {
        int konaklama_hizmeti_id PK
        int konaklama_id FK
        int ek_hizmet_id FK
        smallint adet
        datetime hizmet_tarihi
    }
    Odeme {
        int odeme_id PK
        int konaklama_id FK
        decimal tutar
        enum odeme_turu
        datetime odeme_tarihi
    }
    TemizlikKaydi {
        int temizlik_id PK
        int oda_id FK
        int personel_id FK
        datetime temizlik_tarihi
        enum durum
        varchar notlar
    }
    IslemLog {
        bigint log_id PK
        varchar tablo_adi
        enum islem_tipi
        int kayit_id
        datetime islem_zamani
        text detay
    }
```

### 3NF (Üçüncü Normal Form) Doğrulaması
- **1NF:** Tüm hücreler atomiktir; tekrarlayan gruplar (`KonaklamaHizmeti`, `Odeme`, `TemizlikKaydi`) ayrı tablolara bölünmüştür.
- **2NF:** Tüm tablolar tekil `PRIMARY KEY` kullandığından kısmi bağımlılık yoktur.
- **3NF:** Geçişli bağımlılık yoktur. Örneğin `Oda` tablosunda `tip_adi` veya `temel_fiyat` tutulmaz; `oda_tipi_id` üzerinden `OdaTipi` tablosuna bağlanır. Konaklama toplam tutarı türetilmiş bir değer olduğu için saklanmaz, `sp_konaklama_tutar_hesapla` ile dinamik hesaplanır.

---

## 2. Video Demosu Test Senaryoları

### Senaryo 1: Çakışan Rezervasyon Engeli (TRIGGER)
**Amaç:** Uygulama katmanından bağımsız olarak MySQL trigger'ının (`trg_rezervasyon_cakisma_insert`) aynı oda için çakışan tarihleri reddettiğini göstermek.

1. Mevcut aktif bir rezervasyonu görün:
   ```sql
   SELECT rezervasyon_id, oda_id, giris_tarihi, cikis_tarihi, durum
   FROM Rezervasyon
   WHERE oda_id = 1 AND durum IN ('beklemede', 'onayli')
   LIMIT 3;
   ```
2. Aynı `oda_id = 1` ve çakışan tarihlerle `INSERT` deneyin:
   ```sql
   INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
   VALUES (10, 1, DATE_SUB(CURDATE(), INTERVAL 1 DAY), DATE_ADD(CURDATE(), INTERVAL 1 DAY), 1, 'onayli');
   ```
3. **Beklenen Sonuç:** MySQL `Error Code: 1644 (45000)` fırlatır:
   `Çakışan rezervasyon: Bu oda belirtilen tarih aralığında zaten rezerve edilmiştir.`
   Aynı testi **Web Arayüzü → Resepsiyon → + Yeni Rezervasyon** veya **Postman (`POST /api/rezervasyonlar`)** ile yaptığınızda API `HTTP 409 Conflict` ve aynı Türkçe mesajı döndürür.

---

### Senaryo 2: Kapasite Aşımı Engeli (TRIGGER)
```sql
-- oda_id = 1 "Standart Tek Kisilik" (kapasite = 1)
INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
VALUES (10, 1, DATE_ADD(CURDATE(), INTERVAL 50 DAY), DATE_ADD(CURDATE(), INTERVAL 53 DAY), 3, 'onayli');
```
**Beklenen Sonuç:** `Error Code: 1644` — `Kişi sayısı seçilen oda tipinin maksimum kapasitesini aşıyor.`

---

### Senaryo 3: Check-in / Check-out Otomatik Oda Durumu (TRIGGER)
1. `vw_bugun_giris_cikis` listesinden bugün `'GIRIS'` durumunda olan bir rezervasyonu seçin (`oda_id = 7`).
2. Check-in öncesi oda durumunu kontrol edin (`'bos'`):
   ```sql
   SELECT oda_id, oda_no, durum FROM Oda WHERE oda_id = 7;
   ```
3. Check-in yapın (`POST /api/konaklamalar` veya SQL):
   ```sql
   INSERT INTO Konaklama (rezervasyon_id, giris_personel_id)
   SELECT rezervasyon_id, 3 FROM Rezervasyon WHERE oda_id = 7 AND giris_tarihi = CURDATE() LIMIT 1;
   ```
4. **Beklenen Sonuç:** Trigger otomatik çalışır; `Oda.durum` değeri **`'dolu'`** olur.

---

### Senaryo 4: Başarısız Check-out İşleminde ATOMİK `ROLLBACK` (TRANSACTION)
**Amaç:** Konaklama kapatıldıktan hemen sonra ödeme adımı hata verirse **hem konaklamanın hem trigger'ın yaptığı oda durumu ve `IslemLog` değişikliğinin geri alındığını** göstermek.

1. Bugün çıkış yapacak aktif bir konaklamayı (`oda_id = 5`) bulun:
   ```sql
   SELECT konaklama_id, oda_no, oda_durumu, gercek_cikis_zamani
   FROM vw_bugun_giris_cikis
   WHERE islem_turu = 'CIKIS' AND gercek_cikis_zamani IS NULL
   LIMIT 1;
   ```
2. Gerçek borcu öğrenin (ör. `@kalan`):
   ```sql
   CALL sp_konaklama_tutar_hesapla(@kon_id, @kon_ucret, @ek_ucret, @toplam, @odenen, @kalan);
   ```
3. **Kasıtlı başarısız check-out** (eksik ödeme: `1.00` TL veya geçersiz tür `'kripto'`):
   ```sql
   CALL sp_checkout_yap(@kon_id, 3, 1.00, 'kart');
   ```
   - **Beklenen Hata:** `Check-out başarısız: Ödeme tutarı kalan bakiyeden az olamaz (ROLLBACK uygulandı).`
4. Doğrulama sorgusu:
   ```sql
   SELECT konaklama_id, gercek_cikis_zamani FROM Konaklama WHERE konaklama_id = @kon_id; -- NULL kalmalı!
   SELECT oda_id, oda_no, durum FROM Oda WHERE oda_id = 5;                                -- 'dolu' kalmalı!
   SELECT COUNT(*) FROM Odeme WHERE konaklama_id = @kon_id;                               -- 0 kalmalı!
   ```
5. **Başarılı check-out** (tam bakiye ile):
   ```sql
   CALL sp_checkout_yap(@kon_id, 3, @kalan, 'kart');
   ```
   - **Beklenen Sonuç:** `Konaklama.gercek_cikis_zamani` dolar, `Oda.durum` **`'temizlikte'`**, `Rezervasyon.durum` **`'tamamlandi'`**, `Odeme` kaydedilir ve `IslemLog` tablosuna kayıtlar düşer.

---

### Senaryo 5: `IslemLog` Trigger Denetim Geçmişi
```sql
SELECT log_id, tablo_adi, islem_tipi, kayit_id, islem_zamani, detay
FROM IslemLog
ORDER BY log_id DESC
LIMIT 15;
```
**Beklenen Sonuç:** Hem `Rezervasyon` hem `Odeme` üzerindeki `INSERT`, `UPDATE`, `DELETE` kayıtları zaman damgası ve eski→yeni detaylarıyla listelenir. (Aynı ekran **Yönetici → İşlem Logları** sekmesinde de görünür.)

---

### Senaryo 6: İndeksli vs İndekssiz Performans Karşılaştırması
`database/02_indexes.sql` dosyasının alt bölümündeki `EXPLAIN ANALYZE` sorgularını MySQL Workbench'te çalıştırarak `actual time` ve tarama tipini (`Table scan` vs `Index range scan` / `const lookup`) ekran görüntüsüyle rapora ekleyin.
