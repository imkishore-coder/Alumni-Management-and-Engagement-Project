/**
 * api.js — shared API client for the Alumni Management System frontend.
 *
 * Centralizes: base URL, auth header injection, automatic refresh-token
 * retry on 401, and consistent error surfacing. Every page includes this
 * file before its own page-specific script.
 */

const API_BASE_URL = 'http://localhost:8080/api';

const Auth = {
  getAccessToken() {
    return localStorage.getItem('ams_access_token');
  },
  getRefreshToken() {
    return localStorage.getItem('ams_refresh_token');
  },
  getUser() {
    const raw = localStorage.getItem('ams_user');
    return raw ? JSON.parse(raw) : null;
  },
  setSession({ accessToken, refreshToken, user }) {
    localStorage.setItem('ams_access_token', accessToken);
    localStorage.setItem('ams_refresh_token', refreshToken);
    localStorage.setItem('ams_user', JSON.stringify(user));
  },
  clearSession() {
    localStorage.removeItem('ams_access_token');
    localStorage.removeItem('ams_refresh_token');
    localStorage.removeItem('ams_user');
  },
  isLoggedIn() {
    return !!this.getAccessToken();
  },
  /**
   * Redirects to login if there's no session, or to the correct
   * role-specific dashboard if the current page doesn't match the user's
   * role. Call at the top of every protected page.
   */
  guard(requiredRole) {
    if (!this.isLoggedIn()) {
      window.location.href = '/pages/login.html';
      return null;
    }
    const user = this.getUser();
    if (requiredRole && user.role !== requiredRole && user.role !== 'ADMIN') {
      window.location.href = roleHomePage(user.role);
      return null;
    }
    return user;
  },
  logout() {
    this.clearSession();
    window.location.href = '/pages/login.html';
  },
};

function roleHomePage(role) {
  switch (role) {
    case 'ADMIN': return '/pages/admin/dashboard.html';
    case 'STUDENT': return '/pages/student/dashboard.html';
    case 'ALUMNI': return '/pages/alumni/dashboard.html';
    default: return '/pages/login.html';
  }
}

/**
 * Core request function. Automatically attaches the Bearer token, retries
 * once with a refreshed token on 401, and throws a normalized Error with
 * `.status` and `.fieldErrors` attached for callers to handle uniformly.
 */
async function apiRequest(path, { method = 'GET', body, isFormData = false, _retried = false } = {}) {
  const headers = {};
  const token = Auth.getAccessToken();
  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }
  if (!isFormData) {
    headers['Content-Type'] = 'application/json';
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    method,
    headers,
    body: isFormData ? body : (body !== undefined ? JSON.stringify(body) : undefined),
  });

  // Token expired mid-session — try exactly one silent refresh, then retry
  // the original request once. If that also fails, fall through to normal
  // error handling (which will redirect to login).
  if (response.status === 401 && !_retried && Auth.getRefreshToken() && path !== '/auth/refresh-token') {
    const refreshed = await tryRefreshToken();
    if (refreshed) {
      return apiRequest(path, { method, body, isFormData, _retried: true });
    }
  }

  let data = null;
  const contentType = response.headers.get('content-type') || '';
  if (contentType.includes('application/json')) {
    data = await response.json().catch(() => null);
  }

  if (!response.ok) {
    if (response.status === 401) {
      Auth.clearSession();
      window.location.href = '/pages/login.html';
    }
    const message = (data && data.message) || `Request failed with status ${response.status}`;
    const error = new Error(message);
    error.status = response.status;
    error.fieldErrors = data ? data.fieldErrors : null;
    throw error;
  }

  return data;
}

async function tryRefreshToken() {
  try {
    const res = await fetch(`${API_BASE_URL}/auth/refresh-token`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ refreshToken: Auth.getRefreshToken() }),
    });
    if (!res.ok) return false;
    const json = await res.json();
    const { accessToken, refreshToken, user } = json.data;
    Auth.setSession({ accessToken, refreshToken, user });
    return true;
  } catch {
    return false;
  }
}

/** Convenience wrappers used throughout the page scripts. */
const Api = {
  get: (path) => apiRequest(path, { method: 'GET' }),
  post: (path, body) => apiRequest(path, { method: 'POST', body }),
  put: (path, body) => apiRequest(path, { method: 'PUT', body }),
  patch: (path, body) => apiRequest(path, { method: 'PATCH', body }),
  delete: (path) => apiRequest(path, { method: 'DELETE' }),
  upload: (path, formData) => apiRequest(path, { method: 'POST', body: formData, isFormData: true }),
};

/**
 * Downloads a binary file (e.g. a PDF report) from a protected endpoint and
 * triggers a browser save. This is intentionally separate from apiRequest,
 * which assumes JSON responses and would silently discard raw bytes for a
 * Content-Type like application/pdf.
 */
async function downloadFile(path, suggestedFilename) {
  const token = Auth.getAccessToken();
  const response = await fetch(`${API_BASE_URL}${path}`, {
    headers: token ? { Authorization: `Bearer ${token}` } : {},
  });

  if (!response.ok) {
    let message = `Download failed with status ${response.status}`;
    const contentType = response.headers.get('content-type') || '';
    if (contentType.includes('application/json')) {
      const errBody = await response.json().catch(() => null);
      if (errBody && errBody.message) message = errBody.message;
    }
    const error = new Error(message);
    error.status = response.status;
    throw error;
  }

  const blob = await response.blob();
  const url = window.URL.createObjectURL(blob);
  const link = document.createElement('a');
  link.href = url;
  link.download = suggestedFilename || 'report.pdf';
  document.body.appendChild(link);
  link.click();
  link.remove();
  window.URL.revokeObjectURL(url);
}

/** File URL helper — converts a relative "/uploads/..." path from the API into an absolute URL. */
function fileUrl(relativePath) {
  if (!relativePath) return null;
  return `${API_BASE_URL}${relativePath}`;
}
