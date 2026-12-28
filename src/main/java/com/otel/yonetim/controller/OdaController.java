package com.otel.yonetim.controller;

import com.otel.yonetim.dto.CrudDtos.OdaRequest;
import com.otel.yonetim.dto.CrudDtos.OdaResponse;
import com.otel.yonetim.entity.enums.OdaDurum;
import com.otel.yonetim.service.OdaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/odalar")
@Tag(name = "04. Odalar")
public class OdaController {

    private final OdaService service;

    public OdaController(OdaService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI','MISAFIR')")
    public List<OdaResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI','MISAFIR')")
    public OdaResponse findById(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<OdaResponse> create(@Valid @RequestBody OdaRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public OdaResponse update(@PathVariable Integer id, @Valid @RequestBody OdaRequest req) {
        return service.update(id, req);
    }

    @PatchMapping("/{id}/durum")
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
    public OdaResponse updateDurum(@PathVariable Integer id, @RequestParam OdaDurum durum) {
        return service.updateDurum(id, durum);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
