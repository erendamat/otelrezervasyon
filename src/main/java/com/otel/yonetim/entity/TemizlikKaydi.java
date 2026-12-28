package com.otel.yonetim.entity;

import com.otel.yonetim.entity.enums.TemizlikDurum;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "TemizlikKaydi")
public class TemizlikKaydi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "temizlik_id")
    private Integer temizlikId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "oda_id", nullable = false)
    private Oda oda;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "personel_id", nullable = false)
    private Personel personel;

    @Column(name = "temizlik_tarihi", nullable = false)
    private LocalDateTime temizlikTarihi;

    @Enumerated(EnumType.STRING)
    @Column(name = "durum", nullable = false, length = 20)
    private TemizlikDurum durum = TemizlikDurum.tamamlandi;

    @Column(name = "notlar", length = 255)
    private String notlar;

    public Integer getTemizlikId() { return temizlikId; }
    public void setTemizlikId(Integer temizlikId) { this.temizlikId = temizlikId; }
    public Oda getOda() { return oda; }
    public void setOda(Oda oda) { this.oda = oda; }
    public Personel getPersonel() { return personel; }
    public void setPersonel(Personel personel) { this.personel = personel; }
    public LocalDateTime getTemizlikTarihi() { return temizlikTarihi; }
    public void setTemizlikTarihi(LocalDateTime temizlikTarihi) { this.temizlikTarihi = temizlikTarihi; }
    public TemizlikDurum getDurum() { return durum; }
    public void setDurum(TemizlikDurum durum) { this.durum = durum; }
    public String getNotlar() { return notlar; }
    public void setNotlar(String notlar) { this.notlar = notlar; }
}
