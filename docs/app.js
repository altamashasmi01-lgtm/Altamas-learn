(() => {
  'use strict';

  const STORAGE_KEYS = {
    IS_HINDI: 'al_is_hindi',
    THEME: 'al_theme_mode',
    CONTINUE: 'al_continue_reading',
    QUIZ_SCORES: 'al_quiz_scores',
    SESSION: 'al_user_session',
    CUSTOM_STORE: 'al_admin_custom_store',
  };

  const ADMIN_PASSCODE = "Allah ta'ala";

  const THEMES = [
    { key: 'aurora_dark', labelHi: 'ऑरोरा डार्क (डिफ़ॉल्ट)', labelEn: 'Aurora Dark (Default)', metaColor: '#070b1a' },
    { key: 'warm_paper', labelHi: 'वॉर्म पेपर (हल्का)', labelEn: 'Warm Paper (Light)', metaColor: '#faf6ee' },
    { key: 'ocean_slate', labelHi: 'ओशन स्लेट', labelEn: 'Ocean Slate', metaColor: '#0b1926' },
  ];

  const BUILTIN_SUBJECTS = [
    {
      key: 'history',
      titleHi: 'इतिहास',
      titleEn: 'History',
      subtitleHi: 'विश्व एवं भारतीय इतिहास',
      subtitleEn: 'World & Indian History',
      accent: '#f59e0b',
      classFilter: 0,
    },
    {
      key: 'hindi',
      titleHi: 'हिंदी ऐच्छिक',
      titleEn: 'Hindi Elective',
      subtitleHi: 'अंतरा एवं अंतराल',
      subtitleEn: 'Antra & Antral',
      accent: '#ec4899',
      classFilter: 0,
    },
    {
      key: 'pe',
      titleHi: 'शारीरिक शिक्षा',
      titleEn: 'Physical Education',
      subtitleHi: 'कोड 048 पाठ्यक्रम',
      subtitleEn: 'Code 048 Syllabus',
      accent: '#14b8a6',
      classFilter: 0,
    },
    {
      key: 'polsci',
      titleHi: 'राजनीति विज्ञान',
      titleEn: 'Political Science',
      subtitleHi: 'संविधान एवं समकालीन राजनीति',
      subtitleEn: 'Constitution & World Politics',
      accent: '#8b5cf6',
      classFilter: 0,
    },
    {
      key: 'sociology',
      titleHi: 'समाजशास्त्र',
      titleEn: 'Sociology',
      subtitleHi: 'समाज, संस्थाएँ एवं परिवर्तन',
      subtitleEn: 'Society, Institutions & Social Change',
      accent: '#06b6d4',
      classFilter: 0,
    },
    {
      key: 'psychology',
      titleHi: 'मनोविज्ञान',
      titleEn: 'Psychology',
      subtitleHi: 'मानव व्यवहार, संज्ञान एवं व्यक्तित्व',
      subtitleEn: 'Human Behaviour, Cognition & Personality',
      accent: '#f43f5e',
      classFilter: 0,
    },
    {
      key: 'geography',
      titleHi: 'भूगोल',
      titleEn: 'Geography',
      subtitleHi: 'भौतिक, मानव एवं भारत का भूगोल',
      subtitleEn: 'Physical, Human & Indian Geography',
      accent: '#10b981',
      classFilter: 0,
    },
    {
      key: 'economics',
      titleHi: 'अर्थशास्त्र',
      titleEn: 'Economics',
      subtitleHi: 'सांख्यिकी, व्यष्टि एवं समष्टि अर्थशास्त्र',
      subtitleEn: 'Statistics, Micro, Macro & Indian Economy',
      accent: '#6366f1',
      classFilter: 0,
    },
  ];

  const ACCENT_MAP = {
    history: '#f59e0b', amber: '#f59e0b',
    hindi: '#ec4899', pink: '#ec4899',
    pe: '#14b8a6', teal: '#14b8a6',
    polsci: '#8b5cf6', violet: '#8b5cf6',
    sociology: '#06b6d4', cyan: '#06b6d4',
    psychology: '#f43f5e', rose: '#f43f5e',
    geography: '#10b981', emerald: '#10b981',
    economics: '#6366f1', indigo: '#6366f1',
  };

  const ACCENT_SWATCHES = [
    ['emerald', 'हरा', 'Emerald'],
    ['indigo', 'नीला', 'Indigo'],
    ['cyan', 'आसमानी', 'Cyan'],
    ['rose', 'गुलाबी लाल', 'Rose'],
    ['amber', 'सुनहरा', 'Amber'],
    ['pink', 'मजेंटा', 'Pink'],
    ['teal', 'टीएल', 'Teal'],
    ['violet', 'बैंगनी', 'Violet'],
  ];

  const ICONS = {
    back: '<svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 12H5"/><path d="m12 19-7-7 7-7"/></svg>',
    arrow: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M5 12h14"/><path d="m12 5 7 7-7 7"/></svg>',
    sparkles: '<svg width="19" height="19" viewBox="0 0 24 24" fill="currentColor"><path d="M12 2l2.1 5.9L20 10l-5.9 2.1L12 18l-2.1-5.9L4 10l5.9-2.1L12 2zm7 13l1.1 2.9L23 19l-2.9 1.1L19 23l-1.1-2.9L15 19l2.9-1.1L19 15z"/></svg>',
    translate: '<svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m5 8 6 6"/><path d="m4 14 6-6 2-3"/><path d="M2 5h12"/><path d="M7 2h1"/><path d="m22 22-5-10-5 10"/><path d="M14 18h6"/></svg>',
    palette: '<svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="13.5" cy="6.5" r=".5" fill="currentColor"/><circle cx="17.5" cy="10.5" r=".5" fill="currentColor"/><circle cx="8.5" cy="7.5" r=".5" fill="currentColor"/><circle cx="6.5" cy="12.5" r=".5" fill="currentColor"/><path d="M12 2C6.5 2 2 6.5 2 12s4.5 10 10 10c.9 0 1.6-.7 1.6-1.6 0-.4-.2-.8-.4-1.1-.3-.3-.4-.7-.4-1.1 0-.9.7-1.6 1.6-1.6H16c3.3 0 6-2.7 6-6 0-5-4.5-8.6-10-8.6z"/></svg>',
    user: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M19 21v-2a4 4 0 0 0-4-4H9a4 4 0 0 0-4 4v2"/><circle cx="12" cy="7" r="4"/></svg>',
    admin: '<svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/><path d="m9 12 2 2 4-4"/></svg>',
    search: '<svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><circle cx="11" cy="11" r="8"/><path d="m21 21-4.3-4.3"/></svg>',
    close: '<svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round"><path d="M18 6 6 18"/><path d="m6 6 12 12"/></svg>',
    bookmark: '<svg width="22" height="22" viewBox="0 0 24 24" fill="currentColor"><path d="M6 3h12a1 1 0 0 1 1 1v17l-7-3.5L5 21V4a1 1 0 0 1 1-1z"/></svg>',
    play: '<svg width="18" height="18" viewBox="0 0 24 24" fill="currentColor"><path d="M8 5v14l11-7z"/></svg>',
    book: '<svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/><path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/></svg>',
    quiz: '<svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><circle cx="12" cy="12" r="10"/><path d="M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3"/><path d="M12 17h.01"/></svg>',
    check: '<svg width="17" height="17" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round" stroke-linejoin="round"><path d="M20 6 9 17l-5-5"/></svg>',
    campaign: '<svg width="19" height="19" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="m3 11 18-5v12L3 14v-3z"/><path d="M11.6 16.8a3 3 0 1 1-5.8-1.6"/></svg>',
    eye: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7z"/><circle cx="12" cy="12" r="3"/></svg>',
    eyeOff: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M9.88 9.88a3 3 0 1 0 4.24 4.24"/><path d="M10.73 5.08A10.43 10.43 0 0 1 12 5c7 0 10 7 10 7a13.16 13.16 0 0 1-1.67 2.68"/><path d="M6.61 6.61A13.526 13.526 0 0 0 2 12s3 7 10 7a9.74 9.74 0 0 0 5.39-1.61"/><line x1="2" x2="22" y1="2" y2="22"/></svg>',
    trash: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M3 6h18"/><path d="M19 6v14c0 1-1 2-2 2H7c-1 0-2-1-2-2V6"/><path d="M8 6V4c0-1 1-2 2-2h4c1 0 2 1 2 2v2"/></svg>',
    download: '<svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/><polyline points="7 10 12 15 17 10"/><line x1="12" x2="12" y1="15" y2="3"/></svg>',
    trophy: '<svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"><path d="M6 9H4.5a2.5 2.5 0 0 1 0-5H6"/><path d="M18 9h1.5a2.5 2.5 0 0 0 0-5H18"/><path d="M4 22h16"/><path d="M10 14.66V17c0 .55-.47.98-.97 1.21C7.85 18.75 7 20.24 7 22"/><path d="M14 14.66V17c0 .55.47.98.97 1.21C16.15 18.75 17 20.24 17 22"/><path d="M18 2H6v7a6 6 0 0 0 12 0V2Z"/></svg>',
  };

  function esc(str) {
    return String(str ?? '')
      .replace(/&/g, '&amp;')
      .replace(/</g, '&lt;')
      .replace(/>/g, '&gt;')
      .replace(/"/g, '&quot;')
      .replace(/'/g, '&#39;');
  }

  function loadJsonStorage(key, fallback) {
    try {
      const raw = localStorage.getItem(key);
      return raw ? JSON.parse(raw) : fallback;
    } catch {
      return fallback;
    }
  }

  function saveJsonStorage(key, value) {
    try {
      localStorage.setItem(key, JSON.stringify(value));
    } catch {
      // ignore quota issues
    }
  }

  function uniqueKey(meta) {
    return `c${meta.classNumber}_${meta.subjectKey}_${meta.adhyayNumber}`;
  }

  function getCustomStore() {
    const def = { customSubjects: [], customChapters: [], chapterOverlays: {}, notices: [] };
    const loaded = loadJsonStorage(STORAGE_KEYS.CUSTOM_STORE, def);
    return {
      customSubjects: Array.isArray(loaded.customSubjects) ? loaded.customSubjects : [],
      customChapters: Array.isArray(loaded.customChapters) ? loaded.customChapters : [],
      chapterOverlays: loaded.chapterOverlays && typeof loaded.chapterOverlays === 'object' ? loaded.chapterOverlays : {},
      notices: Array.isArray(loaded.notices) ? loaded.notices : [],
    };
  }

  function getAllSubjects() {
    const custom = (state?.customStore?.customSubjects || []).map((cs) => ({
      key: cs.key,
      titleHi: cs.titleHi,
      titleEn: cs.titleEn || cs.titleHi,
      subtitleHi: cs.subtitleHi || 'कस्टम विषय • एडमिन सामग्री',
      subtitleEn: cs.subtitleEn || cs.subtitleHi || 'Custom Subject • Admin Content',
      accent: ACCENT_MAP[cs.accentKey] || '#14b8a6',
      classFilter: cs.classFilter || 0,
      isCustom: true,
    }));
    return [...BUILTIN_SUBJECTS, ...custom];
  }

  function getSubjectsForClass(classNumber) {
    return getAllSubjects().filter((s) => !s.classFilter || s.classFilter === classNumber);
  }

  function getSubject(key) {
    return getAllSubjects().find((s) => s.key === key) || BUILTIN_SUBJECTS[0];
  }

  function saveCustomStore(store) {
    saveJsonStorage(STORAGE_KEYS.CUSTOM_STORE, store);
  }

  const chapterCache = new Map();

  const state = {
    isLoadingCatalog: true,
    isHindi: localStorage.getItem(STORAGE_KEYS.IS_HINDI) !== 'false',
    themeMode: localStorage.getItem(STORAGE_KEYS.THEME) || 'aurora_dark',
    themeMenuOpen: false,
    searchQuery: '',
    bundledCatalog: [],
    catalog: [],
    customStore: getCustomStore(),
    screenStack: [{ type: 'home' }],
    continueReading: loadJsonStorage(STORAGE_KEYS.CONTINUE, null),
    quizScores: loadJsonStorage(STORAGE_KEYS.QUIZ_SCORES, {}),
    userSession: loadJsonStorage(STORAGE_KEYS.SESSION, { role: 'GUEST', name: '', studentClass: 12, studentId: '' }),
    activeChapter: null,
    isLoadingChapter: false,
    selectedTab: 0,
    markFilter: 0,
    collapsedQuestions: {},
    quizState: { index: 0, selectedOption: null, score: 0, finished: false },
    showLoginModal: false,
    loginTab: 'student',
    showAdminPwd: false,
    loginError: '',
    adminTab: 0,
    adminFeedback: '',
    adminClass: 12,
    adminSubject: 'geography',
    adminHindiBook: 0,
    adminItemType: 0,
    adminSelectedChapterKey: '',
    adminMarks: 3,
    adminCorrectIdx: 0,
    adminNoticeClass: 0,
    adminSubjectClassFilter: 0,
    adminSubjectAccent: 'emerald',
  };

  function applyThemeAndLang() {
    document.documentElement.setAttribute('data-theme', state.themeMode);
    document.body.classList.toggle('lang-hi', state.isHindi);
    document.documentElement.lang = state.isHindi ? 'hi' : 'en';
    const metaTheme = document.querySelector('meta[name="theme-color"]');
    const found = THEMES.find((t) => t.key === state.themeMode);
    if (metaTheme && found) metaTheme.setAttribute('content', found.metaColor);
  }

  function rebuildCatalog() {
    const store = state.customStore;
    const updatedBundled = state.bundledCatalog.map((meta) => {
      const ov = store.chapterOverlays[uniqueKey(meta)];
      if (!ov) return meta;
      return {
        ...meta,
        quizCount: meta.quizCount + (ov.extraQuiz?.length || 0),
        questionCount: meta.questionCount + (ov.extraQuestions?.length || 0),
        isCustom: true,
      };
    });

    const customMetas = store.customChapters.map((ch) => {
      const key = uniqueKey(ch);
      const ov = store.chapterOverlays[key];
      return {
        classNumber: ch.classNumber,
        subjectKey: ch.subjectKey,
        adhyayNumber: ch.adhyayNumber,
        labelHi: ch.labelHi,
        labelEn: ch.labelEn,
        bookHi: ch.bookHi,
        bookEn: ch.bookEn,
        sectionHi: ch.sectionHi,
        sectionEn: ch.sectionEn,
        authorHi: ch.authorHi || '',
        authorEn: ch.authorEn || '',
        titleHi: ch.titleHi,
        titleEn: ch.titleEn,
        subtitleHi: ch.subtitleHi,
        subtitleEn: ch.subtitleEn,
        assetPath: `custom://${key}`,
        quizCount: (ch.quiz?.length || 0) + (ov?.extraQuiz?.length || 0),
        questionCount: (ch.importantQuestions?.length || 0) + (ov?.extraQuestions?.length || 0),
        isCustom: true,
      };
    });

    const seen = new Set();
    const merged = [];
    for (const item of [...updatedBundled, ...customMetas]) {
      const k = uniqueKey(item);
      if (!seen.has(k)) {
        seen.add(k);
        merged.push(item);
      }
    }
    merged.sort((a, b) =>
      a.classNumber - b.classNumber ||
      a.subjectKey.localeCompare(b.subjectKey) ||
      a.adhyayNumber - b.adhyayNumber
    );
    state.catalog = merged;
  }

  async function initData() {
    applyThemeAndLang();
    render();
    try {
      const res = await fetch('data/catalog.json');
      const data = await res.json();
      state.bundledCatalog = data.chapters || [];
      rebuildCatalog();
    } catch (err) {
      console.error('Failed to load catalog:', err);
    } finally {
      state.isLoadingCatalog = false;
      render();
    }
  }

  async function loadChapterData(meta) {
    const key = uniqueKey(meta);
    if (chapterCache.has(key)) return chapterCache.get(key);

    let base = null;
    if (String(meta.assetPath).startsWith('custom://')) {
      base = state.customStore.customChapters.find((c) => uniqueKey(c) === key) || null;
    } else {
      const url = meta.assetPath.replace(/^src\/data\//, 'data/');
      const res = await fetch(url);
      base = await res.json();
    }

    const ov = state.customStore.chapterOverlays[key];
    if (base && ov) {
      base = {
        ...base,
        notes: [...(base.notes || []), ...(ov.extraNotes || [])],
        importantQuestions: [...(base.importantQuestions || []), ...(ov.extraQuestions || [])],
        quiz: [...(base.quiz || []), ...(ov.extraQuiz || [])],
      };
    }

    if (base) chapterCache.set(key, base);
    return base;
  }

  function pushScreen(screen) {
    state.screenStack = [...state.screenStack, screen];
    state.themeMenuOpen = false;
    window.history.pushState({ depth: state.screenStack.length }, '');
    window.scrollTo({ top: 0, behavior: 'instant' });
    render();
  }

  function popScreen() {
    if (state.screenStack.length <= 1) return false;
    state.screenStack = state.screenStack.slice(0, -1);
    state.themeMenuOpen = false;
    window.scrollTo({ top: 0, behavior: 'instant' });
    render();
    return true;
  }

  async function openChapter(meta, initialTab = 0) {
    state.continueReading = {
      classNumber: meta.classNumber,
      subjectKey: meta.subjectKey,
      adhyayNumber: meta.adhyayNumber,
      tabIndex: initialTab,
      timestampMs: Date.now(),
    };
    saveJsonStorage(STORAGE_KEYS.CONTINUE, state.continueReading);
    state.selectedTab = initialTab;
    state.markFilter = 0;
    state.collapsedQuestions = {};
    state.quizState = { index: 0, selectedOption: null, score: 0, finished: false };
    state.activeChapter = null;
    state.isLoadingChapter = true;
    pushScreen({ type: 'detail', meta });
    try {
      state.activeChapter = await loadChapterData(meta);
    } catch (e) {
      console.error(e);
    } finally {
      state.isLoadingChapter = false;
      render();
    }
  }

  function verifyAdminPassword(input) {
    const normalized = String(input || '')
      .trim()
      .replace(/[\u2019\u2018\u02BC]/g, "'");
    return normalized === ADMIN_PASSCODE;
  }

  function topBarInfo() {
    const hi = state.isHindi;
    const cur = state.screenStack[state.screenStack.length - 1];
    switch (cur.type) {
      case 'subjects': {
        const subCount = getSubjectsForClass(cur.classNumber).length;
        return {
          title: hi ? `कक्षा ${cur.classNumber}` : `Class ${cur.classNumber}`,
          subtitle: hi ? `विषय सूची (${subCount} विषय)` : `Subjects (${subCount} Subjects)`,
        };
      }
      case 'chapters': {
        const subj = getSubject(cur.subjectKey);
        return {
          title: hi ? subj.titleHi : subj.titleEn,
          subtitle: hi ? `कक्षा ${cur.classNumber} • अध्याय सूची` : `Class ${cur.classNumber} • Chapters`,
        };
      }
      case 'detail': {
        const subj = getSubject(cur.meta.subjectKey);
        const label = hi ? cur.meta.labelHi : cur.meta.labelEn;
        return {
          title: label,
          subtitle: `${hi ? 'कक्षा' : 'Class'} ${cur.meta.classNumber} • ${hi ? subj.titleHi : subj.titleEn}`,
        };
      }
      case 'admin':
        return {
          title: hi ? 'एडमिन पैनल' : 'Admin Panel',
          subtitle: hi ? 'नई सामग्री जोड़ें' : 'Add Study Content',
        };
      default:
        return {
          title: hi ? 'अलतमश लर्न' : 'Altamash Learn',
          subtitle: hi ? 'NCERT कक्षा 11 एवं 12' : 'NCERT Class 11 & 12',
        };
    }
  }

  function renderTopBar() {
    const hi = state.isHindi;
    const info = topBarInfo();
    const showBack = state.screenStack.length > 1;
    const role = state.userSession?.role || 'GUEST';
    const isAdmin = role === 'ADMIN';
    const isStudent = role === 'STUDENT';

    return `
      <header class="top-bar">
        <div class="top-bar-inner">
          ${showBack
            ? `<button class="icon-btn" id="btn-back" aria-label="${hi ? 'पीछे जाएँ' : 'Go back'}">${ICONS.back}</button>`
            : `<span class="brand-orb" aria-hidden="true">${ICONS.sparkles}</span>`
          }
          <div class="top-titles">
            <h1 class="top-title">${esc(info.title)}</h1>
            <p class="top-subtitle">${esc(info.subtitle)}</p>
          </div>
          <button class="lang-pill" id="btn-lang" aria-label="${hi ? 'भाषा बदलें' : 'Switch language'}">
            ${ICONS.translate}
            <span>${hi ? 'हिंदी' : 'EN'}</span>
          </button>
          <div class="theme-wrap">
            <button class="icon-btn" id="btn-theme" aria-label="${hi ? 'थीम बदलें' : 'Switch theme'}" style="color: var(--warm);">
              ${ICONS.palette}
            </button>
            ${state.themeMenuOpen ? `
              <div class="theme-menu" role="menu">
                ${THEMES.map((t) => `
                  <button class="theme-item ${state.themeMode === t.key ? 'active' : ''}" data-theme-pick="${t.key}">
                    <span>${esc(hi ? t.labelHi : t.labelEn)}</span>
                    ${state.themeMode === t.key ? ICONS.check : ''}
                  </button>
                `).join('')}
              </div>
            ` : ''}
          </div>
          <button class="icon-btn" id="btn-login" aria-label="${hi ? 'लॉगिन / अकाउंट' : 'Login / Account'}">
            <span class="account-circle ${isAdmin ? 'admin' : isStudent ? 'student' : ''}">
              ${isAdmin ? ICONS.admin : ICONS.user}
              ${(isAdmin || isStudent) ? `<span class="status-dot ${isAdmin ? 'admin' : ''}"></span>` : ''}
            </span>
          </button>
        </div>
      </header>
    `;
  }

  function getSearchResults(q) {
    const query = q.trim().toLowerCase();
    if (!query) return [];
    return state.catalog
      .filter((it) =>
        [it.titleHi, it.titleEn, it.subtitleHi, it.subtitleEn, it.bookHi, it.bookEn, it.authorHi, it.authorEn, it.labelHi, it.labelEn]
          .some((v) => String(v || '').toLowerCase().includes(query))
      )
      .slice(0, 25);
  }

  function renderSearchResultsHtml(q) {
    const hi = state.isHindi;
    const results = getSearchResults(q);
    if (!results.length) {
      return `
        <p class="muted small" style="margin:0;">${hi ? 'खोज परिणाम (0)' : 'Search Results (0)'}</p>
        <div class="glass-card card-pad" style="text-align:center;">
          <p style="margin:8px 0 0; font-weight:700;">${hi ? 'कोई अध्याय नहीं मिला' : 'No matching chapter found'}</p>
        </div>
      `;
    }
    return `
      <p class="muted small" style="margin:0;">${hi ? `खोज परिणाम (${results.length})` : `Search Results (${results.length})`}</p>
      ${results.map((meta) => {
        const subj = getSubject(meta.subjectKey);
        return `
          <div class="glass-card clickable" style="border-color: color-mix(in srgb, ${subj.accent} 48%, transparent);" data-open-chapter="${uniqueKey(meta)}">
            <div class="card-row">
              <div class="num-pill" style="background: color-mix(in srgb, ${subj.accent} 18%, transparent); color:${subj.accent};">${meta.classNumber}</div>
              <div style="flex:1; min-width:0;">
                <div class="xs" style="color:${subj.accent}; font-weight:700;">${esc(hi ? subj.titleHi : subj.titleEn)} • ${esc(hi ? meta.labelHi : meta.labelEn)}</div>
                <div style="font-weight:700; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">${esc(hi ? meta.titleHi : meta.titleEn)}</div>
                <div class="xs muted">${esc(hi ? meta.bookHi : meta.bookEn)}</div>
              </div>
              <span style="color:var(--text-muted);">${ICONS.arrow}</span>
            </div>
          </div>
        `;
      }).join('')}
    `;
  }

  function renderHomeBody(skipSearchInputRender = false) {
    const hi = state.isHindi;
    const c11 = state.catalog.filter((c) => c.classNumber === 11).length;
    const c12 = state.catalog.filter((c) => c.classNumber === 12).length;
    const totalQuiz = state.catalog.reduce((acc, c) => acc + (c.quizCount || 0), 0);
    const totalQ = state.catalog.reduce((acc, c) => acc + (c.questionCount || 0), 0);

    const role = state.userSession?.role || 'GUEST';
    const visibleNotices = (state.customStore.notices || []).filter((n) =>
      n.classFilter === 0 || role !== 'STUDENT' || n.classFilter === state.userSession.studentClass
    ).slice(0, 3);

    let continueMeta = null;
    if (state.continueReading) {
      continueMeta = state.catalog.find((c) =>
        c.classNumber === state.continueReading.classNumber &&
        c.subjectKey === state.continueReading.subjectKey &&
        c.adhyayNumber === state.continueReading.adhyayNumber
      ) || null;
    }

    const q = state.searchQuery.trim();
    const afterSearchHtml = q ? renderSearchResultsHtml(q) : `
      ${role === 'ADMIN' ? `
        <div class="glass-card strong clickable" id="home-admin-card" style="border-color: color-mix(in srgb, var(--warm) 55%, transparent);">
          <div class="card-row">
            <div class="num-pill" style="background: color-mix(in srgb, var(--warm) 22%, transparent); color:var(--warm);">${ICONS.admin}</div>
            <div style="flex:1;">
              <div style="font-weight:800; color:var(--warm);">${hi ? 'एडमिन मोड सक्रिय' : 'Admin Mode Active'}</div>
              <div class="small muted">${hi ? 'नया अध्याय, नोट्स, प्रश्न या MCQ जोड़ने के लिए टैप करें' : 'Tap to add new chapters, notes, questions or MCQs'}</div>
            </div>
            <span style="color:var(--warm);">${ICONS.arrow}</span>
          </div>
        </div>
      ` : role === 'STUDENT' ? `
        <div class="glass-card clickable" id="home-student-card" style="border-color: color-mix(in srgb, var(--primary) 50%, transparent);">
          <div class="card-row" style="padding:12px 16px;">
            <span style="color:var(--primary);">${ICONS.user}</span>
            <div style="flex:1;">
              <div style="font-weight:700;">${hi ? `स्वागत है, ${esc(state.userSession.name)}` : `Welcome, ${esc(state.userSession.name)}`}</div>
              <div class="xs" style="color:var(--primary); font-weight:700;">${hi ? `कक्षा ${state.userSession.studentClass} • लॉगिन प्रोफ़ाइल` : `Class ${state.userSession.studentClass} • Student Profile`}</div>
            </div>
          </div>
        </div>
      ` : ''}

      ${visibleNotices.map((n) => `
        <div class="glass-card" style="border-color: color-mix(in srgb, var(--secondary) 50%, transparent);">
          <div class="card-pad" style="display:flex; gap:10px; align-items:flex-start;">
            <span style="color:var(--secondary);">${ICONS.campaign}</span>
            <div>
              <div style="font-weight:700; font-size:0.92rem;">${esc(hi ? n.titleHi : n.titleEn)}</div>
              <div class="small muted">${esc(hi ? n.messageHi : n.messageEn)}</div>
            </div>
          </div>
        </div>
      `).join('')}

      ${continueMeta ? (() => {
        const subj = getSubject(continueMeta.subjectKey);
        const tabIdx = state.continueReading?.tabIndex || 0;
        const tabName = tabIdx === 1
          ? (hi ? 'महत्वपूर्ण प्रश्न' : 'Important Questions')
          : tabIdx === 2
          ? (hi ? 'क्विज़' : 'Quiz')
          : (hi ? 'मुख्य नोट्स' : 'Notes');
        return `
          <div class="glass-card strong clickable" id="btn-resume-chapter" style="border-color: color-mix(in srgb, ${subj.accent} 55%, transparent);">
            <div class="card-row">
              <div class="num-pill" style="width:48px; height:48px; background: color-mix(in srgb, ${subj.accent} 20%, transparent); color:${subj.accent};">${ICONS.bookmark}</div>
              <div style="flex:1; min-width:0;">
                <div class="xs" style="color:${subj.accent}; font-weight:700;">${hi ? `जारी रखें • कक्षा ${continueMeta.classNumber}` : `Continue Reading • Class ${continueMeta.classNumber}`}</div>
                <div style="font-weight:700; white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">${esc(hi ? continueMeta.labelHi : continueMeta.labelEn)}: ${esc(hi ? continueMeta.titleHi : continueMeta.titleEn)}</div>
                <div class="xs muted">${esc(hi ? subj.titleHi : subj.titleEn)} • ${esc(tabName)}</div>
              </div>
              <div class="brand-orb" style="background:${subj.accent};">${ICONS.play}</div>
            </div>
          </div>
        `;
      })() : ''}

      <h2 style="margin:4px 0 0; font-size:1.05rem;">${hi ? 'अपनी कक्षा चुनें' : 'Choose Your Class'}</h2>

      ${[11, 12].map((cls) => {
        const accent = cls === 11 ? 'var(--primary)' : 'var(--secondary)';
        const cnt = cls === 11 ? c11 : c12;
        const subCount = getSubjectsForClass(cls).length;
        return `
          <div class="glass-card strong clickable" data-open-class="${cls}" style="border-color: color-mix(in srgb, ${accent} 50%, transparent);">
            <div class="card-row" style="padding:20px;">
              <div class="class-badge" style="background: linear-gradient(135deg, ${accent}, color-mix(in srgb, ${accent} 45%, #000));">${cls}</div>
              <div style="flex:1; min-width:0;">
                <div style="font-size:1.25rem; font-weight:800;">${hi ? `कक्षा ${cls}` : `Class ${cls}`}</div>
                <div class="small muted">${hi ? 'इतिहास • राजनीति विज्ञान • भूगोल • अर्थशास्त्र • समाजशास्त्र • मनोविज्ञान' : 'History • Pol. Science • Geography • Economics • Sociology • Psychology'}</div>
                <div style="display:flex; flex-wrap:wrap; gap:8px; margin-top:8px; align-items:center;">
                  <span class="pill-tag" style="background: color-mix(in srgb, ${accent} 18%, transparent); color:${accent};">${hi ? `${cnt} अध्याय` : `${cnt} Chapters`}</span>
                  <span class="xs muted">${hi ? `${subCount} विषय • हिंदी व शारीरिक शिक्षा` : `${subCount} Subjects • Hindi & Physical Ed.`}</span>
                </div>
              </div>
              <span style="color:${accent};">${ICONS.arrow}</span>
            </div>
          </div>
        `;
      }).join('')}

      <div class="glass-card">
        <div class="card-pad" style="display:flex; flex-direction:column; gap:10px;">
          <div style="display:flex; align-items:center; gap:8px; font-weight:700;">
            <span style="color:var(--warm);">${ICONS.book}</span>
            <span>${hi ? `शामिल ${getAllSubjects().length} विषय (पूर्ण पाठ्यक्रम)` : `${getAllSubjects().length} Arts Subjects (Complete Syllabus)`}</span>
          </div>
          <p class="small muted" style="margin:0;">
            ${hi
              ? 'इतिहास • हिंदी ऐच्छिक • शारीरिक शिक्षा • राजनीति विज्ञान • भूगोल • अर्थशास्त्र • समाजशास्त्र • मनोविज्ञान — नोट्स, परिभाषाएँ, प्रश्नोत्तर, क्विज़ एवं प्रैक्टिकल।'
              : 'History • Hindi Elective • Physical Ed • Political Science • Geography • Economics • Sociology • Psychology — detailed notes, definitions, Q&As, MCQs & practicals.'}
          </p>
          <div style="display:flex; flex-wrap:wrap; gap:8px;">
            <span class="pill-tag" style="background: color-mix(in srgb, var(--primary) 16%, transparent); color:var(--primary); border:1px solid color-mix(in srgb, var(--primary) 35%, transparent);">${totalQuiz} MCQ</span>
            <span class="pill-tag" style="background: color-mix(in srgb, var(--warm) 16%, transparent); color:var(--warm); border:1px solid color-mix(in srgb, var(--warm) 35%, transparent);">${hi ? `${state.catalog.length} अध्याय` : `${state.catalog.length} Chapters`}</span>
            <span class="pill-tag" style="background: color-mix(in srgb, var(--secondary) 16%, transparent); color:var(--secondary); border:1px solid color-mix(in srgb, var(--secondary) 35%, transparent);">${hi ? `${totalQ} प्रश्न` : `${totalQ} Q&A`}</span>
          </div>
        </div>
      </div>
    `;

    if (skipSearchInputRender) return afterSearchHtml;

    return `
      <div class="hero-banner">
        <img src="assets/hero.jpg" alt="${hi ? 'अध्ययन बैनर' : 'Study banner'}" />
        <div class="hero-overlay">
          <span class="hero-pill">${hi ? 'NCERT कक्षा 11 एवं 12' : 'NCERT Class 11 & 12'}</span>
          <div>
            <h2 class="hero-title">${hi ? 'सटीक अध्ययन, आसान पुनरावृत्ति' : 'Focused Study, Effortless Revision'}</h2>
            <p class="hero-stats">
              ${hi
                ? `${getAllSubjects().length} विषय • ${state.catalog.length} अध्याय • ${totalQ} प्रश्न • ${totalQuiz} MCQ`
                : `${getAllSubjects().length} Subjects • ${state.catalog.length} Chapters • ${totalQ} Q&A • ${totalQuiz} MCQs`}
            </p>
          </div>
        </div>
      </div>

      <div class="search-box">
        ${ICONS.search}
        <input
          type="search"
          id="home-search-input"
          class="search-input"
          value="${esc(state.searchQuery)}"
          placeholder="${hi ? 'अध्याय, लेखक या विषय खोजें...' : 'Search chapter, author or subject...'}"
        />
        ${state.searchQuery ? `<button class="icon-btn search-clear" id="btn-clear-search" aria-label="${hi ? 'साफ़ करें' : 'Clear'}">${ICONS.close}</button>` : ''}
      </div>

      <div id="home-dynamic-area" style="display:flex; flex-direction:column; gap:14px;">
        ${afterSearchHtml}
      </div>
    `;
  }

  function renderSubjectsBody(classNumber) {
    const hi = state.isHindi;
    const subjects = getSubjectsForClass(classNumber);
    return `
      <div>
        <h2 style="margin:0; font-size:1.25rem;">${hi ? `कक्षा ${classNumber} — विषय चुनें` : `Class ${classNumber} — Choose Subject`}</h2>
        <p class="small muted" style="margin:2px 0 0;">${hi ? `सभी ${subjects.length} विषयों की पूर्ण अध्याय सूची` : `Complete chapter lists for all ${subjects.length} subjects`}</p>
      </div>
      ${subjects.map((subj) => {
        const chapters = state.catalog.filter((c) => c.classNumber === classNumber && c.subjectKey === subj.key);
        const books = [...new Set(chapters.map((c) => hi ? c.bookHi : c.bookEn))].join(' • ');
        const quizSum = chapters.reduce((a, c) => a + (c.quizCount || 0), 0);
        return `
          <div class="glass-card strong clickable" data-open-subject="${subj.key}" style="border-color: color-mix(in srgb, ${subj.accent} 50%, transparent);">
            <div class="card-row" style="padding:18px;">
              <div class="subject-badge" style="background: linear-gradient(135deg, ${subj.accent}, color-mix(in srgb, ${subj.accent} 45%, #000));">${ICONS.book}</div>
              <div style="flex:1; min-width:0;">
                <div style="display:flex; align-items:center; gap:6px; flex-wrap:wrap;">
                  <span style="font-size:1.12rem; font-weight:800;">${esc(hi ? subj.titleHi : subj.titleEn)}</span>
                  ${subj.isCustom ? `<span class="pill-tag" style="padding:2px 7px; background: color-mix(in srgb, var(--warm) 20%, transparent); color:var(--warm);">${hi ? 'एडमिन' : 'Admin'}</span>` : ''}
                </div>
                <div class="small" style="color:${subj.accent}; font-weight:600;">${esc(hi ? subj.subtitleHi : subj.subtitleEn)}</div>
                ${books ? `<div class="xs muted" style="margin-top:3px;">${esc(books)}</div>` : ''}
                <div style="display:flex; gap:8px; margin-top:8px; flex-wrap:wrap;">
                  <span class="pill-tag" style="background: color-mix(in srgb, ${subj.accent} 18%, transparent); color:${subj.accent};">${hi ? `${chapters.length} अध्याय` : `${chapters.length} Chapters`}</span>
                  <span class="pill-tag" style="background: color-mix(in srgb, var(--warm) 16%, transparent); color:var(--warm);">${quizSum} MCQ</span>
                </div>
              </div>
              <span style="color:${subj.accent};">${ICONS.arrow}</span>
            </div>
          </div>
        `;
      }).join('')}
    `;
  }

  function renderChaptersBody(classNumber, subjectKey) {
    const hi = state.isHindi;
    const subj = getSubject(subjectKey);
    const chapters = state.catalog
      .filter((c) => c.classNumber === classNumber && c.subjectKey === subjectKey)
      .sort((a, b) => a.adhyayNumber - b.adhyayNumber);

    const groups = new Map();
    for (const meta of chapters) {
      const bk = hi ? meta.bookHi : meta.bookEn;
      const sec = hi ? meta.sectionHi : meta.sectionEn;
      const hdr = (subjectKey === 'hindi' || (subjectKey === 'history' && classNumber === 12)) ? `${bk} — ${sec}` : bk;
      if (!groups.has(hdr)) groups.set(hdr, []);
      groups.get(hdr).push(meta);
    }

    let html = `
      <div class="glass-card" style="border-color: color-mix(in srgb, ${subj.accent} 50%, transparent);">
        <div class="card-row">
          <div class="num-pill" style="background: color-mix(in srgb, ${subj.accent} 20%, transparent); color:${subj.accent};">${ICONS.book}</div>
          <div>
            <div style="font-weight:700;">${hi ? `अध्याय सूची (${chapters.length} अध्याय)` : `Chapter List (${chapters.length} Chapters)`}</div>
            <div class="small muted">${hi ? 'प्रत्येक अध्याय में विस्तृत नोट्स, 1/3/5 अंक के 12 प्रश्न एवं 15 MCQ' : 'Each chapter includes detailed Notes, 12 exam Q&As & 15 MCQs'}</div>
          </div>
        </div>
      </div>
    `;

    for (const [hdr, list] of groups.entries()) {
      html += `
        <div class="group-header" style="color:${subj.accent};">
          <span class="group-bar" style="background:${subj.accent};"></span>
          <span>${esc(hdr)}</span>
        </div>
      `;
      for (const meta of list) {
        const key = uniqueKey(meta);
        const best = state.quizScores[key];
        html += `
          <div class="glass-card clickable" data-open-chapter="${key}">
            <div class="card-row">
              <div class="num-pill" style="background: color-mix(in srgb, ${subj.accent} 18%, transparent); color:${subj.accent}; border:1px solid color-mix(in srgb, ${subj.accent} 35%, transparent);">${meta.adhyayNumber}</div>
              <div style="flex:1; min-width:0;">
                <div style="display:flex; flex-wrap:wrap; align-items:center; gap:6px;">
                  <span class="xs" style="color:${subj.accent}; font-weight:700;">${esc(hi ? meta.labelHi : meta.labelEn)}</span>
                  ${meta.isCustom ? `<span class="pill-tag" style="padding:2px 7px; background: color-mix(in srgb, var(--warm) 20%, transparent); color:var(--warm);">${hi ? 'नया / एडमिन' : 'Admin'}</span>` : ''}
                  ${meta.authorHi ? `<span class="xs muted">• ${esc(hi ? meta.authorHi : meta.authorEn)}</span>` : ''}
                </div>
                <div style="font-weight:700; margin-top:2px;">${esc(hi ? meta.titleHi : meta.titleEn)}</div>
                <div class="xs muted" style="white-space:nowrap; overflow:hidden; text-overflow:ellipsis;">${esc(hi ? meta.subtitleHi : meta.subtitleEn)}</div>
                <div style="display:flex; gap:10px; margin-top:6px; align-items:center;" class="xs">
                  <span class="muted">${meta.questionCount} ${hi ? 'प्रश्न' : 'Q&A'} • ${meta.quizCount} MCQ</span>
                  ${best !== undefined ? `<span style="color:var(--correct); font-weight:700;">✓ ${hi ? `सर्वश्रेष्ठ: ${best}/${meta.quizCount}` : `Best: ${best}/${meta.quizCount}`}</span>` : ''}
                </div>
              </div>
              <span style="color:var(--text-muted);">${ICONS.arrow}</span>
            </div>
          </div>
        `;
      }
    }
    return html;
  }

  function renderDetailBody(meta) {
    const hi = state.isHindi;
    const subj = getSubject(meta.subjectKey);
    const c = state.activeChapter;
    const qCount = c?.quiz?.length ?? meta.quizCount;

    const tabsHtml = `
      <div class="tab-strip">
        <button class="tab-btn ${state.selectedTab === 0 ? 'active' : ''}" data-detail-tab="0" style="${state.selectedTab === 0 ? `background:${subj.accent};` : ''}">${ICONS.book}<span>${hi ? 'मुख्य नोट्स' : 'Notes'}</span></button>
        <button class="tab-btn ${state.selectedTab === 1 ? 'active' : ''}" data-detail-tab="1" style="${state.selectedTab === 1 ? `background:${subj.accent};` : ''}">${ICONS.quiz}<span>${hi ? 'प्रश्नोत्तर' : 'Questions'}</span></button>
        <button class="tab-btn ${state.selectedTab === 2 ? 'active' : ''}" data-detail-tab="2" style="${state.selectedTab === 2 ? `background:${subj.accent};` : ''}">${ICONS.check}<span>${hi ? `क्विज़ (${qCount})` : `Quiz (${qCount})`}</span></button>
      </div>
    `;

    if (state.isLoadingChapter || !c) {
      return `${tabsHtml}<div class="glass-card card-pad" style="text-align:center; padding:36px;">${hi ? 'अध्याय लोड हो रहा है...' : 'Loading chapter...'}</div>`;
    }

    if (state.selectedTab === 0) {
      return tabsHtml + renderNotesTab(c, subj.accent);
    }
    if (state.selectedTab === 1) {
      return tabsHtml + renderQuestionsTab(c, subj.accent);
    }
    return tabsHtml + renderQuizTab(meta, c.quiz || [], subj.accent);
  }

  function renderNotesTab(c, accent) {
    const hi = state.isHindi;
    return `
      <div class="glass-card strong" style="border-color: color-mix(in srgb, ${accent} 50%, transparent);">
        <div class="card-pad">
          <div style="display:flex; gap:8px; align-items:center; flex-wrap:wrap;">
            <span class="pill-tag" style="background: color-mix(in srgb, ${accent} 18%, transparent); color:${accent};">${esc(hi ? c.labelHi : c.labelEn)}</span>
            <span class="xs muted">${esc(hi ? c.bookHi : c.bookEn)}</span>
          </div>
          <h2 style="margin:8px 0 4px; font-size:1.28rem;">${esc(hi ? c.titleHi : c.titleEn)}</h2>
          ${c.authorHi ? `<div class="small" style="color:${accent}; font-weight:700; margin-bottom:6px;">${hi ? `रचनाकार: ${esc(c.authorHi)}` : `Author / Poet: ${esc(c.authorEn)}`}</div>` : ''}
          <p class="small muted" style="margin:8px 0 0;">${esc(hi ? c.summaryHi : c.summaryEn)}</p>
        </div>
      </div>

      ${c.bhavarthHi ? `
        <div class="glass-card" style="border-color: color-mix(in srgb, var(--warm) 50%, transparent);">
          <div class="card-pad">
            <div style="font-weight:800; color:var(--warm); margin-bottom:8px;">${hi ? 'भावार्थ एवं व्याख्या' : 'Literary Meaning (Bhavarth)'}</div>
            <p style="margin:0; font-size:0.95rem;">${esc(hi ? c.bhavarthHi : c.bhavarthEn)}</p>
          </div>
        </div>
      ` : ''}

      ${(c.shabdarth && c.shabdarth.length) ? `
        <div class="glass-card">
          <div class="card-pad">
            <div style="font-weight:800; margin-bottom:8px;">${hi ? 'शब्दार्थ (कठिन शब्द)' : 'Glossary (Shabdarth)'}</div>
            ${c.shabdarth.map((item, idx) => `
              <div style="display:flex; justify-content:space-between; gap:10px; padding:7px 0;">
                <strong style="color:${accent}; flex:0.38;">${esc(item.word)}</strong>
                <span style="flex:0.62; font-size:0.9rem;">${esc(hi ? item.meaningHi : `${item.meaningHi} — ${item.meaningEn}`)}</span>
              </div>
              ${idx < c.shabdarth.length - 1 ? '<div class="divider" style="margin:0;"></div>' : ''}
            `).join('')}
          </div>
        </div>
      ` : ''}

      ${(c.notes || []).map((sec) => `
        <div class="glass-card">
          <div class="card-pad">
            <div style="font-weight:800; font-size:1.02rem; color:${accent};">${esc(hi ? sec.headingHi : sec.headingEn)}</div>
            <div class="bullet-list">
              ${(hi ? sec.pointsHi : sec.pointsEn).map((pt) => `
                <div class="bullet-item">
                  <span class="bullet-dot" style="background:${accent};"></span>
                  <span>${esc(pt)}</span>
                </div>
              `).join('')}
            </div>
          </div>
        </div>
      `).join('')}

      ${(c.keyDefinitions && c.keyDefinitions.length) ? `
        <div class="glass-card">
          <div class="card-pad">
            <div style="font-weight:800; margin-bottom:8px;">${hi ? 'प्रमुख परिभाषाएँ एवं शब्दावली' : 'Key Terms & Definitions'}</div>
            ${c.keyDefinitions.map((d, idx) => `
              <div style="padding:6px 0;">
                <div style="font-weight:700; color:var(--primary); font-size:0.94rem;">${esc(hi ? d.termHi : d.termEn)}</div>
                <div class="small muted">${esc(hi ? d.meaningHi : d.meaningEn)}</div>
              </div>
              ${idx < c.keyDefinitions.length - 1 ? '<div class="divider" style="margin:2px 0;"></div>' : ''}
            `).join('')}
          </div>
        </div>
      ` : ''}

      ${(c.tables || []).map((tbl) => {
        const headers = hi ? tbl.headersHi : tbl.headersEn;
        const rows = hi ? tbl.rowsHi : tbl.rowsEn;
        return `
          <div class="glass-card" style="border-color: color-mix(in srgb, ${accent} 45%, transparent);">
            <div class="card-pad">
              <div style="font-weight:800;">${esc(hi ? tbl.titleHi : tbl.titleEn)}</div>
              <div class="data-table-wrap">
                <table class="data-table">
                  <thead>
                    <tr style="background: color-mix(in srgb, ${accent} 18%, transparent); color:${accent};">
                      ${headers.map((h) => `<th>${esc(h)}</th>`).join('')}
                    </tr>
                  </thead>
                  <tbody>
                    ${rows.map((r) => `<tr>${r.map((cell) => `<td>${esc(cell)}</td>`).join('')}</tr>`).join('')}
                  </tbody>
                </table>
              </div>
            </div>
          </div>
        `;
      }).join('')}
    `;
  }

  function renderQuestionsTab(c, accent) {
    const hi = state.isHindi;
    const allQ = c.importantQuestions || [];
    const filtered = state.markFilter === 0 ? allQ : allQ.filter((q) => q.marks === state.markFilter);

    const chips = [0, 1, 3, 5].map((m) => {
      const active = state.markFilter === m;
      const lbl = m === 0
        ? (hi ? `सभी प्रश्न (${allQ.length})` : `All (${allQ.length})`)
        : (hi ? `${m} अंक` : `${m} Mark`);
      return `<button class="chip-btn ${active ? 'active' : ''}" data-mark-filter="${m}" style="${active ? `background:${accent};` : ''}">${esc(lbl)}</button>`;
    }).join('');

    const cards = filtered.map((q, idx) => {
      const open = !state.collapsedQuestions[idx];
      const markColor = q.marks === 1 ? 'var(--primary)' : q.marks === 3 ? 'var(--warm)' : 'var(--secondary)';
      return `
        <div class="glass-card clickable" data-toggle-q="${idx}" style="border-color: color-mix(in srgb, ${markColor} 45%, transparent);">
          <div class="card-pad">
            <div style="display:flex; justify-content:space-between; align-items:center;">
              <span class="pill-tag" style="background: color-mix(in srgb, ${markColor} 18%, transparent); color:${markColor};">
                ${hi ? `${q.marks} अंक` : `${q.marks} Mark${q.marks > 1 ? 's' : ''}`}
              </span>
              <span class="xs muted">${open ? '▲' : '▼'}</span>
            </div>
            <div style="font-weight:700; margin-top:8px; font-size:0.96rem;">${esc(hi ? q.questionHi : q.questionEn)}</div>
            ${open ? `
              <div class="divider"></div>
              <div class="xs" style="color:${markColor}; font-weight:800;">${hi ? 'उत्तर:' : 'Answer:'}</div>
              <div class="small muted" style="margin-top:4px; line-height:1.58;">${esc(hi ? q.answerHi : q.answerEn)}</div>
            ` : ''}
          </div>
        </div>
      `;
    }).join('');

    return `<div class="scroll-chips">${chips}</div>${cards}`;
  }

  function renderQuizTab(meta, quiz, accent) {
    const hi = state.isHindi;
    if (!quiz.length) {
      return `<div class="glass-card card-pad" style="text-align:center;">${hi ? 'क्विज़ उपलब्ध नहीं है।' : 'No quiz available.'}</div>`;
    }

    const qs = state.quizState;
    const key = uniqueKey(meta);
    const best = state.quizScores[key];

    if (qs.finished) {
      const pct = Math.round((qs.score * 100) / quiz.length);
      const msg = pct >= 85
        ? (hi ? 'शानदार प्रदर्शन! परीक्षा की बेहतरीन तैयारी।' : "Outstanding score! You're exam-ready.")
        : pct >= 60
        ? (hi ? 'अच्छा प्रयास! थोड़े और अभ्यास से पूर्ण अंक मिलेंगे।' : 'Great effort! One more review will lock it in.')
        : (hi ? 'मुख्य नोट्स दोबारा पढ़ें और फिर प्रयास करें।' : 'Review the Notes tab and try again!');
      return `
        <div class="glass-card strong" style="border-color: color-mix(in srgb, var(--warm) 55%, transparent);">
          <div class="card-pad" style="text-align:center; padding:24px;">
            <div class="brand-orb" style="width:70px; height:70px; background: color-mix(in srgb, var(--warm) 22%, transparent); color:var(--warm); margin:0 auto 12px;">${ICONS.trophy}</div>
            <h2 style="margin:0;">${hi ? 'क्विज़ परिणाम' : 'Quiz Summary'}</h2>
            <div style="font-size:2.5rem; font-weight:800; color:${accent}; margin:6px 0;">${qs.score} / ${quiz.length}</div>
            <div class="small muted">${hi ? `सटीकता: ${pct}%` : `Accuracy: ${pct}%`}</div>
            ${best !== undefined ? `<div class="small" style="color:var(--correct); font-weight:700; margin-top:6px;">${hi ? `आपका सर्वश्रेष्ठ स्कोर: ${best}/${quiz.length}` : `Best Saved Score: ${best}/${quiz.length}`}</div>` : ''}
            <p style="margin:12px 0 18px;">${esc(msg)}</p>
            <button class="primary-btn" id="btn-quiz-retry" style="background:${accent};">${hi ? 'पुनः प्रयास करें (Retry)' : 'Retry Quiz'}</button>
          </div>
        </div>
      `;
    }

    const q = quiz[qs.index];
    const pct = ((qs.index + 1) * 100) / quiz.length;
    const opts = hi ? q.optionsHi : q.optionsEn;
    const letters = ['A', 'B', 'C', 'D'];
    const picked = qs.selectedOption;
    const isAnswered = picked !== null;

    return `
      <div class="glass-card">
        <div class="card-pad">
          <div style="display:flex; justify-content:space-between; align-items:center;">
            <strong>${hi ? `प्रश्न ${qs.index + 1} / ${quiz.length}` : `Question ${qs.index + 1} / ${quiz.length}`}</strong>
            <span class="pill-tag" style="background: color-mix(in srgb, ${accent} 18%, transparent); color:${accent};">${hi ? `स्कोर: ${qs.score}` : `Score: ${qs.score}`}</span>
          </div>
          <div class="progress-track">
            <div class="progress-fill" style="width:${pct}%; background:${accent};"></div>
          </div>
        </div>
      </div>

      <div class="glass-card strong" style="border-color: color-mix(in srgb, ${accent} 50%, transparent);">
        <div class="card-pad">
          <div style="font-weight:700; font-size:1.03rem;">${esc(hi ? q.questionHi : q.questionEn)}</div>
        </div>
      </div>

      ${opts.map((opt, idx) => {
        const isCorrect = idx === q.correctIndex;
        const isChosen = idx === picked;
        const cls = !isAnswered ? '' : isCorrect ? 'correct' : isChosen ? 'wrong' : '';
        const badgeColor = !isAnswered ? accent : isCorrect ? 'var(--correct)' : isChosen ? 'var(--wrong)' : 'var(--text-muted)';
        return `
          <button class="quiz-option ${cls}" data-quiz-opt="${idx}" ${isAnswered ? 'disabled' : ''}>
            <span class="opt-letter" style="background: color-mix(in srgb, ${badgeColor} 20%, transparent); color:${badgeColor};">${letters[idx] || idx + 1}</span>
            <span style="flex:1;">${esc(opt)}</span>
            ${isAnswered && isCorrect ? `<span style="color:var(--correct);">${ICONS.check}</span>` : ''}
            ${isAnswered && isChosen && !isCorrect ? `<span style="color:var(--wrong);">${ICONS.close}</span>` : ''}
          </button>
        `;
      }).join('')}

      ${isAnswered ? `
        <div class="glass-card" style="border-color: color-mix(in srgb, ${picked === q.correctIndex ? 'var(--correct)' : 'var(--wrong)'} 65%, transparent);">
          <div class="card-pad">
            <div style="font-weight:800; color:${picked === q.correctIndex ? 'var(--correct)' : 'var(--wrong)'};">
              ${picked === q.correctIndex ? (hi ? 'सही उत्तर!' : 'Correct!') : (hi ? 'गलत उत्तर — सही विकल्प हरा है' : 'Not quite — see the green answer')}
            </div>
            <div class="small" style="margin-top:4px;">${esc(hi ? q.explanationHi : q.explanationEn)}</div>
          </div>
        </div>
        <button class="primary-btn" id="btn-quiz-next" style="background:${accent};">
          <span>${qs.index < quiz.length - 1 ? (hi ? 'अगला प्रश्न' : 'Next Question') : (hi ? 'परिणाम देखें' : 'View Score Summary')}</span>
          ${ICONS.arrow}
        </button>
      ` : ''}
    `;
  }

  function renderAdminBody() {
    const hi = state.isHindi;
    const availableSubjects = getSubjectsForClass(state.adminClass);
    if (!availableSubjects.some((s) => s.key === state.adminSubject)) {
      state.adminSubject = availableSubjects[0]?.key || 'history';
    }
    const matching = state.catalog
      .filter((c) => c.classNumber === state.adminClass && c.subjectKey === state.adminSubject)
      .sort((a, b) => a.adhyayNumber - b.adhyayNumber);
    if (!matching.some((c) => uniqueKey(c) === state.adminSelectedChapterKey)) {
      state.adminSelectedChapterKey = matching[0] ? uniqueKey(matching[0]) : '';
    }
    const suggestedNum = (matching.reduce((mx, c) => Math.max(mx, c.adhyayNumber), 0)) + 1;

    const tabs = [
      { idx: 0, lbl: hi ? 'नया अध्याय' : 'New Chapter' },
      { idx: 1, lbl: hi ? 'अध्याय में जोड़ें' : 'Add Content' },
      { idx: 2, lbl: hi ? 'नया विषय' : 'New Subject' },
      { idx: 3, lbl: hi ? 'सूचना' : 'Notice' },
      { idx: 4, lbl: hi ? 'प्रबंधन' : 'Manage' },
    ];

    const classSubjectSelector = `
      <div class="two-col">
        ${[11, 12].map((cls) => `
          <button type="button" class="chip-btn ${state.adminClass === cls ? 'active' : ''}" data-adm-cls="${cls}" style="justify-content:center; ${state.adminClass === cls ? 'background:var(--primary);' : ''}">
            ${hi ? `कक्षा ${cls}` : `Class ${cls}`}
          </button>
        `).join('')}
      </div>
      <div class="scroll-chips">
        ${availableSubjects.map((s) => `
          <button type="button" class="chip-btn ${state.adminSubject === s.key ? 'active' : ''}" data-adm-subj="${s.key}" style="${state.adminSubject === s.key ? `background:${s.accent};` : ''}">
            ${esc(hi ? s.titleHi : s.titleEn)}
          </button>
        `).join('')}
      </div>
    `;

    let tabBody = '';
    if (state.adminTab === 0) {
      const partNum = state.adminClass === 11 ? 1 : 2;
      const curSubj = getSubject(state.adminSubject);
      tabBody = `
        <form id="form-new-chapter" class="glass-card strong card-pad form-stack">
          <h3 style="margin:0;">${hi ? 'नया अध्याय बनाएँ' : 'Create New Chapter'}</h3>
          ${classSubjectSelector}
          ${state.adminSubject === 'hindi' ? `
            <div>
              <span class="field-label">${hi ? 'पुस्तक चुनें (अंतरा / अंतराल):' : 'Book (Antra / Antral):'}</span>
              <div class="two-col">
                ${[
                  hi ? `अंतरा भाग-${partNum}` : `Antra Part-${partNum}`,
                  hi ? `अंतराल भाग-${partNum}` : `Antral Part-${partNum}`,
                ].map((lbl, idx) => `
                  <button type="button" class="chip-btn ${state.adminHindiBook === idx ? 'active' : ''}" data-adm-book="${idx}" style="justify-content:center; ${state.adminHindiBook === idx ? 'background:#ec4899;' : ''}">${esc(lbl)}</button>
                `).join('')}
              </div>
            </div>
          ` : `
            <div>
              <label class="field-label">${hi ? 'पुस्तक का नाम (वैकल्पिक)' : 'Book / Section Name (Optional)'}</label>
              <input type="text" name="bookName" class="field-input" placeholder="${esc(hi ? curSubj.titleHi : curSubj.titleEn)}" />
            </div>
          `}
          <div class="two-col">
            <div>
              <label class="field-label">${hi ? 'अध्याय क्र.' : 'Chapter #'}</label>
              <input type="number" min="1" name="adhyayNumber" class="field-input" value="${suggestedNum}" required />
            </div>
            <div>
              <label class="field-label">${hi ? 'लेखक / कवि' : 'Author'}</label>
              <input type="text" name="author" class="field-input" placeholder="${hi ? 'वैकल्पिक' : 'Optional'}" />
            </div>
          </div>
          <div>
            <label class="field-label">${hi ? 'अध्याय शीर्षक (हिंदी) *' : 'Chapter Title (Hindi) *'}</label>
            <input type="text" name="titleHi" class="field-input" required />
          </div>
          <div>
            <label class="field-label">${hi ? 'अंग्रेज़ी शीर्षक (वैकल्पिक)' : 'English Title (Optional)'}</label>
            <input type="text" name="titleEn" class="field-input" />
          </div>
          <div>
            <label class="field-label">${hi ? 'अध्याय सारांश (Summary)' : 'Chapter Summary'}</label>
            <textarea name="summary" rows="2" class="field-textarea"></textarea>
          </div>
          <div>
            <label class="field-label">${hi ? 'प्रथम नोट्स शीर्षक' : 'First Note Heading'}</label>
            <input type="text" name="noteHeading" class="field-input" />
          </div>
          <div>
            <label class="field-label">${hi ? 'मुख्य बिंदु (हर लाइन में एक बिंदु)' : 'Key Points (one per line)'}</label>
            <textarea name="notePoints" rows="3" class="field-textarea"></textarea>
          </div>
          <button type="submit" class="primary-btn warm-btn">${hi ? 'नया अध्याय सेव करें' : 'Save New Chapter'}</button>
        </form>
      `;
    } else if (state.adminTab === 1) {
      const types = [
        { idx: 0, lbl: hi ? 'नोट्स' : 'Notes' },
        { idx: 1, lbl: hi ? 'प्रश्न' : 'Question' },
        { idx: 2, lbl: 'MCQ' },
      ];
      tabBody = `
        <div class="glass-card strong card-pad form-stack">
          <h3 style="margin:0;">${hi ? 'अध्याय में नई सामग्री जोड़ें' : 'Add Material to Chapter'}</h3>
          ${classSubjectSelector}
          <div>
            <label class="field-label">${hi ? 'अध्याय चुनें' : 'Select Chapter'}</label>
            <select id="adm-chapter-select" class="field-select">
              ${matching.length ? matching.map((ch) => `
                <option value="${uniqueKey(ch)}" ${uniqueKey(ch) === state.adminSelectedChapterKey ? 'selected' : ''}>
                  ${esc(hi ? ch.labelHi : ch.labelEn)}: ${esc(hi ? ch.titleHi : ch.titleEn)}
                </option>
              `).join('') : `<option value="">${hi ? 'पहले इस विषय में एक अध्याय जोड़ें' : 'Add a chapter to this subject first'}</option>`}
            </select>
          </div>
          <div style="display:grid; grid-template-columns:repeat(3,1fr); gap:8px;">
            ${types.map((t) => `
              <button type="button" class="chip-btn ${state.adminItemType === t.idx ? 'active' : ''}" data-adm-itemtype="${t.idx}" style="justify-content:center; ${state.adminItemType === t.idx ? 'background:var(--primary);' : ''}">${esc(t.lbl)}</button>
            `).join('')}
          </div>
          ${state.adminItemType === 0 ? `
            <form id="form-add-note" class="form-stack">
              <input type="text" name="heading" class="field-input" placeholder="${hi ? 'नोट्स शीर्षक *' : 'Note Heading *'}" required />
              <textarea name="points" rows="4" class="field-textarea" placeholder="${hi ? 'नोट्स बिंदु (हर लाइन में एक) *' : 'Bullet Points (one per line) *'}" required></textarea>
              <button type="submit" class="primary-btn" ${matching.length ? '' : 'disabled'}>${hi ? 'नोट्स जोड़ें' : 'Add Note Section'}</button>
            </form>
          ` : state.adminItemType === 1 ? `
            <form id="form-add-question" class="form-stack">
              <div style="display:flex; gap:8px;">
                ${[1, 3, 5].map((m) => `
                  <button type="button" class="chip-btn ${state.adminMarks === m ? 'active' : ''}" data-adm-marks="${m}" style="${state.adminMarks === m ? 'background:var(--warm); color:#000;' : ''}">${hi ? `${m} अंक` : `${m} Mark`}</button>
                `).join('')}
              </div>
              <textarea name="question" rows="2" class="field-textarea" placeholder="${hi ? 'महत्वपूर्ण प्रश्न *' : 'Important Question *'}" required></textarea>
              <textarea name="answer" rows="3" class="field-textarea" placeholder="${hi ? 'उत्तर *' : 'Answer *'}" required></textarea>
              <button type="submit" class="primary-btn" ${matching.length ? '' : 'disabled'}>${hi ? 'प्रश्न जोड़ें' : 'Add Question'}</button>
            </form>
          ` : `
            <form id="form-add-quiz" class="form-stack">
              <textarea name="question" rows="2" class="field-textarea" placeholder="${hi ? 'MCQ प्रश्न *' : 'MCQ Question *'}" required></textarea>
              <input type="text" name="opt0" class="field-input" placeholder="${hi ? 'विकल्प A *' : 'Option A *'}" required />
              <input type="text" name="opt1" class="field-input" placeholder="${hi ? 'विकल्प B *' : 'Option B *'}" required />
              <input type="text" name="opt2" class="field-input" placeholder="${hi ? 'विकल्प C *' : 'Option C *'}" required />
              <input type="text" name="opt3" class="field-input" placeholder="${hi ? 'विकल्प D *' : 'Option D *'}" required />
              <span class="field-label">${hi ? 'सही विकल्प:' : 'Correct Option:'}</span>
              <div class="four-col">
                ${['A', 'B', 'C', 'D'].map((lt, idx) => `
                  <button type="button" class="chip-btn ${state.adminCorrectIdx === idx ? 'active' : ''}" data-adm-correct="${idx}" style="justify-content:center; ${state.adminCorrectIdx === idx ? 'background:var(--correct);' : ''}">${lt}</button>
                `).join('')}
              </div>
              <input type="text" name="explanation" class="field-input" placeholder="${hi ? 'स्पष्टीकरण (वैकल्पिक)' : 'Explanation (Optional)'}" />
              <button type="submit" class="primary-btn" ${matching.length ? '' : 'disabled'}>${hi ? 'MCQ क्विज़ जोड़ें' : 'Add MCQ'}</button>
            </form>
          `}
        </div>
      `;
    } else if (state.adminTab === 2) {
      tabBody = `
        <form id="form-new-subject" class="glass-card strong card-pad form-stack">
          <h3 style="margin:0;">${hi ? 'नया विषय जोड़ें' : 'Add New Subject'}</h3>
          <p class="small muted" style="margin:0;">
            ${hi
              ? 'यहाँ नया विषय बनाने के बाद आप \'नया अध्याय\' टैब से उसमें अध्याय, नोट्स, प्रश्न और क्विज़ जोड़ सकते हैं।'
              : "After adding a subject here, switch to 'New Chapter' to add chapters, notes, Q&A and MCQs to it."}
          </p>
          <div style="display:flex; gap:8px; flex-wrap:wrap;">
            ${[
              [0, hi ? 'कक्षा 11 व 12' : 'Class 11 & 12'],
              [11, hi ? 'कक्षा 11' : 'Class 11'],
              [12, hi ? 'कक्षा 12' : 'Class 12'],
            ].map(([cls, lbl]) => `
              <button type="button" class="chip-btn ${state.adminSubjectClassFilter === cls ? 'active' : ''}" data-adm-subj-cls="${cls}" style="${state.adminSubjectClassFilter === cls ? 'background:var(--primary);' : ''}">${esc(lbl)}</button>
            `).join('')}
          </div>
          <div>
            <label class="field-label">${hi ? 'विषय का नाम (हिंदी) *' : 'Subject Name (Hindi) *'}</label>
            <input type="text" name="titleHi" class="field-input" placeholder="${hi ? 'जैसे: गृह विज्ञान / चित्रकला' : 'e.g. Home Science / Fine Arts'}" required />
          </div>
          <div>
            <label class="field-label">${hi ? 'विषय का नाम (English - वैकल्पिक)' : 'Subject Name (English - Optional)'}</label>
            <input type="text" name="titleEn" class="field-input" placeholder="e.g. Home Science" />
          </div>
          <div>
            <label class="field-label">${hi ? 'संक्षिप्त विवरण / उप-शीर्षक (वैकल्पिक)' : 'Short Subtitle (Optional)'}</label>
            <input type="text" name="subtitleHi" class="field-input" placeholder="${hi ? 'जैसे: पोषण, परिवार एवं संसाधन प्रबंधन' : 'e.g. Nutrition & Resource Management'}" />
          </div>
          <div>
            <span class="field-label">${hi ? 'विषय का रंग चुनें:' : 'Choose Subject Color:'}</span>
            <div class="scroll-chips">
              ${ACCENT_SWATCHES.map(([key, lHi, lEn]) => {
                const sw = ACCENT_MAP[key];
                const act = state.adminSubjectAccent === key;
                return `<button type="button" class="chip-btn ${act ? 'active' : ''}" data-adm-subj-accent="${key}" style="${act ? `background:${sw}; border-color:${sw}; color:#fff;` : `border-color:${sw}; color:${sw};`}">${esc(hi ? lHi : lEn)}</button>`;
              }).join('')}
            </div>
          </div>
          <button type="submit" class="primary-btn warm-btn">${hi ? 'नया विषय सेव करें' : 'Save New Subject'}</button>
        </form>
      `;
    } else if (state.adminTab === 3) {
      tabBody = `
        <form id="form-add-notice" class="glass-card strong card-pad form-stack">
          <h3 style="margin:0;">${hi ? 'छात्रों के लिए नई सूचना जोड़ें' : 'Publish Study Notice'}</h3>
          <div style="display:flex; gap:8px; flex-wrap:wrap;">
            ${[
              [0, hi ? 'दोनों कक्षाएँ' : 'Both'],
              [11, hi ? 'कक्षा 11' : 'Class 11'],
              [12, hi ? 'कक्षा 12' : 'Class 12'],
            ].map(([cls, lbl]) => `
              <button type="button" class="chip-btn ${state.adminNoticeClass === cls ? 'active' : ''}" data-adm-notice-cls="${cls}" style="${state.adminNoticeClass === cls ? 'background:var(--secondary);' : ''}">${esc(lbl)}</button>
            `).join('')}
          </div>
          <input type="text" name="title" class="field-input" placeholder="${hi ? 'सूचना शीर्षक *' : 'Notice Title *'}" required />
          <textarea name="message" rows="3" class="field-textarea" placeholder="${hi ? 'संदेश / विवरण *' : 'Notice Message *'}" required></textarea>
          <button type="submit" class="primary-btn" style="background:var(--secondary);">${hi ? 'सूचना प्रकाशित करें' : 'Publish Notice'}</button>
        </form>
      `;
    } else {
      const store = state.customStore;
      const overlays = Object.entries(store.chapterOverlays || {});
      tabBody = `
        <div class="glass-card strong card-pad form-stack">
          <h3 style="margin:0;">${hi ? 'जोड़ी गई सामग्री का सारांश' : 'Added Content Summary'}</h3>
          <p class="small muted" style="margin:0;">
            ${hi
              ? `नए विषय: ${store.customSubjects.length} • नए अध्याय: ${store.customChapters.length} • अपडेटेड अध्याय: ${overlays.length} • सूचनाएँ: ${store.notices.length}`
              : `New Subjects: ${store.customSubjects.length} • New Chapters: ${store.customChapters.length} • Updated Chapters: ${overlays.length} • Notices: ${store.notices.length}`}
          </p>
          <button type="button" class="outline-btn" id="btn-export-json" style="border-color:var(--primary); color:var(--primary);">
            ${ICONS.download}<span>${hi ? 'कस्टम डेटा डाउनलोड करें (JSON)' : 'Download Custom Backup (JSON)'}</span>
          </button>
        </div>

        ${store.customSubjects.map((cs) => {
          const sw = ACCENT_MAP[cs.accentKey] || 'var(--primary)';
          const chCount = state.catalog.filter((c) => c.subjectKey === cs.key).length;
          return `
            <div class="glass-card card-row" style="border-color: color-mix(in srgb, ${sw} 50%, transparent);">
              <div style="flex:1; min-width:0;">
                <div class="xs" style="color:${sw}; font-weight:700;">${cs.classFilter === 11 ? (hi ? 'कक्षा 11' : 'Class 11') : cs.classFilter === 12 ? (hi ? 'कक्षा 12' : 'Class 12') : (hi ? 'कक्षा 11 व 12' : 'Class 11 & 12')} • ${hi ? `${chCount} अध्याय` : `${chCount} Chapters`}</div>
                <div style="font-weight:700;">${esc(hi ? cs.titleHi : cs.titleEn)}</div>
              </div>
              <button class="icon-btn" data-del-subject="${esc(cs.key)}" style="color:var(--wrong);">${ICONS.trash}</button>
            </div>
          `;
        }).join('')}

        ${store.customChapters.map((ch) => {
          const k = uniqueKey(ch);
          return `
            <div class="glass-card card-row">
              <div style="flex:1; min-width:0; cursor:pointer;" data-open-chapter="${k}">
                <div class="xs" style="color:var(--warm); font-weight:700;">${hi ? `कक्षा ${ch.classNumber}` : `Class ${ch.classNumber}`} • ${esc(hi ? ch.labelHi : ch.labelEn)}</div>
                <div style="font-weight:700;">${esc(hi ? ch.titleHi : ch.titleEn)}</div>
              </div>
              <button class="icon-btn" data-del-chapter="${k}" style="color:var(--wrong);">${ICONS.trash}</button>
            </div>
          `;
        }).join('')}

        ${overlays.map(([k, ov]) => `
          <div class="glass-card card-row">
            <div style="flex:1; min-width:0;">
              <div style="font-weight:700;">${esc(k)}</div>
              <div class="xs muted">${hi ? `नोट्स: ${ov.extraNotes?.length || 0} • प्रश्न: ${ov.extraQuestions?.length || 0} • MCQ: ${ov.extraQuiz?.length || 0}` : `Notes: ${ov.extraNotes?.length || 0} • Q&A: ${ov.extraQuestions?.length || 0} • MCQ: ${ov.extraQuiz?.length || 0}`}</div>
            </div>
            <button class="icon-btn" data-del-overlay="${k}" style="color:var(--wrong);">${ICONS.trash}</button>
          </div>
        `).join('')}

        ${store.notices.map((n) => `
          <div class="glass-card card-row">
            <div style="flex:1; min-width:0;">
              <div style="font-weight:700;">${esc(hi ? n.titleHi : n.titleEn)}</div>
              <div class="xs muted">${esc(hi ? n.messageHi : n.messageEn)}</div>
            </div>
            <button class="icon-btn" data-del-notice="${esc(n.id)}" style="color:var(--wrong);">${ICONS.trash}</button>
          </div>
        `).join('')}
      `;
    }

    return `
      <div class="glass-card strong" style="border-color: color-mix(in srgb, var(--warm) 55%, transparent);">
        <div class="card-row">
          <div class="num-pill" style="background: color-mix(in srgb, var(--warm) 20%, transparent); color:var(--warm);">${ICONS.admin}</div>
          <div>
            <div style="font-weight:800;">${hi ? 'एडमिन सामग्री केंद्र' : 'Admin Content Studio'}</div>
            <div class="small muted">${hi ? 'नए अध्याय, नोट्स, प्रश्न, MCQ क्विज़ व सूचनाएँ जोड़ें' : 'Add new chapters, notes, questions, MCQs & notices'}</div>
          </div>
        </div>
      </div>

      ${state.adminFeedback ? `
        <div class="glass-card strong" style="border-color: var(--correct);">
          <div class="card-row" style="padding:10px 14px;">
            <span style="color:var(--correct);">${ICONS.check}</span>
            <span class="small" style="flex:1; font-weight:700;">${esc(state.adminFeedback)}</span>
            <button class="icon-btn" id="btn-dismiss-feedback">${ICONS.close}</button>
          </div>
        </div>
      ` : ''}

      <div class="scroll-chips">
        ${tabs.map((t) => `
          <button class="chip-btn ${state.adminTab === t.idx ? 'active' : ''}" data-adm-tab="${t.idx}" style="${state.adminTab === t.idx ? 'background:var(--warm); color:#000;' : ''}">${esc(t.lbl)}</button>
        `).join('')}
      </div>

      ${tabBody}
    `;
  }

  function renderLoginModal() {
    if (!state.showLoginModal) return '';
    const hi = state.isHindi;
    const role = state.userSession?.role || 'GUEST';
    const isAdmin = role === 'ADMIN';

    return `
      <div class="modal-backdrop" id="modal-backdrop">
        <div class="modal-card" style="border-color: color-mix(in srgb, ${isAdmin || state.loginTab === 'admin' ? 'var(--warm)' : 'var(--primary)'} 55%, transparent);">
          <div style="display:flex; justify-content:space-between; align-items:center;">
            <div style="display:flex; align-items:center; gap:10px;">
              <span class="brand-orb">${isAdmin || state.loginTab === 'admin' ? ICONS.admin : ICONS.user}</span>
              <div>
                <div style="font-weight:800; font-size:1.1rem;">
                  ${isAdmin ? (hi ? 'एडमिन अकाउंट' : 'Admin Account') : role === 'STUDENT' ? (hi ? 'छात्र प्रोफ़ाइल' : 'Student Profile') : (hi ? 'लॉगिन केंद्र' : 'Account Login')}
                </div>
                <div class="xs muted">${hi ? 'अलतमश लर्न • छात्र एवं एडमिन' : 'Altamash Learn • Student & Admin'}</div>
              </div>
            </div>
            <button class="icon-btn" id="btn-close-modal" aria-label="${hi ? 'बंद करें' : 'Close'}">${ICONS.close}</button>
          </div>

          ${role !== 'GUEST' ? `
            <div class="glass-card card-pad" style="border-color: color-mix(in srgb, ${isAdmin ? 'var(--warm)' : 'var(--primary)'} 50%, transparent);">
              <div class="xs" style="font-weight:800; color:${isAdmin ? 'var(--warm)' : 'var(--primary)'};">
                ${isAdmin ? (hi ? 'एडमिन एक्सेस सक्रिय' : 'Admin Access Active') : (hi ? 'लॉगिन सफल • छात्र' : 'Logged In • Student')}
              </div>
              <div style="font-weight:800; font-size:1.05rem; margin-top:4px;">${esc(state.userSession.name || (isAdmin ? 'Admin' : 'Student'))}</div>
              ${!isAdmin ? `<div class="small muted">${hi ? `कक्षा ${state.userSession.studentClass}` : `Class ${state.userSession.studentClass}`}${state.userSession.studentId ? ` • ${esc(state.userSession.studentId)}` : ''}</div>` : `<div class="small muted">${hi ? 'आप नए अध्याय, नोट्स, प्रश्न, MCQ क्विज़ और सूचनाएँ जोड़ सकते हैं।' : 'You can add new chapters, notes, questions, MCQs & notices.'}</div>`}
            </div>
            ${isAdmin ? `<button class="primary-btn warm-btn" id="btn-modal-open-admin">${hi ? 'एडमिन पैनल खोलें (नई चीज़ें जोड़ें)' : 'Open Admin Panel (Add Content)'}</button>` : ''}
            <button class="outline-btn" id="btn-logout" style="border-color:var(--wrong); color:var(--wrong);">${hi ? 'लॉगआउट / अकाउंट बदलें' : 'Logout / Switch Account'}</button>
          ` : `
            <div class="two-col" style="padding:4px; border-radius:14px; background:var(--surface); border:1px solid var(--border);">
              <button class="tab-btn ${state.loginTab === 'student' ? 'active' : ''}" data-login-tab="student" style="${state.loginTab === 'student' ? 'background:var(--primary);' : ''}">${hi ? 'छात्र लॉगिन' : 'Student Login'}</button>
              <button class="tab-btn ${state.loginTab === 'admin' ? 'active' : ''}" data-login-tab="admin" style="${state.loginTab === 'admin' ? 'background:var(--warm); color:#000;' : ''}">${hi ? 'एडमिन लॉगिन' : 'Admin Login'}</button>
            </div>

            ${state.loginTab === 'student' ? `
              <form id="form-student-login" class="form-stack">
                <div>
                  <label class="field-label">${hi ? 'आपका नाम *' : 'Your Name *'}</label>
                  <input type="text" name="name" class="field-input" placeholder="${hi ? 'जैसे: अलतमश अंसारी' : 'e.g. Altamash Ansari'}" required />
                </div>
                <div>
                  <span class="field-label">${hi ? 'अपनी कक्षा चुनें:' : 'Select Your Class:'}</span>
                  <div class="two-col">
                    ${[11, 12].map((cls) => `
                      <label class="chip-btn" style="justify-content:center; border-color:var(--primary);">
                        <input type="radio" name="studentClass" value="${cls}" ${cls === 12 ? 'checked' : ''} style="accent-color:var(--primary);" />
                        <span>${hi ? `कक्षा ${cls}` : `Class ${cls}`}</span>
                      </label>
                    `).join('')}
                  </div>
                </div>
                <div>
                  <label class="field-label">${hi ? 'रोल नं. / मोबाइल (वैकल्पिक)' : 'Roll No. / Phone (Optional)'}</label>
                  <input type="text" name="studentId" class="field-input" />
                </div>
                ${state.loginError ? `<p class="error-text">${esc(state.loginError)}</p>` : ''}
                <button type="submit" class="primary-btn">${hi ? 'छात्र लॉगिन करें' : 'Login as Student'}</button>
              </form>
            ` : `
              <form id="form-admin-login" class="form-stack">
                <div class="glass-card card-pad" style="border-color: color-mix(in srgb, var(--warm) 40%, transparent); background: color-mix(in srgb, var(--warm) 10%, transparent);">
                  <div class="xs">${hi ? 'एडमिन लॉगिन से आप ऐप में नए अध्याय, नोट्स, महत्वपूर्ण प्रश्न, MCQ क्विज़ और सूचनाएँ जोड़ सकते हैं।' : 'Admin access lets you add new chapters, notes, questions, MCQs, and notices.'}</div>
                </div>
                <div>
                  <label class="field-label">${hi ? 'एडमिन पासवर्ड दर्ज करें *' : 'Enter Admin Password *'}</label>
                  <div class="pwd-wrap">
                    <input type="${state.showAdminPwd ? 'text' : 'password'}" name="password" class="field-input" required autocomplete="off" />
                    <button type="button" class="icon-btn pwd-toggle" id="btn-toggle-pwd" aria-label="${hi ? 'पासवर्ड दिखाएँ/छिपाएँ' : 'Toggle password'}">
                      ${state.showAdminPwd ? ICONS.eyeOff : ICONS.eye}
                    </button>
                  </div>
                </div>
                ${state.loginError ? `<p class="error-text">${esc(state.loginError)}</p>` : ''}
                <button type="submit" class="primary-btn warm-btn">${hi ? 'एडमिन पैनल खोलें' : 'Unlock Admin'}</button>
              </form>
            `}
          `}
        </div>
      </div>
    `;
  }

  function render() {
    const app = document.getElementById('app');
    const cur = state.screenStack[state.screenStack.length - 1];
    let bodyHtml = '';
    if (state.isLoadingCatalog && cur.type === 'home') {
      bodyHtml = `<div class="glass-card card-pad" style="text-align:center;">${state.isHindi ? 'पाठ्यक्रम लोड हो रहा है...' : 'Loading syllabus...'}</div>`;
    } else if (cur.type === 'home') {
      bodyHtml = renderHomeBody(false);
    } else if (cur.type === 'subjects') {
      bodyHtml = renderSubjectsBody(cur.classNumber);
    } else if (cur.type === 'chapters') {
      bodyHtml = renderChaptersBody(cur.classNumber, cur.subjectKey);
    } else if (cur.type === 'detail') {
      bodyHtml = renderDetailBody(cur.meta);
    } else if (cur.type === 'admin') {
      bodyHtml = renderAdminBody();
    }

    app.innerHTML = `${renderTopBar()}<main class="main-content">${bodyHtml}</main>${renderLoginModal()}`;
    bindDynamicEvents();
  }

  function bindDynamicEvents() {
    const searchInput = document.getElementById('home-search-input');
    if (searchInput) {
      searchInput.addEventListener('input', (e) => {
        state.searchQuery = e.target.value;
        const dynamicArea = document.getElementById('home-dynamic-area');
        if (dynamicArea) {
          dynamicArea.innerHTML = renderHomeBody(true);
        }
      });
    }

    const admSelect = document.getElementById('adm-chapter-select');
    if (admSelect) {
      admSelect.addEventListener('change', (e) => {
        state.adminSelectedChapterKey = e.target.value;
      });
    }

    const forms = [
      ['form-student-login', handleStudentLogin],
      ['form-admin-login', handleAdminLogin],
      ['form-new-subject', handleNewSubject],
      ['form-new-chapter', handleNewChapter],
      ['form-add-note', handleAddNote],
      ['form-add-question', handleAddQuestion],
      ['form-add-quiz', handleAddQuiz],
      ['form-add-notice', handleAddNotice],
    ];
    for (const [id, fn] of forms) {
      const form = document.getElementById(id);
      if (form) form.addEventListener('submit', fn);
    }
  }

  function handleStudentLogin(e) {
    e.preventDefault();
    const fd = new FormData(e.target);
    const name = String(fd.get('name') || '').trim();
    if (!name) {
      state.loginError = state.isHindi ? 'कृपया अपना नाम दर्ज करें।' : 'Please enter your name.';
      render();
      return;
    }
    const studentClass = Number(fd.get('studentClass')) === 11 ? 11 : 12;
    const studentId = String(fd.get('studentId') || '').trim();
    state.userSession = { role: 'STUDENT', name, studentClass, studentId };
    saveJsonStorage(STORAGE_KEYS.SESSION, state.userSession);
    state.showLoginModal = false;
    state.loginError = '';
    render();
  }

  function handleAdminLogin(e) {
    e.preventDefault();
    const fd = new FormData(e.target);
    const pwd = String(fd.get('password') || '');
    if (!verifyAdminPassword(pwd)) {
      state.loginError = state.isHindi
        ? 'गलत एडमिन पासवर्ड! कृपया सही पासवर्ड दर्ज करें।'
        : 'Incorrect admin password! Please try again.';
      render();
      return;
    }
    state.userSession = { role: 'ADMIN', name: 'Admin', studentClass: 12, studentId: '' };
    saveJsonStorage(STORAGE_KEYS.SESSION, state.userSession);
    state.showLoginModal = false;
    state.loginError = '';
    state.adminFeedback = '';
    pushScreen({ type: 'admin' });
  }

  function handleNewSubject(e) {
    e.preventDefault();
    const fd = new FormData(e.target);
    const rawHi = String(fd.get('titleHi') || '').trim();
    const rawEn = String(fd.get('titleEn') || '').trim();
    const titleHi = rawHi || rawEn;
    const titleEn = rawEn || rawHi;
    if (!titleHi) return;
    const subtitleHi = String(fd.get('subtitleHi') || '').trim();
    const slugBase = titleEn.toLowerCase().replace(/[^a-z0-9]+/g, '_').replace(/^_+|_+$/g, '').slice(0, 20) || 'subj';
    const key = `custom_${slugBase}_${Date.now() % 100000}`;
    state.customStore.customSubjects.push({
      key,
      titleHi,
      titleEn,
      subtitleHi,
      subtitleEn: subtitleHi,
      classFilter: state.adminSubjectClassFilter,
      accentKey: state.adminSubjectAccent,
      createdAtMs: Date.now(),
    });
    saveCustomStore(state.customStore);
    state.adminSubject = key;
    state.adminFeedback = state.isHindi
      ? `नया विषय '${titleHi}' जोड़ दिया गया! अब आप इसमें अध्याय जोड़ सकते हैं।`
      : `Subject '${titleEn}' added! You can now add chapters to it.`;
    render();
  }

  function handleNewChapter(e) {
    e.preventDefault();
    const fd = new FormData(e.target);
    const num = Math.max(1, Number(fd.get('adhyayNumber')) || 1);
    const titleHi = String(fd.get('titleHi') || '').trim();
    const titleEn = String(fd.get('titleEn') || '').trim() || titleHi;
    const author = String(fd.get('author') || '').trim();
    const customBook = String(fd.get('bookName') || '').trim();
    const summary = String(fd.get('summary') || '').trim() || titleHi;
    const noteHeading = String(fd.get('noteHeading') || '').trim() || (state.isHindi ? 'मुख्य बिंदु' : 'Key Points');
    const notePoints = String(fd.get('notePoints') || '')
      .split(/\r?\n/)
      .map((s) => s.replace(/^[•\-]\s*/, '').trim())
      .filter(Boolean);

    const subj = getSubject(state.adminSubject);
    const partNum = state.adminClass === 11 ? 1 : 2;
    const bookHi = state.adminSubject === 'hindi'
      ? (state.adminHindiBook === 0 ? `अंतरा भाग-${partNum}` : `अंतराल भाग-${partNum}`)
      : (customBook || subj.titleHi);
    const bookEn = state.adminSubject === 'hindi'
      ? (state.adminHindiBook === 0 ? `Antra Part-${partNum}` : `Antral Part-${partNum}`)
      : (customBook || subj.titleEn);

    const ch = {
      classNumber: state.adminClass,
      subjectKey: state.adminSubject,
      adhyayNumber: num,
      labelHi: `अध्याय ${num}`,
      labelEn: `Chapter ${num}`,
      bookHi,
      bookEn,
      sectionHi: 'एडमिन सामग्री',
      sectionEn: 'Admin Addition',
      authorHi: author,
      authorEn: author,
      titleHi,
      titleEn,
      subtitleHi: summary.slice(0, 70),
      subtitleEn: summary.slice(0, 70),
      summaryHi: summary,
      summaryEn: summary,
      notes: notePoints.length ? [{ headingHi: noteHeading, headingEn: noteHeading, pointsHi: notePoints, pointsEn: notePoints }] : [],
      keyDefinitions: [],
      tables: [],
      importantQuestions: [],
      quiz: [],
    };

    const key = uniqueKey(ch);
    state.customStore.customChapters = state.customStore.customChapters.filter((c) => uniqueKey(c) !== key).concat(ch);
    saveCustomStore(state.customStore);
    chapterCache.delete(key);
    rebuildCatalog();
    state.adminFeedback = state.isHindi
      ? `नया अध्याय '${ch.labelHi}: ${ch.titleHi}' जोड़ दिया गया!`
      : `Added '${ch.labelEn}: ${ch.titleEn}'!`;
    render();
  }

  function ensureOverlay(key) {
    if (!state.customStore.chapterOverlays[key]) {
      state.customStore.chapterOverlays[key] = { extraNotes: [], extraQuestions: [], extraQuiz: [] };
    }
    return state.customStore.chapterOverlays[key];
  }

  function handleAddNote(e) {
    e.preventDefault();
    const key = state.adminSelectedChapterKey;
    if (!key) return;
    const fd = new FormData(e.target);
    const heading = String(fd.get('heading') || '').trim();
    const points = String(fd.get('points') || '').split(/\r?\n/).map((s) => s.trim()).filter(Boolean);
    if (!points.length) return;
    ensureOverlay(key).extraNotes.push({ headingHi: heading, headingEn: heading, pointsHi: points, pointsEn: points });
    saveCustomStore(state.customStore);
    chapterCache.delete(key);
    rebuildCatalog();
    state.adminFeedback = state.isHindi ? 'नए नोट्स जोड़ दिए गए!' : 'Added note section!';
    render();
  }

  function handleAddQuestion(e) {
    e.preventDefault();
    const key = state.adminSelectedChapterKey;
    if (!key) return;
    const fd = new FormData(e.target);
    const q = String(fd.get('question') || '').trim();
    const a = String(fd.get('answer') || '').trim();
    ensureOverlay(key).extraQuestions.push({ marks: state.adminMarks, questionHi: q, questionEn: q, answerHi: a, answerEn: a });
    saveCustomStore(state.customStore);
    chapterCache.delete(key);
    rebuildCatalog();
    state.adminFeedback = state.isHindi ? `${state.adminMarks} अंक का प्रश्न जोड़ दिया गया!` : `Added ${state.adminMarks}-mark question!`;
    render();
  }

  function handleAddQuiz(e) {
    e.preventDefault();
    const key = state.adminSelectedChapterKey;
    if (!key) return;
    const fd = new FormData(e.target);
    const q = String(fd.get('question') || '').trim();
    const opts = [0, 1, 2, 3].map((i) => String(fd.get(`opt${i}`) || '').trim());
    const exp = String(fd.get('explanation') || '').trim() || `सही उत्तर: ${opts[state.adminCorrectIdx]}`;
    ensureOverlay(key).extraQuiz.push({
      id: Date.now(),
      questionHi: q,
      questionEn: q,
      optionsHi: opts,
      optionsEn: opts,
      correctIndex: state.adminCorrectIdx,
      explanationHi: exp,
      explanationEn: exp,
    });
    saveCustomStore(state.customStore);
    chapterCache.delete(key);
    rebuildCatalog();
    state.adminFeedback = state.isHindi ? 'नया MCQ क्विज़ जोड़ दिया गया!' : 'Added new MCQ!';
    render();
  }

  function handleAddNotice(e) {
    e.preventDefault();
    const fd = new FormData(e.target);
    const title = String(fd.get('title') || '').trim();
    const message = String(fd.get('message') || '').trim();
    state.customStore.notices.unshift({
      id: `n_${Date.now()}`,
      titleHi: title,
      titleEn: title,
      messageHi: message,
      messageEn: message,
      classFilter: state.adminNoticeClass,
      createdAtMs: Date.now(),
    });
    saveCustomStore(state.customStore);
    state.adminFeedback = state.isHindi ? 'नई सूचना प्रकाशित हो गई!' : 'Notice published!';
    render();
  }

  // Global delegated click handler
  document.addEventListener('click', (e) => {
    const t = e.target;

    if (t.closest('#btn-back')) {
      popScreen();
      return;
    }
    if (t.closest('#btn-lang')) {
      state.isHindi = !state.isHindi;
      localStorage.setItem(STORAGE_KEYS.IS_HINDI, String(state.isHindi));
      applyThemeAndLang();
      render();
      return;
    }
    if (t.closest('#btn-theme')) {
      state.themeMenuOpen = !state.themeMenuOpen;
      render();
      return;
    }
    const themePick = t.closest('[data-theme-pick]');
    if (themePick) {
      state.themeMode = themePick.getAttribute('data-theme-pick');
      state.themeMenuOpen = false;
      localStorage.setItem(STORAGE_KEYS.THEME, state.themeMode);
      applyThemeAndLang();
      render();
      return;
    }
    if (state.themeMenuOpen && !t.closest('.theme-wrap')) {
      state.themeMenuOpen = false;
      render();
    }
    if (t.closest('#btn-login') || t.closest('#home-student-card')) {
      state.showLoginModal = true;
      state.loginError = '';
      render();
      return;
    }
    if (t.closest('#btn-close-modal') || t.id === 'modal-backdrop') {
      state.showLoginModal = false;
      state.loginError = '';
      render();
      return;
    }
    const loginTabBtn = t.closest('[data-login-tab]');
    if (loginTabBtn) {
      state.loginTab = loginTabBtn.getAttribute('data-login-tab');
      state.loginError = '';
      render();
      return;
    }
    if (t.closest('#btn-toggle-pwd')) {
      state.showAdminPwd = !state.showAdminPwd;
      render();
      return;
    }
    if (t.closest('#btn-logout')) {
      state.userSession = { role: 'GUEST', name: '', studentClass: 12, studentId: '' };
      saveJsonStorage(STORAGE_KEYS.SESSION, state.userSession);
      state.showLoginModal = false;
      state.screenStack = state.screenStack.filter((s) => s.type !== 'admin');
      if (!state.screenStack.length) state.screenStack = [{ type: 'home' }];
      render();
      return;
    }
    if (t.closest('#btn-modal-open-admin') || t.closest('#home-admin-card')) {
      state.showLoginModal = false;
      state.adminFeedback = '';
      if (state.screenStack[state.screenStack.length - 1].type !== 'admin') {
        pushScreen({ type: 'admin' });
      } else {
        render();
      }
      return;
    }
    if (t.closest('#btn-clear-search')) {
      state.searchQuery = '';
      render();
      return;
    }
    const clsCard = t.closest('[data-open-class]');
    if (clsCard) {
      pushScreen({ type: 'subjects', classNumber: Number(clsCard.getAttribute('data-open-class')) });
      return;
    }
    const subjCard = t.closest('[data-open-subject]');
    if (subjCard) {
      const cur = state.screenStack[state.screenStack.length - 1];
      pushScreen({ type: 'chapters', classNumber: cur.classNumber, subjectKey: subjCard.getAttribute('data-open-subject') });
      return;
    }
    const chCard = t.closest('[data-open-chapter]');
    if (chCard) {
      const k = chCard.getAttribute('data-open-chapter');
      const meta = state.catalog.find((c) => uniqueKey(c) === k);
      if (meta) openChapter(meta, 0);
      return;
    }
    if (t.closest('#btn-resume-chapter') && state.continueReading) {
      const meta = state.catalog.find((c) =>
        c.classNumber === state.continueReading.classNumber &&
        c.subjectKey === state.continueReading.subjectKey &&
        c.adhyayNumber === state.continueReading.adhyayNumber
      );
      if (meta) openChapter(meta, state.continueReading.tabIndex || 0);
      return;
    }
    const detailTab = t.closest('[data-detail-tab]');
    if (detailTab) {
      state.selectedTab = Number(detailTab.getAttribute('data-detail-tab'));
      if (state.continueReading) {
        state.continueReading.tabIndex = state.selectedTab;
        saveJsonStorage(STORAGE_KEYS.CONTINUE, state.continueReading);
      }
      render();
      return;
    }
    const markChip = t.closest('[data-mark-filter]');
    if (markChip) {
      state.markFilter = Number(markChip.getAttribute('data-mark-filter'));
      render();
      return;
    }
    const toggleQ = t.closest('[data-toggle-q]');
    if (toggleQ) {
      const idx = Number(toggleQ.getAttribute('data-toggle-q'));
      state.collapsedQuestions[idx] = !state.collapsedQuestions[idx];
      render();
      return;
    }
    const quizOpt = t.closest('[data-quiz-opt]');
    if (quizOpt && state.quizState.selectedOption === null && state.activeChapter) {
      const optIdx = Number(quizOpt.getAttribute('data-quiz-opt'));
      const q = state.activeChapter.quiz[state.quizState.index];
      state.quizState.selectedOption = optIdx;
      if (optIdx === q.correctIndex) state.quizState.score += 1;
      render();
      return;
    }
    if (t.closest('#btn-quiz-next') && state.activeChapter) {
      const quiz = state.activeChapter.quiz || [];
      if (state.quizState.index < quiz.length - 1) {
        state.quizState.index += 1;
        state.quizState.selectedOption = null;
      } else {
        const cur = state.screenStack[state.screenStack.length - 1];
        const key = uniqueKey(cur.meta);
        const prev = state.quizScores[key] ?? -1;
        if (state.quizState.score > prev) {
          state.quizScores[key] = state.quizState.score;
          saveJsonStorage(STORAGE_KEYS.QUIZ_SCORES, state.quizScores);
        }
        state.quizState.finished = true;
      }
      render();
      return;
    }
    if (t.closest('#btn-quiz-retry')) {
      state.quizState = { index: 0, selectedOption: null, score: 0, finished: false };
      render();
      return;
    }
    const admTab = t.closest('[data-adm-tab]');
    if (admTab) { state.adminTab = Number(admTab.getAttribute('data-adm-tab')); render(); return; }
    const admCls = t.closest('[data-adm-cls]');
    if (admCls) { state.adminClass = Number(admCls.getAttribute('data-adm-cls')); render(); return; }
    const admSubj = t.closest('[data-adm-subj]');
    if (admSubj) { state.adminSubject = admSubj.getAttribute('data-adm-subj'); render(); return; }
    const admBook = t.closest('[data-adm-book]');
    if (admBook) { state.adminHindiBook = Number(admBook.getAttribute('data-adm-book')); render(); return; }
    const admType = t.closest('[data-adm-itemtype]');
    if (admType) { state.adminItemType = Number(admType.getAttribute('data-adm-itemtype')); render(); return; }
    const admMarks = t.closest('[data-adm-marks]');
    if (admMarks) { state.adminMarks = Number(admMarks.getAttribute('data-adm-marks')); render(); return; }
    const admCorrect = t.closest('[data-adm-correct]');
    if (admCorrect) { state.adminCorrectIdx = Number(admCorrect.getAttribute('data-adm-correct')); render(); return; }
    const admNoticeCls = t.closest('[data-adm-notice-cls]');
    if (admNoticeCls) { state.adminNoticeClass = Number(admNoticeCls.getAttribute('data-adm-notice-cls')); render(); return; }
    const admSubjCls = t.closest('[data-adm-subj-cls]');
    if (admSubjCls) { state.adminSubjectClassFilter = Number(admSubjCls.getAttribute('data-adm-subj-cls')); render(); return; }
    const admSubjAccent = t.closest('[data-adm-subj-accent]');
    if (admSubjAccent) { state.adminSubjectAccent = admSubjAccent.getAttribute('data-adm-subj-accent'); render(); return; }
    if (t.closest('#btn-dismiss-feedback')) { state.adminFeedback = ''; render(); return; }
    if (t.closest('#btn-export-json')) {
      const blob = new Blob([JSON.stringify(state.customStore, null, 2)], { type: 'application/json' });
      const a = document.createElement('a');
      a.href = URL.createObjectURL(blob);
      a.download = 'altamash-learn-custom-data.json';
      a.click();
      return;
    }
    const delSubj = t.closest('[data-del-subject]');
    if (delSubj) {
      const sKey = delSubj.getAttribute('data-del-subject');
      state.customStore.customSubjects = state.customStore.customSubjects.filter((s) => s.key !== sKey);
      const removedChKeys = new Set(state.customStore.customChapters.filter((c) => c.subjectKey === sKey).map(uniqueKey));
      state.customStore.customChapters = state.customStore.customChapters.filter((c) => c.subjectKey !== sKey);
      for (const rk of removedChKeys) {
        delete state.customStore.chapterOverlays[rk];
        chapterCache.delete(rk);
      }
      saveCustomStore(state.customStore);
      rebuildCatalog();
      render();
      return;
    }
    const delCh = t.closest('[data-del-chapter]');
    if (delCh) {
      const k = delCh.getAttribute('data-del-chapter');
      state.customStore.customChapters = state.customStore.customChapters.filter((c) => uniqueKey(c) !== k);
      delete state.customStore.chapterOverlays[k];
      saveCustomStore(state.customStore);
      chapterCache.delete(k);
      rebuildCatalog();
      render();
      return;
    }
    const delOv = t.closest('[data-del-overlay]');
    if (delOv) {
      const k = delOv.getAttribute('data-del-overlay');
      delete state.customStore.chapterOverlays[k];
      saveCustomStore(state.customStore);
      chapterCache.delete(k);
      rebuildCatalog();
      render();
      return;
    }
    const delNot = t.closest('[data-del-notice]');
    if (delNot) {
      const id = delNot.getAttribute('data-del-notice');
      state.customStore.notices = state.customStore.notices.filter((n) => n.id !== id);
      saveCustomStore(state.customStore);
      render();
    }
  });

  window.addEventListener('popstate', () => {
    if (state.showLoginModal) {
      state.showLoginModal = false;
      render();
      return;
    }
    if (state.screenStack.length > 1) {
      state.screenStack = state.screenStack.slice(0, -1);
      render();
    }
  });

  if ('serviceWorker' in navigator) {
    window.addEventListener('load', () => {
      navigator.serviceWorker.register('sw.js').catch(() => {});
    });
  }

  initData();
})();
