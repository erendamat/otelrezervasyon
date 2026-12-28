package com.otel.yonetim.controller;

import com.otel.yonetim.dto.ReportDtos.*;
import com.otel.yonetim.security.CustomUserDetails;
import com.otel.yonetim.service.DatabaseProcedureService;
import com.otel.yonetim.service.KonaklamaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/raporlar")
@Tag(name = "02. Stored Procedure & View API", description = "Doğrudan MySQL Stored Procedure, View ve Transaction Check-out çağrıları")
public class RaporController {

    private final DatabaseProcedureService dbService;
    private final KonaklamaService konaklamaService;

    public RaporController(DatabaseProcedureService dbService, KonaklamaService konaklamaService) {
        this.dbService = dbService;
        this.konaklamaService = konaklamaService;
    }

    @GetMapping("/bos-odalar")
    @Operation(summary = "SP: sp_bos_odalari_getir — Tarih aralığı ve oda tipine göre boş odaları listele")
    public ResponseEntity<List<BosOdaDto>> getBosOdalar(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate girisTarihi,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate cikisTarihi,
            @RequestParam(required = false) Integer odaTipiId
    ) {
        return ResponseEntity.ok(dbService.getBosOdalar(girisTarihi, cikisTarihi, odaTipiId));
    }

    @GetMapping("/konaklama-tutar/{konaklamaId}")
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI','MISAFIR')")
    @Operation(summary = "SP: sp_konaklama_tutar_hesapla — Sezon fiyatları + ek hizmet toplam tutarı")
    public ResponseEntity<KonaklamaTutarDto> getKonaklamaTutar(
            @PathVariable Integer konaklamaId,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        if ("misafir".equals(user.getRol())) {
            Integer ownerMisafirId = konaklamaService.getEntity(konaklamaId).getRezervasyon().getMisafir().getMisafirId();
            if (!ownerMisafirId.equals(user.getMisafirId())) {
                throw new AccessDeniedException("Yalnızca kendi konaklamalarınızın tutarını görüntüleyebilirsiniz.");
            }
        }
        return ResponseEntity.ok(dbService.hesaplaKonaklamaTutari(konaklamaId));
    }

    @GetMapping("/aylik-rapor")
    @PreAuthorize("hasRole('YONETICI')")
    @Operation(summary = "SP: sp_aylik_doluluk_ve_gelir_raporu — Aylık doluluk oranı ve gelir raporu")
    public ResponseEntity<AylikRaporDto> getAylikRapor(
            @RequestParam int yil,
            @RequestParam int ay
    ) {
        return ResponseEntity.ok(dbService.getAylikRapor(yil, ay));
    }

    @PostMapping("/check-out")
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
    @Operation(summary = "SP (Transaction + ROLLBACK): sp_checkout_yap — Atomik check-out ve ödeme")
    public ResponseEntity<CheckoutResultDto> checkOut(
            @Valid @RequestBody CheckoutRequest request,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        Integer personelId = request.cikisPersonelId() != null ? request.cikisPersonelId() : user.getPersonelId();
        return ResponseEntity.ok(dbService.checkoutYap(request, personelId));
    }

    @GetMapping("/bugun-giris-cikis")
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
    @Operation(summary = "VIEW: vw_bugun_giris_cikis — Bugün giriş ve çıkış yapacak misafirler")
    public ResponseEntity<List<BugunGirisCikisDto>> getBugunGirisCikis() {
        return ResponseEntity.ok(dbService.getBugunGirisCikis());
    }

    @GetMapping("/oda-durum-temizlik")
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
    @Operation(summary = "VIEW: vw_oda_durum_ve_son_temizlik — Oda güncel durumu ve son temizlik tarihi")
    public ResponseEntity<List<OdaDurumTemizlikDto>> getOdaDurumTemizlik() {
        return ResponseEntity.ok(dbService.getOdaDurumVeSonTemizlik());
    }

    @GetMapping("/aktif-konaklamalar")
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
    @Operation(summary = "VIEW: vw_aktif_konaklamalar — Halen konaklayan misafirler ve bakiye özetleri")
    public ResponseEntity<List<AktifKonaklamaDto>> getAktifKonaklamalar() {
        return ResponseEntity.ok(dbService.getAktifKonaklamalar());
    }
}
