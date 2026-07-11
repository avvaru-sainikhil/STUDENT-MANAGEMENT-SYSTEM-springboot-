const API_BASE = "http://localhost:8000/api";

async function apiCall(endpoint, method = "GET", body = null) {
    const options = {
        method,
        headers: { "Content-Type": "application/json" },
        credentials: "include"
    };
    if (body) options.body = JSON.stringify(body);

    const response = await fetch(API_BASE + endpoint, options);

    if (!response.ok) {
        let message = "Request failed";
        try {
            const err = await response.json();
            message = err.message || message;
        } catch (e) {}
        throw new Error(message);
    }

    if (response.status === 204 || response.headers.get("content-length") === "0") {
        return null;
    }
    return response.json();
}