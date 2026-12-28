package com.otel.yonetim.dto;

import com.otel.yonetim.entity.enums.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class CrudDtos {
    private CrudDtos() {}

    // --- OdaTipi ---
    public record OdaTipiRequest(
            @NotBlank @Size(max = 50) String tipAdi,
            @NotNull @Min(1) Integer kapasite,
            String aciklama,
            @NotNull @DecimalMin("0.01") BigDecimal temelFiyat
    ) {}

    public record OdaTipiResponse(
            Integer odaTipiId, String tipAdi, Integer kapasite, String aciklama, BigDecimal temelFiyat
    ) {}

    // --- Oda ---
    public record OdaRequest(
            @NotBlank @Size(max = 10) String odaNo,
            @NotNull @Min(0) Integer kat,
            @NotNull Integer odaTipiId,
            OdaDurum durum
    ) {}

    public record OdaResponse(
            Integer odaId, String odaNo, Integer kat, Integer odaTipiId, String tipAdi,
            Integer kapasite, BigDecimal temelFiyat, OdaDurum durum
    ) {}

    // --- SezonFiyati ---
    public record SezonFiyatiRequest(
            @NotNull Integer odaTipiId,
            @Size(max = 60) String sezonAdi,
            @NotNull LocalDate baslangicTarihi,
            @NotNull LocalDate bitisTarihi,
            @NotNull @DecimalMin("0.01") BigDecimal gecelikFiyat
    ) {}

    public record SezonFiyatiResponse(
            Integer sezonFiyatiId, Integer odaTipiId, String tipAdi, String sezonAdi,
            LocalDate baslangicTarihi, LocalDate bitisTarihi, BigDecimal gecelikFiyat
    ) {}

    // --- Misafir ---
    public record MisafirRequest(
            @NotBlank @Size(max = 50) String ad,
            @NotBlank @Size(max = 50) String soyad,
            @NotBlank @Size(max = 20) String tcPasaportNo,
            @NotBlank @Size(max = 20) String telefon,
            @NotBlank @Email @Size(max = 100) String eposta,
            @NotNull LocalDate dogumTarihi
    ) {}

    public record MisafirResponse(
            Integer misafirId, String ad, String soyad, String tcPasaportNo,
            String telefon, String eposta, LocalDate dogumTarihi
    ) {}

    // --- Personel ---
    public record PersonelRequest(
            @NotBlank @Size(max = 50) String ad,
            @NotBlank @Size(max = 50) String soyad,
            @NotNull PersonelGorev gorev,
            @NotNull LocalDate iseGirisTarihi,
            Boolean aktifMi
    ) {}

    public record PersonelResponse(
            Integer personelId, String ad, String soyad, PersonelGorev gorev,
            LocalDate iseGirisTarihi, Boolean aktifMi
    ) {}

    // --- Rezervasyon ---
    public record RezervasyonRequest(
            Integer misafirId,
            @NotNull Integer odaId,
            @NotNull LocalDate girisTarihi,
            @NotNull LocalDate cikisTarihi,
            @NotNull @Min(1) Integer kisiSayisi,
            RezervasyonDurum durum
    ) {}

    public record RezervasyonResponse(
            Integer rezervasyonId, Integer misafirId, String misafirAdSoyad,
            Integer odaId, String odaNo, String tipAdi,
            LocalDate girisTarihi, LocalDate cikisTarihi, Integer kisiSayisi,
            RezervasyonDurum durum, LocalDateTime olusturmaTarihi
    ) {}

    // --- Konaklama (Check-in / CRUD) ---
    public record KonaklamaRequest(
            @NotNull Integer rezervasyonId,
            Integer girisPersonelId,
            LocalDateTime gercekGirisZamani,
            LocalDateTime gercekCikisZamani,
            Integer cikisPersonelId
    ) {}

    public record KonaklamaResponse(
            Integer konaklamaId, Integer rezervasyonId,
            Integer misafirId, String misafirAdSoyad,
            Integer odaId, String odaNo, String tipAdi,
            LocalDate girisTarihi, LocalDate cikisTarihi,
            LocalDateTime gercekGirisZamani, LocalDateTime gercekCikisZamani,
            Integer girisPersonelId, String girisPersonelAdSoyad,
            Integer cikisPersonelId, String cikisPersonelAdSoyad
    ) {}

    // --- EkHizmet ---
    public record EkHizmetRequest(
            @NotBlank @Size(max = 80) String hizmetAdi,
            @NotNull @DecimalMin("0.00") BigDecimal birimFiyat
    ) {}

    public record EkHizmetResponse(
            Integer ekHizmetId, String hizmetAdi, BigDecimal birimFiyat
    ) {}

    // --- KonaklamaHizmeti ---
    public record KonaklamaHizmetiRequest(
            @NotNull Integer konaklamaId,
            @NotNull Integer ekHizmetId,
            @NotNull @Min(1) Integer adet,
            LocalDateTime hizmetTarihi
    ) {}

    public record KonaklamaHizmetiResponse(
            Integer konaklamaHizmetiId, Integer konaklamaId,
            Integer ekHizmetId, String hizmetAdi, BigDecimal birimFiyat,
            Integer adet, BigDecimal toplamTutar, LocalDateTime hizmetTarihi
    ) {}

    // --- Odeme ---
    public record OdemeRequest(
            @NotNull Integer konaklamaId,
            @NotNull @DecimalMin("0.01") BigDecimal tutar,
            @NotNull OdemeTuru odemeTuru,
            LocalDateTime odemeTarihi
    ) {}

    public record OdemeResponse(
            Integer odemeId, Integer konaklamaId, String misafirAdSoyad,
            BigDecimal tutar, OdemeTuru odemeTuru, LocalDateTime odemeTarihi
    ) {}

    // --- TemizlikKaydi ---
    public record TemizlikKaydiRequest(
            @NotNull Integer odaId,
            @NotNull Integer personelId,
            LocalDateTime temizlikTarihi,
            TemizlikDurum durum,
            @Size(max = 255) String notlar
    ) {}

    public record TemizlikKaydiResponse(
            Integer temizlikId, Integer odaId, String odaNo,
            Integer personelId, String personelAdSoyad,
            LocalDateTime temizlikTarihi, TemizlikDurum durum, String notlar
    ) {}

    // --- IslemLog ---
    public record IslemLogResponse(
            Long logId, String tabloAdi, IslemTipi islemTipi,
            Integer kayitId, LocalDateTime islemZamani, String detay
    ) {}
}
