/**
 * CINIFIO PWA / WEB CORE LOGIC
 * Designed & Developed with ❤️ by Nima Fadaei
 * Full Android Feature Parity: Real API Search, Pagination, Infinite Scroll, Series Seasons & Episodes
 */

import { CinifioPlayer } from './player.js';

// ==========================================================================
// 1. CONFIGURATION & CONSTANTS
// ==========================================================================
const API_KEY = "4F5A9C3D9A86FA54EACEDDD635185";

// Rich Curated Fallback Catalog for Instant First-Paint & Offline Mode
const FALLBACK_MOVIES = [
  {
    id: 35424,
    type: "movie",
    title: "At Work (در حال کار)",
    description: "عکاسی موفق همه چیز خود را رها می‌کند تا زندگی‌اش را وقف نویسندگی کند ولی در مسیر دنبال کردن اشتیاق حقیقی‌اش، با دشواری‌های مالی و چالش‌های شخصی زیادی روبرو می‌شود و...",
    year: 2025,
    imdb: 6.7,
    duration: "92 min",
    image: "https://server-hi-speed-iran.info/uploads/cache/poster_thumb/uploads/jpg/a8154c74c9c3c813f459d1af31e53480.jpg",
    cover: "https://server-hi-speed-iran.info/uploads/cache/cover_thumb/uploads/jpg/ae66ec051b096e7dbbf0b65b3204f336.jpg",
    genres: [{ id: 10, title: "درام" }, { id: 11, title: "زندگی نامه" }],
    country: [{ id: 8, title: "فرانسه" }],
    sources: [
      { id: 1, quality: "1080p Full HD", type: "mp4", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4" },
      { id: 2, quality: "720p HD", type: "mp4", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4" },
      { id: 3, quality: "480p SD", type: "mp4", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4" }
    ]
  },
  {
    id: 35423,
    type: "movie",
    title: "The Hedgehog (خارپشت)",
    description: "ژو ژنگ نوجوانی با لکنت زبان و روحیه‌ای شورشی، زندگی سختی را در خانه و مدرسه تجربه می‌کند. زندگی ژو زمانی تغییر می‌کند که عمویش که از بیماری روانی رنج می‌برد، وارد خانه‌شان می‌شود...",
    year: 2024,
    imdb: 6.6,
    duration: "104 min",
    image: "https://server-hi-speed-iran.info/uploads/cache/poster_thumb/uploads/jpg/784d956fee9587d4a50a4dcb3ce76ff5.jpg",
    cover: "https://server-hi-speed-iran.info/uploads/cache/cover_thumb/uploads/jpg/ecfe10c7101f681810d3f29c93cabca6.jpg",
    genres: [{ id: 9, title: "خانوادگی" }, { id: 10, title: "درام" }, { id: 13, title: "کمدی" }],
    country: [{ id: 6, title: "چین" }],
    sources: [
      { id: 4, quality: "1080p زیرنویس", type: "mp4", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4" },
      { id: 5, quality: "720p زیرنویس", type: "mp4", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4" }
    ]
  },
  {
    id: 35422,
    type: "movie",
    title: "Echoes of Tomorrow (پژواک‌های فردا)",
    description: "در چهار داستان علمی‌تخیلی تفکربرانگیز، انسان‌ها با خاطرات دست‌کاری‌شده، عشق ممنوعه، طول عمر مصنوعی و قدرت‌های خارق‌العاده روبرو می‌شوند...",
    year: 2026,
    imdb: 7.4,
    duration: "115 min",
    image: "https://server-hi-speed-iran.info/uploads/cache/poster_thumb/uploads/jpg/0d721578c3f0398d3e0ec38a08dd42eb.jpg",
    cover: "https://server-hi-speed-iran.info/uploads/cache/cover_thumb/uploads/jpg/b3820f25897197d3bf1ea36bfd1f384b.jpg",
    genres: [{ id: 19, title: "علمی تخیلی" }, { id: 10, title: "درام" }],
    country: [{ id: 1, title: "امریکا" }],
    sources: [
      { id: 6, quality: "4K Ultra HD", type: "mp4", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4" },
      { id: 7, quality: "1080p Full HD", type: "mp4", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4" }
    ]
  },
  {
    id: 35420,
    type: "movie",
    title: "Gladiator II (گلادیاتور ۲)",
    description: "سال‌ها پس از مرگ ماکسیموس، لوسیوس وارد کولوسئوم می‌شود تا برای آزادی و افتخار رم مبارزه کند و انتقام خود را از امپراتوری ظالم بگیرد...",
    year: 2024,
    imdb: 7.0,
    duration: "148 min",
    image: "https://images.unsplash.com/photo-1536440136628-849c177e76a1?w=600&auto=format&fit=crop&q=80",
    cover: "https://images.unsplash.com/photo-1489599849927-2ee91cede3ba?w=1200&auto=format&fit=crop&q=80",
    genres: [{ id: 15, title: "اکشن" }, { id: 10, title: "درام" }, { id: 25, title: "تاریخی" }],
    country: [{ id: 1, title: "امریکا" }],
    sources: [
      { id: 8, quality: "1080p دوبله اختصاصی", type: "mp4", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4" }
    ]
  }
];

const FALLBACK_SERIES = [
  {
    id: 28518,
    type: "serie",
    title: "The New Adventures of Batman (ماجراهای بتمن)",
    description: "ماجراهای جدید بتمن و رابین در شهر گاتهام؛ در حالی که بتمن با ابرشرورهای خطرناکی چون جوکر، پنگوئن و آقای فریز می‌جنگد، متحدان جدیدی نیز به او می‌پیوندند...",
    year: 1997,
    imdb: 8.5,
    duration: "Series",
    image: "https://server-hi-speed-iran.info/uploads/cache/poster_thumb/uploads/jpg/a59684987cc5df6ec35417999e41a9b4.jpg",
    cover: "https://server-hi-speed-iran.info/uploads/cache/cover_thumb/uploads/jpg/3e6e993fa0030c785ab8c260bc62fbbe.jpg",
    genres: [{ id: 15, title: "اکشن" }, { id: 14, title: "جنایی" }, { id: 16, title: "انیمیشن" }],
    country: [{ id: 1, title: "امریکا" }],
    seasons: [
      {
        id: 1,
        title: "فصل اول",
        episodes: [
          { id: 101, title: "قسمت ۱: شوالیه‌های تاریکی", image: "https://server-hi-speed-iran.info/uploads/cache/poster_thumb/uploads/jpg/a59684987cc5df6ec35417999e41a9b4.jpg", sources: [{ quality: "1080p HD", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4" }] },
          { id: 102, title: "قسمت ۲: طلوع جوکر", image: "https://server-hi-speed-iran.info/uploads/cache/poster_thumb/uploads/jpg/a59684987cc5df6ec35417999e41a9b4.jpg", sources: [{ quality: "1080p HD", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4" }] }
        ]
      }
    ]
  },
  {
    id: 201,
    type: "serie",
    title: "Dune: Prophecy (پیشگویی تلماسه)",
    description: "روایت ده هزار سال پیش از صعود پل اتریدیز؛ این سریال خواهران هارکونن را دنبال می‌کند که با نیروهایی که آینده بشریت را تهدید می‌کنند می‌جنگند و فرقه افسانه‌ای بن جزریت را پایه‌گذاری می‌کنند...",
    year: 2024,
    imdb: 8.2,
    duration: "Series",
    image: "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=600&auto=format&fit=crop&q=80",
    cover: "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=1200&auto=format&fit=crop&q=80",
    genres: [{ id: 19, title: "علمی تخیلی" }, { id: 10, title: "درام" }, { id: 15, title: "اکشن" }],
    country: [{ id: 1, title: "امریکا" }],
    seasons: [
      {
        id: 1,
        title: "فصل اول",
        episodes: [
          { id: 201, title: "قسمت ۱: دست پنهان", image: "https://images.unsplash.com/photo-1534447677768-be436bb09401?w=400&auto=format&fit=crop&q=80", sources: [{ quality: "1080p", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4" }] },
          { id: 202, title: "قسمت ۲: دو خواهر", image: "https://images.unsplash.com/photo-1518709268805-4e9042af9f23?w=400&auto=format&fit=crop&q=80", sources: [{ quality: "1080p", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4" }] }
        ]
      }
    ]
  },
  {
    id: 202,
    type: "serie",
    title: "The Penguin (پنگوئن)",
    description: "پس از وقایع بتمن، آزوالد کابلپات ملقب به پنگوئن تلاش می‌کند تا کنترل دنیای زیرزمینی جرم و جنایت شهر گاتهام را به دست بگیرد...",
    year: 2024,
    imdb: 8.8,
    duration: "Series",
    image: "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=600&auto=format&fit=crop&q=80",
    cover: "https://images.unsplash.com/photo-1478760329108-5c3ed9d495a0?w=1200&auto=format&fit=crop&q=80",
    genres: [{ id: 14, title: "جنایی" }, { id: 10, title: "درام" }],
    country: [{ id: 1, title: "امریکا" }],
    seasons: [
      {
        id: 1,
        title: "فصل اول",
        episodes: [
          { id: 301, title: "قسمت ۱: بعد از ساعات اداری", image: "https://images.unsplash.com/photo-1509198397868-475647b2a1e5?w=400&auto=format&fit=crop&q=80", sources: [{ quality: "1080p", url: "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4" }] }
        ]
      }
    ]
  }
];

// ==========================================================================
// 2. STATE MANAGEMENT
// ==========================================================================
let currentTab = 'movies';
let currentLang = localStorage.getItem('cinifio_lang') || 'fa';

// Movies State
let moviesList = [];
let moviePage = 0;
let movieSubTab = 'created'; // 'created' (All), 'imdb' (Top Rated), 'year' (By Year)
let activeMovieGenreId = 0;
let isMoviesLoading = false;
let isMoviesLoadingMore = false;
let canLoadMoreMovies = true;

// Series State
let seriesList = [];
let seriesPage = 0;
let seriesSubTab = 'created';
let activeSeriesGenreId = 0;
let isSeriesLoading = false;
let isSeriesLoadingMore = false;
let canLoadMoreSeries = true;

// Genres & Shared State
let genresList = [];
let favorites = JSON.parse(localStorage.getItem('cinifio_favorites') || '[]');

// Countries State (for country filter parity)
let countriesList = [];
let activeMovieCountryId = 0;
let activeSeriesCountryId = 0;

// Settings State
let fontScale = parseFloat(localStorage.getItem('cinifio_font_scale') || '1');
let seekTime = parseInt(localStorage.getItem('cinifio_seek_time') || '10', 10);

// Search State
let searchResults = [];
let searchQuery = '';
let searchCategory = 'all'; // 'all', 'movie', 'serie'
let isSearching = false;
let searchDebounceTimer = null;

// Modal & Player Active Items
let currentActiveItem = null;
let currentActiveSeasonIdx = 0;
let isLoadingSeasons = false;

// DOM Elements
const mainContent = document.getElementById('main-content');
const contentScroll = document.querySelector('.content-scroll');
const clapperLoader = document.getElementById('clapper-loader');
const detailsModal = document.getElementById('details-modal');
const modalContent = document.getElementById('modal-content');
const modalCloseBtn = document.getElementById('modal-close-btn');
const playerModal = document.getElementById('player-modal');
const btnLangToggle = document.getElementById('btn-lang-toggle');
const langIndicator = document.getElementById('lang-indicator');
const btnIosInstall = document.getElementById('btn-ios-install');
const iosGuideSheet = document.getElementById('ios-guide-sheet');
const closeIosSheet = document.getElementById('close-ios-sheet');
const btnGotIt = document.getElementById('btn-got-it');
const dockButtons = document.querySelectorAll('.dock-btn');

// Obsidian Cinema Web Player
const player = new CinifioPlayer();

// ==========================================================================
// 3. BULLETPROOF API FETCHING
// ==========================================================================
async function fetchApi(endpoint) {
  // Normalize: upstream API requires a trailing slash (else it 302-redirects)
  let cleanEndpoint = endpoint.replace(/^\/+/, '').trim();
  if (!/\/$/.test(cleanEndpoint)) cleanEndpoint += '/';

  // 1. Preferred: same-origin PHP proxy (cPanel). No CORS, follows upstream fallbacks.
  const attempts = [
    `/api.php?endpoint=${encodeURIComponent(cleanEndpoint)}`,
    `/api/${cleanEndpoint}`
  ];

  for (const url of attempts) {
    try {
      const controller = new AbortController();
      const timeoutId = setTimeout(() => controller.abort(), 15000);
      const res = await fetch(url, {
        headers: { 'Accept': 'application/json' },
        signal: controller.signal
      });
      clearTimeout(timeoutId);

      if (res.ok) {
        const text = await res.text();
        // Ignore raw PHP source (dev server) or HTML error pages
        if (text.startsWith('<?php') || /^\s*<!DOCTYPE/i.test(text) || /^\s*<html/i.test(text)) {
          continue;
        }
        const data = JSON.parse(text);
        if (data && !data.error) {
          return data;
        }
      }
    } catch (e) {
      // continue
    }
  }

  // 2. Fallback: public CORS relay against each upstream candidate (local dev / strict hosts)
  const upstreams = [
    'https://server-hi-speed-iran.info',
    'https://hostinnegar.com',
    'https://windowsdiba.info'
  ];
  for (const upstream of upstreams) {
    try {
      const directUrl = `${upstream}/api/${cleanEndpoint}`;
      const proxyUrl = `https://api.allorigins.win/raw?url=${encodeURIComponent(directUrl)}`;
      const res = await fetch(proxyUrl);
      if (res.ok) {
        const data = await res.json();
        if (data && !data.error) return data;
      }
    } catch (e) {
      // continue
    }
  }

  throw new Error(`Failed to fetch from ${endpoint}`);
}

// ==========================================================================
// 4. DATA LOADERS (MOVIES, SERIES, GENRES)
// ==========================================================================
async function loadGenres() {
  try {
    const data = await fetchApi(`genre/all/${API_KEY}`);
    if (Array.isArray(data) && data.length > 0) {
      genresList = [
        { id: 0, title: currentLang === 'fa' ? "همه ژانرها" : "All Genres" },
        ...data
      ];
      return;
    }
  } catch (e) {
    console.warn("Using default genre list:", e);
  }
  genresList = [
    { id: 0, title: currentLang === 'fa' ? "همه ژانرها" : "All Genres" },
    { id: 10, title: currentLang === 'fa' ? "درام" : "Drama" },
    { id: 15, title: currentLang === 'fa' ? "اکشن" : "Action" },
    { id: 19, title: currentLang === 'fa' ? "علمی تخیلی" : "Sci-Fi" },
    { id: 13, title: currentLang === 'fa' ? "کمدی" : "Comedy" },
    { id: 9, title: currentLang === 'fa' ? "خانوادگی" : "Family" },
    { id: 14, title: currentLang === 'fa' ? "جنایی" : "Crime" },
    { id: 16, title: currentLang === 'fa' ? "انیمیشن" : "Animation" }
  ];
}

async function loadCountries() {
  try {
    const data = await fetchApi(`country/all/${API_KEY}/`);
    if (Array.isArray(data) && data.length > 0) {
      countriesList = [
        { id: 0, title: currentLang === 'fa' ? "همه کشورها" : "All Countries" },
        ...data
      ];
      return;
    }
  } catch (e) {
    console.warn("Could not load countries:", e);
  }
  countriesList = [{ id: 0, title: currentLang === 'fa' ? "همه کشورها" : "All Countries" }];
}

async function loadMovies(page = 0, append = false) {
  if (page === 0) {
    isMoviesLoading = true;
    if (!append) showLoader(true);
  } else {
    isMoviesLoadingMore = true;
    updateLoadMoreUi('movies');
  }

  try {
    // Country filter: uses poster/by/filtres/{genreId}/{countryId}/{filterType}/{page}/{KEY}
    const endpoint = activeMovieCountryId === 0
      ? `movie/by/filtres/${activeMovieGenreId}/${movieSubTab}/${page}/${API_KEY}/`
      : `poster/by/filtres/0/${activeMovieCountryId}/${movieSubTab}/${page}/${API_KEY}/`;
    const data = await fetchApi(endpoint);

    if (Array.isArray(data) && data.length > 0) {
      if (append) {
        moviesList = [...moviesList, ...data];
      } else {
        moviesList = data;
      }
      moviePage = page;
      canLoadMoreMovies = (data.length >= 10);
    } else {
      canLoadMoreMovies = false;
      if (!append && moviesList.length === 0) {
        moviesList = FALLBACK_MOVIES;
      }
    }
  } catch (err) {
    console.warn("Movies API fetch notice:", err);
    if (!append && moviesList.length === 0) {
      moviesList = FALLBACK_MOVIES;
    }
    canLoadMoreMovies = false;
  } finally {
    isMoviesLoading = false;
    isMoviesLoadingMore = false;
    showLoader(false);
    if (currentTab === 'movies') {
      renderMoviesView();
    }
  }
}

async function loadSeries(page = 0, append = false) {
  if (page === 0) {
    isSeriesLoading = true;
    if (!append) showLoader(true);
  } else {
    isSeriesLoadingMore = true;
    updateLoadMoreUi('series');
  }

  try {
    // API structure: serie/by/filtres/{genreId}/{filterType}/{page}/{API_KEY}/
    const endpoint = `serie/by/filtres/${activeSeriesGenreId}/${seriesSubTab}/${page}/${API_KEY}/`;
    const data = await fetchApi(endpoint);

    if (Array.isArray(data) && data.length > 0) {
      // Normalize type to 'serie' for all items
      const formatted = data.map(item => ({ ...item, type: 'serie' }));
      if (append) {
        seriesList = [...seriesList, ...formatted];
      } else {
        seriesList = formatted;
      }
      seriesPage = page;
      canLoadMoreSeries = (data.length >= 10);
    } else {
      canLoadMoreSeries = false;
      if (!append && seriesList.length === 0) {
        seriesList = FALLBACK_SERIES;
      }
    }
  } catch (err) {
    console.warn("Series API fetch notice:", err);
    if (!append && seriesList.length === 0) {
      seriesList = FALLBACK_SERIES;
    }
    canLoadMoreSeries = false;
  } finally {
    isSeriesLoading = false;
    isSeriesLoadingMore = false;
    showLoader(false);
    if (currentTab === 'series') {
      renderSeriesView();
    }
  }
}

// ==========================================================================
// 5. LIVE SERVER SEARCH (Matching Android SearchRepository)
// ==========================================================================
async function performLiveSearch(query) {
  const cleanQ = query.trim();
  if (cleanQ.length < 2) {
    searchResults = [];
    isSearching = false;
    renderSearchView();
    return;
  }

  isSearching = true;
  renderSearchView();

  try {
    // Android endpoint: api/search/{encodedQuery}/{API_KEY}/
    const endpoint = `search/${encodeURIComponent(cleanQ)}/${API_KEY}/`;
    const data = await fetchApi(endpoint);

    if (data && Array.isArray(data.posters)) {
      searchResults = data.posters;
    } else if (Array.isArray(data)) {
      searchResults = data;
    } else {
      searchResults = [];
    }
  } catch (err) {
    console.warn("Live search error:", err);
    // Local fallback search across already loaded items
    const allKnown = [...moviesList, ...seriesList, ...FALLBACK_MOVIES, ...FALLBACK_SERIES];
    searchResults = allKnown.filter(item => {
      const matchTitle = item.title && item.title.toLowerCase().includes(cleanQ.toLowerCase());
      const matchDesc = item.description && item.description.toLowerCase().includes(cleanQ.toLowerCase());
      return matchTitle || matchDesc;
    });
  } finally {
    isSearching = false;
    renderSearchView();
  }
}

// ==========================================================================
// 6. VIEW RENDERING
// ==========================================================================
function renderCurrentTab() {
  contentScroll.scrollTo({ top: 0, behavior: 'smooth' });

  // Update Dock active state
  dockButtons.forEach(btn => {
    btn.classList.toggle('active', btn.dataset.tab === currentTab);
  });

  switch (currentTab) {
    case 'movies':
      renderMoviesView();
      break;
    case 'series':
      renderSeriesView();
      break;
    case 'search':
      renderSearchView();
      break;
    case 'favorites':
      renderFavoritesView();
      break;
    case 'about':
      renderAboutView();
      break;
    case 'settings':
      renderSettingsView();
      break;
  }
}

// --- MOVIES VIEW (With Sub-Tabs, Genres & Infinite Scroll) ---
function renderMoviesView() {
  const spotlight = moviesList[0] || FALLBACK_MOVIES[0];
  const isSpotlightFav = isItemFavorite(spotlight.id, spotlight.type || 'movie');

  let html = `
    <!-- Hero Spotlight Premiere -->
    <div class="hero-spotlight" onclick="window.cinifioOpenDetails(${spotlight.id}, '${spotlight.type || 'movie'}')">
      <img src="${spotlight.cover || spotlight.image}" alt="${spotlight.title}" class="hero-backdrop" loading="eager">
      <div class="hero-scrim"></div>
      <div class="hero-content">
        <div class="hero-badge">
          <svg viewBox="0 0 24 24" width="14" height="14"><path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z" fill="currentColor"/></svg>
          ${currentLang === 'fa' ? 'اکران ویژه سینما' : 'Spotlight Premiere'}
        </div>
        <h1 class="hero-title">${spotlight.title}</h1>
        <div class="hero-meta">
          <span class="rating-chip">★ ${spotlight.imdb ? Number(spotlight.imdb).toFixed(1) : '8.5'}</span>
          <span>${spotlight.year || 2025}</span>
          <span>${spotlight.duration || 'Full HD'}</span>
        </div>
        <div class="hero-actions" onclick="event.stopPropagation()">
          <button class="btn-primary" onclick="window.cinifioPlayFirstSource(${spotlight.id}, '${spotlight.type || 'movie'}')">
            <svg viewBox="0 0 24 24" width="20" height="20"><path d="M8 5v14l11-7z" fill="currentColor"/></svg>
            ${currentLang === 'fa' ? 'تماشا کنید' : 'Watch Now'}
          </button>
          <button class="btn-secondary ${isSpotlightFav ? 'saved' : ''}" onclick="window.cinifioToggleFavorite(${spotlight.id}, '${spotlight.type || 'movie'}')">
            ${isSpotlightFav ? '✓ ' + (currentLang === 'fa' ? 'نشان‌شده' : 'Saved') : '+ ' + (currentLang === 'fa' ? 'علاقه‌مندی' : 'Favorite')}
          </button>
        </div>
      </div>
    </div>

    <!-- Section Content -->
    <div class="section-container">
      <div class="section-header">
        <h2 class="section-title">${currentLang === 'fa' ? 'کاتالوگ فیلم‌ها' : 'Explore Movies'} (${moviesList.length})</h2>
      </div>

      <!-- Secondary Sub-Tab Bar (All, Trending, Top IMDb, Year) matching Android -->
      <div class="subtab-bar">
        <button class="subtab-btn ${movieSubTab === 'created' ? 'active' : ''}" onclick="window.cinifioSelectMovieSubTab('created')">
          ${currentLang === 'fa' ? 'همه' : 'All'}
        </button>
        <button class="subtab-btn ${movieSubTab === 'imdb' ? 'active' : ''}" onclick="window.cinifioSelectMovieSubTab('imdb')">
          ★ ${currentLang === 'fa' ? 'برترین امتیاز' : 'Top IMDb'}
        </button>
        <button class="subtab-btn ${movieSubTab === 'year' ? 'active' : ''}" onclick="window.cinifioSelectMovieSubTab('year')">
          ${currentLang === 'fa' ? 'جدیدترین‌ها' : 'By Year'}
        </button>
      </div>

      <!-- Country Filter (matching Android Country browsing) -->
      <div class="country-filter-row">
        <label class="country-filter-label">
          <svg viewBox="0 0 24 24" width="15" height="15"><path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5S10.62 6.5 12 6.5s2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z" fill="currentColor"/></svg>
          ${currentLang === 'fa' ? 'کشور' : 'Country'}
        </label>
        <select class="country-select" onchange="window.cinifioSelectMovieCountry(this.value)">
          ${countriesList.map(c => `
            <option value="${c.id}" ${activeMovieCountryId === c.id ? 'selected' : ''}>${c.title}</option>
          `).join('')}
        </select>
      </div>

      <!-- Genres Filter Capsules -->
      <div class="filter-capsules">
        ${genresList.map(g => `
          <button class="filter-chip ${activeMovieGenreId === g.id ? 'active' : ''}" onclick="window.cinifioSelectMovieGenre(${g.id})">
            ${g.title}
          </button>
        `).join('')}
      </div>

      <!-- Cards Grid -->
      <div class="cards-grid">
        ${moviesList.map(movie => renderMovieCard(movie, movie.type || 'movie')).join('')}
      </div>

      <!-- Pagination / Load More / Reached End Footer -->
      <div class="load-more-container" id="movies-load-more-box">
        ${canLoadMoreMovies ? `
          <button class="btn-load-more" onclick="window.cinifioLoadMoreMovies()">
            ${isMoviesLoadingMore ? `<div class="inline-spinner"></div>` : `<svg viewBox="0 0 24 24" width="18" height="18"><path d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z" fill="currentColor"/></svg>`}
            <span>${isMoviesLoadingMore ? (currentLang === 'fa' ? 'در حال بارگذاری فیلم‌ها...' : 'Loading movies...') : (currentLang === 'fa' ? 'بارگذاری فیلم‌های بیشتر' : 'Load More Movies')}</span>
          </button>
        ` : `
          <div class="obsidian-caught-up-footer">
            <div class="check-icon">✓</div>
            <p style="font-weight: 700; color: #FFF;">${currentLang === 'fa' ? 'کاتالوگ فیلم‌ها کامل بارگذاری شد' : "You're all caught up!"}</p>
            <p style="font-size: 0.8rem;">${currentLang === 'fa' ? 'تمامی فیلم‌های این بخش در دسترس هستند' : 'All available movies loaded'}</p>
          </div>
        `}
      </div>
    </div>
  `;

  mainContent.innerHTML = html;
}

// --- SERIES VIEW (With Sub-Tabs, Genres & Infinite Scroll) ---
function renderSeriesView() {
  const spotlight = seriesList[0] || FALLBACK_SERIES[0];
  const isSpotlightFav = isItemFavorite(spotlight.id, spotlight.type || 'serie');

  let html = `
    <!-- Hero Spotlight Series -->
    <div class="hero-spotlight" onclick="window.cinifioOpenDetails(${spotlight.id}, '${spotlight.type || 'serie'}')">
      <img src="${spotlight.cover || spotlight.image}" alt="${spotlight.title}" class="hero-backdrop" loading="eager">
      <div class="hero-scrim"></div>
      <div class="hero-content">
        <div class="hero-badge">
          <svg viewBox="0 0 24 24" width="14" height="14"><path d="M21 3H3c-1.1 0-2 .9-2 2v12c0 1.1.9 2 2 2h5v2h8v-2h5c1.1 0 1.99-.9 1.99-2L23 5c0-1.1-.9-2-2-2zm0 14H3V5h18v12z" fill="currentColor"/></svg>
          ${currentLang === 'fa' ? 'سریال برگزیده' : 'Featured Series'}
        </div>
        <h1 class="hero-title">${spotlight.title}</h1>
        <div class="hero-meta">
          <span class="rating-chip">★ ${spotlight.imdb ? Number(spotlight.imdb).toFixed(1) : '8.8'}</span>
          <span>${spotlight.year || 2024}</span>
          <span>${currentLang === 'fa' ? 'سریال اختصاصی' : 'TV Series'}</span>
        </div>
        <div class="hero-actions" onclick="event.stopPropagation()">
          <button class="btn-primary" onclick="window.cinifioOpenDetails(${spotlight.id}, '${spotlight.type || 'serie'}')">
            <svg viewBox="0 0 24 24" width="20" height="20"><path d="M8 5v14l11-7z" fill="currentColor"/></svg>
            ${currentLang === 'fa' ? 'تماشای فصل‌ها' : 'Watch Episodes'}
          </button>
          <button class="btn-secondary ${isSpotlightFav ? 'saved' : ''}" onclick="window.cinifioToggleFavorite(${spotlight.id}, '${spotlight.type || 'serie'}')">
            ${isSpotlightFav ? '✓ ' + (currentLang === 'fa' ? 'نشان‌شده' : 'Saved') : '+ ' + (currentLang === 'fa' ? 'علاقه‌مندی' : 'Favorite')}
          </button>
        </div>
      </div>
    </div>

    <!-- Series Grid -->
    <div class="section-container">
      <div class="section-header">
        <h2 class="section-title">${currentLang === 'fa' ? 'کاتالوگ سریال‌ها' : 'Popular Series'} (${seriesList.length})</h2>
      </div>

      <!-- Secondary Sub-Tab Bar -->
      <div class="subtab-bar">
        <button class="subtab-btn ${seriesSubTab === 'created' ? 'active' : ''}" onclick="window.cinifioSelectSeriesSubTab('created')">
          ${currentLang === 'fa' ? 'همه' : 'All'}
        </button>
        <button class="subtab-btn ${seriesSubTab === 'imdb' ? 'active' : ''}" onclick="window.cinifioSelectSeriesSubTab('imdb')">
          ★ ${currentLang === 'fa' ? 'برترین امتیاز' : 'Top IMDb'}
        </button>
        <button class="subtab-btn ${seriesSubTab === 'year' ? 'active' : ''}" onclick="window.cinifioSelectSeriesSubTab('year')">
          ${currentLang === 'fa' ? 'جدیدترین‌ها' : 'By Year'}
        </button>
      </div>

      <div class="filter-capsules">
        ${genresList.map(g => `
          <button class="filter-chip ${activeSeriesGenreId === g.id ? 'active' : ''}" onclick="window.cinifioSelectSeriesGenre(${g.id})">
            ${g.title}
          </button>
        `).join('')}
      </div>

      <div class="cards-grid">
        ${seriesList.map(series => renderMovieCard(series, 'serie')).join('')}
      </div>

      <!-- Pagination / Load More Footer -->
      <div class="load-more-container" id="series-load-more-box">
        ${canLoadMoreSeries ? `
          <button class="btn-load-more" onclick="window.cinifioLoadMoreSeries()">
            ${isSeriesLoadingMore ? `<div class="inline-spinner"></div>` : `<svg viewBox="0 0 24 24" width="18" height="18"><path d="M19 13h-6v6h-2v-6H5v-2h6V5h2v6h6v2z" fill="currentColor"/></svg>`}
            <span>${isSeriesLoadingMore ? (currentLang === 'fa' ? 'در حال بارگذاری سریال‌ها...' : 'Loading series...') : (currentLang === 'fa' ? 'بارگذاری سریال‌های بیشتر' : 'Load More Series')}</span>
          </button>
        ` : `
          <div class="obsidian-caught-up-footer">
            <div class="check-icon">✓</div>
            <p style="font-weight: 700; color: #FFF;">${currentLang === 'fa' ? 'کاتالوگ سریال‌ها کامل بارگذاری شد' : "You're all caught up!"}</p>
            <p style="font-size: 0.8rem;">${currentLang === 'fa' ? 'تمامی سریال‌های این بخش در دسترس هستند' : 'All available series loaded'}</p>
          </div>
        `}
      </div>
    </div>
  `;

  mainContent.innerHTML = html;
}

// --- CARD RENDERER ---
function renderMovieCard(item, type) {
  const isSeries = (type === 'serie' || type === 'series' || item.type === 'serie' || item.type === 'series');
  const cardType = isSeries ? 'serie' : 'movie';
  const rating = item.imdb ? Number(item.imdb).toFixed(1) : (item.rating ? Number(item.rating).toFixed(1) : '7.5');

  return `
    <div class="bento-card" onclick="window.cinifioOpenDetails(${item.id}, '${cardType}')">
      <div class="card-poster-wrapper">
        <img src="${item.image || item.cover || '/logo.png'}" alt="${item.title}" class="card-poster" loading="lazy" onerror="this.src='/logo.png'">
        <div class="card-rating-badge">★ ${rating}</div>
        <div class="card-quality-badge">${isSeries ? 'SERIES' : '4K UHD'}</div>
      </div>
      <div class="card-info">
        <div class="card-title">${item.title}</div>
        <div class="card-subtitle">${item.year || ''} ${item.duration ? '• ' + item.duration : ''}</div>
      </div>
    </div>
  `;
}

// --- SEARCH VIEW (Real Live API Search) ---
function renderSearchView() {
  const filteredResults = searchResults.filter(item => {
    if (searchCategory === 'all') return true;
    const isSeries = (item.type === 'serie' || item.type === 'series');
    return searchCategory === 'serie' ? isSeries : !isSeries;
  });

  mainContent.innerHTML = `
    <div class="search-container">
      <div class="search-box">
        <svg viewBox="0 0 24 24" width="20" height="20" color="#FFB800"><path d="M15.5 14h-.79l-.28-.27C15.41 12.59 16 11.11 16 9.5 16 5.91 13.09 3 9.5 3S3 5.91 3 9.5 5.91 16 9.5 16c1.61 0 3.09-.59 4.23-1.57l.27.28v.79l5 4.99L20.49 19l-4.99-5zm-6 0C7.01 14 5 11.99 5 9.5S7.01 5 9.5 5 14 7.01 14 9.5 11.99 14 9.5 14z" fill="currentColor"/></svg>
        <input type="text" id="search-input" class="search-input" placeholder="${currentLang === 'fa' ? 'جستجوی هزاران فیلم و سریال در سرور سینما...' : 'Search thousands of movies & series...'}" value="${searchQuery}" autocomplete="off">
        ${searchQuery ? `<button id="search-clear-btn" class="glass-circle-btn" style="width: 26px; height: 26px; font-size: 0.75rem;" onclick="window.cinifioClearSearch()">✕</button>` : ''}
      </div>
    </div>

    <!-- Category Tabs for Search -->
    <div class="search-filter-tabs">
      <button class="search-tab-chip ${searchCategory === 'all' ? 'active' : ''}" onclick="window.cinifioSetSearchCategory('all')">
        ${currentLang === 'fa' ? 'همه نتایج' : 'All'}
      </button>
      <button class="search-tab-chip ${searchCategory === 'movie' ? 'active' : ''}" onclick="window.cinifioSetSearchCategory('movie')">
        ${currentLang === 'fa' ? 'فیلم‌ها' : 'Movies'}
      </button>
      <button class="search-tab-chip ${searchCategory === 'serie' ? 'active' : ''}" onclick="window.cinifioSetSearchCategory('serie')">
        ${currentLang === 'fa' ? 'سریال‌ها' : 'Series'}
      </button>
    </div>

    ${searchQuery.length >= 2 ? `
      <div class="search-status-bar">
        <span>${isSearching ? (currentLang === 'fa' ? 'در حال جستجو در سرور...' : 'Searching server...') : `${filteredResults.length} ${currentLang === 'fa' ? 'مورد یافت شد' : 'items found'}`}</span>
        ${isSearching ? `<div class="inline-spinner"></div>` : ''}
      </div>
    ` : ''}

    <div class="section-container">
      <div id="search-results-grid" class="cards-grid">
        ${searchQuery.length >= 2 ? (
          filteredResults.length > 0 ? (
            filteredResults.map(item => renderMovieCard(item, item.type || 'movie')).join('')
          ) : (
            isSearching ? `
              <div style="grid-column: 1 / -1; text-align: center; padding: 60px 0;">
                <div class="inline-spinner" style="width: 36px; height: 36px; margin: 0 auto 16px auto;"></div>
                <p style="color: var(--amber-primary); font-weight: 700;">${currentLang === 'fa' ? 'در حال استعلام از آرشیو سرور سینیفیو...' : 'Querying Cinifio cinema servers...'}</p>
              </div>
            ` : `
              <div style="grid-column: 1 / -1; text-align: center; padding: 60px 20px; color: #8E98A8;">
                <svg viewBox="0 0 24 24" width="48" height="48" color="#FFB800" style="opacity: 0.5; margin-bottom: 12px;"><path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm1 15h-2v-2h2v2zm0-4h-2V7h2v6z" fill="currentColor"/></svg>
                <p style="font-weight: 700; color: #FFF; font-size: 1.05rem; margin-bottom: 6px;">${currentLang === 'fa' ? 'موردی یافت نشد' : 'No titles found'}</p>
                <p style="font-size: 0.85rem;">${currentLang === 'fa' ? 'نام فیلم یا سریال را به فارسی یا انگلیسی جستجو کنید.' : 'Try searching in Persian or English keywords.'}</p>
              </div>
            `
          )
        ) : (
          // Default popular titles display when search is empty
          [...moviesList, ...seriesList].slice(0, 16).map(item => renderMovieCard(item, item.type || 'movie')).join('')
        )}
      </div>
    </div>
  `;

  // Attach input listener with debounce
  const searchInput = document.getElementById('search-input');
  if (searchInput) {
    searchInput.focus();
    searchInput.setSelectionRange(searchInput.value.length, searchInput.value.length);
    searchInput.addEventListener('input', (e) => {
      searchQuery = e.target.value;
      clearTimeout(searchDebounceTimer);
      searchDebounceTimer = setTimeout(() => {
        performLiveSearch(searchQuery);
      }, 380);
    });
  }
}

// --- FAVORITES VIEW ---
function renderFavoritesView() {
  if (favorites.length === 0) {
    mainContent.innerHTML = `
      <div class="section-container" style="text-align: center; padding-top: 80px;">
        <svg viewBox="0 0 24 24" width="70" height="70" color="#FFB800" style="opacity: 0.6; margin-bottom: 16px;"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="currentColor"/></svg>
        <h2 style="font-size: 1.3rem; margin-bottom: 8px;">${currentLang === 'fa' ? 'لیست علاقه‌مندی‌ها خالی است' : 'No Favorites Yet'}</h2>
        <p style="color: #8E98A8; font-size: 0.9rem; max-width: 320px; margin: 0 auto 24px auto;">
          ${currentLang === 'fa' ? 'فیلم‌ها و سریال‌های مورد علاقه خود را با زدن دکمه نشانک ذخیره کنید تا همیشه در دسترس باشند.' : 'Save your favorite movies and series by tapping the bookmark icon on any title.'}
        </p>
        <button class="btn-primary" onclick="window.cinifioSwitchTab('movies')">
          ${currentLang === 'fa' ? 'مشاهده کاتالوگ فیلم‌ها' : 'Explore Catalog'}
        </button>
      </div>
    `;
    return;
  }

  mainContent.innerHTML = `
    <div class="section-container" style="padding-top: 16px;">
      <div class="section-header">
        <h2 class="section-title">${currentLang === 'fa' ? 'علاقه‌مندی‌های من' : 'My Favorites'} (${favorites.length})</h2>
        <button class="btn-secondary" style="padding: 6px 14px; font-size: 0.75rem;" onclick="window.cinifioClearAllFavorites()">
          ${currentLang === 'fa' ? 'حذف همه' : 'Clear All'}
        </button>
      </div>
      <div class="cards-grid">
        ${favorites.map(item => renderMovieCard(item, item.type || 'movie')).join('')}
      </div>
    </div>
  `;
}

// --- ABOUT VIEW ---
function renderAboutView() {
  mainContent.innerHTML = `
    <div class="section-container">
      <div class="about-hero">
        <img src="/logo.png" alt="Cinifio Logo" class="about-logo">
        <h1 style="font-size: 1.8rem; font-weight: 900; color: #FFB800;">CINIFIO</h1>
        <div class="signature-pill">Made With ❤️by Nima Fadaei</div>
        <p style="color: #8E98A8; font-size: 0.85rem;">Version 2.0.0 • iOS PWA & Web Edition</p>
      </div>

      <!-- Developer Profile: Nima Fadaei -->
      <div class="about-card">
        <div class="about-card-title">${currentLang === 'fa' ? 'توسعه‌دهنده و طراح ارشد' : 'Lead Designer & Developer'}</div>
        <div class="about-card-name">Nima Fadaei (نیما فدائی)</div>
        
        <div class="links-list">
          <a href="https://nimaafadaei.ir/" target="_blank" rel="noopener noreferrer" class="link-row">
            <div class="link-left">
              <div class="link-icon-box">🌐</div>
              <div>
                <div class="link-title">${currentLang === 'fa' ? 'وب‌سایت رسمی' : 'Official Website'}</div>
                <div class="link-sub">nimaafadaei.ir</div>
              </div>
            </div>
            <span>➜</span>
          </a>

          <a href="https://gravatar.com/nimafadaei/" target="_blank" rel="noopener noreferrer" class="link-row">
            <div class="link-left">
              <div class="link-icon-box">👤</div>
              <div>
                <div class="link-title">${currentLang === 'fa' ? 'پروفایل گراواتار' : 'Gravatar Profile'}</div>
                <div class="link-sub">gravatar.com/nimafadaei</div>
              </div>
            </div>
            <span>➜</span>
          </a>

          <a href="https://www.linkedin.com/in/nimafadaei/" target="_blank" rel="noopener noreferrer" class="link-row">
            <div class="link-left">
              <div class="link-icon-box">💼</div>
              <div>
                <div class="link-title">${currentLang === 'fa' ? 'پروفایل لینکدین' : 'LinkedIn Profile'}</div>
                <div class="link-sub">linkedin.com/in/nimafadaei</div>
              </div>
            </div>
            <span>➜</span>
          </a>

          <a href="https://github.com/nimafadaei" target="_blank" rel="noopener noreferrer" class="link-row">
            <div class="link-left">
              <div class="link-icon-box">🐙</div>
              <div>
                <div class="link-title">${currentLang === 'fa' ? 'پروفایل گیت‌هاب' : 'GitHub Profile'}</div>
                <div class="link-sub">github.com/nimafadaei</div>
              </div>
            </div>
            <span>➜</span>
          </a>
        </div>
      </div>

      <!-- Forked Project Card -->
      <div class="about-card">
        <div class="about-card-title">${currentLang === 'fa' ? 'پروژه فورک شده متن‌باز' : 'Forked Open-Source Project'}</div>
        <p style="color: #8E98A8; font-size: 0.85rem; line-height: 1.7; margin: 8px 0 16px 0;">
          ${currentLang === 'fa'
            ? 'سینیفیو (Cinifio) یک پروژه فورک‌شده و ارتقایافته از پروژه متن‌باز CCloud اثر حسین پیرا است که به سیستم دیزاین نئونی ابسیدین، انیمیشن‌های کلاکت، وب‌اپلیکیشن نیتیو PWA برای کاربران iOS و رفع کامل محدودیت‌ها مجهز شده است.'
            : 'Cinifio is an enhanced, modernized fork of the open-source CCloud project by Hossein Pira, upgraded with the Obsidian Cinema design system, PWA iOS full-screen support, and rich streaming experiences.'}
        </p>

        <a href="https://github.com/code3-dev/CCloud" target="_blank" rel="noopener noreferrer" class="link-row">
          <div class="link-left">
            <div class="link-icon-box">⭐</div>
            <div>
              <div class="link-title">Original Repository (CCloud)</div>
              <div class="link-sub">github.com/code3-dev/CCloud</div>
            </div>
          </div>
          <span>➜</span>
        </a>
      </div>

      <div class="footer-love">
        Cinifio Cinema Streaming • 2026<br>
        Made With ❤️by Nima Fadaei
      </div>
    </div>
  `;
}

// --- SETTINGS VIEW (Font size, seek time, language, data) ---
function renderSettingsView() {
  const seekOptions = [10, 20, 30];
  const fontOptions = [
    { value: 0.85, label: currentLang === 'fa' ? 'کوچک' : 'Small' },
    { value: 1, label: currentLang === 'fa' ? 'متوسط' : 'Medium' },
    { value: 1.15, label: currentLang === 'fa' ? 'بزرگ' : 'Large' }
  ];

  mainContent.innerHTML = `
    <div class="section-container settings-container">
      <div class="section-header">
        <h2 class="section-title">${currentLang === 'fa' ? 'تنظیمات' : 'Settings'}</h2>
      </div>

      <div class="settings-group">
        <div class="settings-group-title">${currentLang === 'fa' ? 'ظاهر' : 'Appearance'}</div>

        <div class="settings-row">
          <div>
            <div class="settings-row-title">${currentLang === 'fa' ? 'اندازه فونت' : 'Font Size'}</div>
            <div class="settings-row-sub">${currentLang === 'fa' ? 'اندازه متن کل برنامه' : 'Application-wide text size'}</div>
          </div>
          <div class="settings-segmented">
            ${fontOptions.map(f => `
              <button class="settings-seg-btn ${fontScale === f.value ? 'active' : ''}" onclick="window.cinifioSetFontScale(${f.value})">${f.label}</button>
            `).join('')}
          </div>
        </div>

        <div class="settings-row">
          <div>
            <div class="settings-row-title">${currentLang === 'fa' ? 'زبان برنامه' : 'Language'}</div>
            <div class="settings-row-sub">${currentLang === 'fa' ? 'فارسی / انگلیسی' : 'Persian / English'}</div>
          </div>
          <div class="settings-segmented">
            <button class="settings-seg-btn ${currentLang === 'fa' ? 'active' : ''}" onclick="window.cinifioSetLang('fa')">فارسی</button>
            <button class="settings-seg-btn ${currentLang === 'en' ? 'active' : ''}" onclick="window.cinifioSetLang('en')">English</button>
          </div>
        </div>
      </div>

      <div class="settings-group">
        <div class="settings-group-title">${currentLang === 'fa' ? 'پخش ویدیو' : 'Playback'}</div>

        <div class="settings-row">
          <div>
            <div class="settings-row-title">${currentLang === 'fa' ? 'زمان پرش (جلو/عقب)' : 'Seek Time'}</div>
            <div class="settings-row-sub">${currentLang === 'fa' ? 'میزان پرش با دکمه‌های جلو و عقب' : 'Skip amount for forward/rewind'}</div>
          </div>
          <div class="settings-segmented">
            ${seekOptions.map(s => `
              <button class="settings-seg-btn ${seekTime === s ? 'active' : ''}" onclick="window.cinifioSetSeekTime(${s})">${s}s</button>
            `).join('')}
          </div>
        </div>
      </div>

      <div class="settings-group">
        <div class="settings-group-title">${currentLang === 'fa' ? 'داده‌ها' : 'Data'}</div>

        <div class="settings-row">
          <div>
            <div class="settings-row-title">${currentLang === 'fa' ? 'نشانک‌ها' : 'Favorites'}</div>
            <div class="settings-row-sub">${favorites.length} ${currentLang === 'fa' ? 'مورد ذخیره شده' : 'saved items'}</div>
          </div>
          <button class="btn-secondary" style="padding: 9px 16px; font-size: 0.8rem;" onclick="window.cinifioClearAllFavorites()">
            ${currentLang === 'fa' ? 'پاک کردن نشانک‌ها' : 'Clear Favorites'}
          </button>
        </div>
      </div>

      <div class="settings-footer">
        <div class="signature-pill">Made With ❤️by Nima Fadaei</div>
        <p style="color: var(--text-muted); font-size: 0.8rem;">Cinifio Web & iOS PWA • v2.1.0</p>
      </div>
    </div>
  `;
}

window.cinifioSetFontScale = function(scale) {
  fontScale = scale;
  localStorage.setItem('cinifio_font_scale', String(scale));
  applyFontScale();
  renderSettingsView();
};

window.cinifioSetSeekTime = function(seconds) {
  seekTime = seconds;
  localStorage.setItem('cinifio_seek_time', String(seconds));
  if (player) player.seekTime = seconds;
  renderSettingsView();
};

window.cinifioSetLang = function(lang) {
  applyLanguage(lang);
  renderCurrentTab();
};

function applyFontScale() {
  document.documentElement.style.fontSize = `${16 * fontScale}px`;
}

// ==========================================================================
// 7. DETAILS MODAL & SEASONS FETCHING (SINGLE MOVIE / SERIES)
// ==========================================================================
window.cinifioOpenDetails = async function(id, type) {
  const isSeries = (type === 'serie' || type === 'series');
  const cardType = isSeries ? 'serie' : 'movie';

  // Search in all sources
  let item = [...moviesList, ...seriesList, ...searchResults, ...favorites, ...FALLBACK_MOVIES, ...FALLBACK_SERIES].find(x => x.id === id);

  if (!item) {
    item = { id, title: 'عنوان سینمایی', type: cardType };
  }

  currentActiveItem = item;
  currentActiveSeasonIdx = 0;

  renderDetailsModalContent(item, cardType);
  detailsModal.classList.remove('hidden');
  detailsModal.setAttribute('aria-hidden', 'false');

  // If series, fetch real seasons dynamically if not already loaded
  if (isSeries && (!item.seasons || item.seasons.length === 0)) {
    isLoadingSeasons = true;
    renderDetailsModalContent(item, cardType);

    try {
      // Android endpoint: api/season/by/serie/{seriesId}/{API_KEY}/
      const seasonsData = await fetchApi(`season/by/serie/${item.id}/${API_KEY}/`);
      if (Array.isArray(seasonsData) && seasonsData.length > 0) {
        item.seasons = seasonsData;
      }
    } catch (e) {
      console.warn("Could not load seasons from API:", e);
    } finally {
      isLoadingSeasons = false;
      renderDetailsModalContent(item, cardType);
    }
  }
};

function renderDetailsModalContent(item, type) {
  const isSeries = (type === 'serie' || type === 'series' || item.type === 'serie' || item.type === 'series');
  const isFav = isItemFavorite(item.id, isSeries ? 'serie' : 'movie');
  const countryName = (item.country && item.country[0]) ? item.country[0].title : '';

  // 1. Series Seasons & Episodes HTML
  let seasonsHtml = '';
  if (isSeries) {
    if (isLoadingSeasons) {
      seasonsHtml = `
        <div class="seasons-card" style="text-align: center; padding: 30px;">
          <div class="inline-spinner" style="width: 32px; height: 32px; margin: 0 auto 12px auto;"></div>
          <p style="color: var(--amber-primary); font-weight: 700;">${currentLang === 'fa' ? 'در حال بارگذاری فصل‌ها و قسمت‌ها...' : 'Loading seasons and episodes...'}</p>
        </div>
      `;
    } else if (item.seasons && item.seasons.length > 0) {
      const activeSeason = item.seasons[currentActiveSeasonIdx] || item.seasons[0];
      const episodes = activeSeason.episodes || [];

      seasonsHtml = `
        <div class="seasons-card">
          <div class="seasons-header">
            <span>${currentLang === 'fa' ? 'فصل‌ها و قسمت‌ها' : 'Seasons & Episodes'}</span>
            <span style="font-size: 0.75rem; color: var(--cyan-tertiary);">${item.seasons.length} ${currentLang === 'fa' ? 'فصل' : 'Seasons'}</span>
          </div>

          <!-- Season Tabs -->
          <div class="seasons-tabs">
            ${item.seasons.map((season, idx) => `
              <button class="season-tab ${currentActiveSeasonIdx === idx ? 'active' : ''}" onclick="window.cinifioSelectSeason(${idx})">
                ${season.title || (currentLang === 'fa' ? `فصل ${idx + 1}` : `Season ${idx + 1}`)}
              </button>
            `).join('')}
          </div>

          <!-- Episodes List -->
          <div class="episodes-list">
            ${episodes.length > 0 ? episodes.map((ep, epIdx) => {
              const firstSource = (ep.sources && ep.sources.length > 0) ? ep.sources[0] : null;
              const sourceUrl = firstSource ? firstSource.url : '';
              const quality = firstSource ? firstSource.quality : 'HD';
              const noProto = sourceUrl.replace(/^https?:\/\//i, '');

              return `
                <div class="episode-item" onclick="window.cinifioPlayEpisode(${ep.id})">
                  <div class="episode-left">
                    <div class="episode-num-badge">${epIdx + 1}</div>
                    <div style="min-width: 0;">
                      <div class="episode-title">${ep.title || `${currentLang === 'fa' ? 'قسمت' : 'Episode'} ${epIdx + 1}`}</div>
                      <div class="episode-sources-count">
                        ${quality} • ${ep.sources ? `${ep.sources.length} ${currentLang === 'fa' ? 'کیفیت' : 'qualities'}` : ''}
                      </div>
                    </div>
                  </div>
                  <div style="display: flex; align-items: center; gap: 8px;">
                    ${sourceUrl ? `
                      <a href="vlc://${noProto}" class="btn-player-action vlc" style="padding: 5px 9px; font-size: 0.72rem;" onclick="event.stopPropagation()" title="پخش در VLC">
                        VLC
                      </a>
                      <a href="${sourceUrl}" target="_blank" rel="noreferrer" download class="source-btn-direct" onclick="event.stopPropagation()">
                        ${currentLang === 'fa' ? 'دانلود' : 'Direct'}
                      </a>
                    ` : ''}
                    <div class="episode-play-icon" title="پخش در وب‌پلیر">▶</div>
                  </div>
                </div>
              `;
            }).join('') : `
              <p style="text-align: center; color: var(--text-muted); padding: 16px;">${currentLang === 'fa' ? 'قسمتی برای این فصل یافت نشد.' : 'No episodes available for this season.'}</p>
            `}
          </div>
        </div>
      `;
    }
  }

  // 2. Movie Sources HTML
  let sourcesHtml = '';
  if (!isSeries && item.sources && item.sources.length > 0) {
    sourcesHtml = `
      <div class="sources-card">
        <div class="seasons-header">
          <span>${currentLang === 'fa' ? 'کیفیت‌های پخش و دانلود' : 'Streaming Qualities'}</span>
        </div>
        ${item.sources.map(s => {
          const noProto = (s.url || '').replace(/^https?:\/\//i, '');
          return `
          <div class="source-item" onclick="window.cinifioPlaySourceByUrl('${s.url}')">
            <div class="source-left">
              <div class="source-badge">HD</div>
              <div>
                <span class="source-name">${s.quality || 'Standard HD'}</span>
                <span style="font-size: 0.72rem; color: var(--text-muted); display: block;">${s.type ? s.type.toUpperCase() : 'MP4'}</span>
              </div>
            </div>
            <div style="display: flex; align-items: center; gap: 8px;">
              <a href="vlc://${noProto}" class="btn-player-action vlc" style="padding: 5px 10px; font-size: 0.72rem;" onclick="event.stopPropagation()" title="پخش در VLC">
                VLC
              </a>
              <a href="${s.url}" target="_blank" rel="noreferrer" download class="source-btn-direct" onclick="event.stopPropagation()">
                ${currentLang === 'fa' ? 'دانلود مستقیم' : 'Direct Link'}
              </a>
              <div class="source-play-circle" title="پخش در وب‌پلیر">▶</div>
            </div>
          </div>
        `}).join('')}
      </div>
    `;
  }

  modalContent.innerHTML = `
    <!-- Detail Hero -->
    <div class="detail-hero">
      <img src="${item.cover || item.image || '/logo.png'}" alt="${item.title}" class="detail-cover" onerror="this.src='/logo.png'">
      <div class="detail-hero-scrim"></div>
      
      <!-- Prominent Floating Favorite Button (Top Right) -->
      <button class="modal-floating-fav ${isFav ? 'saved' : ''}" onclick="window.cinifioToggleFavorite(${item.id}, '${isSeries ? 'serie' : 'movie'}', true)" title="Favorite">
        <svg viewBox="0 0 24 24" width="22" height="22"><path d="M12 21.35l-1.45-1.32C5.4 15.36 2 12.28 2 8.5 2 5.42 4.42 3 7.5 3c1.74 0 3.41.81 4.5 2.09C13.09 3.81 14.76 3 16.5 3 19.58 3 22 5.42 22 8.5c0 3.78-3.4 6.86-8.55 11.54L12 21.35z" fill="currentColor"/></svg>
      </button>

      <div class="detail-poster-row">
        <img src="${item.image || item.cover || '/logo.png'}" alt="${item.title}" class="detail-poster" onerror="this.src='/logo.png'">
        <div class="detail-hero-info">
          <h2 class="detail-title">${item.title}</h2>
          <div class="detail-meta-line">
            ${item.year || ''} ${countryName ? '• ' + countryName : ''} ${item.duration ? '• ' + item.duration : ''}
          </div>
          <div style="margin-top: 8px;">
            <span class="rating-chip">★ ${item.imdb ? Number(item.imdb).toFixed(1) : '8.0'}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Detail Body -->
    <div class="detail-body">
      <!-- Primary Action Hub -->
      <div class="detail-action-hub">
        <button class="btn-primary" onclick="window.cinifioPlayFirstSource(${item.id}, '${isSeries ? 'serie' : 'movie'}')">
          <svg viewBox="0 0 24 24" width="20" height="20"><path d="M8 5v14l11-7z" fill="currentColor"/></svg>
          ${isSeries ? (currentLang === 'fa' ? 'تماشای قسمت ۱' : 'Watch Ep 1') : (currentLang === 'fa' ? 'تماشا کنید' : 'Watch Now')}
        </button>

        <button id="modal-action-fav-btn" class="btn-secondary ${isFav ? 'saved' : ''}" onclick="window.cinifioToggleFavorite(${item.id}, '${isSeries ? 'serie' : 'movie'}', true)">
          ${isFav ? '✓ ' + (currentLang === 'fa' ? 'ذخیره شده' : 'Saved') : '+ ' + (currentLang === 'fa' ? 'نشانک' : 'Favorite')}
        </button>
      </div>

      <!-- Genres -->
      ${item.genres && item.genres.length > 0 ? `
        <div class="genre-tags-row">
          ${item.genres.map(g => `<span class="genre-tag">${g.title}</span>`).join('')}
        </div>
      ` : ''}

      <!-- Synopsis -->
      ${item.description ? `
        <div class="synopsis-card">
          <div class="synopsis-title">${currentLang === 'fa' ? 'خلاصه داستان' : 'Synopsis'}</div>
          <p class="synopsis-text">${item.description}</p>
        </div>
      ` : ''}

      ${seasonsHtml}
      ${sourcesHtml}
    </div>
  `;
}

window.cinifioSelectSeason = function(idx) {
  currentActiveSeasonIdx = idx;
  if (currentActiveItem) {
    renderDetailsModalContent(currentActiveItem, currentActiveItem.type || 'serie');
  }
};

window.cinifioPlayEpisode = function(episodeId) {
  if (!currentActiveItem || !currentActiveItem.seasons) return;
  const activeSeason = currentActiveItem.seasons[currentActiveSeasonIdx];
  if (!activeSeason || !activeSeason.episodes) return;

  const ep = activeSeason.episodes.find(e => e.id === episodeId);
  if (ep && ep.sources && ep.sources.length > 0) {
    window.cinifioPlayVideo(
      ep.sources[0].url,
      `${currentActiveItem.title} - ${ep.title}`,
      ep.sources[0].quality,
      ep.sources,
      ep.sources[0].type
    );
  } else {
    alert(currentLang === 'fa' ? 'لینکی برای این قسمت موجود نیست.' : 'No stream source for this episode.');
  }
};

// ==========================================================================
// 8. VIDEO PLAYER (Obsidian Web Player: HLS + native + MKV remux fallback)
// ==========================================================================
window.cinifioPlaySourceByUrl = function(url) {
  const item = currentActiveItem;
  if (!item) return;
  const sources = item.sources || [];
  const found = sources.find((s) => s.url === url);
  if (found) {
    window.cinifioPlayVideo(found.url, item.title, found.quality, sources, found.type);
  } else if (sources.length > 0) {
    window.cinifioPlayVideo(sources[0].url, item.title, sources[0].quality, sources, sources[0].type);
  }
};

window.cinifioPlayVideo = function(rawUrl, title, quality, allSources, type) {
  if (!rawUrl) return;

  const sources = (allSources && allSources.length > 0)
    ? allSources
    : [{ url: rawUrl, quality: quality || 'HD', type: type || '' }];

  player.setExternalLinks(rawUrl);
  player.open({
    title: title || 'Cinifio Stream',
    quality: quality || 'HD',
    sources,
    activeUrl: rawUrl,
    activeType: type || ''
  });
};

window.cinifioPlayFirstSource = async function(id, type) {
  const isSeries = (type === 'serie' || type === 'series');
  const item = [...moviesList, ...seriesList, ...searchResults, ...FALLBACK_MOVIES, ...FALLBACK_SERIES].find(x => x.id === id);

  if (!item) return;

  if (isSeries) {
    // If seasons not loaded yet, fetch them first
    if (!item.seasons || item.seasons.length === 0) {
      try {
        const seasonsData = await fetchApi(`season/by/serie/${item.id}/${API_KEY}/`);
        if (Array.isArray(seasonsData) && seasonsData.length > 0) {
          item.seasons = seasonsData;
        }
      } catch (e) {
        console.warn("Could not fetch seasons:", e);
      }
    }

    if (item.seasons && item.seasons[0]?.episodes[0]?.sources[0]?.url) {
      const ep = item.seasons[0].episodes[0];
      window.cinifioPlayVideo(ep.sources[0].url, `${item.title} - ${ep.title}`, ep.sources[0].quality, ep.sources, ep.sources[0].type);
    } else {
      window.cinifioOpenDetails(id, type);
    }
  } else if (item.sources && item.sources.length > 0) {
    window.cinifioPlayVideo(item.sources[0].url, item.title, item.sources[0].quality, item.sources, item.sources[0].type);
  } else {
    window.cinifioOpenDetails(id, type);
  }
};


// ==========================================================================
// 9. PAGINATION & SUB-TAB CONTROLS
// ==========================================================================
window.cinifioSelectMovieSubTab = function(subTab) {
  if (movieSubTab === subTab) return;
  movieSubTab = subTab;
  moviePage = 0;
  moviesList = [];
  canLoadMoreMovies = true;
  loadMovies(0, false);
};

window.cinifioSelectMovieGenre = function(genreId) {
  if (activeMovieGenreId === genreId) return;
  activeMovieGenreId = genreId;
  moviePage = 0;
  moviesList = [];
  canLoadMoreMovies = true;
  loadMovies(0, false);
};

window.cinifioSelectMovieCountry = function(countryId) {
  const id = parseInt(countryId, 10) || 0;
  if (activeMovieCountryId === id) return;
  activeMovieCountryId = id;
  activeMovieGenreId = 0;
  moviePage = 0;
  moviesList = [];
  canLoadMoreMovies = true;
  loadMovies(0, false);
};

window.cinifioLoadMoreMovies = function() {
  if (!isMoviesLoading && !isMoviesLoadingMore && canLoadMoreMovies) {
    loadMovies(moviePage + 1, true);
  }
};

window.cinifioSelectSeriesSubTab = function(subTab) {
  if (seriesSubTab === subTab) return;
  seriesSubTab = subTab;
  seriesPage = 0;
  seriesList = [];
  canLoadMoreSeries = true;
  loadSeries(0, false);
};

window.cinifioSelectSeriesGenre = function(genreId) {
  if (activeSeriesGenreId === genreId) return;
  activeSeriesGenreId = genreId;
  seriesPage = 0;
  seriesList = [];
  canLoadMoreSeries = true;
  loadSeries(0, false);
};

window.cinifioLoadMoreSeries = function() {
  if (!isSeriesLoading && !isSeriesLoadingMore && canLoadMoreSeries) {
    loadSeries(seriesPage + 1, true);
  }
};

function updateLoadMoreUi(type) {
  const boxId = (type === 'series') ? 'series-load-more-box' : 'movies-load-more-box';
  const box = document.getElementById(boxId);
  if (!box) return;
  box.innerHTML = `
    <button class="btn-load-more" style="pointer-events: none; opacity: 0.85;">
      <div class="inline-spinner"></div>
      <span>${currentLang === 'fa' ? 'در حال دریافت اطلاعات از سرور...' : 'Loading from server...'}</span>
    </button>
  `;
}

// Search UI Controls
window.cinifioSetSearchCategory = function(cat) {
  searchCategory = cat;
  renderSearchView();
};

window.cinifioClearSearch = function() {
  searchQuery = '';
  searchResults = [];
  renderSearchView();
};

// ==========================================================================
// 10. FAVORITES MANAGEMENT
// ==========================================================================
function isItemFavorite(id, type) {
  return favorites.some(f => f.id === id);
}

window.cinifioToggleFavorite = function(id, type, fromModal = false) {
  const isSeries = (type === 'serie' || type === 'series');
  const item = [...moviesList, ...seriesList, ...searchResults, ...FALLBACK_MOVIES, ...FALLBACK_SERIES].find(x => x.id === id);

  if (!item) return;

  const idx = favorites.findIndex(f => f.id === id);
  if (idx >= 0) {
    favorites.splice(idx, 1);
  } else {
    favorites.push({ ...item, type: isSeries ? 'serie' : 'movie' });
  }

  localStorage.setItem('cinifio_favorites', JSON.stringify(favorites));

  if (fromModal) {
    renderDetailsModalContent(item, isSeries ? 'serie' : 'movie');
  } else {
    renderCurrentTab();
  }
};

window.cinifioClearAllFavorites = function() {
  if (confirm(currentLang === 'fa' ? 'آیا از پاک کردن تمامی نشانک‌ها مطمئن هستید؟' : 'Are you sure you want to clear all favorites?')) {
    favorites = [];
    localStorage.removeItem('cinifio_favorites');
    renderFavoritesView();
  }
};

// ==========================================================================
// 11. INITIALIZATION & PWA SETUP
// ==========================================================================
async function initApp() {
  applyLanguage(currentLang);
  applyFontScale();
  player.seekTime = seekTime;
  setupPwaAndIosDetection();
  setupEventListeners();

  showLoader(true);
  try {
    await Promise.all([loadGenres(), loadCountries(), loadMovies(0, false), loadSeries(0, false)]);
  } catch (e) {
    console.warn("Init notice:", e);
  }
  showLoader(false);

  renderCurrentTab();
}

function setupPwaAndIosDetection() {
  if ('serviceWorker' in navigator) {
    window.addEventListener('load', () => {
      navigator.serviceWorker.register('/sw.js').catch(err => {
        console.log('SW registration error:', err);
      });
    });
  }

  const isIOS = /iPad|iPhone|iPod/.test(navigator.userAgent) && !window.MSStream;
  const isStandalone = window.navigator.standalone === true || window.matchMedia('(display-mode: standalone)').matches;

  if (isIOS && !isStandalone) {
    btnIosInstall.style.display = 'flex';
  }
}

function showLoader(show) {
  if (show) {
    clapperLoader.classList.remove('hidden');
  } else {
    clapperLoader.classList.add('hidden');
  }
}

window.cinifioSwitchTab = function(tabName) {
  currentTab = tabName;
  renderCurrentTab();
};

function applyLanguage(lang) {
  currentLang = lang;
  localStorage.setItem('cinifio_lang', lang);
  document.documentElement.lang = lang;
  document.documentElement.dir = (lang === 'fa') ? 'rtl' : 'ltr';
  langIndicator.textContent = (lang === 'fa') ? 'EN' : 'FA';
}

function setupEventListeners() {
  // Dock click handlers
  dockButtons.forEach(btn => {
    btn.addEventListener('click', () => {
      currentTab = btn.dataset.tab;
      renderCurrentTab();
    });
  });

  // Language toggle
  btnLangToggle.addEventListener('click', () => {
    const nextLang = (currentLang === 'fa') ? 'en' : 'fa';
    applyLanguage(nextLang);
    renderCurrentTab();
  });

  // Settings button
  const btnSettings = document.getElementById('btn-settings');
  if (btnSettings) {
    btnSettings.addEventListener('click', () => {
      currentTab = 'settings';
      renderCurrentTab();
    });
  }

  // Modal Close
  modalCloseBtn.addEventListener('click', () => {
    detailsModal.classList.add('hidden');
    detailsModal.setAttribute('aria-hidden', 'true');
  });
  detailsModal.addEventListener('click', (e) => {
    if (e.target === detailsModal) {
      detailsModal.classList.add('hidden');
    }
  });

  // Player Close (handled internally by player.close())
  playerModal.addEventListener('click', (e) => {
    if (e.target === playerModal) {
      player.close();
    }
  });

  // iOS Sheet controls
  btnIosInstall.addEventListener('click', () => {
    iosGuideSheet.classList.remove('hidden');
  });
  closeIosSheet.addEventListener('click', () => {
    iosGuideSheet.classList.add('hidden');
  });
  btnGotIt.addEventListener('click', () => {
    iosGuideSheet.classList.add('hidden');
  });
  iosGuideSheet.addEventListener('click', (e) => {
    if (e.target === iosGuideSheet) {
      iosGuideSheet.classList.add('hidden');
    }
  });

  // Infinite Scroll Listener on content container
  let isScrollThrottled = false;
  contentScroll.addEventListener('scroll', () => {
    if (isScrollThrottled) return;
    const distanceToBottom = contentScroll.scrollHeight - contentScroll.scrollTop - contentScroll.clientHeight;
    if (distanceToBottom < 350) {
      isScrollThrottled = true;
      setTimeout(() => { isScrollThrottled = false; }, 400);

      if (currentTab === 'movies') {
        window.cinifioLoadMoreMovies();
      } else if (currentTab === 'series') {
        window.cinifioLoadMoreSeries();
      }
    }
  });
}

// Start Application
initApp();
