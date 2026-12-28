package com.otel.yonetim.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(
            @NotBlank(message = "E-posta veya kullanıcı adı zorunludur.")
            String kullaniciVeyaEposta,
            @NotBlank(message = "Şifre zorunludur.")
            String sifre
    ) {}

    public record RegisterRequest(
            @NotBlank(message = "Ad zorunludur.")
            @Size(max = 50)
            String ad,
            @NotBlank(message = "Soyad zorunludur.")
            @Size(max = 50)
            String soyad,
            @NotBlank(message = "TC veya pasaport no zorunludur.")
            @Size(min = 5, max = 20)
            String tcPasaportNo,
            @NotBlank(message = "Telefon zorunludur.")
            @Size(max = 20)
            String telefon,
            @NotBlank(message = "E-posta zorunludur.")
            @Email(message = "Geçerli bir e-posta adresi girin.")
            String eposta,
            @NotNull(message = "Doğum tarihi zorunludur.")
            @Past(message = "Doğum tarihi geçmiş bir tarih olmalıdır.")
            LocalDate dogumTarihi,
            @NotBlank(message = "Kullanıcı adı zorunludur.")
            @Size(min = 3, max = 60)
            String kullaniciAdi,
            @NotBlank(message = "Şifre zorunludur.")
            @Size(min = 6, max = 100, message = "Şifre en az 6 karakter olmalıdır.")
            String sifre
    ) {}

    public record UserProfileResponse(
            Integer kullaniciId,
            String kullaniciAdi,
            String eposta,
            String rol,
            Integer misafirId,
            Integer personelId,
            String adSoyad
    ) {}

    public record AuthResponse(
            String token,
            String tokenType,
            long expiresInMs,
            UserProfileResponse kullanici
    ) {}
}
