package com.otel.yonetim.controller;

import com.otel.yonetim.dto.CrudDtos.OdemeRequest;
import com.otel.yonetim.dto.CrudDtos.OdemeResponse;
import com.otel.yonetim.service.OdemeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/odemeler")
@Tag(name = "12. Ödemeler")
@PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
public class OdemeController {

    private final OdemeService service;

    public OdemeController(OdemeService service) { this.service = service; }

    @GetMapping
    public List<OdemeResponse> findAll(@RequestParam(required = false) Integer konaklamaId) {
        return service.findAll(konaklamaId);
    }

    @GetMapping("/{id}")
    public OdemeResponse findById(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    @Operation(summary = "Ödeme kaydet (MySQL trigger otomatik olarak IslemLog yazar)")
    public ResponseEntity<OdemeResponse> create(@Valid @RequestBody OdemeRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public OdemeResponse update(@PathVariable Integer id, @Valid @RequestBody OdemeRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
