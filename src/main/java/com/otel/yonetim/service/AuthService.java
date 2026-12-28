package com.otel.yonetim.service;

import com.otel.yonetim.dto.AuthDtos.*;
import com.otel.yonetim.entity.Kullanici;
import com.otel.yonetim.entity.Misafir;
import com.otel.yonetim.entity.enums.KullaniciRol;
import com.otel.yonetim.exception.BusinessException;
import com.otel.yonetim.repository.KullaniciRepository;
import com.otel.yonetim.repository.MisafirRepository;
import com.otel.yonetim.security.CustomUserDetails;
import com.otel.yonetim.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Locale;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final KullaniciRepository kullaniciRepository;
    private final MisafirRepository misafirRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(
            AuthenticationManager authenticationManager,
            KullaniciRepository kullaniciRepository,
            MisafirRepository misafirRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService
    ) {
        this.authenticationManager = authenticationManager;
        this.kullaniciRepository = kullaniciRepository;
        this.misafirRepository = misafirRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    public AuthResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.kullaniciVeyaEposta().trim(), request.sifre())
        );
        CustomUserDetails userDetails = (CustomUserDetails) auth.getPrincipal();
        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), toProfile(userDetails));
    }

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        String eposta = request.eposta().trim().toLowerCase(Locale.ROOT);
        String kullaniciAdi = request.kullaniciAdi().trim();
        String tc = request.tcPasaportNo().trim();

        if (kullaniciRepository.existsByEposta(eposta) || misafirRepository.existsByEposta(eposta)) {
            throw new BusinessException("Bu e-posta adresi zaten kayıtlıdır.");
        }
        if (kullaniciRepository.existsByKullaniciAdi(kullaniciAdi)) {
            throw new BusinessException("Bu kullanıcı adı zaten kullanılmaktadır.");
        }
        if (misafirRepository.existsByTcPasaportNo(tc)) {
            throw new BusinessException("Bu TC / pasaport numarası zaten kayıtlıdır.");
        }

        Misafir misafir = new Misafir();
        misafir.setAd(request.ad().trim());
        misafir.setSoyad(request.soyad().trim());
        misafir.setTcPasaportNo(tc);
        misafir.setTelefon(request.telefon().trim());
        misafir.setEposta(eposta);
        misafir.setDogumTarihi(request.dogumTarihi());
        misafir = misafirRepository.save(misafir);

        Kullanici kullanici = new Kullanici();
        kullanici.setKullaniciAdi(kullaniciAdi);
        kullanici.setEposta(eposta);
        kullanici.setSifreHash(passwordEncoder.encode(request.sifre()));
        kullanici.setRol(KullaniciRol.misafir);
        kullanici.setMisafir(misafir);
        kullanici = kullaniciRepository.save(kullanici);

        CustomUserDetails userDetails = new CustomUserDetails(kullanici);
        String token = jwtService.generateToken(userDetails);
        return new AuthResponse(token, "Bearer", jwtService.getExpirationMs(), toProfile(userDetails));
    }

    public UserProfileResponse getCurrentProfile(CustomUserDetails user) {
        return toProfile(user);
    }

    private UserProfileResponse toProfile(CustomUserDetails user) {
        Kullanici k = kullaniciRepository.findByEpostaOrKullaniciAdiWithDetails(user.getEposta()).orElse(null);
        String adSoyad = user.getKullaniciAdi();
        if (k != null) {
            if (k.getMisafir() != null) {
                adSoyad = k.getMisafir().getAd() + " " + k.getMisafir().getSoyad();
            } else if (k.getPersonel() != null) {
                adSoyad = k.getPersonel().getAd() + " " + k.getPersonel().getSoyad();
            }
        }
        return new UserProfileResponse(
                user.getKullaniciId(),
                user.getKullaniciAdi(),
                user.getEposta(),
                user.getRol(),
                user.getMisafirId(),
                user.getPersonelId(),
                adSoyad
        );
    }
}
