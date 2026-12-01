// Toolbelt shortcuts: number keys follow the toolbelt links (0 = first slot).
// Never fires in a text field or with a modifier key; the switch turns it off.
// The on/off choice is kept in localStorage on this device only (no cookie,
// sent nowhere). If storage is blocked, the switch still works for the page.
(function () {
  var KEY = 'np-shortcuts';
  var btn = document.getElementById('np-keys');
  var links = document.querySelectorAll('.hotbar a[data-k]');
  if (!btn || !links.length) return;

  function load() { try { return localStorage.getItem(KEY) !== 'off'; } catch (e) { return true; } }
  function save(v) { try { localStorage.setItem(KEY, v ? 'on' : 'off'); } catch (e) {} }

  var on = load();
  function paint() {
    btn.setAttribute('aria-pressed', String(on));
    btn.textContent = on ? btn.dataset.on : btn.dataset.off;
  }
  btn.hidden = false;
  paint();
  btn.addEventListener('click', function () { on = !on; save(on); paint(); });

  document.addEventListener('keydown', function (e) {
    if (!on || e.ctrlKey || e.metaKey || e.altKey || e.shiftKey || e.isComposing) return;
    var t = e.target, tag = t && t.tagName;
    if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT' || (t && t.isContentEditable)) return;
    // Each slot's key is its data-k (0-based since 2026-11-24).
    for (var i = 0; i < links.length; i++) {
      if (links[i].getAttribute('data-k') === e.key) { location.href = links[i].href; return; }
    }
  });
})();

// Visit and click counts, sent to GoatCounter (cookieless; docs/analytics.md).
// Off unless the page carries <meta name="np-count">, which the build adds
// only when :analytics/goatcounter is set in data/site.edn.
//
// Sends: the page path and title, the referrer, campaign tags from the link
// that brought the visitor here (only the keys in CAMPAIGN_KEYS), a "land:"
// event when the visit started on this page, and for a click the name in its
// data-count, or "out:" plus the address of an off-site link (with the page
// it was on as the title). Never sends what's typed in the Workbench, screen
// size, or anything stored on the device. Nothing is sent from a local build,
// a prerender, or when the visitor's browser asks not to be tracked (Do Not
// Track or Global Privacy Control).
//
// Other scripts count with window.npCount('name'); it's a no-op when off.
(function () {
  window.npCount = function () {};
  var meta = document.querySelector('meta[name="np-count"]');
  var endpoint = meta && meta.content;
  if (!endpoint) return;
  // The site's root, e.g. https://lambduhh.github.io/powertools-and-parens.
  // Other sites on the same github.io origin are "elsewhere", not "here".
  var root = location.origin + (meta.getAttribute('data-base') || '');
  if (navigator.doNotTrack === '1' || navigator.globalPrivacyControl === true) return;
  if (/^(localhost|127\.|\[::1\])/.test(location.hostname)) return;

  function send(params) {
    var q = [];
    for (var k in params) q.push(k + '=' + encodeURIComponent(params[k]));
    // b=153: GoatCounter's flag for a WebDriver-driven browser, so it's
    // filed as a bot instead of a visit.
    if (navigator.webdriver) q.push('b=153');
    q.push('rnd=' + Math.random().toString(36).slice(2));
    var url = endpoint + '?' + q.join('&');
    // sendBeacon survives the page unloading, which a click on an outbound
    // link does. The image is the fallback GoatCounter documents.
    if (navigator.sendBeacon && navigator.sendBeacon(url)) return;
    new Image().src = url;
  }

  // GoatCounter reads campaigns from the q parameter (help/pixel, help/campaigns).
  // Only these keys are sent, so nothing else in a query string leaves the page.
  var CAMPAIGN_KEYS = /^(utm_campaign|utm_source|campaign|ref|src|source)$/;

  function campaignParams() {
    var keep = [], rest = [];
    var pairs = location.search.replace(/^\?/, '').split('&');
    for (var i = 0; i < pairs.length; i++) {
      if (!pairs[i]) continue;
      // A malformed %-escape must not stop the visit from being counted.
      var key;
      try { key = decodeURIComponent(pairs[i].split('=')[0]); } catch (e) { key = ''; }
      (CAMPAIGN_KEYS.test(key) ? keep : rest).push(pairs[i]);
    }
    return { keep: keep, rest: rest };
  }

  // After counting, drop the tags from the address bar, so a visitor who
  // copies the URL doesn't credit our campaign with their own share.
  function stripCampaign(rest) {
    if (!history.replaceState) return;
    var search = rest.length ? '?' + rest.join('&') : '';
    try { history.replaceState(history.state, '', location.pathname + search + location.hash); } catch (e) {}
  }

  // A visit "lands" here when it didn't come from another page of this site.
  // A reload keeps the old referrer, so it doesn't count as a new landing.
  function isLanding() {
    var perf = window.performance;
    var nav = perf && perf.getEntriesByType && perf.getEntriesByType('navigation')[0];
    if (nav && nav.type === 'reload') return false;
    var r = document.referrer;
    if (fromGo(r)) return true;
    return !(r === root || r.indexOf(root + '/') === 0);
  }

  // /go/<slug>/ pages forward to a tagged URL (nooks.pages.go). The hop isn't
  // counted, and a visit that came through one is a landing on the next page,
  // with no referrer: the ref tag already says where it came from.
  var GO = root + '/go/';
  function fromGo(r) { return r.indexOf(GO) === 0; }
  if ((location.origin + location.pathname).indexOf(GO) === 0) return;

  function pageview() {
    var c = campaignParams();
    var r = fromGo(document.referrer) ? '' : document.referrer;
    var hit = { p: location.pathname, t: document.title, r: r };
    if (c.keep.length) hit.q = '?' + c.keep.join('&');
    send(hit);
    if (isLanding()) window.npCount('land:' + location.pathname);
    if (c.keep.length) stripCampaign(c.rest);
  }

  window.npCount = function (name) {
    send({ p: name, t: location.pathname, e: 'true' });
  };

  // The name a click is counted under: its data-count, else "out:" and the
  // address of an off-site http(s) link (host, path and query; no #fragment).
  // On-site links aren't events: the next page's visit already counts them.
  function clickName(target) {
    if (!target || !target.closest) return null;
    var named = target.closest('[data-count]');
    if (named) return named.getAttribute('data-count');
    var a = target.closest('a[href]');
    if (!a || !/^https?:$/.test(a.protocol)) return null;
    if (a.href === root || a.href.indexOf(root + '/') === 0) return null;
    return ('out:' + a.host + a.pathname.replace(/\/$/, '') + a.search).slice(0, 200);
  }

  if (document.visibilityState === 'prerender') {
    document.addEventListener('visibilitychange', function once() {
      if (document.visibilityState !== 'visible') return;
      document.removeEventListener('visibilitychange', once);
      pageview();
    });
  } else {
    pageview();
  }

  // 'click' covers a plain click, Ctrl/Cmd-click and keyboard activation.
  // A middle click (open in a new tab) fires only 'auxclick'. Every click is
  // its own hit, so three clicks on the template link count three times.
  // (Right-click → "Open in new tab" can't be seen by a page.)
  function onClick(e) {
    var name = clickName(e.target);
    if (name) window.npCount(name);
  }
  document.addEventListener('click', onClick);
  document.addEventListener('auxclick', function (e) { if (e.button === 1) onClick(e); });
})();
