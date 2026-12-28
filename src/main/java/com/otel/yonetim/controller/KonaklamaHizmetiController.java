package com.otel.yonetim.controller;

import com.otel.yonetim.dto.CrudDtos.KonaklamaHizmetiRequest;
import com.otel.yonetim.dto.CrudDtos.KonaklamaHizmetiResponse;
import com.otel.yonetim.service.KonaklamaHizmetiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/konaklama-hizmetleri")
@Tag(name = "11. Konaklama Hizmetleri")
@PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
public class KonaklamaHizmetiController {

    private final KonaklamaHizmetiService service;

    public KonaklamaHizmetiController(KonaklamaHizmetiService service) { this.service = service; }

    @GetMapping
    public List<KonaklamaHizmetiResponse> findAll(@RequestParam(required = false) Integer konaklamaId) {
        return service.findAll(konaklamaId);
    }

    @GetMapping("/{id}")
    public KonaklamaHizmetiResponse findById(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<KonaklamaHizmetiResponse> create(@Valid @RequestBody KonaklamaHizmetiRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    public KonaklamaHizmetiResponse update(@PathVariable Integer id, @Valid @RequestBody KonaklamaHizmetiRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
