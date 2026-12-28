-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yönetim Sistemi
-- Dosya  : 04_procedures.sql
-- Amaç   : Zorunlu Saklı Yordamlar (Stored Procedures) ve Transaction Check-out
-- İçerik :
--   1) sp_bos_odalari_getir              : Tarih + oda tipi için boş odalar
--   2) sp_konaklama_tutar_hesapla        : Sezon fiyatı + ek hizmet toplamı
--   3) sp_aylik_doluluk_ve_gelir_raporu  : Aylık doluluk (%) ve gelir raporu
--   4) sp_checkout_yap                   : Tek transaction içinde atomik check-out
-- ============================================================================

USE otel_yonetim_sistemi;

DELIMITER $$

-- ----------------------------------------------------------------------------
-- 1. Verilen tarih aralığı ve oda tipi için boş odaları listeleyen prosedür
--    p_oda_tipi_id NULL geçilirse tüm oda tipleri aranır.
--    Ek olarak her geceye ait sezon fiyatı toplamını da tahmini olarak döner.
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_bos_odalari_getir$$
CREATE PROCEDURE sp_bos_odalari_getir(
    IN p_giris_tarihi DATE,
    IN p_cikis_tarihi DATE,
    IN p_oda_tipi_id  INT
)
BEGIN
    IF p_giris_tarihi IS NULL OR p_cikis_tarihi IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Giriş ve çıkış tarihleri zorunludur.';
    END IF;

    IF p_cikis_tarihi <= p_giris_tarihi THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Çıkış tarihi giriş tarihinden büyük olmalıdır.';
    END IF;

    WITH RECURSIVE geceler AS (
        SELECT p_giris_tarihi AS gece_tarihi
        UNION ALL
        SELECT DATE_ADD(gece_tarihi, INTERVAL 1 DAY)
          FROM geceler
         WHERE DATE_ADD(gece_tarihi, INTERVAL 1 DAY) < p_cikis_tarihi
    ),
    tip_fiyatlari AS (
        SELECT
            ot.oda_tipi_id,
            COUNT(g.gece_tarihi) AS gece_sayisi,
            SUM(
                COALESCE(
                    (
                        SELECT sf.gecelik_fiyat
                          FROM SezonFiyati sf
                         WHERE sf.oda_tipi_id = ot.oda_tipi_id
                           AND g.gece_tarihi BETWEEN sf.baslangic_tarihi AND sf.bitis_tarihi
                         ORDER BY sf.baslangic_tarihi DESC, sf.sezon_fiyati_id DESC
                         LIMIT 1
                    ),
                    ot.temel_fiyat
                )
            ) AS tahmini_toplam_tutar
          FROM OdaTipi ot
          CROSS JOIN geceler g
         GROUP BY ot.oda_tipi_id
    )
    SELECT
        o.oda_id,
        o.oda_no,
        o.kat,
        ot.oda_tipi_id,
        ot.tip_adi,
        ot.kapasite,
        ot.temel_fiyat,
        o.durum,
        tf.gece_sayisi,
        tf.tahmini_toplam_tutar
      FROM Oda o
      INNER JOIN OdaTipi ot ON ot.oda_tipi_id = o.oda_tipi_id
      INNER JOIN tip_fiyatlari tf ON tf.oda_tipi_id = ot.oda_tipi_id
    -- Bakımdaki odalar hiçbir tarih için listelenmez.
    -- Giriş tarihi bugün veya öncesi ise anlık durumu 'dolu' olan odalar kesinlikle hariç tutulur.
    -- Ayrıca [p_giris_tarihi, p_cikis_tarihi) aralığında aktif (beklemede/onayli) rezervasyonu
    -- veya henüz çıkışı yapılmamış (gercek_cikis_zamani IS NULL) aktif konaklaması olan odalar hariç tutulur.
     WHERE o.durum <> 'bakimda'
       AND NOT (p_giris_tarihi <= CURDATE() AND o.durum = 'dolu')
       AND (p_oda_tipi_id IS NULL OR o.oda_tipi_id = p_oda_tipi_id)
       AND NOT EXISTS (
           SELECT 1
             FROM Rezervasyon r
            WHERE r.oda_id = o.oda_id
              AND r.durum IN ('beklemede', 'onayli')
              AND r.giris_tarihi < p_cikis_tarihi
              AND r.cikis_tarihi > p_giris_tarihi
       )
       AND NOT EXISTS (
           SELECT 1
             FROM Konaklama k
             INNER JOIN Rezervasyon r2 ON r2.rezervasyon_id = k.rezervasyon_id
            WHERE r2.oda_id = o.oda_id
              AND k.gercek_cikis_zamani IS NULL
              AND r2.giris_tarihi < p_cikis_tarihi
              AND GREATEST(r2.cikis_tarihi, DATE_ADD(CURDATE(), INTERVAL 1 DAY)) > p_giris_tarihi
       )
     ORDER BY ot.oda_tipi_id, o.kat, o.oda_no;
END$$

-- ----------------------------------------------------------------------------
-- 2. Bir konaklamanın toplam tutarını hesaplayan prosedür
--    (Her geceye ait sezon fiyatı — yoksa OdaTipi temel fiyatı — + ek hizmetler)
--    OUT parametrelerini doldurur ve tek satırlık özet sonuç seti döner.
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_konaklama_tutar_hesapla$$
CREATE PROCEDURE sp_konaklama_tutar_hesapla(
    IN  p_konaklama_id      INT,
    OUT p_konaklama_ucreti  DECIMAL(10, 2),
    OUT p_ek_hizmet_ucreti  DECIMAL(10, 2),
    OUT p_toplam_tutar      DECIMAL(10, 2),
    OUT p_odenen_tutar      DECIMAL(10, 2),
    OUT p_kalan_tutar       DECIMAL(10, 2)
)
BEGIN
    DECLARE v_giris_tarihi  DATE;
    DECLARE v_cikis_tarihi  DATE;
    DECLARE v_oda_tipi_id   INT;
    DECLARE v_temel_fiyat   DECIMAL(10, 2);
    DECLARE v_gece_sayisi   INT DEFAULT 0;

    SELECT
        r.giris_tarihi,
        r.cikis_tarihi,
        ot.oda_tipi_id,
        ot.temel_fiyat
      INTO
        v_giris_tarihi,
        v_cikis_tarihi,
        v_oda_tipi_id,
        v_temel_fiyat
      FROM Konaklama k
      INNER JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
      INNER JOIN Oda o         ON o.oda_id = r.oda_id
      INNER JOIN OdaTipi ot    ON ot.oda_tipi_id = o.oda_tipi_id
     WHERE k.konaklama_id = p_konaklama_id;

    IF v_giris_tarihi IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Belirtilen konaklama_id bulunamadı.';
    END IF;

    -- Her gece için geçerli sezon fiyatı (yoksa temel_fiyat) toplamı
    WITH RECURSIVE geceler AS (
        SELECT v_giris_tarihi AS gece_tarihi
        UNION ALL
        SELECT DATE_ADD(gece_tarihi, INTERVAL 1 DAY)
          FROM geceler
         WHERE DATE_ADD(gece_tarihi, INTERVAL 1 DAY) < v_cikis_tarihi
    )
    SELECT
        COUNT(*),
        COALESCE(
            SUM(
                COALESCE(
                    (
                        SELECT sf.gecelik_fiyat
                          FROM SezonFiyati sf
                         WHERE sf.oda_tipi_id = v_oda_tipi_id
                           AND g.gece_tarihi BETWEEN sf.baslangic_tarihi AND sf.bitis_tarihi
                         ORDER BY sf.baslangic_tarihi DESC, sf.sezon_fiyati_id DESC
                         LIMIT 1
                    ),
                    v_temel_fiyat
                )
            ),
            0.00
        )
      INTO v_gece_sayisi, p_konaklama_ucreti
      FROM geceler g;

    -- Ek hizmetler toplamı
    SELECT COALESCE(SUM(kh.adet * eh.birim_fiyat), 0.00)
      INTO p_ek_hizmet_ucreti
      FROM KonaklamaHizmeti kh
      INNER JOIN EkHizmet eh ON eh.ek_hizmet_id = kh.ek_hizmet_id
     WHERE kh.konaklama_id = p_konaklama_id;

    -- Mevcut ödemeler toplamı
    SELECT COALESCE(SUM(od.tutar), 0.00)
      INTO p_odenen_tutar
      FROM Odeme od
     WHERE od.konaklama_id = p_konaklama_id;

    SET p_toplam_tutar = p_konaklama_ucreti + p_ek_hizmet_ucreti;
    SET p_kalan_tutar  = GREATEST(p_toplam_tutar - p_odenen_tutar, 0.00);

    SELECT
        p_konaklama_id      AS konaklama_id,
        v_giris_tarihi      AS giris_tarihi,
        v_cikis_tarihi      AS cikis_tarihi,
        v_gece_sayisi       AS gece_sayisi,
        p_konaklama_ucreti  AS konaklama_ucreti,
        p_ek_hizmet_ucreti  AS ek_hizmet_ucreti,
        p_toplam_tutar      AS toplam_tutar,
        p_odenen_tutar      AS odenen_tutar,
        p_kalan_tutar       AS kalan_tutar;
END$$

-- ----------------------------------------------------------------------------
-- 3. Aylık doluluk oranı ve gelir raporu üreten prosedür
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_aylik_doluluk_ve_gelir_raporu$$
CREATE PROCEDURE sp_aylik_doluluk_ve_gelir_raporu(
    IN p_yil INT,
    IN p_ay  INT
)
BEGIN
    DECLARE v_ay_basi           DATE;
    DECLARE v_ay_sonu           DATE;
    DECLARE v_gun_sayisi        INT;
    DECLARE v_toplam_oda        INT;
    DECLARE v_maks_oda_gece     INT;
    DECLARE v_dolu_oda_gece     INT;
    DECLARE v_rezervasyon_adet  INT;
    DECLARE v_iptal_adet        INT;
    DECLARE v_konaklama_adet    INT;
    DECLARE v_odeme_geliri      DECIMAL(12, 2);
    DECLARE v_nakit_gelir       DECIMAL(12, 2);
    DECLARE v_kart_gelir        DECIMAL(12, 2);
    DECLARE v_ek_hizmet_geliri  DECIMAL(12, 2);

    IF p_yil < 2000 OR p_yil > 2100 OR p_ay < 1 OR p_ay > 12 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Geçersiz yıl veya ay parametresi (yıl: 2000-2100, ay: 1-12).';
    END IF;

    SET v_ay_basi    = STR_TO_DATE(CONCAT(p_yil, '-', LPAD(p_ay, 2, '0'), '-01'), '%Y-%m-%d');
    SET v_ay_sonu    = LAST_DAY(v_ay_basi);
    SET v_gun_sayisi = DAY(v_ay_sonu);

    SELECT COUNT(*) INTO v_toplam_oda FROM Oda;
    SET v_maks_oda_gece = v_toplam_oda * v_gun_sayisi;

    -- İlgili aydaki her bir takvim günü için dolu oda-gece sayısı
    WITH RECURSIVE gunler AS (
        SELECT v_ay_basi AS gun
        UNION ALL
        SELECT DATE_ADD(gun, INTERVAL 1 DAY)
          FROM gunler
         WHERE gun < v_ay_sonu
    )
    SELECT COUNT(*)
      INTO v_dolu_oda_gece
      FROM gunler g
      INNER JOIN Rezervasyon r
              ON r.durum IN ('onayli', 'tamamlandi')
             AND g.gun >= r.giris_tarihi
             AND g.gun < r.cikis_tarihi;

    -- Ay içinde başlayan rezervasyon / iptal sayıları
    SELECT
        COUNT(*),
        COALESCE(SUM(CASE WHEN durum = 'iptal' THEN 1 ELSE 0 END), 0)
      INTO v_rezervasyon_adet, v_iptal_adet
      FROM Rezervasyon
     WHERE giris_tarihi BETWEEN v_ay_basi AND v_ay_sonu;

    -- Ay içinde check-in yapılan konaklama sayısı
    SELECT COUNT(*)
      INTO v_konaklama_adet
      FROM Konaklama
     WHERE gercek_giris_zamani >= v_ay_basi
       AND gercek_giris_zamani < DATE_ADD(v_ay_sonu, INTERVAL 1 DAY);

    -- Ay içinde tahsil edilen ödeme gelirleri
    SELECT
        COALESCE(SUM(tutar), 0.00),
        COALESCE(SUM(CASE WHEN odeme_turu = 'nakit' THEN tutar ELSE 0.00 END), 0.00),
        COALESCE(SUM(CASE WHEN odeme_turu = 'kart'  THEN tutar ELSE 0.00 END), 0.00)
      INTO v_odeme_geliri, v_nakit_gelir, v_kart_gelir
      FROM Odeme
     WHERE odeme_tarihi >= v_ay_basi
       AND odeme_tarihi < DATE_ADD(v_ay_sonu, INTERVAL 1 DAY);

    -- Ay içindeki ek hizmet satışları toplamı
    SELECT COALESCE(SUM(kh.adet * eh.birim_fiyat), 0.00)
      INTO v_ek_hizmet_geliri
      FROM KonaklamaHizmeti kh
      INNER JOIN EkHizmet eh ON eh.ek_hizmet_id = kh.ek_hizmet_id
     WHERE kh.hizmet_tarihi >= v_ay_basi
       AND kh.hizmet_tarihi < DATE_ADD(v_ay_sonu, INTERVAL 1 DAY);

    SELECT
        p_yil                                                       AS yil,
        p_ay                                                        AS ay,
        v_ay_basi                                                   AS donem_baslangic,
        v_ay_sonu                                                   AS donem_bitis,
        v_toplam_oda                                                AS toplam_oda_sayisi,
        v_gun_sayisi                                                AS ayin_gun_sayisi,
        v_maks_oda_gece                                             AS maksimum_oda_gece,
        v_dolu_oda_gece                                             AS dolu_oda_gece,
        ROUND(
            COALESCE(v_dolu_oda_gece / NULLIF(v_maks_oda_gece, 0), 0) * 100,
            2
        )                                                           AS doluluk_orani_yuzde,
        v_rezervasyon_adet                                          AS rezervasyon_sayisi,
        v_iptal_adet                                                AS iptal_sayisi,
        v_konaklama_adet                                            AS konaklama_sayisi,
        v_ek_hizmet_geliri                                          AS ek_hizmet_geliri,
        v_nakit_gelir                                               AS nakit_odeme_geliri,
        v_kart_gelir                                                AS kart_odeme_geliri,
        v_odeme_geliri                                              AS toplam_tahsilat_geliri;
END$$

-- ----------------------------------------------------------------------------
-- 4. Atomik Check-out Transaction Prosedürü (ROLLBACK garantili)
--    Adımlar tek transaction içinde yürütülür:
--      1) Konaklama kapatılır -> Trigger odayı 'temizlikte', rezervasyonu 'tamamlandi' yapar.
--      2) Ödeme kaydedilir    -> Trigger IslemLog kaydını yazar.
--    Herhangi bir hata (yetersiz ödeme, geçersiz ödeme türü, negatif tutar vb.)
--    oluştuğunda EXIT HANDLER tüm değişiklikleri (trigger etkileri dahil) ROLLBACK eder.
-- ----------------------------------------------------------------------------
DROP PROCEDURE IF EXISTS sp_checkout_yap$$
CREATE PROCEDURE sp_checkout_yap(
    IN p_konaklama_id      INT,
    IN p_cikis_personel_id INT,
    IN p_odeme_tutari      DECIMAL(10, 2),
    IN p_odeme_turu        VARCHAR(10)
)
BEGIN
    DECLARE v_giris_tarihi      DATE;
    DECLARE v_cikis_tarihi      DATE;
    DECLARE v_gercek_cikis      DATETIME;
    DECLARE v_oda_tipi_id       INT;
    DECLARE v_temel_fiyat       DECIMAL(10, 2);
    DECLARE v_konaklama_ucreti  DECIMAL(10, 2) DEFAULT 0.00;
    DECLARE v_ek_hizmet_ucreti  DECIMAL(10, 2) DEFAULT 0.00;
    DECLARE v_odenen_tutar      DECIMAL(10, 2) DEFAULT 0.00;
    DECLARE v_kalan_tutar       DECIMAL(10, 2) DEFAULT 0.00;
    DECLARE v_personel_var_mi   INT DEFAULT 0;

    DECLARE EXIT HANDLER FOR SQLEXCEPTION
    BEGIN
        ROLLBACK;
        RESIGNAL;
    END;

    START TRANSACTION;

    -- Konaklama satırını kilitle (eşzamanlı check-out önlemi)
    SELECT
        r.giris_tarihi,
        r.cikis_tarihi,
        k.gercek_cikis_zamani,
        ot.oda_tipi_id,
        ot.temel_fiyat
      INTO
        v_giris_tarihi,
        v_cikis_tarihi,
        v_gercek_cikis,
        v_oda_tipi_id,
        v_temel_fiyat
      FROM Konaklama k
      INNER JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
      INNER JOIN Oda o         ON o.oda_id = r.oda_id
      INNER JOIN OdaTipi ot    ON ot.oda_tipi_id = o.oda_tipi_id
     WHERE k.konaklama_id = p_konaklama_id
     FOR UPDATE;

    IF v_giris_tarihi IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Check-out başarısız: konaklama_id bulunamadı.';
    END IF;

    IF v_gercek_cikis IS NOT NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Check-out başarısız: Bu konaklama zaten kapatılmış.';
    END IF;

    SELECT COUNT(*) INTO v_personel_var_mi
      FROM Personel
     WHERE personel_id = p_cikis_personel_id AND aktif_mi = TRUE;

    IF v_personel_var_mi = 0 THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Check-out başarısız: Geçerli aktif personel bulunamadı.';
    END IF;

    -- Toplam konaklama ücretini hesapla
    WITH RECURSIVE geceler AS (
        SELECT v_giris_tarihi AS gece_tarihi
        UNION ALL
        SELECT DATE_ADD(gece_tarihi, INTERVAL 1 DAY)
          FROM geceler
         WHERE DATE_ADD(gece_tarihi, INTERVAL 1 DAY) < v_cikis_tarihi
    )
    SELECT COALESCE(
        SUM(
            COALESCE(
                (
                    SELECT sf.gecelik_fiyat
                      FROM SezonFiyati sf
                     WHERE sf.oda_tipi_id = v_oda_tipi_id
                       AND g.gece_tarihi BETWEEN sf.baslangic_tarihi AND sf.bitis_tarihi
                     ORDER BY sf.baslangic_tarihi DESC, sf.sezon_fiyati_id DESC
                     LIMIT 1
                ),
                v_temel_fiyat
            )
        ),
        0.00
    )
      INTO v_konaklama_ucreti
      FROM geceler g;

    SELECT COALESCE(SUM(kh.adet * eh.birim_fiyat), 0.00)
      INTO v_ek_hizmet_ucreti
      FROM KonaklamaHizmeti kh
      INNER JOIN EkHizmet eh ON eh.ek_hizmet_id = kh.ek_hizmet_id
     WHERE kh.konaklama_id = p_konaklama_id;

    SELECT COALESCE(SUM(tutar), 0.00)
      INTO v_odenen_tutar
      FROM Odeme
     WHERE konaklama_id = p_konaklama_id;

    SET v_kalan_tutar = GREATEST((v_konaklama_ucreti + v_ek_hizmet_ucreti) - v_odenen_tutar, 0.00);

    -- Adım 1: Konaklamayı kapat (Trigger: Oda='temizlikte', Rezervasyon='tamamlandi')
    UPDATE Konaklama
       SET gercek_cikis_zamani = NOW(),
           cikis_personel_id   = p_cikis_personel_id
     WHERE konaklama_id = p_konaklama_id;

    -- Adım 2: Kalan bakiye varsa ödemeyi kaydet (hata oluşursa Adım 1 de ROLLBACK olur!)
    IF p_odeme_turu IS NULL OR p_odeme_turu NOT IN ('nakit', 'kart') THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Check-out başarısız: Ödeme türü nakit veya kart olmalıdır (ROLLBACK uygulandı).';
    END IF;

    IF v_kalan_tutar > 0 THEN
        IF p_odeme_tutari IS NULL OR p_odeme_tutari < v_kalan_tutar THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Check-out başarısız: Ödeme tutarı kalan bakiyeden az olamaz (ROLLBACK uygulandı).';
        END IF;

        INSERT INTO Odeme (konaklama_id, tutar, odeme_turu, odeme_tarihi)
        VALUES (p_konaklama_id, p_odeme_tutari, p_odeme_turu, NOW());
    ELSEIF p_odeme_tutari IS NOT NULL AND p_odeme_tutari > 0 THEN
        INSERT INTO Odeme (konaklama_id, tutar, odeme_turu, odeme_tarihi)
        VALUES (p_konaklama_id, p_odeme_tutari, p_odeme_turu, NOW());
    END IF;

    COMMIT;

    SELECT
        p_konaklama_id                          AS konaklama_id,
        'TAMAMLANDI'                            AS islem_durumu,
        v_konaklama_ucreti + v_ek_hizmet_ucreti AS toplam_tutar,
        v_odenen_tutar + COALESCE(p_odeme_tutari, 0.00) AS yeni_odenen_toplam,
        p_odeme_turu                            AS odeme_turu;
END$$

DELIMITER ;
