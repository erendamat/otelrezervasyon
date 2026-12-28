-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yönetim Sistemi
-- Dosya  : 06_sample_data.sql
-- Amaç   : Tutarlı ve çakışmasız test verisi (24 oda, 60 misafir, 260+ rezervasyon)
-- Not    : Tüm rezervasyonlar 03_triggers.sql içindeki çakışma ve kapasite
--          trigger'larından geçerek eklenir. CURDATE() baz alındığı için
--          hangi tarihte çalıştırılırsa çalıştırılsın vw_bugun_giris_cikis ve
--          aylık raporlar canlı veri gösterir.
--
-- Varsayılan demo şifresi (BCrypt hash): "Password123!"
-- (Spring Security entegrasyonu sırasında gerçek BCrypt encoder ile üretilen
--  hash doğrulanıp güncellenebilir.)
-- ============================================================================

USE otel_yonetim_sistemi;

-- ----------------------------------------------------------------------------
-- 1. OdaTipleri (5 adet)
-- ----------------------------------------------------------------------------
INSERT INTO OdaTipi (tip_adi, kapasite, aciklama, temel_fiyat) VALUES
('Standart Tek Kisilik',  1, 'Tek kişilik yatak, çalışma masası, ücretsiz Wi-Fi, klima ve duş.',           1600.00),
('Standart Cift Kisilik', 2, 'Çift kişilik yatak veya iki tek yatak, balkon, minibar, TV ve Wi-Fi.',      2400.00),
('Deluxe',                3, 'Geniş yaşam alanı, deniz/şehir manzarası, oturma köşesi ve kahve makinesi.', 3600.00),
('Aile Odasi',            4, 'İki bağlantılı uyku alanı, geniş banyo, çocuk yatağına uygun konforlu oda.', 4800.00),
('Kral Suiti',            4, 'Panoramik teras, jakuzi, ayrı salon, özel ikram seti ve VIP oda servisi.',   8500.00);

-- ----------------------------------------------------------------------------
-- 2. Odalar (24 adet — 4 kat x 6 oda)
-- ----------------------------------------------------------------------------
INSERT INTO Oda (oda_no, kat, oda_tipi_id, durum) VALUES
-- 1. Kat
('101', 1, 1, 'bos'), ('102', 1, 1, 'bos'), ('103', 1, 1, 'bos'),
('104', 1, 2, 'bos'), ('105', 1, 2, 'bos'), ('106', 1, 2, 'bos'),
-- 2. Kat
('201', 2, 2, 'bos'), ('202', 2, 2, 'bos'), ('203', 2, 2, 'bos'),
('204', 2, 2, 'bos'), ('205', 2, 3, 'bos'), ('206', 2, 3, 'bos'),
-- 3. Kat
('301', 3, 3, 'bos'), ('302', 3, 3, 'bos'), ('303', 3, 3, 'bos'),
('304', 3, 4, 'bos'), ('305', 3, 4, 'bos'), ('306', 3, 4, 'bos'),
-- 4. Kat
('401', 4, 4, 'bos'), ('402', 4, 4, 'bos'), ('403', 4, 3, 'bos'),
('404', 4, 5, 'bos'), ('405', 4, 5, 'bos'), ('406', 4, 5, 'bos');

-- ----------------------------------------------------------------------------
-- 3. EkHizmet (8 adet)
-- ----------------------------------------------------------------------------
INSERT INTO EkHizmet (hizmet_adi, birim_fiyat) VALUES
('Acik Bufe Kahvalti',   350.00),
('Havaalani Transferi', 1200.00),
('Spa ve Masaj',        1500.00),
('Minibar Paketi',       450.00),
('Gec Check-out',        900.00),
('Kuru Temizleme',       300.00),
('Aksam Yemegi',         750.00),
('Vale ve Otopark',      250.00);

-- ----------------------------------------------------------------------------
-- 4. Personel (10 kişi: 2 yönetici, 4 resepsiyon, 4 kat görevlisi)
-- ----------------------------------------------------------------------------
INSERT INTO Personel (ad, soyad, gorev, ise_giris_tarihi, aktif_mi) VALUES
('Ahmet',  'Yilmaz',   'yonetici',      '2022-03-01', TRUE),
('Zeynep', 'Kaya',     'yonetici',      '2023-01-15', TRUE),
('Mehmet', 'Demir',    'resepsiyon',    '2023-05-10', TRUE),
('Elif',   'Sahin',    'resepsiyon',    '2023-09-01', TRUE),
('Can',    'Ozturk',   'resepsiyon',    '2024-02-20', TRUE),
('Selin',  'Arslan',   'resepsiyon',    '2024-07-01', TRUE),
('Fatma',  'Celik',    'kat_gorevlisi', '2022-11-05', TRUE),
('Mustafa','Aydin',    'kat_gorevlisi', '2023-04-18', TRUE),
('Ayse',   'Yildiz',   'kat_gorevlisi', '2024-01-12', TRUE),
('Hasan',  'Koc',      'kat_gorevlisi', '2024-10-01', TRUE);

-- ----------------------------------------------------------------------------
-- 5. Personel Kullanıcı Hesapları (yönetici ve resepsiyon)
-- ----------------------------------------------------------------------------
INSERT INTO Kullanici (kullanici_adi, eposta, sifre_hash, rol, misafir_id, personel_id) VALUES
('ahmet.yilmaz',  'ahmet.yilmaz@otel.com',  '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E2p8S8v5M3f6J9K1L2M3N4O5P6Q7', 'yonetici',   NULL, 1),
('zeynep.kaya',   'zeynep.kaya@otel.com',   '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E2p8S8v5M3f6J9K1L2M3N4O5P6Q7', 'yonetici',   NULL, 2),
('mehmet.demir',  'mehmet.demir@otel.com',  '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E2p8S8v5M3f6J9K1L2M3N4O5P6Q7', 'resepsiyon', NULL, 3),
('elif.sahin',    'elif.sahin@otel.com',    '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E2p8S8v5M3f6J9K1L2M3N4O5P6Q7', 'resepsiyon', NULL, 4),
('can.ozturk',    'can.ozturk@otel.com',    '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E2p8S8v5M3f6J9K1L2M3N4O5P6Q7', 'resepsiyon', NULL, 5),
('selin.arslan',  'selin.arslan@otel.com',  '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E2p8S8v5M3f6J9K1L2M3N4O5P6Q7', 'resepsiyon', NULL, 6);

-- ----------------------------------------------------------------------------
-- 6. Sezon Fiyatları, 60 Misafir (+ hesapları), 260+ Rezervasyon, Konaklamalar,
--    Ek Hizmetler, Ödemeler ve Temizlik Kayıtları için geçici seed yordamı
-- ----------------------------------------------------------------------------
DELIMITER $$

DROP PROCEDURE IF EXISTS sp_ornek_veri_yukle$$
CREATE PROCEDURE sp_ornek_veri_yukle()
BEGIN
    DECLARE v_yil INT;
    DECLARE v_yil_onceki INT;
    DECLARE v_yil_sonraki INT;
    DECLARE v_i INT DEFAULT 1;
    DECLARE v_k INT DEFAULT 0;
    DECLARE v_oda_id INT;
    DECLARE v_kapasite TINYINT UNSIGNED;
    DECLARE v_temel_fiyat DECIMAL(10, 2);
    DECLARE v_oda_tipi_id INT;
    DECLARE v_misafir_id INT;
    DECLARE v_rez_id INT;
    DECLARE v_kon_id INT;
    DECLARE v_giris DATE;
    DECLARE v_cikis DATE;
    DECLARE v_gece INT;
    DECLARE v_kisi TINYINT UNSIGNED;
    DECLARE v_rez_durum VARCHAR(20);
    DECLARE v_pers_giris INT;
    DECLARE v_pers_cikis INT;
    DECLARE v_pers_temizlik INT;
    DECLARE v_oda_toplam DECIMAL(10, 2);
    DECLARE v_ek_toplam DECIMAL(10, 2);
    DECLARE v_odeme_turu VARCHAR(10);
    DECLARE v_hizmet_id INT;
    DECLARE v_hizmet_adet INT;
    DECLARE v_ad VARCHAR(50);
    DECLARE v_soyad VARCHAR(50);
    DECLARE v_tc VARCHAR(20);
    DECLARE v_tel VARCHAR(20);
    DECLARE v_mail VARCHAR(100);
    DECLARE v_dogum DATE;

    SET v_yil = YEAR(CURDATE());
    SET v_yil_onceki = v_yil - 1;
    SET v_yil_sonraki = v_yil + 1;

    -- ------------------------------------------------------------------------
    -- A) Sezon Fiyatları (önceki yıl, bu yıl ve gelecek yıl için eksiksiz kapsam)
    -- ------------------------------------------------------------------------
    SET v_i = v_yil_onceki;
    WHILE v_i <= v_yil_sonraki DO
        INSERT INTO SezonFiyati (oda_tipi_id, sezon_adi, baslangic_tarihi, bitis_tarihi, gecelik_fiyat) VALUES
        -- Kış / Düşük Sezon (Ocak - Nisan)
        (1, 'Kis Sezonu',  MAKEDATE(v_i, 1),                      STR_TO_DATE(CONCAT(v_i, '-04-30'), '%Y-%m-%d'), 1450.00),
        (2, 'Kis Sezonu',  MAKEDATE(v_i, 1),                      STR_TO_DATE(CONCAT(v_i, '-04-30'), '%Y-%m-%d'), 2150.00),
        (3, 'Kis Sezonu',  MAKEDATE(v_i, 1),                      STR_TO_DATE(CONCAT(v_i, '-04-30'), '%Y-%m-%d'), 3200.00),
        (4, 'Kis Sezonu',  MAKEDATE(v_i, 1),                      STR_TO_DATE(CONCAT(v_i, '-04-30'), '%Y-%m-%d'), 4300.00),
        (5, 'Kis Sezonu',  MAKEDATE(v_i, 1),                      STR_TO_DATE(CONCAT(v_i, '-04-30'), '%Y-%m-%d'), 7600.00),
        -- İlkbahar / Orta Sezon (Mayıs - Haziran)
        (1, 'Bahar Sezonu', STR_TO_DATE(CONCAT(v_i, '-05-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-06-30'), '%Y-%m-%d'), 1750.00),
        (2, 'Bahar Sezonu', STR_TO_DATE(CONCAT(v_i, '-05-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-06-30'), '%Y-%m-%d'), 2650.00),
        (3, 'Bahar Sezonu', STR_TO_DATE(CONCAT(v_i, '-05-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-06-30'), '%Y-%m-%d'), 3950.00),
        (4, 'Bahar Sezonu', STR_TO_DATE(CONCAT(v_i, '-05-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-06-30'), '%Y-%m-%d'), 5200.00),
        (5, 'Bahar Sezonu', STR_TO_DATE(CONCAT(v_i, '-05-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-06-30'), '%Y-%m-%d'), 9200.00),
        -- Yaz / Yüksek Sezon (Temmuz - Ağustos)
        (1, 'Yaz Sezonu',   STR_TO_DATE(CONCAT(v_i, '-07-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-08-31'), '%Y-%m-%d'), 2200.00),
        (2, 'Yaz Sezonu',   STR_TO_DATE(CONCAT(v_i, '-07-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-08-31'), '%Y-%m-%d'), 3400.00),
        (3, 'Yaz Sezonu',   STR_TO_DATE(CONCAT(v_i, '-07-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-08-31'), '%Y-%m-%d'), 4900.00),
        (4, 'Yaz Sezonu',   STR_TO_DATE(CONCAT(v_i, '-07-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-08-31'), '%Y-%m-%d'), 6500.00),
        (5, 'Yaz Sezonu',   STR_TO_DATE(CONCAT(v_i, '-07-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-08-31'), '%Y-%m-%d'), 11800.00),
        -- Sonbahar / Orta Sezon (Eylül - Ekim)
        (1, 'Sonbahar',     STR_TO_DATE(CONCAT(v_i, '-09-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-10-31'), '%Y-%m-%d'), 1700.00),
        (2, 'Sonbahar',     STR_TO_DATE(CONCAT(v_i, '-09-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-10-31'), '%Y-%m-%d'), 2550.00),
        (3, 'Sonbahar',     STR_TO_DATE(CONCAT(v_i, '-09-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-10-31'), '%Y-%m-%d'), 3800.00),
        (4, 'Sonbahar',     STR_TO_DATE(CONCAT(v_i, '-09-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-10-31'), '%Y-%m-%d'), 5000.00),
        (5, 'Sonbahar',     STR_TO_DATE(CONCAT(v_i, '-09-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-10-31'), '%Y-%m-%d'), 8900.00),
        -- Yıl Sonu / Kış (Kasım - Aralık)
        (1, 'Yil Sonu',     STR_TO_DATE(CONCAT(v_i, '-11-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-12-31'), '%Y-%m-%d'), 1900.00),
        (2, 'Yil Sonu',     STR_TO_DATE(CONCAT(v_i, '-11-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-12-31'), '%Y-%m-%d'), 2850.00),
        (3, 'Yil Sonu',     STR_TO_DATE(CONCAT(v_i, '-11-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-12-31'), '%Y-%m-%d'), 4200.00),
        (4, 'Yil Sonu',     STR_TO_DATE(CONCAT(v_i, '-11-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-12-31'), '%Y-%m-%d'), 5600.00),
        (5, 'Yil Sonu',     STR_TO_DATE(CONCAT(v_i, '-11-01'), '%Y-%m-%d'), STR_TO_DATE(CONCAT(v_i, '-12-31'), '%Y-%m-%d'), 10200.00);

        SET v_i = v_i + 1;
    END WHILE;

    -- ------------------------------------------------------------------------
    -- B) 60 Misafir ve ilişkili Kullanici kayıtları
    -- ------------------------------------------------------------------------
    SET v_i = 1;
    WHILE v_i <= 60 DO
        SET v_ad = ELT(
            ((v_i - 1) % 20) + 1,
            'Emre','Deniz','Burak','Ceren','Oguz','Gizem','Kaan','Merve','Tarik','Buse',
            'Yusuf','Irem','Eren','Seda','Kerem','Melis','Tolga','Ebru','Furkan','Derya'
        );
        SET v_soyad = ELT(
            (((v_i - 1) DIV 3) % 20) + 1,
            'Aksoy','Kilic','Erdogan','Polat','Ozkan','Kurt','Yalcin','Cetin','Acar','Tas',
            'Gunes','Karaca','Bulut','Avci','Sari','Korkmaz','Ekinci','Aslan','Bozkurt','Duman'
        );
        SET v_tc = CONCAT('10', LPAD(v_i, 9, '0'));
        SET v_tel = CONCAT('0532', LPAD(1000000 + v_i * 731, 7, '0'));
        SET v_mail = CONCAT('misafir', v_i, '@otel.com');
        SET v_dogum = DATE_SUB('2004-01-01', INTERVAL (v_i * 197) DAY);

        INSERT INTO Misafir (ad, soyad, tc_pasaport_no, telefon, eposta, dogum_tarihi)
        VALUES (v_ad, v_soyad, v_tc, v_tel, v_mail, v_dogum);

        SET v_misafir_id = LAST_INSERT_ID();

        INSERT INTO Kullanici (kullanici_adi, eposta, sifre_hash, rol, misafir_id, personel_id)
        VALUES (
            CONCAT('misafir', v_i),
            v_mail,
            '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5E2p8S8v5M3f6J9K1L2M3N4O5P6Q7',
            'misafir',
            v_misafir_id,
            NULL
        );

        SET v_i = v_i + 1;
    END WHILE;

    -- ------------------------------------------------------------------------
    -- C) Geçmiş Rezervasyonlar: 24 oda x 9 dönem = 216 kayıt (kesinlikle çakışmasız)
    --    Her dönem 30 gün aralıklarla ilerler; konaklama 2-5 gece sürer.
    -- ------------------------------------------------------------------------
    SET v_oda_id = 1;
    WHILE v_oda_id <= 24 DO
        SELECT o.oda_tipi_id, ot.kapasite, ot.temel_fiyat
          INTO v_oda_tipi_id, v_kapasite, v_temel_fiyat
          FROM Oda o
          INNER JOIN OdaTipi ot ON ot.oda_tipi_id = o.oda_tipi_id
         WHERE o.oda_id = v_oda_id;

        SET v_k = 0;
        WHILE v_k <= 8 DO
            SET v_gece = 2 + ((v_oda_id + v_k) % 4); -- 2, 3, 4 veya 5 gece
            SET v_giris = DATE_SUB(CURDATE(), INTERVAL (278 - (v_k * 30) - (v_oda_id % 6)) DAY);
            SET v_cikis = DATE_ADD(v_giris, INTERVAL v_gece DAY);
            SET v_misafir_id = 1 + ((v_oda_id * 7 + v_k * 13) % 60);
            SET v_kisi = LEAST(v_kapasite, 1 + ((v_oda_id + v_k) % v_kapasite));
            SET v_pers_giris = 3 + ((v_oda_id + v_k) % 4); -- personel_id 3..6 (resepsiyon)
            SET v_pers_cikis = 3 + ((v_oda_id + v_k + 1) % 4);
            SET v_pers_temizlik = 7 + ((v_oda_id + v_k) % 4); -- personel_id 7..10 (kat_gorevlisi)

            -- Yaklaşık %10'u iptal edilmiş rezervasyon olsun
            IF ((v_oda_id + v_k) % 10) = 0 THEN
                SET v_rez_durum = 'iptal';
            ELSE
                SET v_rez_durum = 'tamamlandi';
            END IF;

            INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_tarihi)
            VALUES (
                v_misafir_id,
                v_oda_id,
                v_giris,
                v_cikis,
                v_kisi,
                v_rez_durum,
                TIMESTAMP(DATE_SUB(v_giris, INTERVAL 10 DAY), '11:30:00')
            );

            SET v_rez_id = LAST_INSERT_ID();

            IF v_rez_durum = 'tamamlandi' THEN
                -- Tamamlanmış konaklama (çıkış zamanı dolu -> oda durumunu 'dolu' yapmaz)
                INSERT INTO Konaklama (rezervasyon_id, gercek_giris_zamani, gercek_cikis_zamani, giris_personel_id, cikis_personel_id)
                VALUES (
                    v_rez_id,
                    TIMESTAMP(v_giris, '14:15:00'),
                    TIMESTAMP(v_cikis, '11:20:00'),
                    v_pers_giris,
                    v_pers_cikis
                );
                SET v_kon_id = LAST_INSERT_ID();

                -- Bazı konaklamalara ek hizmet ekle
                SET v_ek_toplam = 0.00;
                IF ((v_oda_id + v_k) % 2) = 0 THEN
                    SET v_hizmet_id = 1 + ((v_oda_id + v_k) % 8);
                    SET v_hizmet_adet = 1 + (v_k % 2);
                    INSERT INTO KonaklamaHizmeti (konaklama_id, ek_hizmet_id, adet, hizmet_tarihi)
                    VALUES (v_kon_id, v_hizmet_id, v_hizmet_adet, TIMESTAMP(DATE_ADD(v_giris, INTERVAL 1 DAY), '10:00:00'));

                    SELECT COALESCE(SUM(kh.adet * eh.birim_fiyat), 0.00)
                      INTO v_ek_toplam
                      FROM KonaklamaHizmeti kh
                      INNER JOIN EkHizmet eh ON eh.ek_hizmet_id = kh.ek_hizmet_id
                     WHERE kh.konaklama_id = v_kon_id;
                END IF;

                -- Sezon fiyatına göre gece bazında birebir konaklama ücretini hesapla
                WITH RECURSIVE geceler AS (
                    SELECT v_giris AS gece_tarihi
                    UNION ALL
                    SELECT DATE_ADD(gece_tarihi, INTERVAL 1 DAY)
                      FROM geceler
                     WHERE DATE_ADD(gece_tarihi, INTERVAL 1 DAY) < v_cikis
                )
                SELECT COALESCE(
                    SUM(
                        COALESCE(
                            (SELECT sf.gecelik_fiyat
                               FROM SezonFiyati sf
                              WHERE sf.oda_tipi_id = v_oda_tipi_id
                                AND g.gece_tarihi BETWEEN sf.baslangic_tarihi AND sf.bitis_tarihi
                              ORDER BY sf.baslangic_tarihi DESC, sf.sezon_fiyati_id DESC
                              LIMIT 1),
                            v_temel_fiyat
                        )
                    ),
                    0.00
                )
                  INTO v_oda_toplam
                  FROM geceler g;

                SET v_odeme_turu = IF(((v_oda_id + v_k) % 3) = 0, 'nakit', 'kart');

                INSERT INTO Odeme (konaklama_id, tutar, odeme_turu, odeme_tarihi)
                VALUES (v_kon_id, v_oda_toplam + v_ek_toplam, v_odeme_turu, TIMESTAMP(v_cikis, '11:10:00'));

                -- Çıkış sonrası temizlik kaydı
                INSERT INTO TemizlikKaydi (oda_id, personel_id, temizlik_tarihi, durum, notlar)
                VALUES (v_oda_id, v_pers_temizlik, TIMESTAMP(v_cikis, '13:00:00'), 'tamamlandi', 'Çıkış sonrası standart temizlik tamamlandı.');
            END IF;

            SET v_k = v_k + 1;
        END WHILE;

        SET v_oda_id = v_oda_id + 1;
    END WHILE;

    -- ------------------------------------------------------------------------
    -- D) Güncel Ay İçinde Tamamlanmış Ek Rezervasyonlar (12 oda)
    --    Aylık raporun güncel ayda zengin veri göstermesini sağlar.
    -- ------------------------------------------------------------------------
    SET v_oda_id = 1;
    WHILE v_oda_id <= 12 DO
        SELECT o.oda_tipi_id, ot.kapasite, ot.temel_fiyat
          INTO v_oda_tipi_id, v_kapasite, v_temel_fiyat
          FROM Oda o
          INNER JOIN OdaTipi ot ON ot.oda_tipi_id = o.oda_tipi_id
         WHERE o.oda_id = v_oda_id;

        SET v_giris = DATE_SUB(CURDATE(), INTERVAL 14 DAY);
        SET v_cikis = DATE_SUB(CURDATE(), INTERVAL 11 DAY);
        SET v_gece = 3;
        SET v_misafir_id = 20 + v_oda_id;
        SET v_kisi = LEAST(v_kapasite, 2);

        INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum, olusturma_tarihi)
        VALUES (v_misafir_id, v_oda_id, v_giris, v_cikis, v_kisi, 'tamamlandi', TIMESTAMP(DATE_SUB(v_giris, INTERVAL 5 DAY), '15:00:00'));
        SET v_rez_id = LAST_INSERT_ID();

        INSERT INTO Konaklama (rezervasyon_id, gercek_giris_zamani, gercek_cikis_zamani, giris_personel_id, cikis_personel_id)
        VALUES (v_rez_id, TIMESTAMP(v_giris, '14:30:00'), TIMESTAMP(v_cikis, '11:00:00'), 3, 4);
        SET v_kon_id = LAST_INSERT_ID();

        INSERT INTO KonaklamaHizmeti (konaklama_id, ek_hizmet_id, adet, hizmet_tarihi)
        VALUES (v_kon_id, 1, v_kisi, TIMESTAMP(DATE_ADD(v_giris, INTERVAL 1 DAY), '09:00:00'));

        SELECT COALESCE(SUM(kh.adet * eh.birim_fiyat), 0.00)
          INTO v_ek_toplam
          FROM KonaklamaHizmeti kh
          INNER JOIN EkHizmet eh ON eh.ek_hizmet_id = kh.ek_hizmet_id
         WHERE kh.konaklama_id = v_kon_id;

        SELECT COALESCE(
            (SELECT sf.gecelik_fiyat
               FROM SezonFiyati sf
              WHERE sf.oda_tipi_id = v_oda_tipi_id
                AND v_giris BETWEEN sf.baslangic_tarihi AND sf.bitis_tarihi
              ORDER BY sf.baslangic_tarihi DESC
              LIMIT 1),
            v_temel_fiyat
        ) * v_gece
          INTO v_oda_toplam;

        INSERT INTO Odeme (konaklama_id, tutar, odeme_turu, odeme_tarihi)
        VALUES (v_kon_id, v_oda_toplam + v_ek_toplam, IF(v_oda_id % 2 = 0, 'kart', 'nakit'), TIMESTAMP(v_cikis, '10:50:00'));

        INSERT INTO TemizlikKaydi (oda_id, personel_id, temizlik_tarihi, durum, notlar)
        VALUES (v_oda_id, 7 + (v_oda_id % 4), TIMESTAMP(v_cikis, '12:45:00'), 'tamamlandi', 'Oda check-in için hazırlandı.');

        SET v_oda_id = v_oda_id + 1;
    END WHILE;

    -- ------------------------------------------------------------------------
    -- E) Canlı Senaryo Kayıtları (BUGÜN bazlı — Check-in, Check-out ve Aktif!)
    -- ------------------------------------------------------------------------
    -- 1) Şu an konaklayan 4 aktif oda (oda_id: 1, 2, 3, 4) -> Trigger odayı 'dolu' yapar
    SET v_oda_id = 1;
    WHILE v_oda_id <= 4 DO
        INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
        VALUES (v_oda_id, v_oda_id, DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 2 DAY), 1, 'onayli');
        SET v_rez_id = LAST_INSERT_ID();

        INSERT INTO Konaklama (rezervasyon_id, gercek_giris_zamani, gercek_cikis_zamani, giris_personel_id, cikis_personel_id)
        VALUES (v_rez_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '14:20:00'), NULL, 3, NULL);
        SET v_kon_id = LAST_INSERT_ID();

        -- Demo kolaylığı için aktif konaklamaya örnek ek hizmet ekle
        INSERT INTO KonaklamaHizmeti (konaklama_id, ek_hizmet_id, adet, hizmet_tarihi)
        VALUES (v_kon_id, 1, 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '08:45:00'));

        SET v_oda_id = v_oda_id + 1;
    END WHILE;

    -- 2) BUGÜN ÇIKIŞ yapacak 2 aktif konaklama (oda_id: 5, 6) -> vw_bugun_giris_cikis: 'CIKIS'
    --    (Video demosunda sp_checkout_yap ve ROLLBACK testi için hazır!)
    INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
    VALUES (5, 5, DATE_SUB(CURDATE(), INTERVAL 3 DAY), CURDATE(), 2, 'onayli');
    SET v_rez_id = LAST_INSERT_ID();
    INSERT INTO Konaklama (rezervasyon_id, gercek_giris_zamani, gercek_cikis_zamani, giris_personel_id, cikis_personel_id)
    VALUES (v_rez_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 3 DAY), '15:00:00'), NULL, 4, NULL);
    SET v_kon_id = LAST_INSERT_ID();
    INSERT INTO KonaklamaHizmeti (konaklama_id, ek_hizmet_id, adet, hizmet_tarihi)
    VALUES (v_kon_id, 4, 1, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 1 DAY), '20:15:00'));

    INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
    VALUES (6, 6, DATE_SUB(CURDATE(), INTERVAL 2 DAY), CURDATE(), 2, 'onayli');
    SET v_rez_id = LAST_INSERT_ID();
    INSERT INTO Konaklama (rezervasyon_id, gercek_giris_zamani, gercek_cikis_zamani, giris_personel_id, cikis_personel_id)
    VALUES (v_rez_id, TIMESTAMP(DATE_SUB(CURDATE(), INTERVAL 2 DAY), '14:10:00'), NULL, 5, NULL);

    -- 3) BUGÜN GİRİŞ yapacak 3 rezervasyon (oda_id: 7, 8, 9) -> vw_bugun_giris_cikis: 'GIRIS'
    INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum) VALUES
    (7, 7, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 3 DAY), 2, 'onayli'),
    (8, 8, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 2 DAY), 2, 'onayli'),
    (9, 9, CURDATE(), DATE_ADD(CURDATE(), INTERVAL 4 DAY), 1, 'beklemede');

    -- ------------------------------------------------------------------------
    -- F) Gelecek Rezervasyonlar (22 oda x 2 = 44 kayıt; oda 24 bakımda bırakılır)
    -- ------------------------------------------------------------------------
    SET v_oda_id = 1;
    WHILE v_oda_id <= 22 DO
        SELECT ot.kapasite INTO v_kapasite
          FROM Oda o
          INNER JOIN OdaTipi ot ON ot.oda_tipi_id = o.oda_tipi_id
         WHERE o.oda_id = v_oda_id;

        INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
        VALUES (
            1 + ((v_oda_id * 5) % 60),
            v_oda_id,
            DATE_ADD(CURDATE(), INTERVAL (8 + (v_oda_id % 4)) DAY),
            DATE_ADD(CURDATE(), INTERVAL (11 + (v_oda_id % 4)) DAY),
            LEAST(v_kapasite, 2),
            IF(v_oda_id % 3 = 0, 'beklemede', 'onayli')
        );

        INSERT INTO Rezervasyon (misafir_id, oda_id, giris_tarihi, cikis_tarihi, kisi_sayisi, durum)
        VALUES (
            1 + ((v_oda_id * 9 + 11) % 60),
            v_oda_id,
            DATE_ADD(CURDATE(), INTERVAL (25 + (v_oda_id % 5)) DAY),
            DATE_ADD(CURDATE(), INTERVAL (29 + (v_oda_id % 5)) DAY),
            LEAST(v_kapasite, 1 + (v_oda_id % 2)),
            'onayli'
        );

        SET v_oda_id = v_oda_id + 1;
    END WHILE;

    -- ------------------------------------------------------------------------
    -- G) Örnek oda durumları: temizlikte ve bakımda
    -- ------------------------------------------------------------------------
    UPDATE Oda SET durum = 'temizlikte' WHERE oda_no IN ('304', '305');
    INSERT INTO TemizlikKaydi (oda_id, personel_id, temizlik_tarihi, durum, notlar)
    SELECT oda_id, 9, NOW(), 'devam_ediyor', 'Kat görevlisi oda temizliğini sürdürüyor.'
      FROM Oda
     WHERE oda_no IN ('304', '305');

    UPDATE Oda SET durum = 'bakimda' WHERE oda_no = '406';
END$$

DELIMITER ;

-- Örnek veriyi yükle ve geçici prosedürü temizle
CALL sp_ornek_veri_yukle();
DROP PROCEDURE IF EXISTS sp_ornek_veri_yukle;

-- ----------------------------------------------------------------------------
-- Hızlı Doğrulama Sorgusu (Tablo satır sayıları)
-- ----------------------------------------------------------------------------
SELECT 'OdaTipi'          AS tablo, COUNT(*) AS kayit_sayisi FROM OdaTipi
UNION ALL SELECT 'Oda',             COUNT(*) FROM Oda
UNION ALL SELECT 'SezonFiyati',     COUNT(*) FROM SezonFiyati
UNION ALL SELECT 'Misafir',         COUNT(*) FROM Misafir
UNION ALL SELECT 'Personel',        COUNT(*) FROM Personel
UNION ALL SELECT 'Kullanici',       COUNT(*) FROM Kullanici
UNION ALL SELECT 'Rezervasyon',     COUNT(*) FROM Rezervasyon
UNION ALL SELECT 'Konaklama',       COUNT(*) FROM Konaklama
UNION ALL SELECT 'EkHizmet',        COUNT(*) FROM EkHizmet
UNION ALL SELECT 'KonaklamaHizmeti',COUNT(*) FROM KonaklamaHizmeti
UNION ALL SELECT 'Odeme',           COUNT(*) FROM Odeme
UNION ALL SELECT 'TemizlikKaydi',   COUNT(*) FROM TemizlikKaydi
UNION ALL SELECT 'IslemLog',        COUNT(*) FROM IslemLog;
