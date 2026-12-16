"use strict";
(() => {
    const token = new URLSearchParams(window.location.hash.slice(1)).get("token");
    history.replaceState(null, "", window.location.pathname);
    const form = document.getElementById("action-form");
    const status = document.getElementById("status");
    if (!token) {
        status.textContent = "The link is missing a token. Request a new email.";
        form.hidden = true;
        return;
    }
    form.addEventListener("submit", async (event) => {
        event.preventDefault();
        const button = form.querySelector("button");
        button.disabled = true;
        status.textContent = "Processing…";
        try {
            const csrfResponse = await fetch("/api/v1/csrf", {cache: "no-store"});
            if (!csrfResponse.ok) throw new Error();
            const csrf = await csrfResponse.json();
            const reset = document.body.dataset.action === "reset";
            const body = reset ? {token, password: document.getElementById("password").value} : {token};
            const response = await fetch(reset ? "/api/v1/auth/reset-password" : "/api/v1/auth/verify", {
                method: "POST",
                headers: {"Content-Type": "application/json", [csrf.headerName]: csrf.token},
                body: JSON.stringify(body)
            });
            if (response.ok) {
                form.hidden = true;
                status.textContent = reset ? "Password changed. You can now sign in." : "Email verified. You can now sign in.";
            } else {
                status.textContent = reset
                    ? "The link may be invalid or expired, or the password does not meet the policy. Request a new link or try a longer password."
                    : "The link is invalid or expired. Request a new verification email.";
                button.disabled = false;
            }
        } catch (_) {
            status.textContent = "The service is unavailable. Please try again.";
            button.disabled = false;
        }
    });
})();
