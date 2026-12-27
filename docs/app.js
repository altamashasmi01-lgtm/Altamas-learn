(function () {
  'use strict';

  const SUBJECTS = [
    { key: 'all', hi: 'सभी विषय', en: 'All Subjects' },
    { key: 'history', hi: 'इतिहास', en: 'History' },
    { key: 'polsci', hi: 'राजनीति विज्ञान', en: 'Political Science' },
    { key: 'geography', hi: 'भूगोल', en: 'Geography' },
    { key: 'economics', hi: 'अर्थशास्त्र', en: 'Economics' },
    { key: 'sociology', hi: 'समाजशास्त्र', en: 'Sociology' },
    { key: 'psychology', hi: 'मनोविज्ञान', en: 'Psychology' },
    { key: 'hindi', hi: 'हिंदी ऐच्छिक', en: 'Hindi Elective' },
    { key: 'pe', hi: 'शारीरिक शिक्षा', en: 'Physical Education' }
  ];

  const I18N = {
    hi: {
      brandSub: 'NCERT कक्षा 11 एवं 12 • सभी 8 विषय',
      navDownload: 'App डाउनलोड',
      heroBadge: 'Official Study Portal • 100% Free & Verified',
      heroDesc: 'कक्षा 11 और 12 (Arts / Humanities) के सभी 8 विषयों के साफ़ और सटीक NCERT नोट्स, शब्दावली, महत्वपूर्ण प्रश्न-उत्तर और 3,435+ MCQ क्विज़ — हिंदी व English दोनों में। बिना डाउनलोड किए नीचे ऑनलाइन पढ़ें या ऑफ़लाइन पढ़ने के लिए Android App इंस्टॉल करें।',
      downloadCta: 'Android App डाउनलोड करें',
      studyOnlineCta: 'ब्राउज़र में अभी पढ़ें ↓',
      chip1: '✓ 100% निःशुल्क • कोई विज्ञापन नहीं',
      chip2: '✓ 229 अध्याय • 3,435 MCQ • 2,748 प्रश्न',
      chip3: '✓ इंटरनेट के बिना भी काम करे',
      statChapters: 'अध्याय',
      statSubjects: 'विषय',
      statMcq: 'MCQ क्विज़',
      statQa: 'प्रश्न-उत्तर',
      installTitle: 'Android App सुरक्षित रूप से कैसे इंस्टॉल करें?',
      installDesc: 'यह ऐप सीधे आधिकारिक GitHub Release से मिलता है (Play Store के बाहर होने के कारण फ़ोन पहली बार सामान्य चेतावनी दिखाता है — यह पूरी तरह सुरक्षित है)।',
      step1: 'ऊपर Android App डाउनलोड करें बटन दबाएँ (कोई लॉगिन ज़रूरी नहीं)।',
      step2: 'फ़ाइल डाउनलोड होने के बाद उसे खोलें और “Install anyway” / “Allow from this source” चुनें।',
      step3: 'ऐप खोलकर Google से साइन-इन करें ताकि शिक्षक द्वारा जोड़े गए नए नोट्स व प्रश्न अपने-आप मिलते रहें।',
      directApkBtn: 'सीधा APK डाउनलोड करें',
      releasePageBtn: 'सभी रिलीज़ देखें (GitHub)',
      pendingRelease: 'GitHub Workflow चलते ही यहाँ सीधा डाउनलोड लिंक अपने-आप सक्रिय हो जाएगा।',
      portalTitle: 'ऑनलाइन अध्ययन केंद्र (वेब पोर्टल)',
      portalSub: 'ऐप डाउनलोड किए बिना किसी भी अध्याय के नोट्स, शब्दावली, प्रश्न-उत्तर और MCQ क्विज़ यहीं देखें।',
      class12: 'कक्षा 12 (Class 12)',
      class11: 'कक्षा 11 (Class 11)',
      searchPlaceholder: 'अध्याय या विषय खोजें...',
      tabNotes: 'नोट्स व शब्दावली',
      tabQa: 'प्रश्न-उत्तर',
      tabQuiz: 'MCQ क्विज़',
      footerNote: 'NCERT कक्षा 11 एवं 12 Arts के छात्रों के लिए निःशुल्क अध्ययन पोर्टल',
      loading: 'अध्याय लोड हो रहा है...',
      noResults: 'इस खोज के लिए कोई अध्याय नहीं मिला।',
      catalogUnavailable: 'ऑफ़लाइन प्रीव्यू के लिए अध्याय डेटा अभी उपलब्ध नहीं है — GitHub Pages डिप्लॉय होते ही सभी 229 अध्याय यहाँ खुलने लगेंगे।',
      summary: 'अध्याय सारांश',
      bhavarth: 'भावार्थ',
      glossary: 'मुख्य शब्दावली',
      shabdarth: 'शब्दार्थ',
      showAnswer: 'उत्तर देखें',
      hideAnswer: 'उत्तर छिपाएँ',
      marks: 'अंक'
    },
    en: {
      brandSub: 'NCERT Class 11 & 12 • All 8 Subjects',
      navDownload: 'Download App',
      heroBadge: 'Official Study Portal • 100% Free & Verified',
      heroDesc: 'Clean, accurate bilingual (Hindi & English) NCERT notes, glossary, exam Q&As, and 3,435+ interactive MCQ quizzes across all 8 Class 11 & 12 Arts subjects. Read directly in your browser below or install the offline-ready Android app.',
      downloadCta: 'Download Android App',
      studyOnlineCta: 'Read Online Now ↓',
      chip1: '✓ 100% Free • Zero Ads',
      chip2: '✓ 229 Chapters • 3,435 MCQs • 2,748 Q&As',
      chip3: '✓ Works Offline on Android',
      statChapters: 'Chapters',
      statSubjects: 'Subjects',
      statMcq: 'MCQ Quizzes',
      statQa: 'Exam Q&A',
      installTitle: 'How to Safely Install the Android App',
      installDesc: 'Downloads directly from our verified GitHub Release. Because it is distributed outside Google Play to keep it 100% free, Android shows a standard browser prompt once.',
      step1: 'Tap Download Android App above (no GitHub account required).',
      step2: 'Open the downloaded file and tap “Install anyway” / “Allow from this source”.',
      step3: 'Sign in with Google inside the app to receive live teacher updates and notices.',
      directApkBtn: 'Direct APK Download',
      releasePageBtn: 'View Releases (GitHub)',
      pendingRelease: 'Direct APK download link activates automatically as soon as GitHub Actions finishes building.',
      portalTitle: 'Online Study Portal',
      portalSub: 'Read complete NCERT summaries, notes, glossary, Q&A and practice MCQ quizzes without installing anything.',
      class12: 'Class 12',
      class11: 'Class 11',
      searchPlaceholder: 'Search chapters or subjects...',
      tabNotes: 'Notes & Glossary',
      tabQa: 'Exam Q&A',
      tabQuiz: 'MCQ Quiz',
      footerNote: 'Free NCERT Study Portal for Class 11 & 12 Arts Students',
      loading: 'Loading chapter...',
      noResults: 'No chapters matched your search.',
      catalogUnavailable: 'Chapter JSON bundle activates automatically once deployed via GitHub Pages.',
      summary: 'Chapter Summary',
      bhavarth: 'Bhavarth',
      glossary: 'Key Definitions / Glossary',
      shabdarth: 'Shabdarth',
      showAnswer: 'Show Answer',
      hideAnswer: 'Hide Answer',
      marks: 'Marks'
    }
  };

  let isHindi = true;
  let selectedClass = 12;
  let selectedSubject = 'all';
  let searchQuery = '';
  let catalog = [];
  let activeChapter = null;
  let activeReaderTab = 'notes';

  function el(tag, className, text) {
    const node = document.createElement(tag);
    if (className) node.className = className;
    if (text !== undefined && text !== null) node.textContent = text;
    return node;
  }

  function t(key) {
    return (isHindi ? I18N.hi[key] : I18N.en[key]) || key;
  }

  function subjectLabel(key) {
    const found = SUBJECTS.find((s) => s.key === key);
    if (!found) return key;
    return isHindi ? found.hi : found.en;
  }

  function applyLanguage() {
    document.documentElement.lang = isHindi ? 'hi' : 'en';
    document.querySelectorAll('[data-i18n]').forEach((node) => {
      const key = node.getAttribute('data-i18n');
      if (key && I18N.hi[key]) {
        node.textContent = t(key);
      }
    });
    const search = document.getElementById('searchInput');
    if (search) search.placeholder = t('searchPlaceholder');
    const langLabel = document.getElementById('langLabel');
    if (langLabel) langLabel.textContent = isHindi ? 'English' : 'हिंदी';
    renderSubjectChips();
    renderChapterGrid();
    if (activeChapter && !document.getElementById('readerModal').hidden) {
      renderReaderContent();
    }
  }

  function renderSubjectChips() {
    const wrap = document.getElementById('subjectChips');
    if (!wrap) return;
    wrap.textContent = '';
    SUBJECTS.forEach((s) => {
      const btn = el('button', 'subj-chip' + (selectedSubject === s.key ? ' active' : ''), isHindi ? s.hi : s.en);
      btn.type = 'button';
      btn.addEventListener('click', () => {
        selectedSubject = s.key;
        renderSubjectChips();
        renderChapterGrid();
      });
      wrap.appendChild(btn);
    });
  }

  function renderChapterGrid() {
    const grid = document.getElementById('chapterGrid');
    const status = document.getElementById('chapterStatus');
    if (!grid || !status) return;
    grid.textContent = '';

    if (catalog.length === 0) {
      status.style.display = 'block';
      status.textContent = t('catalogUnavailable');
      return;
    }

    const q = searchQuery.trim().toLowerCase();
    const filtered = catalog.filter((ch) => {
      if (ch.classNumber !== selectedClass) return false;
      if (selectedSubject !== 'all' && ch.subjectKey !== selectedSubject) return false;
      if (!q) return true;
      const hay = `${ch.titleHi} ${ch.titleEn} ${ch.subtitleHi} ${ch.subtitleEn} ${ch.labelHi} ${ch.labelEn} ${subjectLabel(ch.subjectKey)}`.toLowerCase();
      return hay.includes(q);
    });

    if (filtered.length === 0) {
      status.style.display = 'block';
      status.textContent = t('noResults');
      return;
    }

    status.style.display = 'none';
    filtered.forEach((meta) => {
      const card = el('button', 'chapter-card');
      card.type = 'button';

      const badge = el('span', 'ch-badge', `${subjectLabel(meta.subjectKey)} • ${isHindi ? meta.labelHi : meta.labelEn}`);
      const title = el('span', 'ch-title', isHindi ? meta.titleHi : meta.titleEn);
      const sub = el('span', 'ch-sub', isHindi ? meta.subtitleHi : meta.subtitleEn);
      const counts = el('span', 'ch-counts', `${meta.questionCount || 0} Q&A • ${meta.quizCount || 0} MCQ`);

      card.append(badge, title, sub, counts);
      card.addEventListener('click', () => openChapter(meta));
      grid.appendChild(card);
    });
  }

  async function openChapter(meta) {
    const modal = document.getElementById('readerModal');
    const body = document.getElementById('readerBody');
    const titleEl = document.getElementById('readerTitle');
    const metaEl = document.getElementById('readerMeta');

    metaEl.textContent = `${isHindi ? 'कक्षा' : 'Class'} ${meta.classNumber} • ${subjectLabel(meta.subjectKey)} • ${isHindi ? meta.labelHi : meta.labelEn}`;
    titleEl.textContent = isHindi ? meta.titleHi : meta.titleEn;
    body.textContent = t('loading');
    activeChapter = null;
    activeReaderTab = 'notes';
    updateReaderTabButtons();
    modal.hidden = false;

    try {
      const res = await fetch(meta.assetPath);
      if (!res.ok) throw new Error('HTTP ' + res.status);
      activeChapter = await res.json();
      renderReaderContent();
    } catch (err) {
      body.textContent = t('catalogUnavailable');
    }
  }

  function updateReaderTabButtons() {
    document.querySelectorAll('.r-tab').forEach((btn) => {
      btn.classList.toggle('active', btn.getAttribute('data-rtab') === activeReaderTab);
    });
  }

  function renderReaderContent() {
    const body = document.getElementById('readerBody');
    if (!body || !activeChapter) return;
    body.textContent = '';

    const ch = activeChapter;
    document.getElementById('readerTitle').textContent = isHindi ? ch.titleHi : ch.titleEn;

    if (activeReaderTab === 'notes') {
      const sumText = isHindi ? ch.summaryHi : ch.summaryEn;
      if (sumText) {
        const card = el('div', 'reader-card');
        card.append(el('h3', '', t('summary')), el('p', '', sumText));
        body.appendChild(card);
      }

      const bhText = isHindi ? ch.bhavarthHi : ch.bhavarthEn;
      if (bhText) {
        const card = el('div', 'reader-card');
        card.append(el('h3', '', t('bhavarth')), el('p', '', bhText));
        body.appendChild(card);
      }

      (ch.notes || []).forEach((sec) => {
        const card = el('div', 'reader-card');
        card.appendChild(el('h3', '', isHindi ? sec.headingHi : sec.headingEn));
        const ul = el('ul');
        const pts = isHindi ? sec.pointsHi : sec.pointsEn;
        (pts || []).forEach((p) => ul.appendChild(el('li', '', p)));
        card.appendChild(ul);
        body.appendChild(card);
      });

      if ((ch.keyDefinitions || []).length > 0) {
        const card = el('div', 'reader-card');
        card.appendChild(el('h3', '', t('glossary')));
        const ul = el('ul');
        ch.keyDefinitions.forEach((d) => {
          const term = isHindi ? d.termHi : d.termEn;
          const mean = isHindi ? d.meaningHi : d.meaningEn;
          ul.appendChild(el('li', '', `${term}: ${mean}`));
        });
        card.appendChild(ul);
        body.appendChild(card);
      }

      if ((ch.shabdarth || []).length > 0) {
        const card = el('div', 'reader-card');
        card.appendChild(el('h3', '', t('shabdarth')));
        const ul = el('ul');
        ch.shabdarth.forEach((s) => {
          const mean = isHindi ? s.meaningHi : (s.meaningEn || s.meaningHi);
          ul.appendChild(el('li', '', `${s.word}: ${mean}`));
        });
        card.appendChild(ul);
        body.appendChild(card);
      }

      (ch.tables || []).forEach((tbl) => {
        const card = el('div', 'reader-card');
        card.appendChild(el('h3', '', isHindi ? tbl.titleHi : tbl.titleEn));
        const wrap = el('div', 'table-scroll');
        const table = el('table', 'data-tbl');
        const thead = el('thead');
        const trH = el('tr');
        const headers = isHindi ? tbl.headersHi : tbl.headersEn;
        (headers || []).forEach((h) => trH.appendChild(el('th', '', h)));
        thead.appendChild(trH);
        const tbody = el('tbody');
        const rows = isHindi ? tbl.rowsHi : tbl.rowsEn;
        (rows || []).forEach((r) => {
          const tr = el('tr');
          (r || []).forEach((cell) => tr.appendChild(el('td', '', cell)));
          tbody.appendChild(tr);
        });
        table.append(thead, tbody);
        wrap.appendChild(table);
        card.appendChild(wrap);
        body.appendChild(card);
      });
    } else if (activeReaderTab === 'qa') {
      (ch.importantQuestions || []).forEach((item, idx) => {
        const card = el('div', 'reader-card');
        const head = el('h3', '', `#${idx + 1} (${item.marks} ${t('marks')})`);
        const q = el('p', '', isHindi ? item.questionHi : item.questionEn);
        const ans = el('div', 'qa-answer', isHindi ? item.answerHi : item.answerEn);
        ans.hidden = true;
        const toggle = el('button', 'btn-ghost', t('showAnswer'));
        toggle.type = 'button';
        toggle.style.marginTop = '8px';
        toggle.addEventListener('click', () => {
          ans.hidden = !ans.hidden;
          toggle.textContent = ans.hidden ? t('showAnswer') : t('hideAnswer');
        });
        card.append(head, q, toggle, ans);
        body.appendChild(card);
      });
    } else {
      const letters = ['A', 'B', 'C', 'D'];
      (ch.quiz || []).forEach((q, idx) => {
        const card = el('div', 'reader-card');
        card.appendChild(el('h3', '', `Q${idx + 1}. ${isHindi ? q.questionHi : q.questionEn}`));
        const opts = isHindi ? q.optionsHi : q.optionsEn;
        const exp = el('div', 'quiz-exp', isHindi ? q.explanationHi : q.explanationEn);
        exp.hidden = true;

        const btnList = [];
        (opts || []).forEach((optText, oIdx) => {
          const btn = el('button', 'quiz-option', `${letters[oIdx] || '?'}) ${optText}`);
          btn.type = 'button';
          btn.addEventListener('click', () => {
            btnList.forEach((b, bIdx) => {
              b.classList.remove('correct', 'wrong');
              if (bIdx === q.correctIndex) b.classList.add('correct');
              else if (bIdx === oIdx) b.classList.add('wrong');
            });
            exp.hidden = false;
          });
          btnList.push(btn);
          card.appendChild(btn);
        });
        card.appendChild(exp);
        body.appendChild(card);
      });
    }
  }

  async function loadSiteConfig() {
    try {
      const res = await fetch('site-config.json');
      if (!res.ok) return;
      const cfg = await res.json();
      if (cfg.version) {
        const pill = document.getElementById('versionPill');
        if (pill) pill.textContent = 'v' + cfg.version;
      }
      if (cfg.apkUrl) {
        const heroBtn = document.getElementById('heroDownloadLink');
        const navBtn = document.getElementById('navDownloadBtn');
        const directBtn = document.getElementById('directApkBtn');
        const relBtn = document.getElementById('releasePageLink');
        const pending = document.getElementById('pendingReleaseMsg');
        if (heroBtn) heroBtn.href = cfg.apkUrl;
        if (navBtn) navBtn.href = cfg.apkUrl;
        if (directBtn) {
          directBtn.href = cfg.apkUrl;
          directBtn.style.display = 'inline-flex';
        }
        if (relBtn && cfg.releasesUrl) {
          relBtn.href = cfg.releasesUrl;
          relBtn.style.display = 'inline-flex';
        }
        if (pending) pending.style.display = 'none';
      }
    } catch (_) {
      // Static local preview fallback
    }
  }

  async function loadCatalog() {
    try {
      const res = await fetch('src/data/catalog.json');
      if (!res.ok) throw new Error('HTTP ' + res.status);
      const data = await res.json();
      catalog = data.chapters || [];
      const totalMcq = catalog.reduce((sum, c) => sum + (c.quizCount || 0), 0);
      const totalQa = catalog.reduce((sum, c) => sum + (c.questionCount || 0), 0);
      document.getElementById('statChapters').textContent = String(catalog.length);
      document.getElementById('statMcq').textContent = totalMcq.toLocaleString('en-IN');
      document.getElementById('statQa').textContent = totalQa.toLocaleString('en-IN');
    } catch (_) {
      catalog = [];
    }
    renderChapterGrid();
  }

  function init() {
    document.getElementById('langToggle').addEventListener('click', () => {
      isHindi = !isHindi;
      applyLanguage();
    });

    document.querySelectorAll('.class-btn').forEach((btn) => {
      btn.addEventListener('click', () => {
        selectedClass = Number(btn.getAttribute('data-class')) || 12;
        document.querySelectorAll('.class-btn').forEach((b) => b.classList.toggle('active', b === btn));
        renderChapterGrid();
      });
    });

    document.getElementById('searchInput').addEventListener('input', (e) => {
      searchQuery = e.target.value || '';
      renderChapterGrid();
    });

    document.querySelectorAll('.r-tab').forEach((btn) => {
      btn.addEventListener('click', () => {
        activeReaderTab = btn.getAttribute('data-rtab') || 'notes';
        updateReaderTabButtons();
        renderReaderContent();
      });
    });

    const modal = document.getElementById('readerModal');
    document.getElementById('closeReader').addEventListener('click', () => {
      modal.hidden = true;
    });
    modal.addEventListener('click', (e) => {
      if (e.target === modal) modal.hidden = true;
    });

    applyLanguage();
    loadSiteConfig();
    loadCatalog();
  }

  document.addEventListener('DOMContentLoaded', init);
})();
