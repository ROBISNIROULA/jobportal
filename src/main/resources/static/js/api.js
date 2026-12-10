// Base URL of the REST API. Same origin as the pages, so a relative path works.
// If you host the pages elsewhere (e.g. Live Server on :5500), use "http://localhost:8080/api".
const API = "/api";

// ---- token storage (localStorage) ----
const Auth = {
  save(data) {
    localStorage.setItem("token", data.token);
    localStorage.setItem("role", data.role);
    localStorage.setItem("email", data.email);
  },
  token() { return localStorage.getItem("token"); },
  role() { return localStorage.getItem("role"); },
  email() { return localStorage.getItem("email"); },
  isLoggedIn() { return !!localStorage.getItem("token"); },
  logout() {
    localStorage.removeItem("token");
    localStorage.removeItem("role");
    localStorage.removeItem("email");
    window.location.href = "login.html";
  }
};

// UI-only guard. The real enforcement is on the server (SecurityConfig);
// this just avoids showing a page whose API calls would all fail.
function requireRole(role) {
  if (!Auth.isLoggedIn() || Auth.role() !== role) {
    window.location.href = "login.html";
    return false;
  }
  return true;
}

// ---- one place that talks to the API ----
async function apiFetch(path, options = {}) {
  const headers = { ...(options.headers || {}) };

  // JSON bodies need a Content-Type; FormData (file upload) must NOT get one, the browser sets it
  if (options.body && !(options.body instanceof FormData)) {
    headers["Content-Type"] = "application/json";
  }

  const token = Auth.token();
  if (token) {
    headers["Authorization"] = "Bearer " + token;
  }

  const response = await fetch(API + path, { ...options, headers });

  if (response.status === 401) {
    Auth.logout();
    throw new Error("Session expired. Please log in again.");
  }
  if (response.status === 204) {
    return null;
  }

  let data = null;
  const text = await response.text();
  if (text) {
    try { data = JSON.parse(text); } catch (e) { data = text; }
  }

  if (!response.ok) {
    const message = data && data.message ? data.message : "Request failed (" + response.status + ")";
    const error = new Error(message);
    error.status = response.status; // lets pages react to e.g. 404 differently
    throw error;
  }
  return data;
}

// ---- download a protected file ----
// A plain <a href="/api/profile/cv"> would NOT work: normal navigation cannot add our
// Authorization header. So we fetch with the header, then hand the bytes to the browser.
async function apiDownload(path, filename) {
  const response = await fetch(API + path, {
    headers: { "Authorization": "Bearer " + Auth.token() }
  });
  if (response.status === 401) {
    Auth.logout();
    throw new Error("Session expired. Please log in again.");
  }
  if (!response.ok) {
    let message = "Download failed (" + response.status + ")";
    try {
      const data = await response.json();
      if (data && data.message) message = data.message;
    } catch (e) { /* body was not JSON */ }
    throw new Error(message);
  }
  const blob = await response.blob();
  const url = URL.createObjectURL(blob);
  const link = document.createElement("a");
  link.href = url;
  link.download = filename || "download.pdf";
  document.body.appendChild(link);
  link.click();
  link.remove();
  URL.revokeObjectURL(url);
}

// ---- escape untrusted text before putting it into HTML ----
function escapeHtml(value) {
  return String(value ?? "")
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

// ---- shared job card (used by the job list and the saved list) ----
function jobCardHtml(j, actionsHtml) {
  const salary = j.salary != null ? "Salary: " + j.salary : "Salary not listed";
  const desc = j.description.length > 200 ? j.description.substring(0, 200) + "..." : j.description;
  return `
    <div class="card">
      <h3>${escapeHtml(j.title)}</h3>
      <div class="meta">${escapeHtml(j.companyName)} · ${escapeHtml(j.location || "Location not listed")} · ${escapeHtml(j.jobType)} · ${escapeHtml(salary)}</div>
      <p>${escapeHtml(desc)}</p>
      <div class="meta">Posted ${escapeHtml(new Date(j.createdAt).toLocaleDateString())}</div>
      ${actionsHtml || ""}
      <div class="card-message"></div>
    </div>`;
}

// ---- top navigation bar ----
function renderNav() {
  const nav = document.getElementById("nav");
  if (!nav) return;
  let html = '<a href="index.html" class="brand">JobPortal</a>';
  if (Auth.isLoggedIn()) {
	if (Auth.role() === "JOB_SEEKER") {
	  html += '<a href="saved.html">Saved</a><a href="applications.html">My Applications</a><a href="profile.html">Profile</a>';
	} else if (Auth.role() === "EMPLOYER") {
	  html += '<a href="company.html">Company</a><a href="my-jobs.html">My Jobs</a>';
	} else if (Auth.role() === "ADMIN") {
	  html += '<a href="admin.html">Dashboard</a>';
	}
    html += '<span class="spacer"></span>';
    html += "<span>" + escapeHtml(Auth.email()) + " (" + escapeHtml(Auth.role()) + ")</span>";
    html += '<a href="#" id="logoutLink">Logout</a>';
  } else {
    html += '<span class="spacer"></span><a href="login.html">Login</a><a href="register.html">Register</a>';
  }
  
  nav.innerHTML = html;
  const logout = document.getElementById("logoutLink");
  if (logout) {
    logout.addEventListener("click", (e) => { e.preventDefault(); Auth.logout(); });
  }
  
}