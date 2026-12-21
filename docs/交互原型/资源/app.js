/*
 * Coda 交互原型共享脚本
 * 仅实现原型状态演示；交互事件 → 状态变更 → 视图更新，与 Compose 单向数据流一致。
 */

const ICONS = {
  back: '<path d="M20 11H7.83l5.59-5.59L12 4l-8 8 8 8 1.41-1.41L7.83 13H20v-2z"/>',
  settings: '<path d="M19.14 12.94c.04-.3.06-.61.06-.94 0-.32-.02-.64-.07-.94l2.03-1.58c.18-.14.23-.41.12-.61l-1.92-3.32c-.12-.22-.37-.29-.59-.22l-2.39.96c-.5-.38-1.03-.7-1.62-.94l-.36-2.54c-.04-.24-.24-.41-.48-.41h-3.84c-.24 0-.43.17-.47.41l-.36 2.54c-.59.24-1.13.57-1.62.94l-2.39-.96c-.22-.08-.47 0-.59.22L2.74 8.87c-.12.21-.08.47.12.61l2.03 1.58c-.05.3-.09.63-.09.94s.02.64.07.94l-2.03 1.58c-.18.14-.23.41-.12.61l1.92 3.32c.12.22.37.29.59.22l2.39-.96c.5.38 1.03.7 1.62.94l.36 2.54c.05.24.24.41.48.41h3.84c.24 0 .44-.17.47-.41l.36-2.54c.59-.24 1.13-.56 1.62-.94l2.39.96c.22.08.47 0 .59-.22l1.92-3.32c.12-.22.07-.47-.12-.61l-2.01-1.58zM12 15.6c-1.98 0-3.6-1.62-3.6-3.6s1.62-3.6 3.6-3.6 3.6 1.62 3.6 3.6-1.62 3.6-3.6 3.6z"/>',
  mic: '<path d="M12 14c1.66 0 3-1.34 3-3V5c0-1.66-1.34-3-3-3S9 3.34 9 5v6c0 1.66 1.34 3 3 3zm5.91-3c-.49 0-.9.36-.98.85C16.52 14.2 14.47 16 12 16s-4.52-1.8-4.93-4.15c-.08-.49-.49-.85-.98-.85-.61 0-1.09.54-1 1.14.49 3 2.89 5.35 5.91 5.78V20c0 .55.45 1 1 1s1-.45 1-1v-2.08c3.02-.43 5.42-2.78 5.91-5.78.1-.6-.39-1.14-1-1.14z"/>',
  play: '<path d="M8 5v14l11-7z"/>',
  check: '<path d="M9 16.17 4.83 12l-1.42 1.41L9 19 21 7l-1.41-1.41z"/>',
  close: '<path d="M19 6.41 17.59 5 12 10.59 6.41 5 5 6.41 10.59 12 5 17.59 6.41 19 12 13.41 17.59 19 19 17.59 13.41 12z"/>',
  chevron: '<path d="M10 6L8.59 7.41 13.17 12l-4.58 4.59L10 18l6-6z"/>',
  download: '<path d="M19 9h-4V3H9v6H5l7 7 7-7zM5 18v2h14v-2H5z"/>',
  delete: '<path d="M6 19c0 1.1.9 2 2 2h8c1.1 0 2-.9 2-2V7H6v12zM19 4h-3.5l-1-1h-5l-1 1H5v2h14V4z"/>',
  dot: '<circle cx="12" cy="12" r="4"/>',
};

/* 各簇的语句样本：拆分时按句勾选 */
const CLUSTER_SENTENCES = {
  'card-a': [
    { t: '00:03', text: '今天主要过一下移动端方案的三个问题。' },
    { t: '00:07', text: '先看端侧模型能不能在真机上跑起来。' },
    { t: '00:14', text: '功耗和发热要一起看，不能只看实时率。' },
    { t: '00:24', text: '我建议 M0 先跑两小时连续录音。' },
    { t: '00:31', text: '纪要的引用校验必须放在客户端。' },
  ],
  'card-b': [
    { t: '00:11', text: '端侧模型能不能跑，得先做真机验证。' },
    { t: '00:18', text: '中低端机可以走云端兜底。' },
    { t: '00:26', text: '机型分级阈值等 M0 压测后再定。' },
    { t: '00:34', text: '导出先做 Word，飞书放到 V1。' },
  ],
  'card-c': [
    { t: '00:45', text: '导出先做 Word，飞书集成放到 V1。' },
    { t: '00:48', text: '复制功能也一起做。' },
    { t: '00:52', text: '那就把决策记下来，下周出结论。' },
    { t: '00:57', text: '我来整理 M0 结论。' },
  ],
};

const FALLBACK_SENTENCES = [
  { t: '00:06', text: '这是一段拆出后的语句样本。' },
  { t: '00:15', text: '用于演示再次拆分时选择语句。' },
  { t: '00:28', text: '真实实现按 segment 拆分。' },
  { t: '00:41', text: '拆出后生成新的待确认说话人。' },
];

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

let toastTimer;
function toast(message) {
  const bar = document.querySelector('.snackbar');
  if (!bar) return;
  bar.textContent = message;
  bar.classList.add('show');
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => bar.classList.remove('show'), 2200);
}

/* 试听 5 秒：事件委托，兼容动态生成的采样块 */
function bindListen() {
  document.addEventListener('click', (event) => {
    const btn = event.target.closest('[data-listen]');
    if (!btn || btn.classList.contains('playing')) return;
    const original = btn.textContent;
    btn.textContent = '播放中…';
    btn.classList.add('playing');
    setTimeout(() => {
      btn.textContent = original;
      btn.classList.remove('playing');
    }, 5000);
  });
}

function initPage() {
  const page = document.body.dataset.page;
  if (page === 'recording') initRecording();
  if (page === 'processing') initProcessing();
  if (page === 'speakers') initSpeakers();
  if (page === 'settings') initSettings();
  if (page === 'voiceprints') initVoiceprints();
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
    for (let i = 0; i < 32; i += 1) {
      const bar = document.createElement('span');
      bar.style.height = `${6 + Math.random() * 40}px`;
      wave.appendChild(bar);
      bars.push(bar);
    }
    setInterval(() => {
      bars.forEach((bar) => {
        if (Math.random() > 0.25) bar.style.height = `${6 + Math.random() * 42}px`;
      });
    }, 240);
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
let nameTarget = null;
let nameMode = 'modify';
let mergeBase = null;
let mergePick = null;
let splitSource = null;

function initSpeakers() {
  document.addEventListener('click', (event) => {
    const editBtn = event.target.closest('[data-edit]');
    if (editBtn) {
      openNameDialog(editBtn);
      return;
    }
    const mergeBtn = event.target.closest('[data-merge]');
    if (mergeBtn) {
      mergeBase = document.getElementById(mergeBtn.dataset.merge);
      mergePick = null;
      renderMerge();
      openDialog('merge-dialog');
      return;
    }
    const splitBtn = event.target.closest('[data-split]');
    if (splitBtn) openSplit(splitBtn.dataset.split);
  });

  document.querySelectorAll('[data-fill]').forEach((chip) => {
    chip.addEventListener('click', () => {
      document.getElementById('name-input').value = chip.dataset.fill;
    });
  });

  document.getElementById('name-confirm')?.addEventListener('click', confirmName);
  document.getElementById('merge-confirm')?.addEventListener('click', confirmMerge);
  document.getElementById('split-confirm')?.addEventListener('click', confirmSplit);
  document.getElementById('split-list')?.addEventListener('change', updateSplitCount);
  updatePendingNotice();
}

function openNameDialog(btn) {
  nameTarget = document.getElementById(btn.dataset.edit);
  nameMode = btn.dataset.mode === 'bind' ? 'bind' : 'modify';
  const titleEl = document.getElementById('name-dialog-title');
  const hintEl = document.getElementById('name-dialog-hint');
  const input = document.getElementById('name-input');
  titleEl.textContent = nameMode === 'bind' ? '绑定声纹' : '修改姓名';
  hintEl.textContent = nameMode === 'bind'
    ? '输入姓名后，本场纪要使用该名字。声纹库已开启，确认后会为该说话人创建声纹库记录。'
    : '输入或选择姓名。声纹库已开启，确认后会把该说话人的声纹样本更新到本机加密声纹库。';
  const current = nameTarget.querySelector('.speaker-name h2');
  input.value = current.textContent.trim() === '待确认' ? '' : current.textContent.trim();
  openDialog('name-dialog');
  setTimeout(() => input.focus(), 60);
}

function confirmName() {
  if (!nameTarget) return;
  const value = document.getElementById('name-input').value.trim();
  if (!value) {
    toast('请输入姓名');
    return;
  }
  const nameEl = nameTarget.querySelector('.speaker-name h2');
  nameEl.textContent = value;
  nameEl.classList.remove('pending');
  const nameRow = nameTarget.querySelector('.speaker-name');
  let badge = nameRow.querySelector('.badge');
  if (!badge) {
    badge = document.createElement('span');
    badge.className = 'badge';
    nameRow.appendChild(badge);
  }
  badge.textContent = nameMode === 'bind' ? '已绑定声纹' : '已更新声纹';
  closeDialog('name-dialog');
  updatePendingNotice();
  toast(nameMode === 'bind' ? '已绑定并创建声纹记录（原型演示）' : '姓名与声纹库已更新（原型演示）');
}

function confirmMerge() {
  if (!mergeBase || !mergePick) {
    toast('请选择要合并的说话人');
    return;
  }
  const baseName = mergeBase.querySelector('.speaker-name h2').textContent.trim();
  const pickName = mergePick.querySelector('.speaker-name h2').textContent.trim();
  mergePick.remove();
  closeDialog('merge-dialog');
  updatePendingNotice();
  toast(`已将「${pickName}」并入「${baseName}」（原型演示）`);
}

function cardInfo(card) {
  return {
    name: card.querySelector('.speaker-name h2').textContent.trim(),
    sub: card.querySelector('.speaker-sub').textContent.trim(),
  };
}

function sampleHtml(card) {
  const info = cardInfo(card);
  const parts = info.sub.split(' · ');
  return `
    <div class="merge-sample">
      <div class="voice-avatar">
        <span class="vr vr1"></span><span class="vr vr2"></span><span class="vr vr3"></span>
        <b>${info.name.slice(0, 1)}</b>
      </div>
      <div class="ms-body">
        <div class="ms-title">${info.name}</div>
        <div class="ms-meta">${parts.slice(0, 2).join(' · ')}</div>
        <button class="btn btn--text listen-btn" data-listen style="width:auto;padding:0;height:32px">试听 5 秒</button>
      </div>
    </div>`;
}

function renderMerge() {
  const baseBox = document.getElementById('merge-base');
  const targetBox = document.getElementById('merge-target');
  const picksBox = document.getElementById('merge-picks');
  if (!baseBox || !picksBox || !targetBox) return;

  baseBox.innerHTML = sampleHtml(mergeBase);
  picksBox.innerHTML = '';
  targetBox.innerHTML = '';

  const others = [...document.querySelectorAll('.speaker-card')].filter((card) => card !== mergeBase);
  others.forEach((card) => {
    const info = cardInfo(card);
    const button = document.createElement('button');
    button.className = 'merge-pick';
    button.innerHTML = `<span class="mp-name">${info.name}</span><span class="mp-meta">${info.sub}</span>`;
    button.addEventListener('click', () => {
      mergePick = card;
      picksBox.querySelectorAll('.merge-pick').forEach((item) => item.classList.toggle('selected', item === button));
      targetBox.innerHTML = sampleHtml(card);
    });
    picksBox.appendChild(button);
  });

  const first = picksBox.querySelector('.merge-pick');
  if (first) {
    first.click();
  } else {
    targetBox.innerHTML = '<p class="body-small muted" style="margin:8px 0 0">没有其他可合并的说话人</p>';
  }
}

/* 拆分：勾选簇内语句 → 生成新的待确认簇 */
function openSplit(cardId) {
  splitSource = document.getElementById(cardId);
  if (!splitSource) return;
  const sentences = CLUSTER_SENTENCES[cardId] || FALLBACK_SENTENCES;
  const list = document.getElementById('split-list');
  list.innerHTML = sentences.map((sentence, index) => `
    <div class="split-item">
      <input type="checkbox" value="${index}" aria-label="选择 ${sentence.t} 的语句">
      <div class="si-body">
        <span class="ts-chip">${sentence.t}</span>
        <span class="si-text">${sentence.text}</span>
      </div>
      <button class="btn btn--text listen-btn" data-listen>试听</button>
    </div>`).join('');
  document.getElementById('split-count').textContent = '已选 0 句';
  openDialog('split-dialog');
}

function updateSplitCount() {
  const boxes = [...document.querySelectorAll('#split-list input[type="checkbox"]')];
  const checked = boxes.filter((box) => box.checked).length;
  const label = document.getElementById('split-count');
  if (label) label.textContent = `已选 ${checked} / ${boxes.length} 句`;
}

function confirmSplit() {
  if (!splitSource) return;
  const boxes = [...document.querySelectorAll('#split-list input[type="checkbox"]')];
  const checked = boxes.filter((box) => box.checked).length;
  if (checked === 0) {
    toast('请勾选要拆出的语句');
    return;
  }
  if (checked === boxes.length) {
    toast('至少要保留 1 句在原说话人');
    return;
  }

  const label = nextLabel();
  const id = `card-split-${Date.now()}`;
  splitSource.insertAdjacentHTML('afterend', newClusterCard(id, label, checked));

  const subEl = splitSource.querySelector('.speaker-sub');
  const parts = subEl.textContent.split(' · ');
  const total = parseInt(parts[2], 10);
  if (!Number.isNaN(total)) {
    parts[2] = `${Math.max(1, total - checked)} 句`;
    subEl.textContent = parts.join(' · ');
  }

  closeDialog('split-dialog');
  updatePendingNotice();
  toast(`已拆出 ${checked} 句，生成新的待确认说话人 ${label}（原型演示）`);
}

function nextLabel() {
  return String.fromCharCode(65 + document.querySelectorAll('.speaker-card').length);
}

function randomWave() {
  let html = '';
  for (let i = 0; i < 13; i += 1) {
    html += `<i style="height:${4 + Math.round(Math.random() * 12)}px"></i>`;
  }
  return html;
}

function newClusterCard(id, label, sentenceCount) {
  return `
  <div class="card speaker-card" id="${id}">
    <div class="speaker-head">
      <div class="voice-avatar">
        <span class="vr vr1"></span><span class="vr vr2"></span><span class="vr vr3"></span>
        <b>${label}</b>
      </div>
      <div class="speaker-body">
        <div class="speaker-name"><h2 class="pending">待确认</h2></div>
        <div class="speaker-sub">说话人 ${label} · 03:10 · ${sentenceCount} 句</div>
        <div class="speaker-wave"><div class="wave-mini">${randomWave()}</div></div>
      </div>
    </div>
    <p class="speaker-quote">“从原说话人拆出的语音片段（原型演示）。”</p>
    <div class="speaker-actions">
      <button class="btn btn--text listen-btn" data-listen>试听 5 秒</button>
      <button class="btn btn--text" data-edit="${id}" data-mode="bind">绑定声纹</button>
      <button class="btn btn--text" data-merge="${id}">合并</button>
      <button class="btn btn--text" data-split="${id}">拆分</button>
    </div>
  </div>`;
}

function updatePendingNotice() {
  const pending = [...document.querySelectorAll('.speaker-card')]
    .filter((card) => card.querySelector('.speaker-name h2').classList.contains('pending')).length;
  const notice = document.querySelector('.pending-notice');
  if (!notice) return;
  if (pending > 0) {
    notice.textContent = `还有 ${pending} 位发言人待确认，将使用默认标签`;
    notice.style.display = 'block';
  } else {
    notice.style.display = 'none';
  }
}

/* ---------- 设置 ---------- */
const PICKERS = {
  model: { title: '纪要模型', valueId: 'model-value', options: ['DeepSeek', '豆包', '通义'] },
  exportFormat: { title: '默认导出格式', valueId: 'export-value', options: ['Word', 'Markdown'] },
  retention: {
    title: '音频保留时长',
    valueId: 'retention-value',
    options: ['3 天', '7 天', '14 天', '30 天', '60 天', '90 天'],
  },
  appearance: { title: '外观', valueId: 'appearance-value', options: ['跟随系统', '浅色', '深色'] },
};

function initSettings() {
  const switchEl = document.getElementById('voiceprint-switch');
  const panel = document.getElementById('voiceprint-panel');
  if (switchEl && panel) {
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

  initAudioCleanup();

  document.querySelectorAll('[data-pick]').forEach((row) => {
    row.addEventListener('click', () => openPicker(row.dataset.pick));
  });
}

function initAudioCleanup() {
  const state = { meetings: 42, size: '1.24 GB' };
  const usageEl = document.getElementById('audio-usage');
  const cleanButton = document.getElementById('clean-audio-button');
  const meetingsEl = document.getElementById('clean-audio-meetings');
  const sizeEl = document.getElementById('clean-audio-size');

  const render = () => {
    const hasAudio = state.meetings > 0;
    if (usageEl) {
      usageEl.textContent = hasAudio
        ? `音频占用：${state.meetings} 场会议 · 约 ${state.size}`
        : '音频占用：当前没有保存的原始音频';
    }
    if (cleanButton) {
      cleanButton.disabled = !hasAudio;
      cleanButton.textContent = hasAudio ? '清理全部音频' : '暂无音频可清理';
    }
    if (meetingsEl) meetingsEl.textContent = String(state.meetings);
    if (sizeEl) sizeEl.textContent = state.size;
  };

  document.getElementById('clean-audio-confirm')?.addEventListener('click', () => {
    if (state.meetings === 0) return;
    state.meetings = 0;
    state.size = '0 B';
    render();
    closeDialog('clean-audio-dialog');
    toast('已清理全部原始音频（原型演示）');
  });

  render();
}

function openPicker(key) {
  const config = PICKERS[key];
  if (!config) return;
  const valueEl = document.getElementById(config.valueId);
  const current = valueEl ? valueEl.textContent.trim() : '';
  document.getElementById('pick-title').textContent = config.title;
  const list = document.getElementById('pick-list');
  list.innerHTML = '';
  config.options.forEach((option) => {
    const button = document.createElement('button');
    button.className = 'pick-option' + (option === current ? ' selected' : '');
    button.innerHTML = `<span>${option}</span><span class="pick-check" data-icon="check"></span>`;
    button.addEventListener('click', () => {
      if (valueEl) valueEl.textContent = option;
      closeDialog('pick-dialog');
      toast(`已设置${config.title}：${option}`);
    });
    list.appendChild(button);
  });
  injectIcons();
  openDialog('pick-dialog');
}

/* ---------- 声纹库管理 ---------- */
function initVoiceprints() {
  let renameTarget = null;
  let deleteTarget = null;

  document.querySelectorAll('[data-vp-rename]').forEach((btn) => {
    btn.addEventListener('click', () => {
      renameTarget = document.getElementById(btn.dataset.vpRename);
      const input = document.getElementById('vp-name-input');
      input.value = renameTarget.querySelector('.vp-name').textContent.trim();
      openDialog('vp-rename-dialog');
      setTimeout(() => input.focus(), 60);
    });
  });

  document.getElementById('vp-rename-confirm')?.addEventListener('click', () => {
    if (!renameTarget) return;
    const value = document.getElementById('vp-name-input').value.trim();
    if (!value) {
      toast('请输入姓名');
      return;
    }
    renameTarget.querySelector('.vp-name').textContent = value;
    closeDialog('vp-rename-dialog');
    toast('已更新声纹库姓名（原型演示）');
  });

  document.querySelectorAll('[data-vp-delete]').forEach((btn) => {
    btn.addEventListener('click', () => {
      deleteTarget = document.getElementById(btn.dataset.vpDelete);
      openDialog('vp-delete-dialog');
    });
  });

  document.getElementById('vp-delete-confirm')?.addEventListener('click', () => {
    if (deleteTarget) {
      deleteTarget.remove();
      deleteTarget = null;
      updateVpSummary();
    }
    closeDialog('vp-delete-dialog');
    toast('已删除该说话人的声纹记录（原型演示）');
  });

  document.getElementById('vp-clear-confirm')?.addEventListener('click', () => {
    document.querySelectorAll('.vp-item').forEach((item) => item.remove());
    updateVpSummary();
    closeDialog('vp-clear-dialog');
    toast('已彻底删除全部声纹数据（原型演示）');
  });
}

function updateVpSummary() {
  const items = document.querySelectorAll('.vp-item');
  const empty = document.getElementById('vp-empty');
  const count = document.getElementById('vp-count');
  if (empty) empty.style.display = items.length ? 'none' : 'block';
  if (count) count.textContent = `${items.length} 位说话人`;
}
