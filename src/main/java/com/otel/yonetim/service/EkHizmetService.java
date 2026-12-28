package com.otel.yonetim.service;

import com.otel.yonetim.dto.CrudDtos.EkHizmetRequest;
import com.otel.yonetim.dto.CrudDtos.EkHizmetResponse;
import com.otel.yonetim.entity.EkHizmet;
import com.otel.yonetim.exception.BusinessException;
import com.otel.yonetim.exception.ResourceNotFoundException;
import com.otel.yonetim.repository.EkHizmetRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class EkHizmetService {

    private final EkHizmetRepository repo;

    public EkHizmetService(EkHizmetRepository repo) { this.repo = repo; }

    public List<EkHizmetResponse> findAll() {
        return repo.findAll().stream().map(this::toDto).toList();
    }

    public EkHizmetResponse findById(Integer id) {
        return toDto(getEntity(id));
    }

    @Transactional
    public EkHizmetResponse create(EkHizmetRequest req) {
        if (repo.existsByHizmetAdi(req.hizmetAdi().trim())) {
            throw new BusinessException("Bu ek hizmet adı zaten mevcut.");
        }
        EkHizmet e = new EkHizmet();
        e.setHizmetAdi(req.hizmetAdi().trim());
        e.setBirimFiyat(req.birimFiyat());
        return toDto(repo.save(e));
    }

    @Transactional
    public EkHizmetResponse update(Integer id, EkHizmetRequest req) {
        EkHizmet e = getEntity(id);
        e.setHizmetAdi(req.hizmetAdi().trim());
        e.setBirimFiyat(req.birimFiyat());
        return toDto(repo.save(e));
    }

    @Transactional
    public void delete(Integer id) {
        repo.delete(getEntity(id));
    }

    public EkHizmet getEntity(Integer id) {
        return repo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Ek hizmet bulunamadı: " + id));
    }

    private EkHizmetResponse toDto(EkHizmet e) {
        return new EkHizmetResponse(e.getEkHizmetId(), e.getHizmetAdi(), e.getBirimFiyat());
    }
}
