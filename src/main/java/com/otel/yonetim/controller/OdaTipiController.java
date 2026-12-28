package com.otel.yonetim.controller;

import com.otel.yonetim.dto.CrudDtos.OdaTipiRequest;
import com.otel.yonetim.dto.CrudDtos.OdaTipiResponse;
import com.otel.yonetim.service.OdaTipiService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/oda-tipleri")
@Tag(name = "03. Oda Tipleri")
public class OdaTipiController {

    private final OdaTipiService service;

    public OdaTipiController(OdaTipiService service) { this.service = service; }

    @GetMapping
    public List<OdaTipiResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public OdaTipiResponse findById(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<OdaTipiResponse> create(@Valid @RequestBody OdaTipiRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public OdaTipiResponse update(@PathVariable Integer id, @Valid @RequestBody OdaTipiRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
