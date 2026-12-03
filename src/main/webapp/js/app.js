/*
 * Babylon storefront behaviour.
 *
 * Every page works as plain links and form posts. This script makes the same
 * requests in the background and swaps in the parts of the answer that changed,
 * so the cart, the quick look panel and the shelf search update without a jump
 * to the top of the page.
 */
(function () {
  'use strict';

  var doc = document;
  var toastTimer = 0;
  var searchTimer = 0;
  var searchRun = 0;
  var busy = false;

  var MONTHS = ['Jan', 'Feb', 'Mar', 'Apr', 'May', 'Jun', 'Jul', 'Aug', 'Sep', 'Oct', 'Nov', 'Dec'];

  function one(selector, root) {
    return (root || doc).querySelector(selector);
  }

  function all(selector, root) {
    return Array.prototype.slice.call((root || doc).querySelectorAll(selector));
  }

  function plural(n, word, many) {
    return n + ' ' + (n === 1 ? word : many);
  }

  // ---------------------------------------------------------------- swapping

  /*
   * Replaces regions of this page with the same regions of a freshly rendered
   * one. With no ids, every element marked data-swap is replaced. Returns false
   * when the answer has none of them (a different page, such as the login form).
   */
  function swapFrom(html, ids) {
    var next = new DOMParser().parseFromString(html, 'text/html');
    var active = doc.activeElement;
    var focusKey = active && active.getAttribute ? active.getAttribute('data-focus') : null;
    var targets = ids
      ? ids.map(function (id) { return doc.getElementById(id); })
      : all('[data-swap][id]');
    var swapped = false;

    targets.forEach(function (old) {
      if (!old) {
        return;
      }
      var fresh = next.getElementById(old.id);
      if (!fresh) {
        return;
      }
      // A panel that is already on screen should not slide in a second time.
      if (!old.hidden && one('.panel', old)) {
        all('.slide', fresh).forEach(function (el) { el.classList.remove('slide'); });
      }
      old.replaceWith(doc.importNode(fresh, true));
      swapped = true;
    });

    if (swapped) {
      if (next.title) {
        doc.title = next.title;
      }
      if (focusKey) {
        var again = one('[data-focus="' + focusKey + '"]');
        if (again && !again.disabled) {
          again.focus();
        }
      }
      afterRender();
    }
    return swapped;
  }

  function samePage(url) {
    var there = new URL(url, location.href);
    return there.pathname === location.pathname && there.search === location.search;
  }

  /* Loads a page in the background. options: ids, push, replace. */
  function visit(url, options) {
    options = options || {};
    return fetch(url, { credentials: 'same-origin' })
      .then(function (response) {
        return response.text().then(function (html) {
          if (options.stale && options.stale()) {
            return;
          }
          if (!swapFrom(html, options.ids)) {
            location.assign(url);
            return;
          }
          if (options.replace) {
            history.replaceState(null, '', response.url);
          } else if (options.push && !samePage(response.url)) {
            history.pushState(null, '', response.url);
          }
        });
      })
      .catch(function () { location.assign(url); });
  }

  /* Posts a form in the background and shows the page the server sends back. */
  function send(form, submitter) {
    if (busy) {
      return;
    }
    busy = true;
    var data = new URLSearchParams(new FormData(form));
    if (submitter && submitter.name) {
      data.set(submitter.name, submitter.value);
    }
    fetch(form.getAttribute('action'), { method: 'POST', body: data, credentials: 'same-origin' })
      .then(function (response) {
        return response.text().then(function (html) {
          busy = false;
          if (!swapFrom(html)) {
            location.assign(response.url);
          } else if (!samePage(response.url)) {
            history.replaceState(null, '', response.url);
          }
        });
      })
      .catch(function () {
        busy = false;
        form.submit();
      });
  }

  // ---------------------------------------------------------------- panels

  function cartPanel() {
    return doc.getElementById('cart-panel');
  }

  function quickOpen() {
    return !!one('#quick-panel .panel');
  }

  function showCart() {
    var panel = cartPanel();
    if (!panel || !panel.hidden) {
      return;
    }
    var side = one('.panel', panel);
    side.classList.add('slide');
    panel.hidden = false;
    var close = one('.icon-btn', panel);
    if (close) {
      close.focus();
    }
  }

  function openCart() {
    if (!quickOpen()) {
      showCart();
      return;
    }
    // The cart takes the place of the quick look, so close that first.
    var close = one('#quick-panel [data-close-quick]');
    visit(close.href, { replace: true }).then(showCart);
  }

  function closeCart() {
    var panel = cartPanel();
    if (!panel || panel.hidden) {
      return;
    }
    panel.hidden = true;
    var button = doc.getElementById('cart-button');
    if (button) {
      button.focus();
    }
  }

  // ---------------------------------------------------------------- small pieces

  function startToast() {
    clearTimeout(toastTimer);
    var toast = one('[data-toast]');
    if (!toast) {
      return;
    }
    toastTimer = setTimeout(function () { toast.remove(); }, 5000);
  }

  /* Quantity picker beside Add to cart. The cart itself is only changed on submit. */
  function stepBuy(button) {
    var form = button.closest('[data-buy]');
    var input = form.elements.quantity;
    var max = Number(form.getAttribute('data-max'));
    var count = Number(input.value) + Number(button.getAttribute('data-step'));
    count = Math.max(1, Math.min(max, count));
    input.value = count;
    one('.qty', form).textContent = count;
    one('[data-sum]', form).textContent = '$' + (Number(form.getAttribute('data-price')) * count).toFixed(2);
    one('[data-step="1"]', form).disabled = count >= max;
  }

  function setAsking(key, asking) {
    all('[data-idle]').forEach(function (el) {
      if (el.getAttribute('data-idle') === key) {
        el.hidden = asking;
      }
    });
    all('[data-asking]').forEach(function (el) {
      if (el.getAttribute('data-asking') === key) {
        el.hidden = !asking;
        if (asking) {
          var keep = one('[data-keep]', el);
          if (keep) {
            keep.focus();
          }
        }
      }
    });
  }

  function showRating() {
    var text = one('[data-rating-text]');
    if (!text) {
      return;
    }
    var picked = one('.star-pick input:checked');
    text.textContent = picked ? picked.value + ' of 5' : 'Pick a rating';
  }

  function showArrival() {
    var input = one('[data-arrival]');
    var text = one('[data-arrival-text]');
    if (!input || !text) {
      return;
    }
    var parts = input.value.split('-');
    if (parts.length === 3) {
      text.textContent = MONTHS[Number(parts[1]) - 1] + ' ' + Number(parts[2]) + ', ' + parts[0];
    }
  }

  function showMeter() {
    var input = one('[data-meter-input]');
    if (!input) {
      return;
    }
    var length = input.value.length;
    all('[data-meter] i').forEach(function (bar, i) {
      var lit = length >= (i + 1) * 2;
      bar.className = lit ? (length >= 8 ? 'full' : 'some') : '';
    });
    var text = one('[data-meter-text]');
    text.classList.toggle('ok', length >= 8);
    if (length === 0) {
      text.textContent = 'At least 8 characters';
    } else if (length < 8) {
      text.textContent = plural(8 - length, 'more character', 'more characters') + ' to go';
    } else {
      text.textContent = 'Long enough';
    }
    var confirm = one('[data-confirm-input]').value;
    one('[data-confirm-ok]').hidden = confirm === '' || confirm !== input.value;
    one('[data-confirm-bad]').hidden = confirm === '' || confirm === input.value;
  }

  function searchShelf(form, options) {
    var url = form.getAttribute('action') + '?' + new URLSearchParams(new FormData(form)).toString();
    var run = ++searchRun;
    options.ids = ['shelf-results'];
    options.stale = function () { return run !== searchRun; };
    visit(url, options);
  }

  function afterRender() {
    startToast();
    showRating();
    showArrival();
    showMeter();
  }

  // ---------------------------------------------------------------- events

  doc.addEventListener('click', function (event) {
    if (event.defaultPrevented || event.button !== 0 || event.metaKey || event.ctrlKey || event.shiftKey) {
      return;
    }
    var target = event.target.closest('[data-open-cart], [data-close-panel], [data-step], [data-ask], [data-keep], [data-pw-toggle], a[data-live]');
    if (!target) {
      return;
    }
    if (target.hasAttribute('data-open-cart')) {
      event.preventDefault();
      openCart();
    } else if (target.hasAttribute('data-close-panel')) {
      event.preventDefault();
      closeCart();
    } else if (target.hasAttribute('data-step')) {
      stepBuy(target);
    } else if (target.hasAttribute('data-ask')) {
      setAsking(target.getAttribute('data-ask'), true);
    } else if (target.hasAttribute('data-keep')) {
      setAsking(target.getAttribute('data-keep'), false);
    } else if (target.hasAttribute('data-pw-toggle')) {
      var field = doc.getElementById(target.getAttribute('data-pw-toggle'));
      var hidden = field.type === 'password';
      field.type = hidden ? 'text' : 'password';
      target.textContent = hidden ? 'Hide' : 'Show';
    } else {
      event.preventDefault();
      visit(target.href, { push: true });
    }
  });

  doc.addEventListener('submit', function (event) {
    var form = event.target;
    if (form.hasAttribute('data-shelf-form')) {
      event.preventDefault();
      clearTimeout(searchTimer);
      searchShelf(form, { push: true });
    } else if (form.hasAttribute('data-live')) {
      event.preventDefault();
      send(form, event.submitter);
    }
  });

  doc.addEventListener('input', function (event) {
    var target = event.target;
    if (target.id === 'shelf-q') {
      clearTimeout(searchTimer);
      searchTimer = setTimeout(function () { searchShelf(target.form, { replace: true }); }, 180);
    } else if (target.hasAttribute('data-meter-input') || target.hasAttribute('data-confirm-input')) {
      showMeter();
    }
  });

  doc.addEventListener('change', function (event) {
    var target = event.target;
    if (target.id === 'shelf-sort') {
      searchShelf(target.form, { push: true });
    } else if (target.hasAttribute('data-arrival')) {
      showArrival();
    } else if (target.closest('.star-pick')) {
      showRating();
    }
  });

  doc.addEventListener('keydown', function (event) {
    if (event.key !== 'Escape') {
      return;
    }
    var panel = cartPanel();
    if (panel && !panel.hidden) {
      closeCart();
    } else if (quickOpen()) {
      visit(one('#quick-panel [data-close-quick]').href, { push: true });
    }
  });

  window.addEventListener('popstate', function () {
    visit(location.href, {});
  });

  afterRender();
})();
