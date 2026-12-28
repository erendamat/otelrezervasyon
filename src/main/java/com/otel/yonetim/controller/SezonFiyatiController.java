package com.otel.yonetim.controller;

import com.otel.yonetim.dto.CrudDtos.SezonFiyatiRequest;
import com.otel.yonetim.dto.CrudDtos.SezonFiyatiResponse;
import com.otel.yonetim.service.SezonFiyatiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/sezon-fiyatlari")
@Tag(name = "05. Sezon Fiyatları")
public class SezonFiyatiController {

    private final SezonFiyatiService service;

    public SezonFiyatiController(SezonFiyatiService service) { this.service = service; }

    @GetMapping
    public List<SezonFiyatiResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public SezonFiyatiResponse findById(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<SezonFiyatiResponse> create(@Valid @RequestBody SezonFiyatiRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public SezonFiyatiResponse update(@PathVariable Integer id, @Valid @RequestBody SezonFiyatiRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
