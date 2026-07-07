/**
 * ui.js — shared, framework-free UI helpers used across all pages:
 * toasts, button loading states, and inline form validation error display.
 */

function ensureToastStack() {
  let stack = document.querySelector('.toast-stack');
  if (!stack) {
    stack = document.createElement('div');
    stack.className = 'toast-stack';
    document.body.appendChild(stack);
  }
  return stack;
}

/**
 * Shows a transient toast message.
 * @param {string} message
 * @param {'info'|'success'|'error'} type
 */
function showToast(message, type = 'info') {
  const stack = ensureToastStack();
  const toast = document.createElement('div');
  toast.className = `app-toast ${type === 'error' ? 'toast-error' : type === 'success' ? 'toast-success' : ''}`;
  toast.setAttribute('role', 'status');
  toast.textContent = message;
  stack.appendChild(toast);

  setTimeout(() => {
    toast.style.transition = 'opacity 0.2s ease';
    toast.style.opacity = '0';
    setTimeout(() => toast.remove(), 200);
  }, 4000);
}

/** Shows the API error in a toast, using the message from a thrown Api error when available. */
function showApiError(error, fallback = 'Something went wrong. Please try again.') {
  showToast(error && error.message ? error.message : fallback, 'error');
}

/**
 * Renders field-level validation errors (from ApiErrorResponse.fieldErrors)
 * next to their corresponding <input name="..."> elements within a form.
 */
function renderFieldErrors(formEl, fieldErrors) {
  formEl.querySelectorAll('.field-error-msg').forEach((el) => el.remove());
  formEl.querySelectorAll('.is-invalid').forEach((el) => el.classList.remove('is-invalid'));

  if (!fieldErrors) return;

  Object.entries(fieldErrors).forEach(([field, message]) => {
    const input = formEl.querySelector(`[name="${field}"]`);
    if (!input) return;
    input.classList.add('is-invalid');
    const msgEl = document.createElement('div');
    msgEl.className = 'field-error-msg invalid-feedback d-block';
    msgEl.textContent = message;
    input.insertAdjacentElement('afterend', msgEl);
  });
}

/** Toggles a submit button into/out of a loading state with a spinner. */
function setButtonLoading(buttonEl, isLoading, loadingText = 'Please wait...') {
  if (isLoading) {
    buttonEl.dataset.originalText = buttonEl.innerHTML;
    buttonEl.disabled = true;
    buttonEl.innerHTML = `<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>${loadingText}`;
  } else {
    buttonEl.disabled = false;
    buttonEl.innerHTML = buttonEl.dataset.originalText || buttonEl.innerHTML;
  }
}

/** Renders a simple empty-state block inside a container. */
function renderEmptyState(container, { icon = 'bi-inbox', title = 'Nothing here yet', subtitle = '' } = {}) {
  container.innerHTML = `
    <div class="empty-state">
      <i class="bi ${icon}"></i>
      <div class="fw-semibold">${title}</div>
      ${subtitle ? `<div class="small mt-1">${subtitle}</div>` : ''}
    </div>`;
}

/** Renders N skeleton row placeholders into a container while data loads. */
function renderSkeletonRows(container, count = 3, heightPx = 56) {
  container.innerHTML = Array.from({ length: count })
    .map(() => `<div class="skeleton mb-2" style="height:${heightPx}px;"></div>`)
    .join('');
}

/** Formats an ISO date string for display, e.g. "26 Jun 2026, 03:30 PM". */
function formatDateTime(isoString) {
  if (!isoString) return '—';
  const date = new Date(isoString);
  if (isNaN(date.getTime())) return '—';
  return date.toLocaleString('en-US', {
    day: '2-digit', month: 'short', year: 'numeric',
    hour: '2-digit', minute: '2-digit',
  });
}

function formatDate(isoString) {
  if (!isoString) return '—';
  const date = new Date(isoString);
  if (isNaN(date.getTime())) return '—';
  return date.toLocaleDateString('en-US', { day: '2-digit', month: 'short', year: 'numeric' });
}

/** Maps a status string to a status-pill CSS variant for consistent color-coding. */
function statusPillClass(status) {
  const map = {
    SUCCESS: 'pill-success', ACTIVE: 'pill-success', ACCEPTED: 'pill-success',
    APPROVED: 'pill-success', SELECTED: 'pill-success', ATTENDED: 'pill-success', OPEN: 'pill-success',
    PENDING: 'pill-warning', REQUESTED: 'pill-warning', UNDER_REVIEW: 'pill-warning', SHORTLISTED: 'pill-warning',
    REGISTERED: 'pill-info', UPCOMING: 'pill-info', APPLIED: 'pill-info',
    REJECTED: 'pill-danger', DECLINED: 'pill-danger', CANCELLED: 'pill-danger',
    FAILED: 'pill-danger', NO_SHOW: 'pill-danger', EXPIRED: 'pill-danger',
    COMPLETED: 'pill-neutral', CLOSED: 'pill-neutral',
  };
  return map[status] || 'pill-neutral';
}

function escapeHtml(str) {
  if (str === null || str === undefined) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}
