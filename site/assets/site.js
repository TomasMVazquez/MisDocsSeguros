(function () {
  var root = document.documentElement;
  var stored = null;
  try { stored = localStorage.getItem('theme'); } catch (e) {}
  var dark = stored ? stored === 'dark' : window.matchMedia('(prefers-color-scheme: dark)').matches;
  root.dataset.theme = dark ? 'dark' : 'light';

  function pickLanguage() {
    var hash = location.hash.replace('#', '');
    if (hash === 'es' || hash === 'en') return hash;
    return (navigator.language || 'es').toLowerCase().indexOf('es') === 0 ? 'es' : 'en';
  }
  function applyLanguage(lang) { root.lang = lang; }
  applyLanguage(pickLanguage());
  window.addEventListener('hashchange', function () { applyLanguage(pickLanguage()); window.scrollTo(0, 0); });

  document.addEventListener('DOMContentLoaded', function () {
    var button = document.getElementById('theme');
    if (!button) return;
    button.hidden = false;
    button.setAttribute('aria-checked', String(root.dataset.theme === 'dark'));
    button.addEventListener('click', function () {
      var next = root.dataset.theme === 'dark' ? 'light' : 'dark';
      root.dataset.theme = next;
      button.setAttribute('aria-checked', String(next === 'dark'));
      try { localStorage.setItem('theme', next); } catch (e) {}
    });
  });
})();
