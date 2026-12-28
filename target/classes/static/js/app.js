// ============================================================================
// Grand Horizon Otel — Ana Frontend Uygulaması
// ============================================================================
const App = (() => {
    let odaTipleri = [];
    let ekHizmetler = [];
    let personeller = [];
    let odalar = [];
    let sezonlar = [];
    let occupancyChart = null;
    let revenueChart = null;

    // --- Yardımcılar ---
    const $ = (id) => document.getElementById(id);
    const esc = (s) => String(s ?? "").replace(/[&<>"']/g, (c) => ({
        "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;"
    }[c]));
    const money = (v) => Number(v ?? 0).toLocaleString("tr-TR", { minimumFractionDigits: 2, maximumFractionDigits: 2 }) + " ₺";
    const fmtDateTime = (v) => v ? String(v).replace("T", " ").slice(0, 16) : "—";
    const todayStr = (offsetDays = 0) => {
        const d = new Date();
        d.setDate(d.getDate() + offsetDays);
        const y = d.getFullYear();
        const m = String(d.getMonth() + 1).padStart(2, "0");
        const day = String(d.getDate()).padStart(2, "0");
        return `${y}-${m}-${day}`;
    };
    const badge = (val) => {
        if (!val) return "—";
        const key = String(val).toLowerCase();
        return `<span class="badge badge-${esc(key)}">${esc(val)}</span>`;
    };

    function toast(msg, type = "info") {
        const el = document.createElement("div");
        el.className = `toast ${type}`;
        el.textContent = msg;
        $("toastContainer").appendChild(el);
        setTimeout(() => el.remove(), 4800);
    }

    function openModal(title, html) {
        $("modalTitle").textContent = title;
        $("modalBody").innerHTML = html;
        $("modalOverlay").classList.remove("hidden");
    }
    function closeModal() {
        $("modalOverlay").classList.add("hidden");
        $("modalBody").innerHTML = "";
    }
    function closeModalOnBackdrop(e) {
        if (e.target.id === "modalOverlay") closeModal();
    }

    // --- Başlangıç ---
    async function init() {
        $("searchGiris").value = todayStr(1);
        $("searchCikis").value = todayStr(4);
        const now = new Date();
        $("repYil").value = now.getFullYear();
        $("repAy").value = now.getMonth() + 1;

        renderAuthBar();
        await loadPublicCatalog();
        await searchAvailableRooms();
    }

    async function loadPublicCatalog() {
        try {
            const [tipler, hizmet] = await Promise.all([
                Api.get("/api/oda-tipleri"),
                Api.get("/api/ek-hizmetler")
            ]);
            odaTipleri = tipler || [];
            ekHizmetler = hizmet || [];

            const sel = $("searchOdaTipi");
            sel.innerHTML = `<option value="">Tüm Oda Tipleri</option>` +
                odaTipleri.map(t => `<option value="${t.odaTipiId}">${esc(t.tipAdi)} (max ${t.kapasite} kişi)</option>`).join("");

            $("roomTypesGrid").innerHTML = odaTipleri.map(t => `
                <div class="room-card">
                    <div>
                        <div class="room-card-top">
                            <strong>${esc(t.tipAdi)}</strong>
                            <span class="badge badge-bos">Max ${t.kapasite} kişi</span>
                        </div>
                        <p class="muted" style="margin-top:8px">${esc(t.aciklama || "")}</p>
                    </div>
                    <div class="room-card-top">
                        <span class="price-tag">${money(t.temelFiyat)}</span>
                        <span class="price-sub">/ gece (temel)</span>
                    </div>
                </div>
            `).join("");
        } catch (err) {
            toast("Katalog yüklenemedi: " + err.message, "error");
        }
    }

    // --- Navigasyon & Oturum ---
    function renderAuthBar() {
        const user = Api.getUser();
        const area = $("authArea");
        $("navGuest").classList.add("hidden");
        $("navReception").classList.add("hidden");
        $("navAdmin").classList.add("hidden");

        if (!user) {
            area.innerHTML = `
                <button class="btn btn-outline btn-sm" onclick="App.openAuthModal('login')">Giriş Yap</button>
                <button class="btn btn-gold btn-sm" onclick="App.openAuthModal('register')">Kayıt Ol</button>`;
            return;
        }
        if (user.rol === "misafir") {
            $("navGuest").classList.remove("hidden");
        } else if (user.rol === "resepsiyon") {
            $("navReception").classList.remove("hidden");
        } else if (user.rol === "yonetici") {
            $("navReception").classList.remove("hidden");
            $("navAdmin").classList.remove("hidden");
        }

        area.innerHTML = `
            <div class="user-pill">
                <span>${esc(user.adSoyad || user.kullaniciAdi)}</span>
                <span class="role-tag">${esc(user.rol)}</span>
            </div>
            <button class="btn btn-outline btn-sm" onclick="App.logout()">Çıkış</button>`;
    }

    function goHome() { switchView("home"); }

    function switchView(name) {
        document.querySelectorAll(".view").forEach(v => v.classList.remove("active"));
        document.querySelectorAll(".nav-btn").forEach(b => b.classList.toggle("active", b.dataset.view === name));
        const target = $(`view-${name}`);
        if (target) target.classList.add("active");

        if (name === "guest") refreshGuest();
        if (name === "reception") refreshReception();
        if (name === "admin") refreshAdmin();
    }

    function switchTab(prefix, tabKey, btn) {
        const parent = btn.closest(".view");
        parent.querySelectorAll(".tab-btn").forEach(b => b.classList.remove("active"));
        parent.querySelectorAll(".tab-panel").forEach(p => p.classList.remove("active"));
        btn.classList.add("active");
        $(`${prefix}-tab-${tabKey}`).classList.add("active");

        if (prefix === "adm" && tabKey === "logs") loadLogs();
        if (prefix === "adm" && tabKey === "report") loadMonthlyReport();
    }

    function logout() {
        Api.clearSession();
        renderAuthBar();
        switchView("home");
        toast("Oturum kapatıldı.", "info");
    }

    // --- Giriş / Kayıt ---
    function openAuthModal(mode = "login") {
        if (mode === "login") {
            openModal("Sisteme Giriş (JWT)", `
                <form onsubmit="App.handleLogin(event)">
                    <div class="form-group">
                        <label>E-posta veya Kullanıcı Adı</label>
                        <input id="loginId" required placeholder="ahmet.yilmaz@otel.com">
                    </div>
                    <div class="form-group">
                        <label>Şifre</label>
                        <input id="loginPw" type="password" required placeholder="Password123!">
                    </div>
                    <button type="submit" class="btn btn-primary btn-block">Giriş Yap</button>
                </form>
                <div class="demo-box">
                    <p><strong>Hızlı Demo Hesapları</strong> (Şifre: <code>Password123!</code>)</p>
                    <div class="btn-group">
                        <button class="btn btn-outline btn-sm" onclick="App.fillDemo('ahmet.yilmaz@otel.com')">Yönetici</button>
                        <button class="btn btn-outline btn-sm" onclick="App.fillDemo('mehmet.demir@otel.com')">Resepsiyon</button>
                        <button class="btn btn-outline btn-sm" onclick="App.fillDemo('misafir1@otel.com')">Misafir</button>
                    </div>
                </div>
                <p class="muted" style="margin-top:12px; text-align:center;">
                    Hesabınız yok mu? <a href="#" onclick="App.openAuthModal('register');return false;">Kayıt Ol</a>
                </p>
            `);
        } else {
            openModal("Misafir Kayıt Ol", `
                <form onsubmit="App.handleRegister(event)">
                    <div class="form-row">
                        <div class="form-group"><label>Ad</label><input id="regAd" required></div>
                        <div class="form-group"><label>Soyad</label><input id="regSoyad" required></div>
                    </div>
                    <div class="form-row">
                        <div class="form-group"><label>TC / Pasaport No</label><input id="regTc" required minlength="5"></div>
                        <div class="form-group"><label>Telefon</label><input id="regTel" required placeholder="05321234567"></div>
                    </div>
                    <div class="form-row">
                        <div class="form-group"><label>E-posta</label><input id="regMail" type="email" required></div>
                        <div class="form-group"><label>Doğum Tarihi</label><input id="regDogum" type="date" required value="1999-05-15"></div>
                    </div>
                    <div class="form-row">
                        <div class="form-group"><label>Kullanıcı Adı</label><input id="regUser" required minlength="3"></div>
                        <div class="form-group"><label>Şifre</label><input id="regPw" type="password" required minlength="6"></div>
                    </div>
                    <button type="submit" class="btn btn-gold btn-block">Hesap Oluştur</button>
                </form>
            `);
        }
    }

    function fillDemo(email) {
        $("loginId").value = email;
        $("loginPw").value = "Password123!";
    }

    async function handleLogin(e) {
        e.preventDefault();
        try {
            const res = await Api.post("/api/auth/login", {
                kullaniciVeyaEposta: $("loginId").value.trim(),
                sifre: $("loginPw").value
            });
            Api.setSession(res);
            closeModal();
            renderAuthBar();
            toast(`Hoş geldiniz, ${res.kullanici.adSoyad} (${res.kullanici.rol})`, "success");
            if (res.kullanici.rol === "yonetici") switchView("admin");
            else if (res.kullanici.rol === "resepsiyon") switchView("reception");
            else switchView("guest");
        } catch (err) {
            toast(err.message, "error");
        }
    }

    async function handleRegister(e) {
        e.preventDefault();
        try {
            const res = await Api.post("/api/auth/register", {
                ad: $("regAd").value.trim(),
                soyad: $("regSoyad").value.trim(),
                tcPasaportNo: $("regTc").value.trim(),
                telefon: $("regTel").value.trim(),
                eposta: $("regMail").value.trim(),
                dogumTarihi: $("regDogum").value,
                kullaniciAdi: $("regUser").value.trim(),
                sifre: $("regPw").value
            });
            Api.setSession(res);
            closeModal();
            renderAuthBar();
            toast("Kaydınız başarıyla oluşturuldu!", "success");
            switchView("guest");
        } catch (err) {
            toast(err.message, "error");
        }
    }

    // --- 1. Boş Oda Arama (SP: sp_bos_odalari_getir) ---
    async function searchAvailableRooms(e) {
        if (e) e.preventDefault();
        const giris = $("searchGiris").value;
        const cikis = $("searchCikis").value;
        const tip = $("searchOdaTipi").value;
        if (!giris || !cikis) return;
        if (cikis <= giris) {
            toast("Çıkış tarihi giriş tarihinden sonra olmalıdır.", "error");
            return;
        }

        try {
            const qs = `girisTarihi=${encodeURIComponent(giris)}&cikisTarihi=${encodeURIComponent(cikis)}` +
                       (tip ? `&odaTipiId=${encodeURIComponent(tip)}` : "");
            const rooms = await Api.get(`/api/raporlar/bos-odalar?${qs}`);
            $("searchResultMeta").textContent = `${rooms.length} müsait oda bulundu (${giris} → ${cikis})`;

            if (!rooms.length) {
                $("availableRoomsGrid").innerHTML = `<div class="empty-state">Seçilen tarih aralığında müsait oda bulunamadı.</div>`;
                return;
            }
            $("availableRoomsGrid").innerHTML = rooms.map(r => `
                <div class="room-card">
                    <div>
                        <div class="room-card-top">
                            <span class="room-no">Oda ${esc(r.odaNo)}</span>
                            ${r.durum === "dolu"
                                ? `<span class="badge badge-bos">Seçilen Tarihte Müsait</span>`
                                : badge(r.durum)}
                        </div>
                        <div style="font-weight:600; margin-top:6px">${esc(r.tipAdi)}</div>
                        <div class="muted">${r.kat}. Kat · Maks. ${r.kapasite} kişi · ${r.geceSayisi} gece${r.durum === "dolu" ? " · (Şu an konaklamada, seçilen tarihte boş)" : ""}</div>
                    </div>
                    <div>
                        <div class="room-card-top" style="margin-bottom:10px">
                            <span class="price-tag">${money(r.tahminiToplamTutar)}</span>
                            <span class="price-sub">sezon toplamı</span>
                        </div>
                        <button class="btn btn-gold btn-block btn-sm"
                            onclick="App.openBookingConfirm(${r.odaId}, '${esc(r.odaNo)}', '${esc(r.tipAdi)}', ${r.kapasite}, '${giris}', '${cikis}', ${r.tahminiToplamTutar})">
                            Rezervasyon Yap
                        </button>
                    </div>
                </div>
            `).join("");
        } catch (err) {
            toast(err.message, "error");
        }
    }

    function openBookingConfirm(odaId, odaNo, tipAdi, kapasite, giris, cikis, toplam) {
        const user = Api.getUser();
        if (!user) {
            toast("Rezervasyon yapmak için lütfen giriş yapın veya kayıt olun.", "info");
            openAuthModal("login");
            return;
        }
        const misafirField = user.rol === "misafir" ? "" : `
            <div class="form-group">
                <label>Misafir ID</label>
                <input id="bkMisafirId" type="number" required value="1" min="1">
            </div>`;
        openModal(`Oda ${odaNo} — Rezervasyon Onayı`, `
            <form onsubmit="App.submitBooking(event, ${odaId})">
                <p class="muted" style="margin-bottom:12px"><strong>${esc(tipAdi)}</strong> · ${giris} → ${cikis} · Tahmini Toplam: <strong>${money(toplam)}</strong></p>
                ${misafirField}
                <div class="form-row">
                    <div class="form-group"><label>Giriş</label><input id="bkGiris" type="date" required value="${giris}"></div>
                    <div class="form-group"><label>Çıkış</label><input id="bkCikis" type="date" required value="${cikis}"></div>
                </div>
                <div class="form-group">
                    <label>Kişi Sayısı (Maks. ${kapasite})</label>
                    <input id="bkKisi" type="number" min="1" max="${kapasite}" value="1" required>
                </div>
                <button type="submit" class="btn btn-gold btn-block">Rezervasyonu Onayla</button>
            </form>
        `);
    }

    async function submitBooking(e, odaId) {
        e.preventDefault();
        const user = Api.getUser();
        try {
            const payload = {
                misafirId: user.rol === "misafir" ? null : Number($("bkMisafirId").value),
                odaId,
                girisTarihi: $("bkGiris").value,
                cikisTarihi: $("bkCikis").value,
                kisiSayisi: Number($("bkKisi").value)
            };
            await Api.post("/api/rezervasyonlar", payload);
            closeModal();
            toast("Rezervasyon oluşturuldu! (IslemLog trigger'ı kaydedildi)", "success");
            await searchAvailableRooms();
            if (user.rol === "misafir") switchView("guest");
        } catch (err) {
            toast(err.message, "error");
        }
    }

    // --- 2. Misafir Paneli ---
    async function refreshGuest() {
        try {
            const [rez, stays] = await Promise.all([
                Api.get("/api/rezervasyonlar/benim"),
                Api.get("/api/konaklamalar/gecmisim")
            ]);
            $("guestRezTable").innerHTML = rez.length ? rez.map(r => `
                <tr>
                    <td>#${r.rezervasyonId}</td>
                    <td><strong>${esc(r.odaNo)}</strong></td>
                    <td>${esc(r.tipAdi)}</td>
                    <td>${r.girisTarihi}</td>
                    <td>${r.cikisTarihi}</td>
                    <td>${r.kisiSayisi}</td>
                    <td>${badge(r.durum)}</td>
                    <td>
                        ${(r.durum === "beklemede" || r.durum === "onayli")
                            ? `<button class="btn btn-danger btn-sm" onclick="App.cancelReservation(${r.rezervasyonId})">İptal Et</button>`
                            : "—"}
                    </td>
                </tr>
            `).join("") : `<tr><td colspan="8" class="muted" style="text-align:center">Henüz rezervasyonunuz yok.</td></tr>`;

            $("guestStaysTable").innerHTML = stays.length ? stays.map(k => `
                <tr>
                    <td>#${k.konaklamaId}</td>
                    <td><strong>${esc(k.odaNo)}</strong> (${esc(k.tipAdi)})</td>
                    <td>${k.girisTarihi}</td>
                    <td>${k.cikisTarihi}</td>
                    <td>${fmtDateTime(k.gercekGirisZamani)}</td>
                    <td>${fmtDateTime(k.gercekCikisZamani)}</td>
                    <td><button class="btn btn-outline btn-sm" onclick="App.showInvoiceModal(${k.konaklamaId})">Fatura (SP)</button></td>
                </tr>
            `).join("") : `<tr><td colspan="7" class="muted" style="text-align:center">Henüz konaklama kaydınız yok.</td></tr>`;
        } catch (err) {
            toast(err.message, "error");
        }
    }

    async function cancelReservation(id) {
        if (!confirm(`#${id} numaralı rezervasyonu iptal etmek istediğinize emin misiniz?`)) return;
        try {
            await Api.patch(`/api/rezervasyonlar/${id}/iptal`);
            toast("Rezervasyon iptal edildi.", "success");
            refreshGuest();
            refreshReceptionIfVisible();
        } catch (err) {
            toast(err.message, "error");
        }
    }

    function refreshReceptionIfVisible() {
        if ($("view-reception").classList.contains("active")) refreshReception();
    }

    // --- 3. Resepsiyon Paneli ---
    async function refreshReception() {
        try {
            const [today, active, rooms, allRez, payments] = await Promise.all([
                Api.get("/api/raporlar/bugun-giris-cikis"),
                Api.get("/api/raporlar/aktif-konaklamalar"),
                Api.get("/api/raporlar/oda-durum-temizlik"),
                Api.get("/api/rezervasyonlar"),
                Api.get("/api/odemeler")
            ]);

            const girisler = today.filter(x => x.islemTuru === "GIRIS").length;
            const cikislar = today.filter(x => x.islemTuru === "CIKIS").length;
            const temizlikte = rooms.filter(r => r.odaDurumu === "temizlikte").length;
            $("receptionKpis").innerHTML = `
                <div class="kpi-card"><div class="kpi-label">Bugün Giriş</div><div class="kpi-val">${girisler}</div></div>
                <div class="kpi-card"><div class="kpi-label">Bugün Çıkış</div><div class="kpi-val">${cikislar}</div></div>
                <div class="kpi-card"><div class="kpi-label">Aktif Konaklama</div><div class="kpi-val">${active.length}</div></div>
                <div class="kpi-card"><div class="kpi-label">Temizlik Bekleyen</div><div class="kpi-val">${temizlikte}</div></div>
            `;

            $("recTodayTable").innerHTML = today.length ? today.map(t => `
                <tr>
                    <td>${badge(t.islemTuru)}</td>
                    <td><strong>${esc(t.odaNo)}</strong> (${esc(t.odaTipi)})</td>
                    <td>${esc(t.misafirAdSoyad)}</td>
                    <td>${esc(t.telefon)}</td>
                    <td>${t.girisTarihi} → ${t.cikisTarihi}</td>
                    <td>${badge(t.odaDurumu)}</td>
                    <td>${badge(t.rezervasyonDurumu)}</td>
                    <td>
                        ${t.islemTuru === "GIRIS" && !t.konaklamaId
                            ? `<button class="btn btn-success btn-sm" onclick="App.doCheckIn(${t.rezervasyonId})">Check-in Yap</button>`
                            : (t.islemTuru === "CIKIS" && t.konaklamaId && !t.gercekCikisZamani
                                ? `<button class="btn btn-gold btn-sm" onclick="App.openCheckoutModal(${t.konaklamaId}, '${esc(t.odaNo)}')">Check-out Yap</button>`
                                : "—")}
                    </td>
                </tr>
            `).join("") : `<tr><td colspan="8" class="muted" style="text-align:center">Bugün planlanmış giriş/çıkış yok.</td></tr>`;

            $("recActiveTable").innerHTML = active.length ? active.map(k => `
                <tr>
                    <td>#${k.konaklamaId}</td>
                    <td><strong>${esc(k.odaNo)}</strong></td>
                    <td>${esc(k.misafirAdSoyad)}</td>
                    <td>${fmtDateTime(k.gercekGirisZamani)}</td>
                    <td>${k.cikisTarihi}</td>
                    <td>${money(k.ekHizmetToplami)}</td>
                    <td>${money(k.odenenToplam)}</td>
                    <td class="btn-group">
                        <button class="btn btn-outline btn-sm" onclick="App.showInvoiceModal(${k.konaklamaId})">Fatura</button>
                        <button class="btn btn-outline btn-sm" onclick="App.openAddServiceModal(${k.konaklamaId}, '${esc(k.odaNo)}')">+ Hizmet</button>
                        <button class="btn btn-outline btn-sm" onclick="App.openPaymentModal(${k.konaklamaId}, '${esc(k.odaNo)}')">+ Ödeme</button>
                        <button class="btn btn-gold btn-sm" onclick="App.openCheckoutModal(${k.konaklamaId}, '${esc(k.odaNo)}')">Check-out</button>
                    </td>
                </tr>
            `).join("") : `<tr><td colspan="8" class="muted" style="text-align:center">Aktif konaklama yok.</td></tr>`;

            $("recRoomsTable").innerHTML = rooms.map(r => `
                <tr>
                    <td><strong>${esc(r.odaNo)}</strong></td>
                    <td>${r.kat}</td>
                    <td>${esc(r.odaTipi)}</td>
                    <td>${badge(r.odaDurumu)}</td>
                    <td>${fmtDateTime(r.sonTemizlikTarihi)}</td>
                    <td>${esc(r.temizleyenPersonel || "—")}</td>
                    <td>
                        ${r.odaDurumu === "temizlikte"
                            ? `<button class="btn btn-success btn-sm" onclick="App.completeCleaning(${r.odaId})">Temizlendi</button>`
                            : `<select onchange="App.changeRoomStatus(${r.odaId}, this.value)">
                                <option value="">Durum Değiştir</option>
                                <option value="bos">bos</option>
                                <option value="temizlikte">temizlikte</option>
                                <option value="bakimda">bakimda</option>
                               </select>`}
                    </td>
                </tr>
            `).join("");

            $("recAllRezTable").innerHTML = allRez.slice(0, 60).map(r => `
                <tr>
                    <td>#${r.rezervasyonId}</td>
                    <td><strong>${esc(r.odaNo)}</strong></td>
                    <td>${esc(r.misafirAdSoyad)}</td>
                    <td>${r.girisTarihi}</td>
                    <td>${r.cikisTarihi}</td>
                    <td>${r.kisiSayisi}</td>
                    <td>${badge(r.durum)}</td>
                    <td class="btn-group">
                        ${(r.durum === "beklemede" || r.durum === "onayli")
                            ? `<button class="btn btn-success btn-sm" onclick="App.doCheckIn(${r.rezervasyonId})">Check-in</button>
                               <button class="btn btn-danger btn-sm" onclick="App.cancelReservation(${r.rezervasyonId})">İptal</button>`
                            : "—"}
                    </td>
                </tr>
            `).join("");

            $("recPaymentsTable").innerHTML = payments.slice(0, 50).map(p => `
                <tr>
                    <td>#${p.odemeId}</td>
                    <td>#${p.konaklamaId}</td>
                    <td>${esc(p.misafirAdSoyad)}</td>
                    <td><strong>${money(p.tutar)}</strong></td>
                    <td>${badge(p.odemeTuru)}</td>
                    <td>${fmtDateTime(p.odemeTarihi)}</td>
                </tr>
            `).join("");
        } catch (err) {
            toast(err.message, "error");
        }
    }

    async function doCheckIn(rezervasyonId) {
        try {
            await Api.post("/api/konaklamalar", { rezervasyonId });
            toast("Check-in tamamlandı! (MySQL trigger odayı 'dolu' yaptı)", "success");
            refreshReception();
        } catch (err) {
            toast(err.message, "error");
        }
    }

    async function showInvoiceModal(konaklamaId) {
        try {
            const inv = await Api.get(`/api/raporlar/konaklama-tutar/${konaklamaId}`);
            openModal(`Konaklama #${konaklamaId} — Fatura Özeti (SP)`, `
                <div class="invoice-row"><span>Tarihler</span><strong>${inv.girisTarihi} → ${inv.cikisTarihi} (${inv.geceSayisi} gece)</strong></div>
                <div class="invoice-row"><span>Konaklama Ücreti (Sezon Fiyatı)</span><span>${money(inv.konaklamaUcreti)}</span></div>
                <div class="invoice-row"><span>Ek Hizmetler</span><span>${money(inv.ekHizmetUcreti)}</span></div>
                <div class="invoice-row total"><span>Genel Toplam</span><span>${money(inv.toplamTutar)}</span></div>
                <div class="invoice-row"><span>Ödenen</span><span style="color:var(--success)">${money(inv.odenenTutar)}</span></div>
                <div class="invoice-row"><span>Kalan Bakiye</span><strong style="color:var(--danger)">${money(inv.kalanTutar)}</strong></div>
            `);
        } catch (err) {
            toast(err.message, "error");
        }
    }

    async function openAddServiceModal(konaklamaId, odaNo) {
        if (!ekHizmetler.length) ekHizmetler = await Api.get("/api/ek-hizmetler");
        openModal(`Oda ${odaNo} — Ek Hizmet Ekle`, `
            <form onsubmit="App.submitAddService(event, ${konaklamaId})">
                <div class="form-group">
                    <label>Ek Hizmet</label>
                    <select id="svcId" required>
                        ${ekHizmetler.map(h => `<option value="${h.ekHizmetId}">${esc(h.hizmetAdi)} (${money(h.birimFiyat)})</option>`).join("")}
                    </select>
                </div>
                <div class="form-group"><label>Adet</label><input id="svcAdet" type="number" min="1" value="1" required></div>
                <button type="submit" class="btn btn-primary btn-block">Hizmeti Ekle</button>
            </form>
        `);
    }

    async function submitAddService(e, konaklamaId) {
        e.preventDefault();
        try {
            await Api.post("/api/konaklama-hizmetleri", {
                konaklamaId,
                ekHizmetId: Number($("svcId").value),
                adet: Number($("svcAdet").value)
            });
            closeModal();
            toast("Ek hizmet konaklamaya eklendi.", "success");
            refreshReception();
        } catch (err) {
            toast(err.message, "error");
        }
    }

    function openPaymentModal(konaklamaId, odaNo) {
        openModal(`Oda ${odaNo} — Ara Ödeme Al`, `
            <form onsubmit="App.submitPayment(event, ${konaklamaId})">
                <div class="form-group"><label>Tutar (₺)</label><input id="payTutar" type="number" step="0.01" min="0.01" required></div>
                <div class="form-group">
                    <label>Ödeme Türü</label>
                    <select id="payTur"><option value="kart">kart</option><option value="nakit">nakit</option></select>
                </div>
                <button type="submit" class="btn btn-success btn-block">Ödemeyi Kaydet</button>
            </form>
        `);
    }

    async function submitPayment(e, konaklamaId) {
        e.preventDefault();
        try {
            await Api.post("/api/odemeler", {
                konaklamaId,
                tutar: Number($("payTutar").value),
                odemeTuru: $("payTur").value
            });
            closeModal();
            toast("Ödeme kaydedildi! (IslemLog trigger'ı güncellendi)", "success");
            refreshReception();
        } catch (err) {
            toast(err.message, "error");
        }
    }

    async function openCheckoutModal(konaklamaId, odaNo) {
        try {
            const inv = await Api.get(`/api/raporlar/konaklama-tutar/${konaklamaId}`);
            openModal(`Oda ${odaNo} — Atomik Check-out (Transaction)`, `
                <div class="invoice-row"><span>Konaklama (Sezon)</span><span>${money(inv.konaklamaUcreti)}</span></div>
                <div class="invoice-row"><span>Ek Hizmetler</span><span>${money(inv.ekHizmetUcreti)}</span></div>
                <div class="invoice-row"><span>Ödenen</span><span>${money(inv.odenenTutar)}</span></div>
                <div class="invoice-row total"><span>Kalan Bakiye</span><span>${money(inv.kalanTutar)}</span></div>
                <form onsubmit="App.submitCheckout(event, ${konaklamaId})" style="margin-top:14px">
                    <div class="form-group">
                        <label>Tahsil Edilecek Tutar (₺) <small class="muted">(eksik girerseniz ROLLBACK tetiklenir!)</small></label>
                        <input id="coTutar" type="number" step="0.01" value="${inv.kalanTutar}" required>
                    </div>
                    <div class="form-group">
                        <label>Ödeme Türü</label>
                        <select id="coTur"><option value="kart">kart</option><option value="nakit">nakit</option></select>
                    </div>
                    <button type="submit" class="btn btn-gold btn-block">Check-out Tamamla (sp_checkout_yap)</button>
                </form>
            `);
        } catch (err) {
            toast(err.message, "error");
        }
    }

    async function submitCheckout(e, konaklamaId) {
        e.preventDefault();
        try {
            const res = await Api.post("/api/raporlar/check-out", {
                konaklamaId,
                odemeTutari: Number($("coTutar").value),
                odemeTuru: $("coTur").value
            });
            closeModal();
            toast(`Check-out tamamlandı! Toplam: ${money(res.toplamTutar)} (Oda 'temizlikte' yapıldı)`, "success");
            refreshReception();
        } catch (err) {
            toast(err.message, "error");
        }
    }

    async function completeCleaning(odaId) {
        try {
            const user = Api.getUser();
            const list = await Api.get("/api/personel");
            const cleaner = list.find(p => p.gorev === "kat_gorevlisi") || list[0];
            await Api.post("/api/temizlik-kayitlari", {
                odaId,
                personelId: cleaner ? cleaner.personelId : (user.personelId || 1),
                durum: "tamamlandi",
                notlar: "Oda temizlendi ve satışa hazır hale getirildi."
            });
            toast("Temizlik tamamlandı, oda 'bos' durumuna alındı.", "success");
            refreshReception();
        } catch (err) {
            toast(err.message, "error");
        }
    }

    async function changeRoomStatus(odaId, durum) {
        if (!durum) return;
        try {
            await Api.patch(`/api/odalar/${odaId}/durum?durum=${encodeURIComponent(durum)}`);
            toast(`Oda durumu '${durum}' olarak güncellendi.`, "success");
            refreshReception();
        } catch (err) {
            toast(err.message, "error");
        }
    }

    async function openRezModal() {
        const [rooms, guests] = await Promise.all([Api.get("/api/odalar"), Api.get("/api/misafirler")]);
        openModal("Yeni Rezervasyon (Trigger Testine Hazır)", `
            <form onsubmit="App.submitAdminRez(event)">
                <div class="form-group">
                    <label>Misafir</label>
                    <select id="nrMisafir" required>${guests.map(g => `<option value="${g.misafirId}">${esc(g.ad)} ${esc(g.soyad)} (${esc(g.eposta)})</option>`).join("")}</select>
                </div>
                <div class="form-group">
                    <label>Oda</label>
                    <select id="nrOda" required>${rooms.map(r => `<option value="${r.odaId}">Oda ${esc(r.odaNo)} — ${esc(r.tipAdi)} (max ${r.kapasite}) [${esc(r.durum)}]</option>`).join("")}</select>
                </div>
                <div class="form-row">
                    <div class="form-group"><label>Giriş Tarihi</label><input id="nrGiris" type="date" required value="${todayStr(2)}"></div>
                    <div class="form-group"><label>Çıkış Tarihi</label><input id="nrCikis" type="date" required value="${todayStr(5)}"></div>
                </div>
                <div class="form-group"><label>Kişi Sayısı</label><input id="nrKisi" type="number" min="1" value="1" required></div>
                <button type="submit" class="btn btn-gold btn-block">Rezervasyon Oluştur</button>
            </form>
        `);
    }

    async function submitAdminRez(e) {
        e.preventDefault();
        try {
            await Api.post("/api/rezervasyonlar", {
                misafirId: Number($("nrMisafir").value),
                odaId: Number($("nrOda").value),
                girisTarihi: $("nrGiris").value,
                cikisTarihi: $("nrCikis").value,
                kisiSayisi: Number($("nrKisi").value),
                durum: "onayli"
            });
            closeModal();
            toast("Rezervasyon başarıyla eklendi!", "success");
            refreshReception();
        } catch (err) {
            toast(err.message, "error");
        }
    }

    // --- 4. Yönetici Paneli ---
    async function refreshAdmin() {
        try {
            const [rList, tList, sList, hList, pList] = await Promise.all([
                Api.get("/api/odalar"),
                Api.get("/api/oda-tipleri"),
                Api.get("/api/sezon-fiyatlari"),
                Api.get("/api/ek-hizmetler"),
                Api.get("/api/personel")
            ]);
            odalar = rList; odaTipleri = tList; sezonlar = sList; ekHizmetler = hList; personeller = pList;

            $("admOdalarTable").innerHTML = odalar.map(o => `
                <tr>
                    <td>${o.odaId}</td><td><strong>${esc(o.odaNo)}</strong></td><td>${o.kat}</td>
                    <td>${esc(o.tipAdi)}</td><td>${o.kapasite}</td><td>${badge(o.durum)}</td>
                    <td class="btn-group">
                        <button class="btn btn-outline btn-sm" onclick="App.openOdaForm(${o.odaId})">Düzenle</button>
                        <button class="btn btn-danger btn-sm" onclick="App.deleteItem('/api/odalar/${o.odaId}', 'Oda')">Sil</button>
                    </td>
                </tr>`).join("");

            $("admOdaTipleriTable").innerHTML = odaTipleri.map(t => `
                <tr>
                    <td>${t.odaTipiId}</td><td><strong>${esc(t.tipAdi)}</strong></td><td>${t.kapasite}</td>
                    <td>${money(t.temelFiyat)}</td><td class="wrap">${esc(t.aciklama || "")}</td>
                    <td class="btn-group">
                        <button class="btn btn-outline btn-sm" onclick="App.openOdaTipiForm(${t.odaTipiId})">Düzenle</button>
                        <button class="btn btn-danger btn-sm" onclick="App.deleteItem('/api/oda-tipleri/${t.odaTipiId}', 'Oda Tipi')">Sil</button>
                    </td>
                </tr>`).join("");

            $("admSezonTable").innerHTML = sezonlar.slice(0, 80).map(s => `
                <tr>
                    <td>${s.sezonFiyatiId}</td><td>${esc(s.tipAdi)}</td><td>${esc(s.sezonAdi || "—")}</td>
                    <td>${s.baslangicTarihi}</td><td>${s.bitisTarihi}</td><td><strong>${money(s.gecelikFiyat)}</strong></td>
                    <td class="btn-group">
                        <button class="btn btn-outline btn-sm" onclick="App.openSezonForm(${s.sezonFiyatiId})">Düzenle</button>
                        <button class="btn btn-danger btn-sm" onclick="App.deleteItem('/api/sezon-fiyatlari/${s.sezonFiyatiId}', 'Sezon Fiyatı')">Sil</button>
                    </td>
                </tr>`).join("");

            $("admHizmetlerTable").innerHTML = ekHizmetler.map(h => `
                <tr>
                    <td>${h.ekHizmetId}</td><td><strong>${esc(h.hizmetAdi)}</strong></td><td>${money(h.birimFiyat)}</td>
                    <td class="btn-group">
                        <button class="btn btn-outline btn-sm" onclick="App.openHizmetForm(${h.ekHizmetId})">Düzenle</button>
                        <button class="btn btn-danger btn-sm" onclick="App.deleteItem('/api/ek-hizmetler/${h.ekHizmetId}', 'Ek Hizmet')">Sil</button>
                    </td>
                </tr>`).join("");

            $("admPersonelTable").innerHTML = personeller.map(p => `
                <tr>
                    <td>${p.personelId}</td><td><strong>${esc(p.ad)} ${esc(p.soyad)}</strong></td>
                    <td>${badge(p.gorev)}</td><td>${p.iseGirisTarihi}</td><td>${p.aktifMi ? "Evet" : "Hayır"}</td>
                    <td class="btn-group">
                        <button class="btn btn-outline btn-sm" onclick="App.openPersonelForm(${p.personelId})">Düzenle</button>
                        <button class="btn btn-danger btn-sm" onclick="App.deleteItem('/api/personel/${p.personelId}', 'Personel')">Sil</button>
                    </td>
                </tr>`).join("");

            await loadMonthlyReport();
        } catch (err) {
            toast(err.message, "error");
        }
    }

    async function loadMonthlyReport() {
        const yil = Number($("repYil").value);
        const ay = Number($("repAy").value);
        try {
            const r = await Api.get(`/api/raporlar/aylik-rapor?yil=${yil}&ay=${ay}`);
            $("adminReportKpis").innerHTML = `
                <div class="kpi-card"><div class="kpi-label">Doluluk Oranı</div><div class="kpi-val">%${Number(r.dolulukOraniYuzde).toFixed(2)}</div></div>
                <div class="kpi-card"><div class="kpi-label">Dolu / Maks Oda-Gece</div><div class="kpi-val">${r.doluOdaGece} / ${r.maksimumOdaGece}</div></div>
                <div class="kpi-card"><div class="kpi-label">Toplam Tahsilat</div><div class="kpi-val">${money(r.toplamTahsilatGeliri)}</div></div>
                <div class="kpi-card"><div class="kpi-label">Ek Hizmet Geliri</div><div class="kpi-val">${money(r.ekHizmetGeliri)}</div></div>
                <div class="kpi-card"><div class="kpi-label">Rezervasyon / İptal</div><div class="kpi-val">${r.rezervasyonSayisi} / ${r.iptalSayisi}</div></div>
            `;

            // Son 6 ay grafiği
            const months = [];
            for (let i = 5; i >= 0; i--) {
                const dt = new Date(yil, ay - 1 - i, 1);
                months.push({ y: dt.getFullYear(), m: dt.getMonth() + 1, label: `${dt.getMonth() + 1}/${dt.getFullYear()}` });
            }
            const trend = await Promise.all(months.map(x => Api.get(`/api/raporlar/aylik-rapor?yil=${x.y}&ay=${x.m}`)));
            renderCharts(months.map(x => x.label), trend.map(x => Number(x.dolulukOraniYuzde)), r);
        } catch (err) {
            toast(err.message, "error");
        }
    }

    function renderCharts(labels, values, selectedReport) {
        if (typeof Chart === "undefined") return;
        if (occupancyChart) occupancyChart.destroy();
        if (revenueChart) revenueChart.destroy();

        occupancyChart = new Chart($("occupancyChart"), {
            type: "bar",
            data: {
                labels,
                datasets: [{
                    label: "Doluluk Oranı (%)",
                    data: values,
                    backgroundColor: "rgba(15, 37, 55, 0.85)",
                    borderRadius: 6
                }]
            },
            options: { responsive: true, maintainAspectRatio: false, scales: { y: { beginAtZero: true, max: 100 } } }
        });

        revenueChart = new Chart($("revenueChart"), {
            type: "doughnut",
            data: {
                labels: ["Nakit Tahsilat", "Kart Tahsilat", "Ek Hizmet Satışı"],
                datasets: [{
                    data: [
                        Number(selectedReport.nakitOdemeGeliri),
                        Number(selectedReport.kartOdemeGeliri),
                        Number(selectedReport.ekHizmetGeliri)
                    ],
                    backgroundColor: ["#0f766e", "#1d4ed8", "#c89b3c"]
                }]
            },
            options: { responsive: true, maintainAspectRatio: false }
        });
    }

    async function loadLogs() {
        const tbl = $("logTabloFilter").value;
        try {
            const logs = await Api.get(`/api/islem-loglari?limit=80${tbl ? `&tabloAdi=${encodeURIComponent(tbl)}` : ""}`);
            $("admLogsTable").innerHTML = logs.length ? logs.map(l => `
                <tr>
                    <td>#${l.logId}</td><td>${esc(l.tabloAdi)}</td><td>${badge(l.islemTipi)}</td>
                    <td>${l.kayitId}</td><td>${fmtDateTime(l.islemZamani)}</td><td class="wrap">${esc(l.detay)}</td>
                </tr>`).join("") : `<tr><td colspan="6" class="muted" style="text-align:center">Log kaydı yok.</td></tr>`;
        } catch (err) {
            toast(err.message, "error");
        }
    }

    // --- Admin CRUD Formları ---
    function openOdaForm(id) {
        const o = id ? odalar.find(x => x.odaId === id) : null;
        openModal(o ? `Oda Düzenle (#${o.odaNo})` : "Yeni Oda Ekle", `
            <form onsubmit="App.saveOda(event, ${id || "null"})">
                <div class="form-row">
                    <div class="form-group"><label>Oda No</label><input id="fOdaNo" required value="${esc(o?.odaNo || "")}"></div>
                    <div class="form-group"><label>Kat</label><input id="fOdaKat" type="number" min="0" required value="${o?.kat ?? 1}"></div>
                </div>
                <div class="form-group"><label>Oda Tipi</label>
                    <select id="fOdaTip">${odaTipleri.map(t => `<option value="${t.odaTipiId}" ${o?.odaTipiId === t.odaTipiId ? "selected" : ""}>${esc(t.tipAdi)}</option>`).join("")}</select>
                </div>
                <div class="form-group"><label>Durum</label>
                    <select id="fOdaDurum">
                        ${["bos","dolu","temizlikte","bakimda"].map(d => `<option value="${d}" ${(o?.durum || "bos") === d ? "selected" : ""}>${d}</option>`).join("")}
                    </select>
                </div>
                <button type="submit" class="btn btn-primary btn-block">Kaydet</button>
            </form>`);
    }
    async function saveOda(e, id) {
        e.preventDefault();
        const body = { odaNo: $("fOdaNo").value.trim(), kat: Number($("fOdaKat").value), odaTipiId: Number($("fOdaTip").value), durum: $("fOdaDurum").value };
        try { id ? await Api.put(`/api/odalar/${id}`, body) : await Api.post("/api/odalar", body); closeModal(); toast("Oda kaydedildi.", "success"); refreshAdmin(); }
        catch (err) { toast(err.message, "error"); }
    }

    function openOdaTipiForm(id) {
        const t = id ? odaTipleri.find(x => x.odaTipiId === id) : null;
        openModal(t ? "Oda Tipi Düzenle" : "Yeni Oda Tipi", `
            <form onsubmit="App.saveOdaTipi(event, ${id || "null"})">
                <div class="form-group"><label>Tip Adı</label><input id="fTipAd" required value="${esc(t?.tipAdi || "")}"></div>
                <div class="form-row">
                    <div class="form-group"><label>Kapasite</label><input id="fTipKap" type="number" min="1" required value="${t?.kapasite ?? 2}"></div>
                    <div class="form-group"><label>Temel Fiyat (₺)</label><input id="fTipFiyat" type="number" step="0.01" min="1" required value="${t?.temelFiyat ?? 2000}"></div>
                </div>
                <div class="form-group"><label>Açıklama</label><textarea id="fTipAcik" rows="2">${esc(t?.aciklama || "")}</textarea></div>
                <button type="submit" class="btn btn-primary btn-block">Kaydet</button>
            </form>`);
    }
    async function saveOdaTipi(e, id) {
        e.preventDefault();
        const body = { tipAdi: $("fTipAd").value.trim(), kapasite: Number($("fTipKap").value), temelFiyat: Number($("fTipFiyat").value), aciklama: $("fTipAcik").value.trim() };
        try { id ? await Api.put(`/api/oda-tipleri/${id}`, body) : await Api.post("/api/oda-tipleri", body); closeModal(); toast("Oda tipi kaydedildi.", "success"); await loadPublicCatalog(); refreshAdmin(); }
        catch (err) { toast(err.message, "error"); }
    }

    function openSezonForm(id) {
        const s = id ? sezonlar.find(x => x.sezonFiyatiId === id) : null;
        openModal(s ? "Sezon Fiyatı Düzenle" : "Yeni Sezon Fiyatı", `
            <form onsubmit="App.saveSezon(event, ${id || "null"})">
                <div class="form-group"><label>Oda Tipi</label>
                    <select id="fSzTip">${odaTipleri.map(t => `<option value="${t.odaTipiId}" ${s?.odaTipiId === t.odaTipiId ? "selected" : ""}>${esc(t.tipAdi)}</option>`).join("")}</select>
                </div>
                <div class="form-group"><label>Sezon Adı</label><input id="fSzAd" value="${esc(s?.sezonAdi || "")}" placeholder="Yılbaşı Özel"></div>
                <div class="form-row">
                    <div class="form-group"><label>Başlangıç</label><input id="fSzBas" type="date" required value="${s?.baslangicTarihi || todayStr(0)}"></div>
                    <div class="form-group"><label>Bitiş</label><input id="fSzBit" type="date" required value="${s?.bitisTarihi || todayStr(30)}"></div>
                </div>
                <div class="form-group"><label>Gecelik Fiyat (₺)</label><input id="fSzFiyat" type="number" step="0.01" min="1" required value="${s?.gecelikFiyat ?? 3000}"></div>
                <button type="submit" class="btn btn-primary btn-block">Kaydet</button>
            </form>`);
    }
    async function saveSezon(e, id) {
        e.preventDefault();
        const body = { odaTipiId: Number($("fSzTip").value), sezonAdi: $("fSzAd").value.trim(), baslangicTarihi: $("fSzBas").value, bitisTarihi: $("fSzBit").value, gecelikFiyat: Number($("fSzFiyat").value) };
        try { id ? await Api.put(`/api/sezon-fiyatlari/${id}`, body) : await Api.post("/api/sezon-fiyatlari", body); closeModal(); toast("Sezon fiyatı kaydedildi.", "success"); refreshAdmin(); }
        catch (err) { toast(err.message, "error"); }
    }

    function openHizmetForm(id) {
        const h = id ? ekHizmetler.find(x => x.ekHizmetId === id) : null;
        openModal(h ? "Ek Hizmet Düzenle" : "Yeni Ek Hizmet", `
            <form onsubmit="App.saveHizmet(event, ${id || "null"})">
                <div class="form-group"><label>Hizmet Adı</label><input id="fHzAd" required value="${esc(h?.hizmetAdi || "")}"></div>
                <div class="form-group"><label>Birim Fiyat (₺)</label><input id="fHzFiyat" type="number" step="0.01" min="0" required value="${h?.birimFiyat ?? 500}"></div>
                <button type="submit" class="btn btn-primary btn-block">Kaydet</button>
            </form>`);
    }
    async function saveHizmet(e, id) {
        e.preventDefault();
        const body = { hizmetAdi: $("fHzAd").value.trim(), birimFiyat: Number($("fHzFiyat").value) };
        try { id ? await Api.put(`/api/ek-hizmetler/${id}`, body) : await Api.post("/api/ek-hizmetler", body); closeModal(); toast("Ek hizmet kaydedildi.", "success"); await loadPublicCatalog(); refreshAdmin(); }
        catch (err) { toast(err.message, "error"); }
    }

    function openPersonelForm(id) {
        const p = id ? personeller.find(x => x.personelId === id) : null;
        openModal(p ? "Personel Düzenle" : "Yeni Personel", `
            <form onsubmit="App.savePersonel(event, ${id || "null"})">
                <div class="form-row">
                    <div class="form-group"><label>Ad</label><input id="fPAd" required value="${esc(p?.ad || "")}"></div>
                    <div class="form-group"><label>Soyad</label><input id="fPSoyad" required value="${esc(p?.soyad || "")}"></div>
                </div>
                <div class="form-row">
                    <div class="form-group"><label>Görev</label>
                        <select id="fPGorev">
                            ${["resepsiyon","kat_gorevlisi","yonetici"].map(g => `<option value="${g}" ${(p?.gorev || "resepsiyon") === g ? "selected" : ""}>${g}</option>`).join("")}
                        </select>
                    </div>
                    <div class="form-group"><label>İşe Giriş</label><input id="fPTarih" type="date" required value="${p?.iseGirisTarihi || todayStr(0)}"></div>
                </div>
                <div class="form-group"><label>Aktif mi?</label>
                    <select id="fPAktif"><option value="true" ${p?.aktifMi !== false ? "selected" : ""}>Evet</option><option value="false" ${p?.aktifMi === false ? "selected" : ""}>Hayır</option></select>
                </div>
                <button type="submit" class="btn btn-primary btn-block">Kaydet</button>
            </form>`);
    }
    async function savePersonel(e, id) {
        e.preventDefault();
        const body = { ad: $("fPAd").value.trim(), soyad: $("fPSoyad").value.trim(), gorev: $("fPGorev").value, iseGirisTarihi: $("fPTarih").value, aktifMi: $("fPAktif").value === "true" };
        try { id ? await Api.put(`/api/personel/${id}`, body) : await Api.post("/api/personel", body); closeModal(); toast("Personel kaydedildi.", "success"); refreshAdmin(); }
        catch (err) { toast(err.message, "error"); }
    }

    async function deleteItem(url, label) {
        if (!confirm(`Bu ${label} kaydını silmek istediğinize emin misiniz?`)) return;
        try {
            await Api.del(url);
            toast(`${label} silindi.`, "success");
            refreshAdmin();
        } catch (err) {
            toast(err.message, "error");
        }
    }

    document.addEventListener("DOMContentLoaded", init);

    return {
        goHome, switchView, switchTab, logout,
        openAuthModal, fillDemo, handleLogin, handleRegister,
        closeModal, closeModalOnBackdrop,
        searchAvailableRooms, openBookingConfirm, submitBooking,
        cancelReservation, refreshReception, doCheckIn, showInvoiceModal,
        openAddServiceModal, submitAddService, openPaymentModal, submitPayment,
        openCheckoutModal, submitCheckout, completeCleaning, changeRoomStatus,
        openRezModal, submitAdminRez,
        loadMonthlyReport, loadLogs,
        openOdaForm, saveOda, openOdaTipiForm, saveOdaTipi,
        openSezonForm, saveSezon, openHizmetForm, saveHizmet,
        openPersonelForm, savePersonel, deleteItem
    };
})();
