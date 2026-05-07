/* =============================================================
   TrustPay AI — Main JavaScript
   ============================================================= */

// ── Live Clock ────────────────────────────────────────────────
function updateClock() {
  const el = document.getElementById('live-clock');
  if (el) {
    el.textContent = new Date().toLocaleTimeString('en-US', { hour12: false });
  }
}
setInterval(updateClock, 1000);
updateClock();

// ── Auto-dismiss flash messages ───────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('.alert-banner').forEach(el => {
    setTimeout(() => {
      el.style.transition = 'opacity 0.5s';
      el.style.opacity = '0';
      setTimeout(() => el.remove(), 500);
    }, 4000);
  });
});

// ── Chart.js Global Defaults (dark theme) ────────────────────
if (typeof Chart !== 'undefined') {
  Chart.defaults.color = '#94a3b8';
  Chart.defaults.borderColor = 'rgba(255,255,255,0.06)';
  Chart.defaults.font.family = "'Inter', sans-serif";
  Chart.defaults.plugins.legend.labels.boxWidth = 12;
  Chart.defaults.plugins.tooltip.backgroundColor = '#111827';
  Chart.defaults.plugins.tooltip.borderColor = 'rgba(99,102,241,0.4)';
  Chart.defaults.plugins.tooltip.borderWidth = 1;
  Chart.defaults.plugins.tooltip.padding = 10;
}

// ── Risk Score Animated Fill ──────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('.risk-bar-fill').forEach(bar => {
    const target = bar.style.width;
    bar.style.width = '0%';
    setTimeout(() => { bar.style.width = target; }, 200);
  });
});

// ── Animate metric values counting up ────────────────────────
function animateCounter(el, target, duration = 800) {
  const start = 0;
  const increment = target / (duration / 16);
  let current = start;
  const timer = setInterval(() => {
    current = Math.min(current + increment, target);
    el.textContent = Math.floor(current).toLocaleString();
    if (current >= target) clearInterval(timer);
  }, 16);
}

document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('.metric-value').forEach(el => {
    const raw = el.textContent.replace(/[^0-9.]/g, '');
    const val = parseFloat(raw);
    if (!isNaN(val) && val > 0 && !el.textContent.includes('$') && !el.textContent.includes('%')) {
      animateCounter(el, val);
    }
  });
});

// ── Confirm destructive actions ───────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('form[data-confirm]').forEach(form => {
    form.addEventListener('submit', e => {
      if (!confirm(form.dataset.confirm)) e.preventDefault();
    });
  });
});

// ── Table row click navigation ────────────────────────────────
document.addEventListener('DOMContentLoaded', () => {
  document.querySelectorAll('tr[data-href]').forEach(row => {
    row.style.cursor = 'pointer';
    row.addEventListener('click', () => { window.location = row.dataset.href; });
  });
});
