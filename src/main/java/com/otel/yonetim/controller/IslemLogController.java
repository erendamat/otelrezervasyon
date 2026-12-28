package com.otel.yonetim.controller;

import com.otel.yonetim.dto.CrudDtos.IslemLogResponse;
import com.otel.yonetim.service.IslemLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/islem-loglari")
@Tag(name = "14. İşlem Logları (Trigger Audit)")
@PreAuthorize("hasRole('YONETICI')")
public class IslemLogController {

    private final IslemLogService service;

    public IslemLogController(IslemLogService service) { this.service = service; }

    @GetMapping
    @Operation(summary = "MySQL trigger'larının doldurduğu son denetim kayıtlarını listele")
    public List<IslemLogResponse> findLatest(
            @RequestParam(required = false) String tabloAdi,
            @RequestParam(defaultValue = "50") int limit
    ) {
        return service.findLatest(tabloAdi, limit);
    }
}
