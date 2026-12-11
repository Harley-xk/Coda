/*
 * Coda 交互原型共享脚本
 * 仅实现原型状态演示；层级与状态模型与 Compose 单向数据流一致：
 * 交互事件 → 状态变更 → 视图更新。
 */

const ICONS = {
  back: '<path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"/>',
  settings: '<path d="M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z"/>',
  mic: '<path d="M12 14c1.66 0 3-1.34 3-3V5c0-1.66-1.34-3-3-3S9 3.34 9 5v6c0 1.66 1.34 3 3 3zm5.91-3c-.49 0-.9.36-.98.85C16.52 14.2 14.47 16 12 16s-4.52-1.8-4.93-4.15c-.08-.49-.49-.85-.98-.85-.61 0-1.09.54-1 1.14.49 3 2.89 5.35 5.91 5.78V20c0 .55.45 1 1 1s1-.45 1-1v-2.08c3.02-.43 5.42-2.78 5.91-5.78.1-.6-.39-1.14-1-1.14z"/>',
  play: '<path d="M8 5v14l11-7z"/>',
  check: '<path d="M9 16.17 4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z"/>',
  close: '<path d="M19 6.41 17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"/>',
  download: '<path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/>',
  delete: '<path d="M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z"/>',
  dot: '<circle cx="12" cy="12" r="4"/>',
};

document.addEventListener('DOMContentLoaded', () => {
  injectIcons();
  markActiveNav();
  bindDialogs();
  bindToasts();
  bindListen();
  initPage();
});

function injectIcons() {
  document.querySelectorAll('[data-icon]').forEach((el) => {
    const path = ICONS[el.dataset.icon] || ICONS.dot;
    el.innerHTML = `<svg class="icon" viewBox="0 0 24 24" aria-hidden="true">${path}</svg>`;
  });
}

function markActiveNav() {
  const current = decodeURIComponent(location.pathname.split('/').pop() || '');
  document.querySelectorAll('.proto-nav a').forEach((a) => {
    if (a.getAttribute('href') === current) a.classList.add('active');
  });
}

function bindDialogs() {
  document.querySelectorAll('[data-open]').forEach((el) => {
    el.addEventListener('click', () => openDialog(el.dataset.open));
  });
  document.querySelectorAll('[data-close]').forEach((el) => {
    el.addEventListener('click', () => closeDialog(el.closest('.dialog-scrim').id));
  });
  document.querySelectorAll('.dialog-scrim').forEach((scrim) => {
    scrim.addEventListener('click', (e) => {
      if (e.target === scrim) closeDialog(scrim.id);
    });
  });
}

function openDialog(id) {
  const dialog = document.getElementById(id);
  if (dialog) dialog.classList.add('open');
}

function closeDialog(id) {
  const dialog = document.getElementById(id);
  if (dialog) dialog.classList.remove('open');
}

function bindToasts() {
  document.querySelectorAll('[data-toast]').forEach((el) => {
    el.addEventListener('click', () => toast(el.dataset.toast));
  });
}

/* 试听 5 秒：按钮进入播放态并展示进度条（对应 Compose 的播放进度） */
function bindListen() {
  document.querySelectorAll('[data-listen]').forEach((btn) => {
    btn.addEventListener('click', () => {
      if (btn.classList.contains('playing')) return;
      const original = btn.textContent;
      btn.textContent = '播放中…';
      btn.classList.add('playing');
      setTimeout(() => {
        btn.textContent = original;
        btn.classList.remove('playing');
      }, 5000);
    });
  });
}

let toastTimer;
function toast(message) {
  const bar = document.querySelector('.snackbar');
  if (!bar) return;
  bar.textContent = message;
  bar.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => bar.classList.remove('show'), 2200);
}

function initPage() {
  const page = document.body.dataset.page;
  if (page === 'recording') initRecording();
  if (page === 'processing') initProcessing();
  if (page === 'speakers') initSpeakers();
  if (page === 'settings') initSettings();
}

/* ---------- 录音 ---------- */
function initRecording() {
  let seconds = 0;
  const timer = document.getElementById('timer');
  setInterval(() => {
    seconds += 1;
    const m = String(Math.floor(seconds / 60)).padStart(2, '0');
    const s = String(seconds % 60).padStart(2, '0');
    if (timer) timer.textContent = `${m}:${s}`;
  }, 1000);

  const wave = document.getElementById('wave');
  if (wave) {
    const bars = [];
    for (let i = 0; i < 28; i += 1) {
      const bar = document.createElement('span');
      bar.style.height = `${6 + Math.random() * 26}px`;
      wave.appendChild(bar);
      bars.push(bar);
    }
    setInterval(() => {
      bars.forEach((bar) => {
        if (Math.random() > 0.25) bar.style.height = `${6 + Math.random() * 30}px`;
      });
    }, 220);
  }

  const lines = document.querySelectorAll('.tline');
  const transcript = document.getElementById('transcript');
  lines.forEach((line) => {
    line.style.display = 'none';
    line.classList.remove('current');
  });
  let index = 0;
  const interval = setInterval(() => {
    if (index < lines.length) {
      lines.forEach((line) => line.classList.remove('current'));
      lines[index].style.display = 'grid';
      lines[index].classList.add('current');
      if (transcript) transcript.scrollTop = transcript.scrollHeight;
      index += 1;
    } else {
      clearInterval(interval);
    }
  }, 1300);
}

/* ---------- 会后处理 ---------- */
function initProcessing() {
  const steps = document.querySelectorAll('.pstep');
  let index = 0;
  const tick = () => {
    if (index > 0) steps[index - 1].classList.remove('active');
    if (index < steps.length) {
      if (index > 0) steps[index - 1].classList.add('done');
      steps[index].classList.add('active');
      index += 1;
      setTimeout(tick, 1000);
    } else {
      steps[steps.length - 1].classList.remove('active');
      steps[steps.length - 1].classList.add('done');
      setTimeout(() => { location.href = '说话人确认.html'; }, 900);
    }
  };
  setTimeout(tick, 400);
}

/* ---------- 说话人确认 ---------- */
let renameTarget = null;

function initSpeakers() {
  document.querySelectorAll('[data-rename]').forEach((button) => {
    button.addEventListener('click', () => {
      renameTarget = document.getElementById(button.dataset.rename);
      openDialog('rename-dialog');
    });
  });
  document.querySelectorAll('.rename-option').forEach((option) => {
    option.addEventListener('click', () => {
      if (!renameTarget) return;
      const nameEl = renameTarget.querySelector('.speaker-name h2');
      nameEl.textContent = option.dataset.name;
      nameEl.classList.remove('pending');
      closeDialog('rename-dialog');
      toast(`已改为「${option.dataset.name}」`);
    });
  });
}

/* ---------- 设置 ---------- */
function initSettings() {
  const switchEl = document.getElementById('voiceprint-switch');
  const panel = document.getElementById('voiceprint-panel');
  if (!switchEl || !panel) return;

  switchEl.addEventListener('click', () => {
    const enabled = switchEl.getAttribute('aria-checked') === 'true';
    openDialog(enabled ? 'disable-dialog' : 'consent-dialog');
  });

  document.getElementById('consent-agree')?.addEventListener('click', () => {
    switchEl.setAttribute('aria-checked', 'true');
    panel.style.display = 'block';
    closeDialog('consent-dialog');
    toast('已开启声纹库（原型演示）');
  });

  document.getElementById('disable-only')?.addEventListener('click', () => {
    switchEl.setAttribute('aria-checked', 'false');
    panel.style.display = 'none';
    closeDialog('disable-dialog');
    toast('已关闭声纹库');
  });

  document.getElementById('disable-delete')?.addEventListener('click', () => {
    switchEl.setAttribute('aria-checked', 'false');
    panel.style.display = 'none';
    closeDialog('disable-dialog');
    toast('已关闭并模拟删除声纹数据');
  });

  document.getElementById('delete-confirm')?.addEventListener('click', () => {
    closeDialog('delete-dialog');
    toast('已模拟彻底删除声纹数据');
  });
}
