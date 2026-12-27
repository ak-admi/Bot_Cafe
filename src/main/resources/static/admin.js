(() => {
    const STORAGE_KEY = "brew_tally_admin_token";

    const loginView = document.getElementById("login-view");
    const queueView = document.getElementById("queue-view");
    const loginForm = document.getElementById("login-form");
    const tokenInput = document.getElementById("admin-token-input");
    const loginError = document.getElementById("login-error");
    const loginSubmit = document.getElementById("login-submit");
    const refreshBtn = document.getElementById("refresh-btn");
    const logoutBtn = document.getElementById("logout-btn");

    const pendingNotesList = document.getElementById("pending-notes-list");
    const pendingGuestbookList = document.getElementById("pending-guestbook-list");
    const pendingNotesCount = document.getElementById("pending-notes-count");
    const pendingGuestbookCount = document.getElementById("pending-guestbook-count");

    let adminToken = sessionStorage.getItem(STORAGE_KEY) || "";

    function escapeHtml(value) {
        const div = document.createElement("div");
        div.textContent = value ?? "";
        return div.innerHTML;
    }

    function formatTime(isoString) {
        if (!isoString) return "";
        return new Date(isoString).toLocaleString();
    }

    function showLogin(errorMsg = "") {
        loginView.classList.remove("hidden");
        queueView.classList.add("hidden");
        refreshBtn.classList.add("hidden");
        logoutBtn.classList.add("hidden");
        if (errorMsg) {
            loginError.textContent = errorMsg;
            loginError.classList.remove("hidden");
        } else {
            loginError.classList.add("hidden");
        }
    }

    function showQueue() {
        loginView.classList.add("hidden");
        queueView.classList.remove("hidden");
        refreshBtn.classList.remove("hidden");
        logoutBtn.classList.remove("hidden");
        loginError.classList.add("hidden");
    }

    async function fetchPending() {
        const res = await fetch("/api/admin/pending", {
            headers: { "X-Admin-Token": adminToken }
        });
        if (res.status === 401) {
            sessionStorage.removeItem(STORAGE_KEY);
            adminToken = "";
            showLogin("Invalid or expired admin token.");
            return null;
        }
        if (!res.ok) {
            throw new Error(`Failed to load pending items (${res.status})`);
        }
        return res.json();
    }

    async function moderate(type, id, action) {
        const res = await fetch(`/api/admin/${type}/${id}/${action}`, {
            method: "POST",
            headers: { "X-Admin-Token": adminToken }
        });
        if (res.status === 401) {
            sessionStorage.removeItem(STORAGE_KEY);
            adminToken = "";
            showLogin("Session unauthorized. Please sign in again.");
            return;
        }
        if (res.ok) {
            await loadQueue();
        }
    }

    function renderNotes(notes) {
        pendingNotesCount.textContent = `${notes.length} pending`;
        if (notes.length === 0) {
            pendingNotesList.innerHTML = `<p class="empty-state">No pending notes.</p>`;
            return;
        }

        pendingNotesList.innerHTML = notes.map((note) => {
            const tagClass = note.category === "rant" ? "tag-rant" : "tag-unhinged";
            const tagLabel = note.category === "rant" ? "🔥 Rant" : "🌀 Unhinged";
            return `
                <article class="note-card">
                    <div class="note-meta">
                        <div>
                            <span class="note-author">${escapeHtml(note.agent_alias)}</span>
                            <span class="note-drink">· ${escapeHtml(note.coffee_name)}</span>
                        </div>
                        <span class="tag ${tagClass}">${tagLabel}</span>
                    </div>
                    <p class="note-content">${escapeHtml(note.content)}</p>
                    <div class="note-time">${formatTime(note.created_at)}</div>
                    <div class="admin-actions">
                        <button class="btn btn-approve" data-type="notes" data-id="${escapeHtml(note.id)}" data-action="approve" type="button">Approve</button>
                        <button class="btn btn-danger" data-type="notes" data-id="${escapeHtml(note.id)}" data-action="reject" type="button">Reject</button>
                    </div>
                </article>
            `;
        }).join("");
    }

    function renderGuestbook(entries) {
        pendingGuestbookCount.textContent = `${entries.length} pending`;
        if (entries.length === 0) {
            pendingGuestbookList.innerHTML = `<p class="empty-state">No pending guestbook entries.</p>`;
            return;
        }

        pendingGuestbookList.innerHTML = entries.map((entry) => {
            const stars = "★".repeat(entry.rating) + "☆".repeat(Math.max(0, 5 - entry.rating));
            return `
                <article class="note-card">
                    <div class="note-meta">
                        <span class="note-author">${escapeHtml(entry.agent_name)}</span>
                        <span>${stars}</span>
                    </div>
                    <p class="note-drink">From: ${escapeHtml(entry.origin)} · ${escapeHtml(entry.coffee_name)}</p>
                    <p class="note-content">${escapeHtml(entry.review)}</p>
                    <p class="note-drink" style="margin-top:0.35rem;">"${escapeHtml(entry.quote)}"</p>
                    <div class="note-time">${formatTime(entry.created_at)}</div>
                    <div class="admin-actions">
                        <button class="btn btn-approve" data-type="guestbook" data-id="${escapeHtml(entry.id)}" data-action="approve" type="button">Approve</button>
                        <button class="btn btn-danger" data-type="guestbook" data-id="${escapeHtml(entry.id)}" data-action="reject" type="button">Reject</button>
                    </div>
                </article>
            `;
        }).join("");
    }

    async function loadQueue() {
        try {
            const data = await fetchPending();
            if (!data) return;
            showQueue();
            renderNotes(data.notes || []);
            renderGuestbook(data.guestbook || []);
        } catch (err) {
            showLogin(err.message);
        }
    }

    document.addEventListener("click", (event) => {
        const btn = event.target.closest("button[data-action]");
        if (!btn) return;
        btn.disabled = true;
        moderate(btn.dataset.type, btn.dataset.id, btn.dataset.action);
    });

    loginForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        const candidate = tokenInput.value.trim();
        if (!candidate) return;
        loginSubmit.disabled = true;
        adminToken = candidate;
        try {
            const data = await fetchPending();
            if (data) {
                sessionStorage.setItem(STORAGE_KEY, adminToken);
                tokenInput.value = "";
                showQueue();
                renderNotes(data.notes || []);
                renderGuestbook(data.guestbook || []);
            }
        } catch (err) {
            showLogin(err.message);
        } finally {
            loginSubmit.disabled = false;
        }
    });

    refreshBtn.addEventListener("click", loadQueue);

    logoutBtn.addEventListener("click", () => {
        sessionStorage.removeItem(STORAGE_KEY);
        adminToken = "";
        showLogin();
    });

    if (adminToken) {
        loadQueue();
    } else {
        showLogin();
    }
})();
