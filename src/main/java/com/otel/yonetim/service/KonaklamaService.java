package com.otel.yonetim.service;

import com.otel.yonetim.dto.CrudDtos.KonaklamaRequest;
import com.otel.yonetim.dto.CrudDtos.KonaklamaResponse;
import com.otel.yonetim.entity.Konaklama;
import com.otel.yonetim.exception.BusinessException;
import com.otel.yonetim.exception.ResourceNotFoundException;
import com.otel.yonetim.repository.KonaklamaRepository;
import com.otel.yonetim.security.CustomUserDetails;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class KonaklamaService {

    private final KonaklamaRepository repo;
    private final RezervasyonService rezervasyonService;
    private final PersonelService personelService;

    public KonaklamaService(
            KonaklamaRepository repo,
            RezervasyonService rezervasyonService,
            PersonelService personelService
    ) {
        this.repo = repo;
        this.rezervasyonService = rezervasyonService;
        this.personelService = personelService;
    }

    public List<KonaklamaResponse> findAll(CustomUserDetails user) {
        if ("misafir".equals(user.getRol())) {
            return repo.findByMisafirIdWithDetails(user.getMisafirId()).stream().map(this::toDto).toList();
        }
        return repo.findAllWithDetails().stream().map(this::toDto).toList();
    }

    public List<KonaklamaResponse> findMine(CustomUserDetails user) {
        if (user.getMisafirId() == null) {
            throw new BusinessException("Bu kullanıcıya bağlı bir misafir kaydı bulunmuyor.");
        }
        return repo.findByMisafirIdWithDetails(user.getMisafirId()).stream().map(this::toDto).toList();
    }

    public KonaklamaResponse findById(Integer id) {
        return toDto(getEntity(id));
    }

    /**
     * Check-in işlemi: MySQL AFTER INSERT trigger otomatik olarak odayı 'dolu' yapar.
     */
    @Transactional
    public KonaklamaResponse create(KonaklamaRequest req, CustomUserDetails user) {
        if (repo.existsByRezervasyon_RezervasyonId(req.rezervasyonId())) {
            throw new BusinessException("Bu rezervasyon için zaten check-in yapılmış.");
        }
        Integer personelId = req.girisPersonelId() != null ? req.girisPersonelId() : user.getPersonelId();
        if (personelId == null) {
            throw new BusinessException("girisPersonelId zorunludur.");
        }

        Konaklama k = new Konaklama();
        k.setRezervasyon(rezervasyonService.getEntity(req.rezervasyonId()));
        k.setGirisPersonel(personelService.getEntity(personelId));
        k.setGercekGirisZamani(req.gercekGirisZamani() != null ? req.gercekGirisZamani() : LocalDateTime.now());
        k.setGercekCikisZamani(req.gercekCikisZamani());
        if (req.cikisPersonelId() != null) {
            k.setCikisPersonel(personelService.getEntity(req.cikisPersonelId()));
        }
        return toDto(repo.saveAndFlush(k));
    }

    @Transactional
    public KonaklamaResponse update(Integer id, KonaklamaRequest req) {
        Konaklama k = getEntity(id);
        if (req.gercekGirisZamani() != null) {
            k.setGercekGirisZamani(req.gercekGirisZamani());
        }
        if (req.gercekCikisZamani() != null) {
            k.setGercekCikisZamani(req.gercekCikisZamani());
        }
        if (req.girisPersonelId() != null) {
            k.setGirisPersonel(personelService.getEntity(req.girisPersonelId()));
        }
        if (req.cikisPersonelId() != null) {
            k.setCikisPersonel(personelService.getEntity(req.cikisPersonelId()));
        }
        return toDto(repo.saveAndFlush(k));
    }

    @Transactional
    public void delete(Integer id) {
        repo.delete(getEntity(id));
    }

    public Konaklama getEntity(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Konaklama bulunamadı: " + id));
    }

    private KonaklamaResponse toDto(Konaklama k) {
        return new KonaklamaResponse(
                k.getKonaklamaId(),
                k.getRezervasyon().getRezervasyonId(),
                k.getRezervasyon().getMisafir().getMisafirId(),
                k.getRezervasyon().getMisafir().getAd() + " " + k.getRezervasyon().getMisafir().getSoyad(),
                k.getRezervasyon().getOda().getOdaId(),
                k.getRezervasyon().getOda().getOdaNo(),
                k.getRezervasyon().getOda().getOdaTipi().getTipAdi(),
                k.getRezervasyon().getGirisTarihi(),
                k.getRezervasyon().getCikisTarihi(),
                k.getGercekGirisZamani(),
                k.getGercekCikisZamani(),
                k.getGirisPersonel().getPersonelId(),
                k.getGirisPersonel().getAd() + " " + k.getGirisPersonel().getSoyad(),
                k.getCikisPersonel() != null ? k.getCikisPersonel().getPersonelId() : null,
                k.getCikisPersonel() != null ? k.getCikisPersonel().getAd() + " " + k.getCikisPersonel().getSoyad() : null
        );
    }
}
