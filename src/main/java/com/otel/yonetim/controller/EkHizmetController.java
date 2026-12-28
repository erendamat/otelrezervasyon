package com.otel.yonetim.controller;

import com.otel.yonetim.dto.CrudDtos.EkHizmetRequest;
import com.otel.yonetim.dto.CrudDtos.EkHizmetResponse;
import com.otel.yonetim.service.EkHizmetService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/ek-hizmetler")
@Tag(name = "10. Ek Hizmetler")
public class EkHizmetController {

    private final EkHizmetService service;

    public EkHizmetController(EkHizmetService service) { this.service = service; }

    @GetMapping
    public List<EkHizmetResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public EkHizmetResponse findById(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<EkHizmetResponse> create(@Valid @RequestBody EkHizmetRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public EkHizmetResponse update(@PathVariable Integer id, @Valid @RequestBody EkHizmetRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
