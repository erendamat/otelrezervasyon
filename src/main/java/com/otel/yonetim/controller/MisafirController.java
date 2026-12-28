package com.otel.yonetim.controller;

import com.otel.yonetim.dto.CrudDtos.MisafirRequest;
import com.otel.yonetim.dto.CrudDtos.MisafirResponse;
import com.otel.yonetim.service.MisafirService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/misafirler")
@Tag(name = "06. Misafirler")
@PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
public class MisafirController {

    private final MisafirService service;

    public MisafirController(MisafirService service) { this.service = service; }

    @GetMapping
    public List<MisafirResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    public MisafirResponse findById(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    public ResponseEntity<MisafirResponse> create(@Valid @RequestBody MisafirRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    public MisafirResponse update(@PathVariable Integer id, @Valid @RequestBody MisafirRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
