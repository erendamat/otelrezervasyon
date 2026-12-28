-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yönetim Sistemi
-- Dosya  : 02_indexes.sql
-- Amaç   : Performans indeksleri ve indeksli vs indekssiz sorgu karşılaştırması
-- Not    : Oda(oda_no) ve Misafir(eposta) sütunları UNIQUE kısıtı nedeniyle
--          MySQL tarafından otomatik B-Tree UNIQUE indeksine sahiptir.
--          Rapor için ayrıca açık isimlendirilmiş indeksler aşağıdadır.
-- ============================================================================

USE otel_yonetim_sistemi;

-- 1. Rezervasyon tarihleri ve çakışma/müsaitlik kontrol indeksleri
CREATE INDEX idx_rezervasyon_oda_durum_tarih
    ON Rezervasyon (oda_id, durum, giris_tarihi, cikis_tarihi);

CREATE INDEX idx_rezervasyon_tarihler
    ON Rezervasyon (giris_tarihi, cikis_tarihi);

CREATE INDEX idx_rezervasyon_misafir
    ON Rezervasyon (misafir_id);

-- 2. Oda arama ve durum filtreleme indeksi
-- (Oda.oda_no üzerinde UNIQUE indeks zaten mevcuttur)
CREATE INDEX idx_oda_tip_durum
    ON Oda (oda_tipi_id, durum);

-- 3. Sezon fiyatı aralık arama indeksi
CREATE INDEX idx_sezon_tip_tarih
    ON SezonFiyati (oda_tipi_id, baslangic_tarihi, bitis_tarihi);

-- 4. Temizlik kayıtlarında oda bazında son temizlik sorguları için indeks
CREATE INDEX idx_temizlik_oda_tarih
    ON TemizlikKaydi (oda_id, temizlik_tarihi DESC);

-- 5. Aylık gelir raporu ve ödeme filtreleme indeksi
CREATE INDEX idx_odeme_tarih
    ON Odeme (odeme_tarihi);

-- 6. Ek hizmet toplamı ve konaklama birleştirmeleri için indeks
CREATE INDEX idx_kh_konaklama_tarih
    ON KonaklamaHizmeti (konaklama_id, hizmet_tarihi);

-- 7. Denetim günlüğü filtreleme indeksi
CREATE INDEX idx_islemlog_tablo_zaman
    ON IslemLog (tablo_adi, islem_zamani DESC);

-- ============================================================================
-- RAPOR İÇİN İNDEKSLİ VS İNDEKSSİZ PERFORMANS KARŞILAŞTIRMA SENARYOSU
-- ============================================================================
-- Not: 06_sample_data.sql yüklendikten sonra aşağıdaki sorguları MySQL Workbench
--      veya mysql CLI üzerinden tek tek çalıştırıp çıktıları raporunuza ekleyin.
--
-- Mevcut indeksleri görmek için:
--   SHOW INDEX FROM Rezervasyon;
--   SHOW INDEX FROM Oda;
--   SHOW INDEX FROM Misafir;
--
-- SENARYO A: Rezervasyon tarih aralığı sorgusu
-- (1) İndekssiz (Full Table Scan zorlaması):
--   EXPLAIN ANALYZE
--   SELECT rez.rezervasyon_id, rez.oda_id, rez.giris_tarihi, rez.cikis_tarihi, rez.durum
--   FROM Rezervasyon rez IGNORE INDEX (idx_rezervasyon_tarihler, idx_rezervasyon_oda_durum_tarih)
--   WHERE rez.giris_tarihi BETWEEN DATE_SUB(CURDATE(), INTERVAL 60 DAY) AND DATE_ADD(CURDATE(), INTERVAL 30 DAY);
--
-- (2) İndeksli (Index Range Scan):
--   EXPLAIN ANALYZE
--   SELECT rez.rezervasyon_id, rez.oda_id, rez.giris_tarihi, rez.cikis_tarihi, rez.durum
--   FROM Rezervasyon rez USE INDEX (idx_rezervasyon_tarihler)
--   WHERE rez.giris_tarihi BETWEEN DATE_SUB(CURDATE(), INTERVAL 60 DAY) AND DATE_ADD(CURDATE(), INTERVAL 30 DAY);
--
-- SENARYO B: Oda numarası ve çakışma kontrolü (Trigger & SP içindeki kritik sorgu)
-- (1) İndekssiz:
--   EXPLAIN ANALYZE
--   SELECT COUNT(*)
--   FROM Rezervasyon IGNORE INDEX (idx_rezervasyon_oda_durum_tarih, idx_rezervasyon_tarihler)
--   WHERE oda_id = 5
--     AND durum IN ('beklemede', 'onayli')
--     AND giris_tarihi < DATE_ADD(CURDATE(), INTERVAL 15 DAY)
--     AND cikis_tarihi > DATE_ADD(CURDATE(), INTERVAL 10 DAY);
--
-- (2) İndeksli:
--   EXPLAIN ANALYZE
--   SELECT COUNT(*)
--   FROM Rezervasyon USE INDEX (idx_rezervasyon_oda_durum_tarih)
--   WHERE oda_id = 5
--     AND durum IN ('beklemede', 'onayli')
--     AND giris_tarihi < DATE_ADD(CURDATE(), INTERVAL 15 DAY)
--     AND cikis_tarihi > DATE_ADD(CURDATE(), INTERVAL 10 DAY);
--
-- SENARYO C: Misafir e-posta araması (Giriş / Login sorgusu)
-- (1) İndekssiz:
--   EXPLAIN ANALYZE
--   SELECT misafir_id, ad, soyad, eposta
--   FROM Misafir IGNORE INDEX (eposta)
--   WHERE eposta = 'misafir25@otel.com';
--
-- (2) İndeksli (UNIQUE B-Tree lookup - const):
--   EXPLAIN ANALYZE
--   SELECT misafir_id, ad, soyad, eposta
--   FROM Misafir
--   WHERE eposta = 'misafir25@otel.com';
-- ============================================================================
