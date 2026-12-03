
const BASE =
  import.meta.env.VITE_API_URL ||
  "https://visionpath-ai-backend.onrender.com";

export function getToken() {
  try {
    return sessionStorage.getItem("vp_token");
  } catch {
    return null;
  }
}

export function setToken(t) {
  try {
    t
      ? sessionStorage.setItem("vp_token", t)
      : sessionStorage.removeItem("vp_token");
  } catch {
    // Ignore storage errors
  }
}

export async function api(path, { method = "GET", body } = {}) {
  const headers = { "Content-Type": "application/json" };

  const token = getToken();

  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const res = await fetch(`${BASE}/api${path}`, {
    method,
    headers,
    body: body ? JSON.stringify(body) : undefined,
  });

  const data = await res.json().catch(() => ({}));

  if (!res.ok) {
    const err = new Error(data.error || `Request failed (${res.status})`);
    err.status = res.status;
    throw err;
  }

  return data;
}
