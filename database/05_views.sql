-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yönetim Sistemi
-- Dosya  : 05_views.sql
-- Amaç   : Zorunlu ve yardımcı VIEW tanımları
-- İçerik :
--   1) vw_bugun_giris_cikis          : Bugün giriş ve çıkış yapacak misafirler
--   2) vw_oda_durum_ve_son_temizlik  : Oda bazında güncel durum & son temizlik
--   3) vw_aktif_konaklamalar         : Halen konaklayan misafirler (yardımcı)
-- ============================================================================

USE otel_yonetim_sistemi;

-- ----------------------------------------------------------------------------
-- 1. Bugün giriş ve çıkış yapacak misafirler listesi
-- ----------------------------------------------------------------------------
DROP VIEW IF EXISTS vw_bugun_giris_cikis;
CREATE VIEW vw_bugun_giris_cikis AS
SELECT
    'GIRIS'                                     AS islem_turu,
    r.rezervasyon_id,
    k.konaklama_id,
    m.misafir_id,
    CONCAT(m.ad, ' ', m.soyad)                  AS misafir_ad_soyad,
    m.telefon,
    m.eposta,
    o.oda_id,
    o.oda_no,
    ot.tip_adi                                  AS oda_tipi,
    o.durum                                     AS oda_durumu,
    r.giris_tarihi,
    r.cikis_tarihi,
    r.kisi_sayisi,
    r.durum                                     AS rezervasyon_durumu,
    k.gercek_giris_zamani,
    k.gercek_cikis_zamani
  FROM Rezervasyon r
  INNER JOIN Misafir m     ON m.misafir_id = r.misafir_id
  INNER JOIN Oda o         ON o.oda_id = r.oda_id
  INNER JOIN OdaTipi ot    ON ot.oda_tipi_id = o.oda_tipi_id
  LEFT  JOIN Konaklama k   ON k.rezervasyon_id = r.rezervasyon_id
 WHERE r.giris_tarihi = CURDATE()
   AND r.durum IN ('beklemede', 'onayli')

UNION ALL

SELECT
    'CIKIS'                                     AS islem_turu,
    r.rezervasyon_id,
    k.konaklama_id,
    m.misafir_id,
    CONCAT(m.ad, ' ', m.soyad)                  AS misafir_ad_soyad,
    m.telefon,
    m.eposta,
    o.oda_id,
    o.oda_no,
    ot.tip_adi                                  AS oda_tipi,
    o.durum                                     AS oda_durumu,
    r.giris_tarihi,
    r.cikis_tarihi,
    r.kisi_sayisi,
    r.durum                                     AS rezervasyon_durumu,
    k.gercek_giris_zamani,
    k.gercek_cikis_zamani
  FROM Rezervasyon r
  INNER JOIN Misafir m     ON m.misafir_id = r.misafir_id
  INNER JOIN Oda o         ON o.oda_id = r.oda_id
  INNER JOIN OdaTipi ot    ON ot.oda_tipi_id = o.oda_tipi_id
  LEFT  JOIN Konaklama k   ON k.rezervasyon_id = r.rezervasyon_id
 WHERE r.cikis_tarihi = CURDATE()
   AND r.durum IN ('onayli', 'tamamlandi');

-- ----------------------------------------------------------------------------
-- 2. Oda bazında güncel durum ve son temizlik tarihi
--    MySQL 8.0 ROW_NUMBER() ile aynı dakikada birden fazla kayıt olsa bile
--    her oda için yalnızca tek ve en güncel temizlik satırı döndürülür.
-- ----------------------------------------------------------------------------
DROP VIEW IF EXISTS vw_oda_durum_ve_son_temizlik;
CREATE VIEW vw_oda_durum_ve_son_temizlik AS
WITH son_temizlik AS (
    SELECT
        tk.temizlik_id,
        tk.oda_id,
        tk.temizlik_tarihi,
        tk.durum AS temizlik_durumu,
        tk.notlar,
        CONCAT(p.ad, ' ', p.soyad) AS temizleyen_personel,
        ROW_NUMBER() OVER (
            PARTITION BY tk.oda_id
            ORDER BY tk.temizlik_tarihi DESC, tk.temizlik_id DESC
        ) AS sira_no
      FROM TemizlikKaydi tk
      INNER JOIN Personel p ON p.personel_id = tk.personel_id
)
SELECT
    o.oda_id,
    o.oda_no,
    o.kat,
    ot.tip_adi          AS oda_tipi,
    ot.kapasite,
    ot.temel_fiyat,
    o.durum             AS oda_durumu,
    st.temizlik_id      AS son_temizlik_id,
    st.temizlik_tarihi  AS son_temizlik_tarihi,
    st.temizlik_durumu  AS son_temizlik_durumu,
    st.temizleyen_personel,
    st.notlar           AS son_temizlik_notu
  FROM Oda o
  INNER JOIN OdaTipi ot      ON ot.oda_tipi_id = o.oda_tipi_id
  LEFT  JOIN son_temizlik st ON st.oda_id = o.oda_id AND st.sira_no = 1;

-- ----------------------------------------------------------------------------
-- 3. (Yardımcı View) Halen devam eden aktif konaklamalar özeti
-- ----------------------------------------------------------------------------
DROP VIEW IF EXISTS vw_aktif_konaklamalar;
CREATE VIEW vw_aktif_konaklamalar AS
SELECT
    k.konaklama_id,
    r.rezervasyon_id,
    o.oda_id,
    o.oda_no,
    ot.tip_adi                                      AS oda_tipi,
    m.misafir_id,
    CONCAT(m.ad, ' ', m.soyad)                      AS misafir_ad_soyad,
    m.telefon,
    r.giris_tarihi,
    r.cikis_tarihi,
    k.gercek_giris_zamani,
    CONCAT(p.ad, ' ', p.soyad)                      AS check_in_personel,
    COALESCE((
        SELECT SUM(kh.adet * eh.birim_fiyat)
          FROM KonaklamaHizmeti kh
          INNER JOIN EkHizmet eh ON eh.ek_hizmet_id = kh.ek_hizmet_id
         WHERE kh.konaklama_id = k.konaklama_id
    ), 0.00)                                        AS ek_hizmet_toplami,
    COALESCE((
        SELECT SUM(od.tutar)
          FROM Odeme od
         WHERE od.konaklama_id = k.konaklama_id
    ), 0.00)                                        AS odenen_toplam
  FROM Konaklama k
  INNER JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
  INNER JOIN Oda o         ON o.oda_id = r.oda_id
  INNER JOIN OdaTipi ot    ON ot.oda_tipi_id = o.oda_tipi_id
  INNER JOIN Misafir m     ON m.misafir_id = r.misafir_id
  INNER JOIN Personel p    ON p.personel_id = k.giris_personel_id
 WHERE k.gercek_cikis_zamani IS NULL;
