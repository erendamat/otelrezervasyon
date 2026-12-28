-- ============================================================================
-- Otel Rezervasyon ve Konaklama Yönetim Sistemi
-- Dosya  : 01_schema.sql
-- Amaç   : Veritabanı ve 13 adet 3NF tablonun oluşturulması (MySQL 8.0.30)
-- Motor  : InnoDB | Karakter Seti: utf8mb4 / utf8mb4_unicode_ci
-- ============================================================================

DROP DATABASE IF EXISTS otel_yonetim_sistemi;

CREATE DATABASE otel_yonetim_sistemi
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE otel_yonetim_sistemi;

-- ----------------------------------------------------------------------------
-- 1. OdaTipi: Oda kategorileri ve temel gecelik fiyatlar
-- ----------------------------------------------------------------------------
CREATE TABLE OdaTipi (
    oda_tipi_id     INT AUTO_INCREMENT PRIMARY KEY,
    tip_adi         VARCHAR(50) NOT NULL UNIQUE,
    kapasite        TINYINT UNSIGNED NOT NULL,
    aciklama        TEXT NULL,
    temel_fiyat     DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_odatipi_kapasite CHECK (kapasite >= 1),
    CONSTRAINT chk_odatipi_fiyat    CHECK (temel_fiyat > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 2. Oda: Oteldeki fiziksel odalar ve anlık durumları
-- durum: bos | dolu | temizlikte | bakimda
-- ----------------------------------------------------------------------------
CREATE TABLE Oda (
    oda_id          INT AUTO_INCREMENT PRIMARY KEY,
    oda_no          VARCHAR(10) NOT NULL UNIQUE,
    kat             TINYINT NOT NULL,
    oda_tipi_id     INT NOT NULL,
    durum           ENUM('bos', 'dolu', 'temizlikte', 'bakimda') NOT NULL DEFAULT 'bos',
    CONSTRAINT chk_oda_kat CHECK (kat >= 0),
    CONSTRAINT fk_oda_odatipi
        FOREIGN KEY (oda_tipi_id) REFERENCES OdaTipi(oda_tipi_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 3. SezonFiyati: Oda tipine göre tarih aralıklı sezonluk gecelik fiyatlar
-- ----------------------------------------------------------------------------
CREATE TABLE SezonFiyati (
    sezon_fiyati_id     INT AUTO_INCREMENT PRIMARY KEY,
    oda_tipi_id         INT NOT NULL,
    sezon_adi           VARCHAR(60) NULL,
    baslangic_tarihi    DATE NOT NULL,
    bitis_tarihi        DATE NOT NULL,
    gecelik_fiyat       DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_sezon_tarih CHECK (bitis_tarihi >= baslangic_tarihi),
    CONSTRAINT chk_sezon_fiyat CHECK (gecelik_fiyat > 0),
    CONSTRAINT fk_sezon_odatipi
        FOREIGN KEY (oda_tipi_id) REFERENCES OdaTipi(oda_tipi_id)
        ON UPDATE CASCADE ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 4. Misafir: Konaklayan / rezervasyon yapan misafir bilgileri
-- ----------------------------------------------------------------------------
CREATE TABLE Misafir (
    misafir_id      INT AUTO_INCREMENT PRIMARY KEY,
    ad              VARCHAR(50) NOT NULL,
    soyad           VARCHAR(50) NOT NULL,
    tc_pasaport_no  VARCHAR(20) NOT NULL UNIQUE,
    telefon         VARCHAR(20) NOT NULL,
    eposta          VARCHAR(100) NOT NULL UNIQUE,
    dogum_tarihi    DATE NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 5. Personel: Otel çalışanları
-- gorev: resepsiyon | kat_gorevlisi | yonetici
-- ----------------------------------------------------------------------------
CREATE TABLE Personel (
    personel_id         INT AUTO_INCREMENT PRIMARY KEY,
    ad                  VARCHAR(50) NOT NULL,
    soyad               VARCHAR(50) NOT NULL,
    gorev               ENUM('resepsiyon', 'kat_gorevlisi', 'yonetici') NOT NULL,
    ise_giris_tarihi    DATE NOT NULL,
    aktif_mi            BOOLEAN NOT NULL DEFAULT TRUE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 6. Kullanici: JWT kimlik doğrulama ve rol bazlı yetkilendirme hesapları
-- rol: misafir | resepsiyon | yonetici
-- Not: MySQL 8.0 Error 3823'ten kaçınmak için misafir_id ve personel_id
--      üzerinde ON UPDATE CASCADE / ON DELETE SET NULL yerine RESTRICT kullanıldı.
-- ----------------------------------------------------------------------------
CREATE TABLE Kullanici (
    kullanici_id        INT AUTO_INCREMENT PRIMARY KEY,
    kullanici_adi       VARCHAR(60) NOT NULL UNIQUE,
    eposta              VARCHAR(100) NOT NULL UNIQUE,
    sifre_hash          VARCHAR(255) NOT NULL,
    rol                 ENUM('misafir', 'resepsiyon', 'yonetici') NOT NULL,
    misafir_id          INT NULL UNIQUE,
    personel_id         INT NULL UNIQUE,
    olusturma_tarihi    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_kullanici_iliski CHECK (
        (rol = 'misafir' AND misafir_id IS NOT NULL AND personel_id IS NULL)
        OR
        (rol IN ('resepsiyon', 'yonetici') AND personel_id IS NOT NULL AND misafir_id IS NULL)
    ),
    CONSTRAINT fk_kullanici_misafir
        FOREIGN KEY (misafir_id) REFERENCES Misafir(misafir_id)
        ON UPDATE RESTRICT ON DELETE RESTRICT,
    CONSTRAINT fk_kullanici_personel
        FOREIGN KEY (personel_id) REFERENCES Personel(personel_id)
        ON UPDATE RESTRICT ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 7. Rezervasyon: Oda rezervasyon kayıtları
-- durum: beklemede | onayli | iptal | tamamlandi
-- ----------------------------------------------------------------------------
CREATE TABLE Rezervasyon (
    rezervasyon_id      INT AUTO_INCREMENT PRIMARY KEY,
    misafir_id          INT NOT NULL,
    oda_id              INT NOT NULL,
    giris_tarihi        DATE NOT NULL,
    cikis_tarihi        DATE NOT NULL,
    kisi_sayisi         TINYINT UNSIGNED NOT NULL,
    durum               ENUM('beklemede', 'onayli', 'iptal', 'tamamlandi') NOT NULL DEFAULT 'beklemede',
    olusturma_tarihi    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_rez_tarih CHECK (cikis_tarihi > giris_tarihi),
    CONSTRAINT chk_rez_kisi  CHECK (kisi_sayisi >= 1),
    CONSTRAINT fk_rez_misafir
        FOREIGN KEY (misafir_id) REFERENCES Misafir(misafir_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_rez_oda
        FOREIGN KEY (oda_id) REFERENCES Oda(oda_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 8. Konaklama: Check-in yapılan rezervasyonların gerçek giriş/çıkış kayıtları
-- ----------------------------------------------------------------------------
CREATE TABLE Konaklama (
    konaklama_id        INT AUTO_INCREMENT PRIMARY KEY,
    rezervasyon_id      INT NOT NULL UNIQUE,
    gercek_giris_zamani DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    gercek_cikis_zamani DATETIME NULL,
    giris_personel_id   INT NOT NULL,
    cikis_personel_id   INT NULL,
    CONSTRAINT chk_konaklama_zaman CHECK (
        gercek_cikis_zamani IS NULL OR gercek_cikis_zamani >= gercek_giris_zamani
    ),
    CONSTRAINT fk_konaklama_rez
        FOREIGN KEY (rezervasyon_id) REFERENCES Rezervasyon(rezervasyon_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_konaklama_giris_personel
        FOREIGN KEY (giris_personel_id) REFERENCES Personel(personel_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    CONSTRAINT fk_konaklama_cikis_personel
        FOREIGN KEY (cikis_personel_id) REFERENCES Personel(personel_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 9. EkHizmet: Otelde sunulan ekstra hizmet kataloğu
-- ----------------------------------------------------------------------------
CREATE TABLE EkHizmet (
    ek_hizmet_id    INT AUTO_INCREMENT PRIMARY KEY,
    hizmet_adi      VARCHAR(80) NOT NULL UNIQUE,
    birim_fiyat     DECIMAL(10, 2) NOT NULL,
    CONSTRAINT chk_ekhizmet_fiyat CHECK (birim_fiyat >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 10. KonaklamaHizmeti: Bir konaklamaya eklenen ekstra hizmetler
-- ----------------------------------------------------------------------------
CREATE TABLE KonaklamaHizmeti (
    konaklama_hizmeti_id    INT AUTO_INCREMENT PRIMARY KEY,
    konaklama_id            INT NOT NULL,
    ek_hizmet_id            INT NOT NULL,
    adet                    SMALLINT UNSIGNED NOT NULL DEFAULT 1,
    hizmet_tarihi           DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_kh_adet CHECK (adet >= 1),
    CONSTRAINT fk_kh_konaklama
        FOREIGN KEY (konaklama_id) REFERENCES Konaklama(konaklama_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_kh_ekhizmet
        FOREIGN KEY (ek_hizmet_id) REFERENCES EkHizmet(ek_hizmet_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 11. Odeme: Konaklamalara ait ödemeler
-- odeme_turu: nakit | kart
-- ----------------------------------------------------------------------------
CREATE TABLE Odeme (
    odeme_id        INT AUTO_INCREMENT PRIMARY KEY,
    konaklama_id    INT NOT NULL,
    tutar           DECIMAL(10, 2) NOT NULL,
    odeme_turu      ENUM('nakit', 'kart') NOT NULL,
    odeme_tarihi    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_odeme_tutar CHECK (tutar > 0),
    CONSTRAINT fk_odeme_konaklama
        FOREIGN KEY (konaklama_id) REFERENCES Konaklama(konaklama_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 12. TemizlikKaydi: Oda temizlik geçmişi
-- durum: beklemede | devam_ediyor | tamamlandi
-- ----------------------------------------------------------------------------
CREATE TABLE TemizlikKaydi (
    temizlik_id         INT AUTO_INCREMENT PRIMARY KEY,
    oda_id              INT NOT NULL,
    personel_id         INT NOT NULL,
    temizlik_tarihi     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    durum               ENUM('beklemede', 'devam_ediyor', 'tamamlandi') NOT NULL DEFAULT 'tamamlandi',
    notlar              VARCHAR(255) NULL,
    CONSTRAINT fk_temizlik_oda
        FOREIGN KEY (oda_id) REFERENCES Oda(oda_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_temizlik_personel
        FOREIGN KEY (personel_id) REFERENCES Personel(personel_id)
        ON UPDATE CASCADE ON DELETE RESTRICT
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ----------------------------------------------------------------------------
-- 13. IslemLog: Tetikleyicilerin otomatik doldurduğu denetim (audit) tablosu
-- ----------------------------------------------------------------------------
CREATE TABLE IslemLog (
    log_id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    tablo_adi       VARCHAR(50) NOT NULL,
    islem_tipi      ENUM('INSERT', 'UPDATE', 'DELETE') NOT NULL,
    kayit_id        INT NOT NULL,
    islem_zamani    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    detay           TEXT NOT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
