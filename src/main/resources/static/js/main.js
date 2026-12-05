/* ================================
   GYMBOOKING – MAIN JS
   Homepage logic & interactions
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

function formatDateTime(dt) {
  if (!dt) return '—';
  const d = new Date(dt);
  return d.toLocaleString('vi-VN', {
    day: '2-digit', month: '2-digit', year: 'numeric',
    hour: '2-digit', minute: '2-digit'
  });
}

/* ---- NAVBAR SCROLL ---- */
(function initNavbar() {
  const nav = document.getElementById('navbar');
  const ham = document.getElementById('hamburger');
  const links = document.getElementById('navLinks');

  window.addEventListener('scroll', () => {
    nav?.classList.toggle('scrolled', window.scrollY > 50);

    // Active nav link highlight
    document.querySelectorAll('section[id]').forEach(sec => {
      const link = document.querySelector(`.nav-link[href="#${sec.id}"]`);
      if (!link) return;
      const rect = sec.getBoundingClientRect();
      link.classList.toggle('active', rect.top <= 80 && rect.bottom > 80);
    });
  });

  ham?.addEventListener('click', () => {
    ham.classList.toggle('active');
    links?.classList.toggle('open');
  });

  // Close mobile menu on link click
  links?.querySelectorAll('a').forEach(a => {
    a.addEventListener('click', () => {
      ham?.classList.remove('active');
      links.classList.remove('open');
    });
  });
})();

/* ---- PARTICLES ---- */
(function initParticles() {
  const container = document.getElementById('particles');
  if (!container) return;
  const colors = ['#FF5E00', '#E8001D', '#FFB800', '#FF8C00'];
  for (let i = 0; i < 30; i++) {
    const p = document.createElement('div');
    p.className = 'particle';
    p.style.cssText = `
      left: ${Math.random() * 100}%;
      --dur: ${4 + Math.random() * 6}s;
      --delay: ${-Math.random() * 10}s;
      background: ${colors[Math.floor(Math.random() * colors.length)]};
      width: ${2 + Math.random() * 4}px;
      height: ${2 + Math.random() * 4}px;
    `;
    container.appendChild(p);
  }
})();

/* ---- COUNTER ANIMATION ---- */
(function initCounters() {
  const nums = document.querySelectorAll('.stat-num');
  if (!nums.length) return;

  const observer = new IntersectionObserver(entries => {
    entries.forEach(e => {
      if (!e.isIntersecting) return;
      const el = e.target;
      const target = parseInt(el.dataset.target);
      let current = 0;
      const step = target / 60;
      const interval = setInterval(() => {
        current = Math.min(current + step, target);
        el.textContent = Math.floor(current);
        if (current >= target) clearInterval(interval);
      }, 25);
      observer.unobserve(el);
    });
  }, { threshold: 0.5 });

  nums.forEach(n => observer.observe(n));
})();

/* ---- SCROLL ANIMATIONS ---- */
(function initScrollAnim() {
  const els = document.querySelectorAll('.feature-card, .trainer-card, .slot-card');

  const observer = new IntersectionObserver(entries => {
    entries.forEach((e, i) => {
      if (e.isIntersecting) {
        setTimeout(() => e.target.classList.add('fade-in-up', 'visible'), i * 80);
        observer.unobserve(e.target);
      }
    });
  }, { threshold: 0.1, rootMargin: '0px 0px -50px 0px' });

  els.forEach(el => {
    el.classList.add('fade-in-up');
    observer.observe(el);
  });
})();

/* ---- LOAD TRAINERS ---- */
async function loadTrainers() {
  const grid = document.getElementById('trainersGrid');
  if (!grid) return;

  try {
    const res = await fetch(`${API_BASE}/users/trainers`, { signal: AbortSignal.timeout(5000) });
    if (!res.ok) throw new Error();
    const trainers = await res.json();

    if (!trainers.length) {
      grid.innerHTML = '<p style="color:var(--text-muted);grid-column:1/-1;text-align:center;padding:40px">Chưa có huấn luyện viên.</p>';
      return;
    }

    const emojis = ['💪','🏋️','🥊','🤸','🧘','🏃'];
    grid.innerHTML = trainers.map((t, i) => `
      <div class="trainer-card fade-in-up">
        <div class="trainer-avatar">${emojis[i % emojis.length]}</div>
        <div class="trainer-name">${t.name || 'Huấn Luyện Viên'}</div>
        <div class="trainer-email">${t.email || ''}</div>
        <span class="trainer-badge">TRAINER</span>
        <div style="margin-top:16px">
          <button class="btn btn-fire btn-sm" onclick="loadAvailableSlots(${t.id || t.userId})">
            Xem Lịch Trống
          </button>
        </div>
      </div>
    `).join('');
  } catch {
    // Show demo cards if API unavailable
    grid.innerHTML = ['Minh Tuấn','Thu Hương','Hoàng Nam'].map((name, i) => `
      <div class="trainer-card fade-in-up">
        <div class="trainer-avatar">${['💪','🏋️','🥊'][i]}</div>
        <div class="trainer-name">${name}</div>
        <div class="trainer-email">trainer${i+1}@gymbooking.vn</div>
        <span class="trainer-badge">TRAINER</span>
        <div style="margin-top:16px">
          <button class="btn btn-fire btn-sm" onclick="loadAvailableSlots(${i+1})">
            Xem Lịch Trống
          </button>
        </div>
      </div>
    `).join('');
  }
}
loadTrainers();

/* ---- LOAD SCHEDULE ---- */
let availableSlotPage = 0;
const availableSlotPageSize = 10;

function renderAvailableSlots(slots, trainerId) {
  return slots.map(s => `
    <div class="slot-card fade-in-up">
      <div class="slot-time">
        ${formatDateTime(s.startTime)} → ${formatDateTime(s.endTime)?.slice(12) || '...'}
      </div>
      <div class="slot-trainer">🏋️ HLV #${s.trainerId || trainerId}</div>
      <div class="slot-date">ID Slot: #${s.scheduleId || s.id || '—'}</div>
      <span class="slot-status status-available">● Còn Trống</span>
      <div>
        <button class="btn btn-fire btn-sm slot-book-btn" onclick="bookSlot(${s.scheduleId || s.id})">
          Đặt Lịch Này
        </button>
      </div>
    </div>
  `).join('');
}

async function loadAvailableSlots(trainerId) {
  const grid = document.getElementById('scheduleGrid');
  const input = document.getElementById('trainerIdInput');
  const loadMoreButton = document.getElementById('loadMoreSlotsBtn');
  if (!grid) return;

  if (trainerId) {
    if (input) input.value = trainerId;
  } else {
    trainerId = parseInt(input?.value);
    if (!trainerId || isNaN(trainerId)) {
      showToast('Vui lòng nhập ID huấn luyện viên', 'error');
      return;
    }
  }

  // Scroll to schedule
  document.getElementById('schedule')?.scrollIntoView({ behavior: 'smooth' });

  grid.innerHTML = `<div class="schedule-placeholder"><div class="placeholder-icon" style="animation:spin 1s linear infinite">⏳</div><p>Đang tải lịch trống...</p></div>`;
  availableSlotPage = 0;
  if (loadMoreButton) loadMoreButton.hidden = true;

  try {
    const res = await fetch(`${API_BASE}/schedule/trainer/${trainerId}/available?page=0&size=${availableSlotPageSize}`);
    if (!res.ok) throw new Error();
    const response = await res.json();
    const page = response.result;
    const slots = page?.content;
    if (!Array.isArray(slots)) throw new Error('Invalid paginated schedule response');

    if (!slots.length) {
      grid.innerHTML = `<div class="schedule-placeholder"><div class="placeholder-icon">😔</div><p>Không có lịch trống cho HLV này.</p></div>`;
      return;
    }

    availableSlotPage = page.page;
    grid.innerHTML = renderAvailableSlots(slots, trainerId);
    if (loadMoreButton) loadMoreButton.hidden = page.last;
  } catch {
    grid.innerHTML = `<div class="schedule-placeholder"><div class="placeholder-icon">⚠️</div><p>Không thể kết nối server. Hãy đảm bảo backend đang chạy tại port 8081.</p></div>`;
  }
}

document.getElementById('loadMoreSlotsBtn')?.addEventListener('click', async () => {
  const trainerId = parseInt(document.getElementById('trainerIdInput')?.value);
  const grid = document.getElementById('scheduleGrid');
  const button = document.getElementById('loadMoreSlotsBtn');
  if (!trainerId || !grid || !button) return;

  button.disabled = true;
  try {
    const nextPage = availableSlotPage + 1;
    const res = await fetch(`${API_BASE}/schedule/trainer/${trainerId}/available?page=${nextPage}&size=${availableSlotPageSize}`);
    if (!res.ok) throw new Error();
    const response = await res.json();
    const page = response.result;
    if (!Array.isArray(page?.content)) throw new Error('Invalid paginated schedule response');

    grid.insertAdjacentHTML('beforeend', renderAvailableSlots(page.content, trainerId));
    availableSlotPage = page.page;
    button.hidden = page.last;
  } catch {
    showToast('Không thể tải thêm lịch. Vui lòng thử lại.', 'error');
  } finally {
    button.disabled = false;
  }
});

async function bookSlot(scheduleId) {
  const user = JSON.parse(localStorage.getItem('gymuser') || 'null');
  if (!user?.userId) {
    showToast('Tính năng đặt lịch hiện chưa hỗ trợ đăng nhập.', 'error');
    return;
  }

  try {
    const res = await fetch(`${API_BASE}/booking/reserve/${user.userId}/${scheduleId}`, { method: 'POST' });
    if (res.ok) {
      showToast('🎉 Đặt lịch thành công!', 'success');
      // Refresh slot
      const input = document.getElementById('trainerIdInput');
      if (input?.value) setTimeout(() => loadAvailableSlots(parseInt(input.value)), 1000);
    } else {
      const err = await res.text();
      showToast(err || 'Đặt lịch thất bại', 'error');
    }
  } catch {
    showToast('Lỗi kết nối server', 'error');
  }
}

document.getElementById('loadScheduleBtn')?.addEventListener('click', () => loadAvailableSlots());

/* ---- CONTACT FORM ---- */
document.getElementById('contactForm')?.addEventListener('submit', function(e) {
  e.preventDefault();
  showToast('✅ Tin nhắn đã được gửi! Chúng tôi sẽ liên hệ sớm.', 'success');
  this.reset();
});
