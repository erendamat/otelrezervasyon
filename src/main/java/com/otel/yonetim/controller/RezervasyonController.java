package com.otel.yonetim.controller;

import com.otel.yonetim.dto.CrudDtos.RezervasyonRequest;
import com.otel.yonetim.dto.CrudDtos.RezervasyonResponse;
import com.otel.yonetim.security.CustomUserDetails;
import com.otel.yonetim.service.RezervasyonService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/rezervasyonlar")
@Tag(name = "08. Rezervasyonlar")
public class RezervasyonController {

    private final RezervasyonService service;

    public RezervasyonController(RezervasyonService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyRole('MISAFIR','RESEPSIYON','YONETICI')")
    public List<RezervasyonResponse> findAll(@AuthenticationPrincipal CustomUserDetails user) {
        return service.findAll(user);
    }

    @GetMapping("/benim")
    @PreAuthorize("hasRole('MISAFIR')")
    @Operation(summary = "Giriş yapmış misafirin kendi rezervasyonları")
    public List<RezervasyonResponse> findMine(@AuthenticationPrincipal CustomUserDetails user) {
        return service.findMine(user);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('MISAFIR','RESEPSIYON','YONETICI')")
    public RezervasyonResponse findById(@PathVariable Integer id, @AuthenticationPrincipal CustomUserDetails user) {
        return service.findById(id, user);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('MISAFIR','RESEPSIYON','YONETICI')")
    @Operation(summary = "Yeni rezervasyon oluştur (MySQL çakışma ve kapasite trigger'ı devrededir)")
    public ResponseEntity<RezervasyonResponse> create(
            @Valid @RequestBody RezervasyonRequest req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req, user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('MISAFIR','RESEPSIYON','YONETICI')")
    public RezervasyonResponse update(
            @PathVariable Integer id,
            @Valid @RequestBody RezervasyonRequest req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return service.update(id, req, user);
    }

    @PatchMapping("/{id}/iptal")
    @PreAuthorize("hasAnyRole('MISAFIR','RESEPSIYON','YONETICI')")
    @Operation(summary = "Rezervasyonu iptal et (IslemLog trigger'ı kaydeder)")
    public RezervasyonResponse cancel(@PathVariable Integer id, @AuthenticationPrincipal CustomUserDetails user) {
        return service.cancel(id, user);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
