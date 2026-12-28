package com.otel.yonetim.controller;

import com.otel.yonetim.dto.CrudDtos.KonaklamaRequest;
import com.otel.yonetim.dto.CrudDtos.KonaklamaResponse;
import com.otel.yonetim.security.CustomUserDetails;
import com.otel.yonetim.service.KonaklamaService;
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
@RequestMapping("/api/konaklamalar")
@Tag(name = "09. Konaklamalar (Check-in)")
public class KonaklamaController {

    private final KonaklamaService service;

    public KonaklamaController(KonaklamaService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyRole('MISAFIR','RESEPSIYON','YONETICI')")
    public List<KonaklamaResponse> findAll(@AuthenticationPrincipal CustomUserDetails user) {
        return service.findAll(user);
    }

    @GetMapping("/gecmisim")
    @PreAuthorize("hasRole('MISAFIR')")
    @Operation(summary = "Giriş yapmış misafirin geçmiş ve aktif konaklamaları")
    public List<KonaklamaResponse> findMine(@AuthenticationPrincipal CustomUserDetails user) {
        return service.findMine(user);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
    public KonaklamaResponse findById(@PathVariable Integer id) {
        return service.findById(id);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
    @Operation(summary = "Check-in yap (MySQL trigger odayı otomatik 'dolu' yapar)")
    public ResponseEntity<KonaklamaResponse> checkIn(
            @Valid @RequestBody KonaklamaRequest req,
            @AuthenticationPrincipal CustomUserDetails user
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req, user));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
    public KonaklamaResponse update(@PathVariable Integer id, @Valid @RequestBody KonaklamaRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
