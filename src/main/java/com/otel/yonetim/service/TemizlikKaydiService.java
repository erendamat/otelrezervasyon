package com.otel.yonetim.service;

import com.otel.yonetim.dto.CrudDtos.TemizlikKaydiRequest;
import com.otel.yonetim.dto.CrudDtos.TemizlikKaydiResponse;
import com.otel.yonetim.entity.TemizlikKaydi;
import com.otel.yonetim.entity.enums.OdaDurum;
import com.otel.yonetim.entity.enums.TemizlikDurum;
import com.otel.yonetim.exception.ResourceNotFoundException;
import com.otel.yonetim.repository.TemizlikKaydiRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TemizlikKaydiService {

    private final TemizlikKaydiRepository repo;
    private final OdaService odaService;
    private final PersonelService personelService;

    public TemizlikKaydiService(
            TemizlikKaydiRepository repo,
            OdaService odaService,
            PersonelService personelService
    ) {
        this.repo = repo;
        this.odaService = odaService;
        this.personelService = personelService;
    }

    public List<TemizlikKaydiResponse> findAll(Integer odaId) {
        List<TemizlikKaydi> list = odaId != null
                ? repo.findByOdaIdWithDetails(odaId)
                : repo.findAllWithDetails();
        return list.stream().map(this::toDto).toList();
    }

    public TemizlikKaydiResponse findById(Integer id) {
        return toDto(getEntity(id));
    }

    @Transactional
    public TemizlikKaydiResponse create(TemizlikKaydiRequest req) {
        TemizlikKaydi t = new TemizlikKaydi();
        t.setOda(odaService.getEntity(req.odaId()));
        t.setPersonel(personelService.getEntity(req.personelId()));
        t.setTemizlikTarihi(req.temizlikTarihi() != null ? req.temizlikTarihi() : LocalDateTime.now());
        t.setDurum(req.durum() != null ? req.durum() : TemizlikDurum.tamamlandi);
        t.setNotlar(req.notlar());
        TemizlikKaydi saved = repo.save(t);
        if (saved.getDurum() == TemizlikDurum.tamamlandi && saved.getOda().getDurum() == OdaDurum.temizlikte) {
            odaService.updateDurum(saved.getOda().getOdaId(), OdaDurum.bos);
        }
        return toDto(saved);
    }

    @Transactional
    public TemizlikKaydiResponse update(Integer id, TemizlikKaydiRequest req) {
        TemizlikKaydi t = getEntity(id);
        t.setOda(odaService.getEntity(req.odaId()));
        t.setPersonel(personelService.getEntity(req.personelId()));
        if (req.temizlikTarihi() != null) {
            t.setTemizlikTarihi(req.temizlikTarihi());
        }
        if (req.durum() != null) {
            t.setDurum(req.durum());
        }
        t.setNotlar(req.notlar());
        TemizlikKaydi saved = repo.save(t);
        if (saved.getDurum() == TemizlikDurum.tamamlandi && saved.getOda().getDurum() == OdaDurum.temizlikte) {
            odaService.updateDurum(saved.getOda().getOdaId(), OdaDurum.bos);
        }
        return toDto(saved);
    }

    @Transactional
    public void delete(Integer id) {
        repo.delete(getEntity(id));
    }

    public TemizlikKaydi getEntity(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Temizlik kaydı bulunamadı: " + id));
    }

    private TemizlikKaydiResponse toDto(TemizlikKaydi t) {
        return new TemizlikKaydiResponse(
                t.getTemizlikId(),
                t.getOda().getOdaId(),
                t.getOda().getOdaNo(),
                t.getPersonel().getPersonelId(),
                t.getPersonel().getAd() + " " + t.getPersonel().getSoyad(),
                t.getTemizlikTarihi(),
                t.getDurum(),
                t.getNotlar()
        );
    }
}
