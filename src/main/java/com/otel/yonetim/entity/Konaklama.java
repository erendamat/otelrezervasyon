package com.otel.yonetim.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Konaklama")
public class Konaklama {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "konaklama_id")
    private Integer konaklamaId;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rezervasyon_id", nullable = false, unique = true)
    private Rezervasyon rezervasyon;

    @Column(name = "gercek_giris_zamani", nullable = false)
    private LocalDateTime gercekGirisZamani;

    @Column(name = "gercek_cikis_zamani")
    private LocalDateTime gercekCikisZamani;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "giris_personel_id", nullable = false)
    private Personel girisPersonel;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cikis_personel_id")
    private Personel cikisPersonel;

    public Integer getKonaklamaId() { return konaklamaId; }
    public void setKonaklamaId(Integer konaklamaId) { this.konaklamaId = konaklamaId; }
    public Rezervasyon getRezervasyon() { return rezervasyon; }
    public void setRezervasyon(Rezervasyon rezervasyon) { this.rezervasyon = rezervasyon; }
    public LocalDateTime getGercekGirisZamani() { return gercekGirisZamani; }
    public void setGercekGirisZamani(LocalDateTime gercekGirisZamani) { this.gercekGirisZamani = gercekGirisZamani; }
    public LocalDateTime getGercekCikisZamani() { return gercekCikisZamani; }
    public void setGercekCikisZamani(LocalDateTime gercekCikisZamani) { this.gercekCikisZamani = gercekCikisZamani; }
    public Personel getGirisPersonel() { return girisPersonel; }
    public void setGirisPersonel(Personel girisPersonel) { this.girisPersonel = girisPersonel; }
    public Personel getCikisPersonel() { return cikisPersonel; }
    public void setCikisPersonel(Personel cikisPersonel) { this.cikisPersonel = cikisPersonel; }
}
