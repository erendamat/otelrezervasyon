package com.otel.yonetim.controller;

import com.otel.yonetim.dto.CrudDtos.PersonelRequest;
import com.otel.yonetim.dto.CrudDtos.PersonelResponse;
import com.otel.yonetim.service.PersonelService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/personel")
@Tag(name = "07. Personel")
public class PersonelController {

    private final PersonelService service;

    public PersonelController(PersonelService service) { this.service = service; }

    @GetMapping
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
    public List<PersonelResponse> findAll() { return service.findAll(); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('RESEPSIYON','YONETICI')")
    public PersonelResponse findById(@PathVariable Integer id) { return service.findById(id); }

    @PostMapping
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<PersonelResponse> create(@Valid @RequestBody PersonelRequest req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(req));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public PersonelResponse update(@PathVariable Integer id, @Valid @RequestBody PersonelRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('YONETICI')")
    public ResponseEntity<Void> delete(@PathVariable Integer id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
