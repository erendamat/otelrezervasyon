package com.otel.yonetim.entity;

import com.otel.yonetim.entity.enums.KullaniciRol;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "Kullanici")
public class Kullanici {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "kullanici_id")
    private Integer kullaniciId;

    @Column(name = "kullanici_adi", nullable = false, unique = true, length = 60)
    private String kullaniciAdi;

    @Column(name = "eposta", nullable = false, unique = true, length = 100)
    private String eposta;

    @Column(name = "sifre_hash", nullable = false, length = 255)
    private String sifreHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "rol", nullable = false, length = 20)
    private KullaniciRol rol;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "misafir_id", unique = true)
    private Misafir misafir;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "personel_id", unique = true)
    private Personel personel;

    @Column(name = "olusturma_tarihi", nullable = false, insertable = false, updatable = false)
    private LocalDateTime olusturmaTarihi;

    public Integer getKullaniciId() { return kullaniciId; }
    public void setKullaniciId(Integer kullaniciId) { this.kullaniciId = kullaniciId; }
    public String getKullaniciAdi() { return kullaniciAdi; }
    public void setKullaniciAdi(String kullaniciAdi) { this.kullaniciAdi = kullaniciAdi; }
    public String getEposta() { return eposta; }
    public void setEposta(String eposta) { this.eposta = eposta; }
    public String getSifreHash() { return sifreHash; }
    public void setSifreHash(String sifreHash) { this.sifreHash = sifreHash; }
    public KullaniciRol getRol() { return rol; }
    public void setRol(KullaniciRol rol) { this.rol = rol; }
    public Misafir getMisafir() { return misafir; }
    public void setMisafir(Misafir misafir) { this.misafir = misafir; }
    public Personel getPersonel() { return personel; }
    public void setPersonel(Personel personel) { this.personel = personel; }
    public LocalDateTime getOlusturmaTarihi() { return olusturmaTarihi; }
    public void setOlusturmaTarihi(LocalDateTime olusturmaTarihi) { this.olusturmaTarihi = olusturmaTarihi; }
}
