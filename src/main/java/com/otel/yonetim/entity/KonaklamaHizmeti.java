package com.otel.yonetim.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "KonaklamaHizmeti")
public class KonaklamaHizmeti {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "konaklama_hizmeti_id")
    private Integer konaklamaHizmetiId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "konaklama_id", nullable = false)
    private Konaklama konaklama;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ek_hizmet_id", nullable = false)
    private EkHizmet ekHizmet;

    @Column(name = "adet", nullable = false)
    private Integer adet = 1;

    @Column(name = "hizmet_tarihi", nullable = false)
    private LocalDateTime hizmetTarihi;

    public Integer getKonaklamaHizmetiId() { return konaklamaHizmetiId; }
    public void setKonaklamaHizmetiId(Integer konaklamaHizmetiId) { this.konaklamaHizmetiId = konaklamaHizmetiId; }
    public Konaklama getKonaklama() { return konaklama; }
    public void setKonaklama(Konaklama konaklama) { this.konaklama = konaklama; }
    public EkHizmet getEkHizmet() { return ekHizmet; }
    public void setEkHizmet(EkHizmet ekHizmet) { this.ekHizmet = ekHizmet; }
    public Integer getAdet() { return adet; }
    public void setAdet(Integer adet) { this.adet = adet; }
    public LocalDateTime getHizmetTarihi() { return hizmetTarihi; }
    public void setHizmetTarihi(LocalDateTime hizmetTarihi) { this.hizmetTarihi = hizmetTarihi; }
}
