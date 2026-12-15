const $ = id => document.getElementById(id);

// Use the same host as the frontend so the local session cookie works.
const API = (location.hostname === "127.0.0.1" || location.hostname === "localhost")
    ? "http://127.0.0.1:8080/api"
    : "/api";

let method = "phone";

document.querySelectorAll("[data-tab]").forEach(button => {
    button.addEventListener("click", () => {
        method = button.dataset.tab;

        document.querySelectorAll("[data-tab]").forEach(tab => {
            tab.classList.toggle("active", tab === button);
        });

        $("phoneGroup").classList.toggle("hidden", method !== "phone");
        $("emailGroup").classList.toggle("hidden", method !== "email");
    });
});

if ($("toggle")) {
    $("toggle").addEventListener("click", () => {
        const password = $("password");
        password.type = password.type === "password" ? "text" : "password";
        $("toggle").textContent = password.type === "password" ? "Show" : "Hide";
    });
}

async function api(path, body) {
    const response = await fetch(API + path, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        credentials: "include",
        body: JSON.stringify(body)
    });

    const data = await response.json().catch(() => ({
        message: "Unexpected server response."
    }));

    if (!response.ok) {
        throw new Error(data.message || "Request failed.");
    }

    return data;
}

if ($("loginForm")) {
    $("loginForm").addEventListener("submit", async event => {
        event.preventDefault();
        $("message").textContent = "";

        const identifier = method === "phone"
            ? $("phone").value.trim()
            : $("email").value.trim();

        if (!identifier || !$("password").value) {
            $("message").textContent = "Enter your login details.";
            return;
        }

        try {
            await api("/auth/login", {
                identifier,
                password: $("password").value
            });

            location.href = "home.html";
        } catch (error) {
            $("message").textContent = error.message;
        }
    });
}

if ($("registerForm")) {
    $("registerForm").addEventListener("submit", async event => {
        event.preventDefault();
        $("message").textContent = "";

        if ($("password").value !== $("confirm").value) {
            $("message").textContent = "Passwords do not match.";
            return;
        }

        try {
            await api("/auth/register", {
                name: $("name").value.trim(),
                email: $("email").value.trim(),
                phoneNumber: $("phoneNumber").value.trim(),
                password: $("password").value
            });

            location.href = "index.html";
        } catch (error) {
            $("message").textContent = error.message;
        }
    });
}

if ($("forgot")) {
    $("forgot").addEventListener("click", event => {
        event.preventDefault();
        $("message").textContent =
            "Contact support to request a password reset. Self-service recovery is not enabled yet.";
    });
}