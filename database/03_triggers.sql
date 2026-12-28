-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yönetim Sistemi
-- Dosya  : 03_triggers.sql
-- Amaç   : Veritabanı seviyesinde iş kuralları, oda durumu otomasyonu ve loglama
-- İçerik :
--   1) Rezervasyon çakışma ve kapasite kontrol trigger'ları (INSERT / UPDATE)
--   2) Check-in / Check-out oda ve rezervasyon durumu trigger'ları
--   3) Rezervasyon ve Odeme denetim (IslemLog) trigger'ları (INSERT/UPDATE/DELETE)
-- ============================================================================

USE otel_yonetim_sistemi;

DELIMITER $$

-- ----------------------------------------------------------------------------
-- 1A. Rezervasyon çakışma ve kapasite kontrolü (BEFORE INSERT)
--     Yarı açık aralık [giris_tarihi, cikis_tarihi) kullanılır:
--     Aynı gün çıkış ve yeni giriş çakışma sayılmaz.
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_rezervasyon_cakisma_insert$$
CREATE TRIGGER trg_rezervasyon_cakisma_insert
BEFORE INSERT ON Rezervasyon
FOR EACH ROW
BEGIN
    DECLARE v_cakisma_sayisi INT DEFAULT 0;
    DECLARE v_aktif_konaklama_sayisi INT DEFAULT 0;
    DECLARE v_kapasite TINYINT UNSIGNED DEFAULT NULL;
    DECLARE v_oda_durum VARCHAR(20) DEFAULT NULL;

    IF NEW.cikis_tarihi <= NEW.giris_tarihi THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Çıkış tarihi giriş tarihinden büyük olmalıdır.';
    END IF;

    -- Oda durumu ve kapasite kontrolü
    SELECT ot.kapasite, o.durum
      INTO v_kapasite, v_oda_durum
      FROM Oda o
      INNER JOIN OdaTipi ot ON ot.oda_tipi_id = o.oda_tipi_id
     WHERE o.oda_id = NEW.oda_id;

    IF v_kapasite IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Geçersiz oda_id.';
    END IF;

    IF NEW.kisi_sayisi > v_kapasite THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Kişi sayısı seçilen oda tipinin maksimum kapasitesini aşıyor.';
    END IF;

    -- Yalnızca aktif rezervasyonlar (beklemede / onayli) oda durumu ve çakışma kontrolüne tabidir
    IF NEW.durum IN ('beklemede', 'onayli') THEN
        IF v_oda_durum = 'bakimda' THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Bu oda bakımda olduğu için rezervasyon yapılamaz.';
        END IF;

        IF v_oda_durum = 'dolu' AND NEW.giris_tarihi <= CURDATE() THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Bu oda şu anda doludur; seçilen giriş tarihi için rezervasyon yapılamaz.';
        END IF;

        SELECT COUNT(*)
          INTO v_cakisma_sayisi
          FROM Rezervasyon r
         WHERE r.oda_id = NEW.oda_id
           AND r.durum IN ('beklemede', 'onayli')
           AND r.giris_tarihi < NEW.cikis_tarihi
           AND r.cikis_tarihi > NEW.giris_tarihi;

        IF v_cakisma_sayisi > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Çakışan rezervasyon: Bu oda belirtilen tarih aralığında zaten rezerve edilmiştir.';
        END IF;

        -- Çıkışı henüz yapılmamış aktif konaklama çakışma kontrolü
        SELECT COUNT(*)
          INTO v_aktif_konaklama_sayisi
          FROM Konaklama k
          INNER JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
         WHERE r.oda_id = NEW.oda_id
           AND k.gercek_cikis_zamani IS NULL
           AND r.giris_tarihi < NEW.cikis_tarihi
           AND GREATEST(r.cikis_tarihi, DATE_ADD(CURDATE(), INTERVAL 1 DAY)) > NEW.giris_tarihi;

        IF v_aktif_konaklama_sayisi > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Aktif konaklama çakışması: Bu oda belirtilen tarihlerde halen kullanılmaktadır.';
        END IF;
    END IF;
END$$

-- ----------------------------------------------------------------------------
-- 1B. Rezervasyon çakışma, oda durumu ve kapasite kontrolü (BEFORE UPDATE)
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_rezervasyon_cakisma_update$$
CREATE TRIGGER trg_rezervasyon_cakisma_update
BEFORE UPDATE ON Rezervasyon
FOR EACH ROW
BEGIN
    DECLARE v_cakisma_sayisi INT DEFAULT 0;
    DECLARE v_aktif_konaklama_sayisi INT DEFAULT 0;
    DECLARE v_kendi_aktif_konaklama INT DEFAULT 0;
    DECLARE v_kapasite TINYINT UNSIGNED DEFAULT NULL;
    DECLARE v_oda_durum VARCHAR(20) DEFAULT NULL;

    IF NEW.cikis_tarihi <= NEW.giris_tarihi THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Çıkış tarihi giriş tarihinden büyük olmalıdır.';
    END IF;

    SELECT ot.kapasite, o.durum
      INTO v_kapasite, v_oda_durum
      FROM Oda o
      INNER JOIN OdaTipi ot ON ot.oda_tipi_id = o.oda_tipi_id
     WHERE o.oda_id = NEW.oda_id;

    IF v_kapasite IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Geçersiz oda_id.';
    END IF;

    IF NEW.kisi_sayisi > v_kapasite THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Kişi sayısı seçilen oda tipinin maksimum kapasitesini aşıyor.';
    END IF;

    IF NEW.durum IN ('beklemede', 'onayli') THEN
        IF v_oda_durum = 'bakimda' THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Bu oda bakımda olduğu için rezervasyon güncellenemez.';
        END IF;

        -- Eğer bu rezervasyonun kendisi aktif olarak check-in yapılmışsa (aynı odayı tutuyorsa) self-block yapma
        SELECT COUNT(*)
          INTO v_kendi_aktif_konaklama
          FROM Konaklama k
         WHERE k.rezervasyon_id = OLD.rezervasyon_id
           AND k.gercek_cikis_zamani IS NULL
           AND NEW.oda_id = OLD.oda_id;

        IF v_oda_durum = 'dolu' AND NEW.giris_tarihi <= CURDATE() AND v_kendi_aktif_konaklama = 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Bu oda şu anda doludur; seçilen giriş tarihi için rezervasyon yapılamaz.';
        END IF;

        SELECT COUNT(*)
          INTO v_cakisma_sayisi
          FROM Rezervasyon r
         WHERE r.oda_id = NEW.oda_id
           AND r.rezervasyon_id <> OLD.rezervasyon_id
           AND r.durum IN ('beklemede', 'onayli')
           AND r.giris_tarihi < NEW.cikis_tarihi
           AND r.cikis_tarihi > NEW.giris_tarihi;

        IF v_cakisma_sayisi > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Çakışan rezervasyon: Güncellenen tarih aralığında bu oda doludur.';
        END IF;

        SELECT COUNT(*)
          INTO v_aktif_konaklama_sayisi
          FROM Konaklama k
          INNER JOIN Rezervasyon r ON r.rezervasyon_id = k.rezervasyon_id
         WHERE r.oda_id = NEW.oda_id
           AND r.rezervasyon_id <> OLD.rezervasyon_id
           AND k.gercek_cikis_zamani IS NULL
           AND r.giris_tarihi < NEW.cikis_tarihi
           AND GREATEST(r.cikis_tarihi, DATE_ADD(CURDATE(), INTERVAL 1 DAY)) > NEW.giris_tarihi;

        IF v_aktif_konaklama_sayisi > 0 THEN
            SIGNAL SQLSTATE '45000'
                SET MESSAGE_TEXT = 'Aktif konaklama çakışması: Güncellenen tarihlerde bu oda halen kullanılmaktadır.';
        END IF;
    END IF;
END$$

-- ----------------------------------------------------------------------------
-- 2A. Check-in öncesi doğrulama (BEFORE INSERT ON Konaklama)
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_konaklama_checkin_kontrol$$
CREATE TRIGGER trg_konaklama_checkin_kontrol
BEFORE INSERT ON Konaklama
FOR EACH ROW
BEGIN
    DECLARE v_rez_durum VARCHAR(20) DEFAULT NULL;
    DECLARE v_oda_durum VARCHAR(20) DEFAULT NULL;

    SELECT r.durum, o.durum
      INTO v_rez_durum, v_oda_durum
      FROM Rezervasyon r
      INNER JOIN Oda o ON o.oda_id = r.oda_id
     WHERE r.rezervasyon_id = NEW.rezervasyon_id;

    IF v_rez_durum IS NULL THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Geçersiz rezervasyon_id.';
    END IF;

    IF v_rez_durum = 'iptal' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'İptal edilmiş rezervasyon için check-in yapılamaz.';
    END IF;

    -- Aktif check-in yapılıyorsa bakımdaki odaya giriş engellenir
    IF NEW.gercek_cikis_zamani IS NULL AND v_oda_durum = 'bakimda' THEN
        SIGNAL SQLSTATE '45000'
            SET MESSAGE_TEXT = 'Bakımdaki odaya check-in yapılamaz.';
    END IF;
END$$

-- ----------------------------------------------------------------------------
-- 2B. Check-in yapıldığında odayı 'dolu' yapan trigger (AFTER INSERT ON Konaklama)
--     Tarihsel (zaten çıkış yapılmış) seed kayıtlarında odayı 'dolu' yapmaz.
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_konaklama_checkin_oda_durum$$
CREATE TRIGGER trg_konaklama_checkin_oda_durum
AFTER INSERT ON Konaklama
FOR EACH ROW
BEGIN
    DECLARE v_oda_id INT;

    SELECT oda_id
      INTO v_oda_id
      FROM Rezervasyon
     WHERE rezervasyon_id = NEW.rezervasyon_id;

    IF NEW.gercek_cikis_zamani IS NULL THEN
        -- Önce rezervasyonu onayla, sonra odayı 'dolu' yap (UPDATE trigger çakışmasını önler)
        UPDATE Rezervasyon
           SET durum = 'onayli'
         WHERE rezervasyon_id = NEW.rezervasyon_id
           AND durum = 'beklemede';

        UPDATE Oda
           SET durum = 'dolu'
         WHERE oda_id = v_oda_id;
    END IF;
END$$

-- ----------------------------------------------------------------------------
-- 2C. Check-out yapıldığında odayı 'temizlikte' ve rezervasyonu 'tamamlandi'
--     yapan trigger (AFTER UPDATE ON Konaklama)
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_konaklama_checkout_oda_durum$$
CREATE TRIGGER trg_konaklama_checkout_oda_durum
AFTER UPDATE ON Konaklama
FOR EACH ROW
BEGIN
    DECLARE v_oda_id INT;

    IF OLD.gercek_cikis_zamani IS NULL AND NEW.gercek_cikis_zamani IS NOT NULL THEN
        SELECT oda_id
          INTO v_oda_id
          FROM Rezervasyon
         WHERE rezervasyon_id = NEW.rezervasyon_id;

        UPDATE Oda
           SET durum = 'temizlikte'
         WHERE oda_id = v_oda_id;

        UPDATE Rezervasyon
           SET durum = 'tamamlandi'
         WHERE rezervasyon_id = NEW.rezervasyon_id;
    END IF;
END$$

-- ----------------------------------------------------------------------------
-- 3A. Rezervasyon değişikliklerini IslemLog tablosuna yazan trigger'lar
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_rezervasyon_log_insert$$
CREATE TRIGGER trg_rezervasyon_log_insert
AFTER INSERT ON Rezervasyon
FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, islem_tipi, kayit_id, detay)
    VALUES (
        'Rezervasyon',
        'INSERT',
        NEW.rezervasyon_id,
        CONCAT(
            'Yeni rezervasyon | misafir_id=', NEW.misafir_id,
            ', oda_id=', NEW.oda_id,
            ', tarih=', NEW.giris_tarihi, ' -> ', NEW.cikis_tarihi,
            ', kisi=', NEW.kisi_sayisi,
            ', durum=', NEW.durum
        )
    );
END$$

DROP TRIGGER IF EXISTS trg_rezervasyon_log_update$$
CREATE TRIGGER trg_rezervasyon_log_update
AFTER UPDATE ON Rezervasyon
FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, islem_tipi, kayit_id, detay)
    VALUES (
        'Rezervasyon',
        'UPDATE',
        NEW.rezervasyon_id,
        CONCAT(
            'Guncelleme | oda_id: ', OLD.oda_id, ' -> ', NEW.oda_id,
            ' | tarih: ', OLD.giris_tarihi, '..', OLD.cikis_tarihi,
            ' -> ', NEW.giris_tarihi, '..', NEW.cikis_tarihi,
            ' | durum: ', OLD.durum, ' -> ', NEW.durum
        )
    );
END$$

DROP TRIGGER IF EXISTS trg_rezervasyon_log_delete$$
CREATE TRIGGER trg_rezervasyon_log_delete
AFTER DELETE ON Rezervasyon
FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, islem_tipi, kayit_id, detay)
    VALUES (
        'Rezervasyon',
        'DELETE',
        OLD.rezervasyon_id,
        CONCAT(
            'Silindi | misafir_id=', OLD.misafir_id,
            ', oda_id=', OLD.oda_id,
            ', tarih=', OLD.giris_tarihi, ' -> ', OLD.cikis_tarihi,
            ', durum=', OLD.durum
        )
    );
END$$

-- ----------------------------------------------------------------------------
-- 3B. Odeme değişikliklerini IslemLog tablosuna yazan trigger'lar
-- ----------------------------------------------------------------------------
DROP TRIGGER IF EXISTS trg_odeme_log_insert$$
CREATE TRIGGER trg_odeme_log_insert
AFTER INSERT ON Odeme
FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, islem_tipi, kayit_id, detay)
    VALUES (
        'Odeme',
        'INSERT',
        NEW.odeme_id,
        CONCAT(
            'Yeni odeme | konaklama_id=', NEW.konaklama_id,
            ', tutar=', NEW.tutar,
            ', tur=', NEW.odeme_turu,
            ', tarih=', NEW.odeme_tarihi
        )
    );
END$$

DROP TRIGGER IF EXISTS trg_odeme_log_update$$
CREATE TRIGGER trg_odeme_log_update
AFTER UPDATE ON Odeme
FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, islem_tipi, kayit_id, detay)
    VALUES (
        'Odeme',
        'UPDATE',
        NEW.odeme_id,
        CONCAT(
            'Guncelleme | konaklama_id=', NEW.konaklama_id,
            ' | tutar: ', OLD.tutar, ' -> ', NEW.tutar,
            ' | tur: ', OLD.odeme_turu, ' -> ', NEW.odeme_turu
        )
    );
END$$

DROP TRIGGER IF EXISTS trg_odeme_log_delete$$
CREATE TRIGGER trg_odeme_log_delete
AFTER DELETE ON Odeme
FOR EACH ROW
BEGIN
    INSERT INTO IslemLog (tablo_adi, islem_tipi, kayit_id, detay)
    VALUES (
        'Odeme',
        'DELETE',
        OLD.odeme_id,
        CONCAT(
            'Silindi | konaklama_id=', OLD.konaklama_id,
            ', tutar=', OLD.tutar,
            ', tur=', OLD.odeme_turu
        )
    );
END$$

DELIMITER ;
