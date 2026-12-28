package com.otel.yonetim.security;

import com.otel.yonetim.entity.Kullanici;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import java.util.Collection;
import java.util.List;
import java.util.Locale;

public class CustomUserDetails implements UserDetails {

    private final Integer kullaniciId;
    private final String kullaniciAdi;
    private final String eposta;
    private final String sifreHash;
    private final String rol;
    private final Integer misafirId;
    private final Integer personelId;
    private final Collection<? extends GrantedAuthority> authorities;

    public CustomUserDetails(Kullanici kullanici) {
        this.kullaniciId = kullanici.getKullaniciId();
        this.kullaniciAdi = kullanici.getKullaniciAdi();
        this.eposta = kullanici.getEposta();
        this.sifreHash = kullanici.getSifreHash();
        this.rol = kullanici.getRol().name();
        this.misafirId = kullanici.getMisafir() != null ? kullanici.getMisafir().getMisafirId() : null;
        this.personelId = kullanici.getPersonel() != null ? kullanici.getPersonel().getPersonelId() : null;
        this.authorities = List.of(new SimpleGrantedAuthority("ROLE_" + this.rol.toUpperCase(Locale.ROOT)));
    }

    public Integer getKullaniciId() { return kullaniciId; }
    public String getKullaniciAdi() { return kullaniciAdi; }
    public String getEposta() { return eposta; }
    public String getRol() { return rol; }
    public Integer getMisafirId() { return misafirId; }
    public Integer getPersonelId() { return personelId; }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() { return authorities; }

    @Override
    public String getPassword() { return sifreHash; }

    @Override
    public String getUsername() { return eposta; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
