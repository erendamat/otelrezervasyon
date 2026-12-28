package com.otel.yonetim.controller;

import com.otel.yonetim.dto.CrudDtos.TemizlikKaydiRequest;
import com.otel.yonetim.dto.CrudDtos.TemizlikKaydiResponse;
import com.otel.yonetim.service.TemizlikKaydiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/temizlik-kayitlari")
@Tag(name = "13. Temizlik Kayıtları")
@PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
public class TemizlikKaydiController {

    private final TemizlikKaydiService service;

    public TemizlikKaydiController(TemizlikKaydiService service) { this.service = service; }

    @GetMapping
    public List<TemizlikKaydiResponse> findAll(@RequestParam(required = false) Integer odaId) {
        return service.findAll(odaId);
    }

    @GetMapping("/{id}")
    public TemizlikKaydiResponse findById(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<TemizlikKaydiResponse> create(@Valid @RequestBody TemizlikKaydiRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    public TemizlikKaydiResponse update(@PathVariable Integer id, @Valid @RequestBody TemizlikKaydiRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
