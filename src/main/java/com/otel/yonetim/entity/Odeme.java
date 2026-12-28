package com.otel.yonetim.entity;

import com.otel.yonetim.entity.enums.OdemeTuru;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "Odeme")
public class Odeme {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "odeme_id")
    private Integer odemeId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "konaklama_id", nullable = false)
    private Konaklama konaklama;

    @Column(name = "tutar", nullable = false, precision = 10, scale = 2)
    private BigDecimal tutar;

    @Enumerated(EnumType.STRING)
    @Column(name = "odeme_turu", nullable = false, length = 10)
    private OdemeTuru odemeTuru;

    @Column(name = "odeme_tarihi", nullable = false)
    private LocalDateTime odemeTarihi;

    public Integer getOdemeId() { return odemeId; }
    public void setOdemeId(Integer odemeId) { this.odemeId = odemeId; }
    public Konaklama getKonaklama() { return konaklama; }
    public void setKonaklama(Konaklama konaklama) { this.konaklama = konaklama; }
    public BigDecimal getTutar() { return tutar; }
    public void setTutar(BigDecimal tutar) { this.tutar = tutar; }
    public OdemeTuru getOdemeTuru() { return odemeTuru; }
    public void setOdemeTuru(OdemeTuru odemeTuru) { this.odemeTuru = odemeTuru; }
    public LocalDateTime getOdemeTarihi() { return odemeTarihi; }
    public void setOdemeTarihi(LocalDateTime odemeTarihi) { this.odemeTarihi = odemeTarihi; }
}
