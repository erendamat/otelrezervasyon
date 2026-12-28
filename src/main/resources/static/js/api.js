// ============================================================================
// Grand Horizon Otel — REST API İstemcisi (JWT Destekli)
// ============================================================================
const Api = (() => {
    const TOKEN_KEY = "gh_jwt_token";
    const USER_KEY = "gh_user_profile";

    function getToken() { return localStorage.getItem(TOKEN_KEY); }
    function getUser() {
        try { return JSON.parse(localStorage.getItem(USER_KEY) || "null"); }
        catch { return null; }
    }
    function setSession(authResponse) {
        localStorage.setItem(TOKEN_KEY, authResponse.token);
        localStorage.setItem(USER_KEY, JSON.stringify(authResponse.kullanici));
    }
    function clearSession() {
        localStorage.removeItem(TOKEN_KEY);
        localStorage.removeItem(USER_KEY);
    }

    async function request(path, options = {}) {
        const headers = Object.assign({ "Content-Type": "application/json" }, options.headers || {});
        const token = getToken();
        if (token) {
            headers["Authorization"] = "Bearer " + token;
        }

        const resp = await fetch(path, Object.assign({}, options, { headers }));
        if (resp.status === 204) return null;

        let data = null;
        const text = await resp.text();
        if (text) {
            try { data = JSON.parse(text); } catch { data = { message: text }; }
        }

        if (!resp.ok) {
            let message = (data && data.message) ? data.message : `HTTP ${resp.status} hatası oluştu.`;
            if (data && data.validationErrors) {
                const details = Object.entries(data.validationErrors)
                    .map(([k, v]) => `${k}: ${v}`)
                    .join(" | ");
                if (details) message += " — " + details;
            }
            const err = new Error(message);
            err.status = resp.status;
            err.payload = data;
            throw err;
        }
        return data;
    }

    return {
        getToken, getUser, setSession, clearSession,
        get: (p) => request(p, { method: "GET" }),
        post: (p, body) => request(p, { method: "POST", body: JSON.stringify(body) }),
        put: (p, body) => request(p, { method: "PUT", body: JSON.stringify(body) }),
        patch: (p, body) => request(p, { method: "PATCH", body: body ? JSON.stringify(body) : undefined }),
        del: (p) => request(p, { method: "DELETE" })
    };
})();
