(function () {
  var order = ['system', 'light', 'dark'];
  var meta = {
    system: { icon: 'desktop_windows', label: 'System' },
    light: { icon: 'light_mode', label: 'Light' },
    dark: { icon: 'dark_mode', label: 'Dark' }
  };

  function stored() {
    try {
      var v = localStorage.getItem('eduvault-theme');
      return meta[v] ? v : 'system';
    } catch (e) {
      return 'system';
    }
  }

  var media = window.matchMedia ? window.matchMedia('(prefers-color-scheme: dark)') : null;

  function apply(choice) {
    var currentMeta = meta[choice] || meta.system;
    var useDark = choice === 'dark' || (choice === 'system' && media && media.matches);
    document.documentElement.classList.toggle('dark', useDark);

    document.querySelectorAll('[data-theme-cycle]').forEach(function (btn) {
      var label = 'Theme: ' + currentMeta.label + ' (tap to switch)';
      btn.setAttribute('aria-label', label);
      btn.setAttribute('title', label);
      var icon = btn.querySelector('[data-theme-cycle-icon]');
      if (icon) icon.textContent = currentMeta.icon;
    });

    document.querySelectorAll('[data-theme-choice]').forEach(function (b) {
      var active = b.getAttribute('data-theme-choice') === choice;
      b.setAttribute('aria-pressed', active ? 'true' : 'false');
    });
  }

  apply(stored()); // runs before the page is drawn, so there is no flash

  function syncUi() {
    apply(stored());
  }

  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', syncUi);
  } else {
    syncUi();
  }

  document.addEventListener('click', function (e) {
    var cycleBtn = e.target.closest('[data-theme-cycle]');
    if (cycleBtn) {
      var current = stored();
      var next = order[(order.indexOf(current) + 1) % order.length];
      try { localStorage.setItem('eduvault-theme', next); } catch (err) {}
      apply(next);
      return;
    }

    var choiceBtn = e.target.closest('[data-theme-choice]');
    if (choiceBtn) {
      var choice = choiceBtn.getAttribute('data-theme-choice');
      if (!meta[choice]) return;
      try { localStorage.setItem('eduvault-theme', choice); } catch (err) {}
      apply(choice);
      return;
    }

    var toggleBtn = e.target.closest('[data-toggle-password]');
    if (toggleBtn) {
      var input = document.getElementById(toggleBtn.getAttribute('data-toggle-password'));
      if (!input) return;
      var show = input.type === 'password';
      input.type = show ? 'text' : 'password';
      toggleBtn.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
      toggleBtn.setAttribute('aria-pressed', show ? 'true' : 'false');
      var icon = toggleBtn.querySelector('.material-symbols-outlined');
      if (icon) {
        icon.textContent = show ? 'visibility_off' : 'visibility';
      } else {
        toggleBtn.textContent = show ? 'Hide' : 'Show';
      }
    }
  });

  if (media && media.addEventListener) {
    media.addEventListener('change', function () {
      if (stored() === 'system') apply('system');
    });
  }
})();
