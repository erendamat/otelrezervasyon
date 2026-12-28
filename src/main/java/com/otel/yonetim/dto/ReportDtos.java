package com.otel.yonetim.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class ReportDtos {
    private ReportDtos() {}

    public record BosOdaDto(
            Integer odaId,
            String odaNo,
            Integer kat,
            Integer odaTipiId,
            String tipAdi,
            Integer kapasite,
            BigDecimal temelFiyat,
            String durum,
            Integer geceSayisi,
            BigDecimal tahminiToplamTutar
    ) {}

    public record KonaklamaTutarDto(
            Integer konaklamaId,
            LocalDate girisTarihi,
            LocalDate cikisTarihi,
            Integer geceSayisi,
            BigDecimal konaklamaUcreti,
            BigDecimal ekHizmetUcreti,
            BigDecimal toplamTutar,
            BigDecimal odenenTutar,
            BigDecimal kalanTutar
    ) {}

    public record AylikRaporDto(
            Integer yil,
            Integer ay,
            LocalDate donemBaslangic,
            LocalDate donemBitis,
            Integer toplamOdaSayisi,
            Integer ayinGunSayisi,
            Integer maksimumOdaGece,
            Integer doluOdaGece,
            BigDecimal dolulukOraniYuzde,
            Integer rezervasyonSayisi,
            Integer iptalSayisi,
            Integer konaklamaSayisi,
            BigDecimal ekHizmetGeliri,
            BigDecimal nakitOdemeGeliri,
            BigDecimal kartOdemeGeliri,
            BigDecimal toplamTahsilatGeliri
    ) {}

    public record CheckoutRequest(
            @NotNull(message = "konaklamaId zorunludur.")
            Integer konaklamaId,
            Integer cikisPersonelId,
            BigDecimal odemeTutari,
            @NotBlank(message = "Ödeme türü zorunludur (nakit veya kart).")
            String odemeTuru
    ) {}

    public record CheckoutResultDto(
            Integer konaklamaId,
            String islemDurumu,
            BigDecimal toplamTutar,
            BigDecimal yeniOdenenToplam,
            String odemeTuru
    ) {}

    public record BugunGirisCikisDto(
            String islemTuru,
            Integer rezervasyonId,
            Integer konaklamaId,
            Integer misafirId,
            String misafirAdSoyad,
            String telefon,
            String eposta,
            Integer odaId,
            String odaNo,
            String odaTipi,
            String odaDurumu,
            LocalDate girisTarihi,
            LocalDate cikisTarihi,
            Integer kisiSayisi,
            String rezervasyonDurumu,
            LocalDateTime gercekGirisZamani,
            LocalDateTime gercekCikisZamani
    ) {}

    public record OdaDurumTemizlikDto(
            Integer odaId,
            String odaNo,
            Integer kat,
            String odaTipi,
            Integer kapasite,
            BigDecimal temelFiyat,
            String odaDurumu,
            Integer sonTemizlikId,
            LocalDateTime sonTemizlikTarihi,
            String sonTemizlikDurumu,
            String temizleyenPersonel,
            String sonTemizlikNotu
    ) {}

    public record AktifKonaklamaDto(
            Integer konaklamaId,
            Integer rezervasyonId,
            Integer odaId,
            String odaNo,
            String odaTipi,
            Integer misafirId,
            String misafirAdSoyad,
            String telefon,
            LocalDate girisTarihi,
            LocalDate cikisTarihi,
            LocalDateTime gercekGirisZamani,
            String checkInPersonel,
            BigDecimal ekHizmetToplami,
            BigDecimal odenenToplam
    ) {}
}
