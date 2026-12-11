/**
 * CINIFIO OBSIDIAN WEB PLAYER
 * A self-contained HTML5 video player with:
 *  - HLS playback (hls.js) + native Safari HLS
 *  - Server-side MKV remux fallback via hls.php
 *  - Native MP4 playback
 *  - Custom Obsidian Cinema control bar
 * Designed & Developed with ❤️ by Nima Fadaei
 */

export function formatTime(seconds) {
  if (!isFinite(seconds) || seconds < 0) seconds = 0;
  seconds = Math.floor(seconds);
  const h = Math.floor(seconds / 3600);
  const m = Math.floor((seconds % 3600) / 60);
  const s = seconds % 60;
  const mm = String(m).padStart(2, '0');
  const ss = String(s).padStart(2, '0');
  return h > 0 ? `${h}:${mm}:${ss}` : `${mm}:${ss}`;
}

function isNativeHls() {
  const v = document.createElement('video');
  return !!(v.canPlayType && v.canPlayType('application/vnd.apple.mpegurl'));
}

function proxyUrl(rawUrl) {
  if (!rawUrl) return '';
  if (window.location.protocol === 'https:' && rawUrl.startsWith('http://')) {
    return `/stream.php?url=${encodeURIComponent(rawUrl)}`;
  }
  return rawUrl;
}

function detectFormat(url, type) {
  const u = (url || '').toLowerCase();
  const t = (type || '').toLowerCase();
  if (t === 'hls' || t === 'm3u8' || u.endsWith('.m3u8')) return 'hls';
  if (t === 'mkv' || t === 'matroska' || u.endsWith('.mkv')) return 'mkv';
  if (t === 'webm' || u.endsWith('.webm')) return 'webm';
  if (t === 'mp4' || u.endsWith('.mp4') || u.endsWith('.m4v')) return 'mp4';
  // Unknown format: guess from extension, else treat as progressive mp4
  if (/\.(mkv|webm|mp4|m4v|m3u8|ts)(\?|$)/.test(u)) {
    const ext = u.match(/\.(mkv|webm|mp4|m4v|m3u8)(\?|$)/)[1];
    if (ext === 'm3u8') return 'hls';
    return ext;
  }
  return 'mp4';
}

export class CinifioPlayer {
  constructor() {
    this.video = document.getElementById('cinifio-video');
    this.stage = document.getElementById('player-stage');
    this.modal = document.getElementById('player-modal');
    this.hls = null;
    this.sources = [];
    this.activeUrl = '';
    this.activeType = '';
    this.speed = 1;
    this.volume = 1;
    this.muted = false;
    this.seekTime = 10;
    this.isSeeking = false;
    this.hideTimer = null;
    this.retryCount = 0;
    this.onFirstPlay = null;

    this._cacheDom();
    this._bindEvents();
  }

  _cacheDom() {
    const q = (id) => document.getElementById(id);
    this.loading = q('player-loading');
    this.loadingText = q('player-loading-text');
    this.errorBox = q('player-error');
    this.errorTitle = q('player-error-title');
    this.errorDesc = q('player-error-desc');
    this.controls = q('player-controls');
    this.progress = q('player-progress');
    this.buffer = q('player-buffer');
    this.fill = q('player-progress-fill');
    this.seek = q('player-seek');
    this.btnPlay = q('btn-play-toggle');
    this.iconPlay = q('icon-play');
    this.iconPause = q('icon-pause');
    this.btnRewind = q('btn-rewind');
    this.btnForward = q('btn-forward');
    this.btnMute = q('btn-mute');
    this.iconVolume = q('icon-volume');
    this.iconMuted = q('icon-muted');
    this.volumeSlider = q('player-volume');
    this.timeLabel = q('player-time');
    this.btnSpeed = q('btn-speed');
    this.btnQuality = q('btn-quality');
    this.btnPip = q('btn-pip');
    this.btnFullscreen = q('btn-fullscreen');
    this.speedMenu = q('player-speed-menu');
    this.qualityMenu = q('player-quality-menu');
    this.closeBtn = q('player-close-btn');
    this.titleEl = q('player-title');
    this.qualityBadge = q('player-quality');
  }

  _bindEvents() {
    const v = this.video;

    this.btnPlay.addEventListener('click', () => this.togglePlay());
    this.btnRewind.addEventListener('click', () => this.seekBy(-this.seekTime));
    this.btnForward.addEventListener('click', () => this.seekBy(this.seekTime));
    this.btnMute.addEventListener('click', () => this.toggleMute());
    this.volumeSlider.addEventListener('input', (e) => this.setVolume(e.target.value / 100));
    this.btnPip.addEventListener('click', () => this.togglePip());
    this.btnFullscreen.addEventListener('click', () => this.toggleFullscreen());
    this.btnSpeed.addEventListener('click', () => this._toggleMenu(this.speedMenu));
    this.btnQuality.addEventListener('click', () => this._toggleMenu(this.qualityMenu));

    this.seek.addEventListener('input', (e) => {
      const pct = Number(e.target.value) / 1000;
      if (v.duration && isFinite(v.duration)) {
        v.currentTime = pct * v.duration;
        this._updateProgress();
      }
    });

    v.addEventListener('timeupdate', () => this._updateProgress());
    v.addEventListener('progress', () => this._updateBuffer());
    v.addEventListener('durationchange', () => this._updateProgress());
    v.addEventListener('play', () => this._syncPlayState());
    v.addEventListener('pause', () => this._syncPlayState());
    v.addEventListener('volumechange', () => this._syncVolume());
    v.addEventListener('waiting', () => this._showLoading(true));
    v.addEventListener('playing', () => this._showLoading(false));
    v.addEventListener('canplay', () => this._showLoading(false));
    v.addEventListener('ended', () => this._syncPlayState());
    v.addEventListener('error', () => this._handleMediaError());

    // Tap video to toggle controls
    this.stage.addEventListener('click', (e) => {
      if (e.target === this.video || e.target === this.stage) {
        this.toggleControls();
      }
    });

    // Auto-hide controls
    this.stage.addEventListener('mousemove', () => this._wakeControls());
    this.stage.addEventListener('touchstart', () => this._wakeControls());

    // Close
    this.closeBtn.addEventListener('click', () => this.close());

    // Keyboard
    document.addEventListener('keydown', (e) => {
      if (this.modal.classList.contains('hidden')) return;
      switch (e.key) {
        case ' ':
        case 'k':
          e.preventDefault();
          this.togglePlay();
          break;
        case 'ArrowLeft':
          this.seekBy(-this.seekTime);
          break;
        case 'ArrowRight':
          this.seekBy(this.seekTime);
          break;
        case 'ArrowUp':
          e.preventDefault();
          this.setVolume(Math.min(1, this.volume + 0.1));
          break;
        case 'ArrowDown':
          e.preventDefault();
          this.setVolume(Math.max(0, this.volume - 0.1));
          break;
        case 'm':
          this.toggleMute();
          break;
        case 'f':
          this.toggleFullscreen();
          break;
        case 'Escape':
          this.close();
          break;
      }
    });
  }

  _wakeControls() {
    this.controls.classList.add('visible');
    clearTimeout(this.hideTimer);
    this.hideTimer = setTimeout(() => {
      if (!this.video.paused) this.controls.classList.remove('visible');
    }, 3000);
  }

  toggleControls() {
    const isVisible = this.controls.classList.contains('visible');
    if (isVisible) {
      this.controls.classList.remove('visible');
    } else {
      this._wakeControls();
    }
  }

  _showLoading(show) {
    this.loading.classList.toggle('hidden', !show);
  }

  _showError(show, title, desc) {
    this.errorBox.classList.toggle('hidden', !show);
    if (show) {
      if (title) this.errorTitle.textContent = title;
      if (desc) this.errorDesc.textContent = desc;
    }
  }

  _updateProgress() {
    const v = this.video;
    if (!v.duration || !isFinite(v.duration)) {
      this.seek.value = 0;
      this.fill.style.width = '0%';
      this.timeLabel.textContent = `00:00 / 00:00`;
      return;
    }
    const pct = (v.currentTime / v.duration) * 1000;
    this.seek.value = pct;
    this.fill.style.width = `${(v.currentTime / v.duration) * 100}%`;
    this.timeLabel.textContent = `${formatTime(v.currentTime)} / ${formatTime(v.duration)}`;
  }

  _updateBuffer() {
    const v = this.video;
    if (!v.buffered || v.buffered.length === 0 || !v.duration) return;
    const bufferedEnd = v.buffered.end(v.buffered.length - 1);
    this.buffer.style.width = `${Math.min(100, (bufferedEnd / v.duration) * 100)}%`;
  }

  _syncPlayState() {
    const playing = !this.video.paused && !this.video.ended;
    this.iconPlay.style.display = playing ? 'none' : 'block';
    this.iconPause.style.display = playing ? 'block' : 'none';
  }

  _syncVolume() {
    const v = this.video;
    this.muted = v.muted || v.volume === 0;
    this.volume = v.muted ? this.volume : v.volume;
    this.volumeSlider.value = this.muted ? 0 : Math.round(this.volume * 100);
    this.iconVolume.style.display = this.muted ? 'none' : 'block';
    this.iconMuted.style.display = this.muted ? 'block' : 'none';
  }

  togglePlay() {
    if (this.video.paused) {
      this.video.play().catch(() => {});
    } else {
      this.video.pause();
    }
  }

  seekBy(seconds) {
    const v = this.video;
    if (!v.duration || !isFinite(v.duration)) return;
    v.currentTime = Math.max(0, Math.min(v.duration, v.currentTime + seconds));
    this._updateProgress();
  }

  setVolume(vol) {
    this.volume = Math.max(0, Math.min(1, vol));
    this.video.volume = this.volume;
    this.video.muted = this.volume === 0;
    this._syncVolume();
  }

  toggleMute() {
    this.video.muted = !this.video.muted;
    this._syncVolume();
  }

  setSpeed(speed) {
    this.speed = speed;
    this.video.playbackRate = speed;
    this.btnSpeed.textContent = speed === 1 ? '1x' : `${speed}x`;
    this._renderSpeedMenu();
  }

  togglePip() {
    if (document.pictureInPictureEnabled && !document.pictureInPictureElement) {
      this.video.requestPictureInPicture().catch(() => {});
    } else if (document.pictureInPictureElement) {
      document.exitPictureInPicture().catch(() => {});
    }
  }

  toggleFullscreen() {
    if (document.fullscreenElement) {
      document.exitFullscreen().catch(() => {});
    } else {
      this.stage.requestFullscreen().catch(() => {});
    }
  }

  _toggleMenu(menu) {
    const isHidden = menu.classList.contains('hidden');
    this._closeMenus();
    if (isHidden) menu.classList.remove('hidden');
  }

  _closeMenus() {
    this.speedMenu.classList.add('hidden');
    this.qualityMenu.classList.add('hidden');
  }

  _renderSpeedMenu() {
    const speeds = [0.5, 0.75, 1, 1.25, 1.5, 2];
    this.speedMenu.innerHTML = speeds
      .map((s) => `<button class="player-menu-item ${s === this.speed ? 'active' : ''}" data-speed="${s}">${s}x</button>`)
      .join('');
    this.speedMenu.querySelectorAll('[data-speed]').forEach((btn) => {
      btn.addEventListener('click', () => {
        this.setSpeed(Number(btn.dataset.speed));
        this._closeMenus();
      });
    });
  }

  _renderQualityMenu() {
    if (!this.sources || this.sources.length <= 1) {
      this.btnQuality.style.display = 'none';
      return;
    }
    this.btnQuality.style.display = 'flex';
    this.qualityMenu.innerHTML = this.sources
      .map((s) => {
        const isActive = s.url === this.activeUrl;
        return `<button class="player-menu-item ${isActive ? 'active' : ''}" data-url="${encodeURIComponent(s.url)}" data-type="${s.type || ''}">${s.quality || 'HD'}</button>`;
      })
      .join('');
    this.qualityMenu.querySelectorAll('[data-url]').forEach((btn) => {
      btn.addEventListener('click', () => {
        const url = decodeURIComponent(btn.dataset.url);
        const type = btn.dataset.type;
        const wasPaused = this.video.paused;
        const currentTime = this.video.currentTime;
        this._loadSource(url, type).then(() => {
          this.video.currentTime = currentTime;
          if (!wasPaused) this.video.play().catch(() => {});
        });
        this._closeMenus();
      });
    });
  }

  // ------------------------------------------------------------------------
  // Playback loading & strategy
  // ------------------------------------------------------------------------
  async _loadSource(url, type) {
    this.activeUrl = url;
    this.activeType = type;
    this.retryCount = 0;
    this._teardownHls();
    this._showError(false);
    this._showLoading(true);
    this.loadingText.textContent = 'در حال آماده‌سازی پخش...';

    const format = detectFormat(url, type);

    if (format === 'hls') {
      return this._playHls(proxyUrl(url));
    }
    if (format === 'mkv') {
      return this._playMkv(url);
    }
    // mp4 / webm / unknown: native progressive
    return this._playNative(proxyUrl(url));
  }

  _playNative(url) {
    return new Promise((resolve) => {
      this.video.src = url;
      this.video.load();
      const onCanPlay = () => {
        this.video.removeEventListener('canplay', onCanPlay);
        this._showLoading(false);
        this.video.play().catch(() => {});
        resolve(true);
      };
      this.video.addEventListener('canplay', onCanPlay, { once: false });
      // Resolve even if canplay never fires quickly; error handler will catch failures
      setTimeout(() => resolve(true), 1500);
    });
  }

  _playHls(url) {
    return new Promise((resolve) => {
      if (window.Hls && window.Hls.isSupported && !isNativeHls()) {
        this._teardownHls();
        this.hls = new window.Hls({
          enableWorker: true,
          lowLatencyMode: false,
          maxBufferLength: 30,
        });
        this.hls.loadSource(url);
        this.hls.attachMedia(this.video);
        this.hls.on(window.Hls.Events.MANIFEST_PARSED, () => {
          this._showLoading(false);
          this.video.play().catch(() => {});
          resolve(true);
        });
        this.hls.on(window.Hls.Events.ERROR, (evt, data) => {
          if (data.fatal) {
            this._teardownHls();
            this._playNative(url).then(resolve);
          }
        });
      } else if (isNativeHls()) {
        // Safari native HLS
        this._playNative(url).then(resolve);
      } else {
        this._playNative(url).then(resolve);
      }
    });
  }

  _playMkv(rawUrl) {
    return new Promise((resolve) => {
      // Strategy 1: server-side remux to HLS (works on iOS + desktop). Needs ffmpeg on server.
      const hlsUrl = `/hls.php?url=${encodeURIComponent(rawUrl)}`;

      // Strategy 2: native progressive MKV (Chrome / Edge / Android browsers)
      const nativeUrl = proxyUrl(rawUrl);

      const tryNative = () => {
        this._teardownHls();
        this.loadingText.textContent = 'در حال پخش مستقیم...';
        this.video.src = nativeUrl;
        this.video.load();
        const onErr = () => {
          this.video.removeEventListener('error', onErr);
          this._showError(true, 'پخش ویدیو ناموفق بود', 'مرورگر شما قادر به پخش این فرمت نیست. از پخش در VLC یا دانلود مستقیم استفاده کنید.');
          resolve(false);
        };
        this.video.addEventListener('error', onErr, { once: true });
        const onCanPlay = () => {
          this.video.removeEventListener('canplay', onCanPlay);
          this._showLoading(false);
          this.video.play().catch(() => {});
          resolve(true);
        };
        this.video.addEventListener('canplay', onCanPlay, { once: true });
      };

      if (window.Hls && window.Hls.isSupported && !isNativeHls()) {
        // Use hls.js against hls.php
        this._teardownHls();
        this.hls = new window.Hls({
          enableWorker: true,
          maxBufferLength: 30,
        });
        this.hls.loadSource(hlsUrl);
        this.hls.attachMedia(this.video);
        this.hls.on(window.Hls.Events.MANIFEST_PARSED, () => {
          this._showLoading(false);
          this.video.play().catch(() => {});
          resolve(true);
        });
        this.hls.on(window.Hls.Events.ERROR, (evt, data) => {
          if (data.fatal) {
            this._teardownHls();
            tryNative();
          }
        });
      } else if (isNativeHls()) {
        // iOS Safari: native HLS against hls.php
        this.video.src = hlsUrl;
        this.video.load();
        const onErr = () => {
          this.video.removeEventListener('error', onErr);
          tryNative();
        };
        this.video.addEventListener('error', onErr, { once: true });
        const onCanPlay = () => {
          this.video.removeEventListener('canplay', onCanPlay);
          this._showLoading(false);
          this.video.play().catch(() => {});
          resolve(true);
        };
        this.video.addEventListener('canplay', onCanPlay, { once: true });
      } else {
        tryNative();
      }
    });
  }

  _teardownHls() {
    if (this.hls) {
      try {
        this.hls.destroy();
      } catch (e) {}
      this.hls = null;
    }
  }

  _handleMediaError() {
    const v = this.video;
    if (!v.error) return;
    // Only surface a hard error when there is no active HLS handler (hls.js reports its own)
    if (this.hls) return;
    if (v.error.code === MediaError.MEDIA_ERR_SRC_NOT_SUPPORTED || v.error.code === MediaError.MEDIA_ERR_DECODE) {
      this._showError(true, 'فرمت پشتیبانی نمی‌شود', 'مرورگر شما قادر به پخش این فرمت نیست. از پخش در VLC یا دانلود مستقیم استفاده کنید.');
    } else {
      this._showError(true, 'خطا در بارگذاری ویدیو', 'مشکلی در دریافت ویدیو از سرور رخ داد. دوباره تلاش کنید.');
    }
  }

  // ------------------------------------------------------------------------
  // Public API
  // ------------------------------------------------------------------------
  open({ title, quality, sources, activeUrl, activeType }) {
    this.sources = sources || [];
    this.titleEl.textContent = title || 'Cinifio Stream';
    this.qualityBadge.textContent = quality || 'HD';
    this._renderSpeedMenu();
    this._renderQualityMenu();
    this._syncVolume();
    this.modal.classList.remove('hidden');
    this.modal.setAttribute('aria-hidden', 'false');
    this._wakeControls();
    this._loadSource(activeUrl, activeType);
  }

  close() {
    this.video.pause();
    this._teardownHls();
    this.video.removeAttribute('src');
    this.video.load();
    this._showError(false);
    this._closeMenus();
    this.modal.classList.add('hidden');
    this.modal.setAttribute('aria-hidden', 'true');
  }

  setExternalLinks(rawUrl) {
    const noProto = rawUrl.replace(/^https?:\/\//i, '');
    const ids = ['btn-player-vlc', 'btn-player-vlc-meta'];
    const infuseIds = ['btn-player-infuse', 'btn-player-infuse-meta'];
    const dlIds = ['btn-player-download', 'btn-player-download-meta'];
    const copyIds = ['btn-player-copy', 'btn-player-copy-meta'];
    ids.forEach((id) => {
      const el = document.getElementById(id);
      if (el) el.href = `vlc://${noProto}`;
    });
    infuseIds.forEach((id) => {
      const el = document.getElementById(id);
      if (el) el.href = `infuse://${noProto}`;
    });
    dlIds.forEach((id) => {
      const el = document.getElementById(id);
      if (el) el.href = rawUrl;
    });
    copyIds.forEach((id) => {
      const el = document.getElementById(id);
      if (el) {
        el.onclick = () => {
          navigator.clipboard.writeText(rawUrl).then(() => {
            alert('لینک ویدیو کپی شد!');
          }).catch(() => {
            prompt('لینک ویدیو را کپی کنید:', rawUrl);
          });
        };
      }
    });
  }
}
