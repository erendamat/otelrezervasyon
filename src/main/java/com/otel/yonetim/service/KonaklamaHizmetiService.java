package com.otel.yonetim.service;

import com.otel.yonetim.dto.CrudDtos.KonaklamaHizmetiRequest;
import com.otel.yonetim.dto.CrudDtos.KonaklamaHizmetiResponse;
import com.otel.yonetim.entity.KonaklamaHizmeti;
import com.otel.yonetim.exception.ResourceNotFoundException;
import com.otel.yonetim.repository.KonaklamaHizmetiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class KonaklamaHizmetiService {

    private final KonaklamaHizmetiRepository repo;
    private final KonaklamaService konaklamaService;
    private final EkHizmetService ekHizmetService;

    public KonaklamaHizmetiService(
            KonaklamaHizmetiRepository repo,
            KonaklamaService konaklamaService,
            EkHizmetService ekHizmetService
    ) {
        this.repo = repo;
        this.konaklamaService = konaklamaService;
        this.ekHizmetService = ekHizmetService;
    }

    public List<KonaklamaHizmetiResponse> findAll(Integer konaklamaId) {
        List<KonaklamaHizmeti> list = konaklamaId != null
                ? repo.findByKonaklamaIdWithDetails(konaklamaId)
                : repo.findAllWithDetails();
        return list.stream().map(this::toDto).toList();
    }

    public KonaklamaHizmetiResponse findById(Integer id) {
        return toDto(getEntity(id));
    }

    @Transactional
    public KonaklamaHizmetiResponse create(KonaklamaHizmetiRequest req) {
        KonaklamaHizmeti kh = new KonaklamaHizmeti();
        kh.setKonaklama(konaklamaService.getEntity(req.konaklamaId()));
        kh.setEkHizmet(ekHizmetService.getEntity(req.ekHizmetId()));
        kh.setAdet(req.adet());
        kh.setHizmetTarihi(req.hizmetTarihi() != null ? req.hizmetTarihi() : LocalDateTime.now());
        return toDto(repo.save(kh));
    }

    @Transactional
    public KonaklamaHizmetiResponse update(Integer id, KonaklamaHizmetiRequest req) {
        KonaklamaHizmeti kh = getEntity(id);
        kh.setKonaklama(konaklamaService.getEntity(req.konaklamaId()));
        kh.setEkHizmet(ekHizmetService.getEntity(req.ekHizmetId()));
        kh.setAdet(req.adet());
        if (req.hizmetTarihi() != null) {
            kh.setHizmetTarihi(req.hizmetTarihi());
        }
        return toDto(repo.save(kh));
    }

    @Transactional
    public void delete(Integer id) {
        repo.delete(getEntity(id));
    }

    public KonaklamaHizmeti getEntity(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Konaklama hizmeti bulunamadı: " + id));
    }

    private KonaklamaHizmetiResponse toDto(KonaklamaHizmeti kh) {
        BigDecimal birim = kh.getEkHizmet().getBirimFiyat();
        BigDecimal toplam = birim.multiply(BigDecimal.valueOf(kh.getAdet()));
        return new KonaklamaHizmetiResponse(
                kh.getKonaklamaHizmetiId(),
                kh.getKonaklama().getKonaklamaId(),
                kh.getEkHizmet().getEkHizmetId(),
                kh.getEkHizmet().getHizmetAdi(),
                birim,
                kh.getAdet(),
                toplam,
                kh.getHizmetTarihi()
        );
    }
}
