/* ================================
   GYMBOOKING – AUTH JS
   Login & Register Logic
   ================================ */

const API_BASE = 'http://localhost:8081';

/* ---- UTILS ---- */
function showToast(msg, type = 'info') {
  const t = document.getElementById('toast');
  if (!t) return;
  t.textContent = msg;
  t.className = `toast ${type} show`;
  clearTimeout(t._timer);
  t._timer = setTimeout(() => t.classList.remove('show'), 3500);
}

function setLoading(formId, loading) {
  const btn = document.getElementById(formId === 'login' ? 'loginSubmitBtn' : 'registerSubmitBtn');
  const spinner = document.getElementById(formId === 'login' ? 'loginSpinner' : 'registerSpinner');
  const text = btn?.querySelector('.btn-text');
  if (!btn) return;

  btn.disabled = loading;
  spinner?.classList.toggle('hidden', !loading);
  if (text) text.style.opacity = loading ? '0.5' : '1';
}

function setFieldError(id, msg) {
  const el = document.getElementById(id);
  if (el) el.textContent = msg;
}

function clearErrors(prefix) {
  ['Email','Password','Name','Role'].forEach(f => {
    const el = document.getElementById(`${prefix}${f}Error`);
    if (el) el.textContent = '';
  });
  const errEl = document.getElementById(`${prefix === 'login' ? 'login' : 'register'}Error`);
  if (errEl) errEl.textContent = '';
}

function markInputState(id, valid) {
  const el = document.getElementById(id);
  if (!el) return;
  el.classList.remove('valid', 'invalid');
  el.classList.add(valid ? 'valid' : 'invalid');
}

/* ---- TABS ---- */
(function initTabs() {
  const tabs = document.querySelectorAll('.auth-tab');
  const indicator = document.getElementById('tabIndicator');
  const loginSection = document.getElementById('loginSection');
  const registerSection = document.getElementById('registerSection');

  function switchTab(tabId) {
    tabs.forEach(t => t.classList.toggle('active', t.dataset.tab === tabId));
    loginSection?.classList.toggle('active', tabId === 'login');
    registerSection?.classList.toggle('active', tabId === 'register');
    if (indicator) indicator.style.left = tabId === 'login' ? '0%' : '50%';
  }

  tabs.forEach(tab => {
    tab.addEventListener('click', () => switchTab(tab.dataset.tab));
  });

  // Switch links inside forms
  document.querySelectorAll('.auth-switch-link').forEach(link => {
    link.addEventListener('click', e => {
      e.preventDefault();
      switchTab(link.dataset.switch);
    });
  });

  // Check URL param ?tab=register
  const params = new URLSearchParams(location.search);
  if (params.get('tab') === 'register') switchTab('register');
})();

/* ---- PARTICLES ---- */
(function initParticles() {
  const container = document.getElementById('authParticles');
  if (!container) return;
  const colors = ['#FF5E00','#E8001D','#FFB800'];
  for (let i = 0; i < 20; i++) {
    const p = document.createElement('div');
    p.className = 'particle';
    p.style.cssText = `
      left: ${Math.random() * 100}%;
      --dur: ${5 + Math.random() * 6}s;
      --delay: ${-Math.random() * 10}s;
      background: ${colors[Math.floor(Math.random() * colors.length)]};
      width: ${2 + Math.random() * 3}px;
      height: ${2 + Math.random() * 3}px;
      opacity: 0.4;
    `;
    container.appendChild(p);
  }
})();

/* ---- PASSWORD TOGGLE ---- */
function initToggle(btnId, inputId) {
  document.getElementById(btnId)?.addEventListener('click', function() {
    const inp = document.getElementById(inputId);
    if (!inp) return;
    const isText = inp.type === 'text';
    inp.type = isText ? 'password' : 'text';
    // Update icon
    this.innerHTML = isText
      ? `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/><circle cx="12" cy="12" r="3"/></svg>`
      : `<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/><line x1="1" y1="1" x2="23" y2="23"/></svg>`;
  });
}
initToggle('toggleLoginPwd', 'loginPassword');
initToggle('toggleRegPwd', 'regPassword');

/* ---- PASSWORD STRENGTH ---- */
document.getElementById('regPassword')?.addEventListener('input', function() {
  const val = this.value;
  const strengthEl = document.getElementById('pwdStrength');
  const fill = document.getElementById('strengthFill');
  const label = document.getElementById('strengthLabel');
  if (!strengthEl) return;

  let cls = '', text = '';
  if (!val.length) {
    fill.style.width = '0';
    label.textContent = 'Độ mạnh';
    strengthEl.className = 'password-strength';
    return;
  }

  const hasUpper = /[A-Z]/.test(val);
  const hasNum   = /\d/.test(val);
  const hasSpec  = /[!@#$%^&*]/.test(val);
  const score = (val.length >= 8 ? 1 : 0) + (hasUpper ? 1 : 0) + (hasNum ? 1 : 0) + (hasSpec ? 1 : 0);

  if (score <= 1)      { cls = 'strength-weak';   text = 'Yếu'; }
  else if (score <= 2) { cls = 'strength-medium';  text = 'Trung bình'; }
  else                 { cls = 'strength-strong';  text = 'Mạnh'; }

  strengthEl.className = `password-strength ${cls}`;
  label.textContent = text;
});

/* ---- REAL-TIME VALIDATION ---- */
function validateEmail(email) {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
}

// Login inputs
document.getElementById('loginEmail')?.addEventListener('blur', function() {
  const valid = validateEmail(this.value);
  setFieldError('loginEmailError', valid || !this.value ? '' : 'Email không hợp lệ');
  if (this.value) markInputState('loginEmail', valid);
});

document.getElementById('loginPassword')?.addEventListener('blur', function() {
  const valid = this.value.length >= 1;
  setFieldError('loginPasswordError', valid ? '' : 'Vui lòng nhập mật khẩu');
  if (this.value) markInputState('loginPassword', valid);
});

// Register inputs
document.getElementById('regName')?.addEventListener('blur', function() {
  const valid = this.value.trim().length >= 2;
  setFieldError('regNameError', valid || !this.value ? '' : 'Tên phải ít nhất 2 ký tự');
  if (this.value) markInputState('regName', valid);
});

document.getElementById('regEmail')?.addEventListener('blur', function() {
  const valid = validateEmail(this.value);
  setFieldError('regEmailError', valid || !this.value ? '' : 'Email không hợp lệ');
  if (this.value) markInputState('regEmail', valid);
});

document.getElementById('regPassword')?.addEventListener('blur', function() {
  const valid = this.value.length >= 6;
  setFieldError('regPasswordError', valid || !this.value ? '' : 'Mật khẩu ít nhất 6 ký tự');
  if (this.value) markInputState('regPassword', valid);
});

/* ---- LOGIN FORM ---- */
document.getElementById('loginForm')?.addEventListener('submit', async function(e) {
  e.preventDefault();
  clearErrors('login');

  const email    = document.getElementById('loginEmail')?.value.trim();
  const password = document.getElementById('loginPassword')?.value;

  // Client validate
  let valid = true;
  if (!validateEmail(email)) {
    setFieldError('loginEmailError', 'Vui lòng nhập email hợp lệ');
    markInputState('loginEmail', false);
    valid = false;
  }
  if (!password) {
    setFieldError('loginPasswordError', 'Vui lòng nhập mật khẩu');
    markInputState('loginPassword', false);
    valid = false;
  }
  if (!valid) return;

  setLoading('login', true);

  try {
    const res = await fetch(`${API_BASE}/auth/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ email, password })
    });

    const data = await res.json();

    if (res.ok) {
      // Save user to localStorage
      localStorage.setItem('gymuser', JSON.stringify(data));
      showToast(`🎉 Chào mừng ${data.name || 'bạn'} trở lại!`, 'success');
      // Redirect to home after short delay
      setTimeout(() => location.href = 'index.html', 1200);
    } else {
      const errMsg = data?.message || data?.error || 'Email hoặc mật khẩu không đúng';
      const errEl = document.getElementById('loginError');
      if (errEl) errEl.textContent = `⚠️ ${errMsg}`;
      showToast(errMsg, 'error');
      markInputState('loginEmail', false);
      markInputState('loginPassword', false);
    }
  } catch (err) {
    const errEl = document.getElementById('loginError');
    if (errEl) errEl.textContent = '⚠️ Không thể kết nối server. Hãy đảm bảo backend đang chạy.';
    showToast('Lỗi kết nối server', 'error');
  } finally {
    setLoading('login', false);
  }
});

/* ---- REGISTER FORM ---- */
document.getElementById('registerForm')?.addEventListener('submit', async function(e) {
  e.preventDefault();
  clearErrors('reg');

  const name     = document.getElementById('regName')?.value.trim();
  const email    = document.getElementById('regEmail')?.value.trim();
  const password = document.getElementById('regPassword')?.value;
  const role     = document.getElementById('regRole')?.value;

  // Client validate
  let valid = true;

  if (!name || name.length < 2) {
    setFieldError('regNameError', 'Tên phải ít nhất 2 ký tự');
    markInputState('regName', false);
    valid = false;
  }
  if (!validateEmail(email)) {
    setFieldError('regEmailError', 'Vui lòng nhập email hợp lệ');
    markInputState('regEmail', false);
    valid = false;
  }
  if (!password || password.length < 6) {
    setFieldError('regPasswordError', 'Mật khẩu ít nhất 6 ký tự');
    markInputState('regPassword', false);
    valid = false;
  }
  if (!role) {
    setFieldError('regRoleError', 'Vui lòng chọn vai trò');
    markInputState('regRole', false);
    valid = false;
  }
  if (!valid) return;

  setLoading('register', true);
  const successEl = document.getElementById('registerSuccess');
  const errEl     = document.getElementById('registerError');
  if (successEl) successEl.textContent = '';
  if (errEl) errEl.textContent = '';

  try {
    const res = await fetch(`${API_BASE}/auth/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ name, email, password, role })
    });

    const data = await res.json();

    if (res.ok || res.status === 201) {
      if (successEl) successEl.textContent = '✅ Tạo tài khoản thành công! Đang chuyển đến đăng nhập...';
      showToast('🎉 Đăng ký thành công!', 'success');
      this.reset();
      // Auto switch to login tab
      setTimeout(() => {
        document.getElementById('loginTab')?.click();
        document.getElementById('loginEmail').value = email;
      }, 1800);
    } else {
      const msg = data?.message || data?.error || 'Đăng ký thất bại. Vui lòng thử lại.';
      if (errEl) errEl.textContent = `⚠️ ${msg}`;
      showToast(msg, 'error');
    }
  } catch {
    if (errEl) errEl.textContent = '⚠️ Không thể kết nối server. Hãy đảm bảo backend đang chạy.';
    showToast('Lỗi kết nối server', 'error');
  } finally {
    setLoading('register', false);
  }
});
