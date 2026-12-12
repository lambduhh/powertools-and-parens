---
type: Guide
title: Analytics
description: What Power Tools & Parens counts with GoatCounter, what it never sends, and how to turn it on.
tags: [nooks-and-parens, analytics, privacy]
created: 2026-11-28
modified: 2026-12-04
source: https://www.goatcounter.com/help/pixel
ai_assisted: Claude Opus 5.5 via Claude Code
session: 18c54804
tools: [babashka, WebFetch, gh]
agents_skills: []
generated: { by: "claude-code/claude-opus-5-5", at: 2026-11-28T05:52:08Z }
review_maturity: L1 (Human-directed)
review_note: "Jordan chose GoatCounter and the four counted interactions, 2026-11-28, and asked for campaigns, landings and all outbound clicks, 2026-12-01; Claude Code wrote this page. Not yet reviewed."
---

# Analytics

**Decision (Jordan, 2026-11-28): cookieless counts with [GoatCounter](https://www.goatcounter.com/), off until `:analytics/goatcounter` is set in [`data/site.edn`](../data/site.edn).** It counts page visits and four kinds of interaction. It replaces "no analytics" in the privacy rules, which is why the rules and this page changed together.

## What's counted

| Count | GoatCounter path | Where it comes from |
|---|---|---|
| Page visit | the page path, e.g. `/powertools-and-parens/learn/` | [`site.js`](../assets/js/site.js), on every page load |
| Primary button: Slack | `cta-slack` (event) | `data-count` on the button from [`layout/primary-button`](../src/nooks/layout.clj). Covers "Join #adventofcode" and "Discuss Day NN" |
| Primary button: Discord | `cta-discord` (event) | Same, for "Join session N on Discord" |
| Template repo link | `template` (event) | `data-count` on every link to the template repo's front page: the landing intro ([`home.clj`](../src/nooks/pages/home.clj)), "Get the template" and every Markdown link in the guides ([`template.clj`](../src/nooks/template.clj)), the announcement post. `bb check` fails one without it (`check-template-counted`) |
| New repo from the template | `template-use` (event) | `data-count` on the "Create clojure-template-aoc" button ([`layout/repo-button`](../src/nooks/layout.clj)), a link to GitHub's new-repository form with the template picked. Counted apart from `template`: a repo started, not a README read (Jordan, 2026-12-02). Shown only while the template is public. `bb check` fails a `/generate` link without it |
| Landing | `land:<path>` (event), e.g. `land:/powertools-and-parens/` | `site.js`, when a visit didn't come from another page of this site (a reload doesn't count). It says which page people **enter** on; the page visit counts every view |
| Outbound link | `out:<host><path><query>` (event), e.g. `out:adventofcode.com/2026` | `site.js`, for any off-site link without a `data-count`. No per-link markup |
| Workbench run | `workbench-run` (event) | `window.npCount` in [`workbench.js`](../assets/js/workbench.js), once per run that has code in it |
| Video play | `video-play-NN` (event) | **Not wired yet:** the click-to-load embed doesn't exist yet (video pages are stubs). When it's built, give its play button `data-count="video-play-NN"` |

For an event, GoatCounter's title column holds the page the click happened on, so "which page sends people to Slack" is a filter, not another event name.

To give a click its own name, add `data-count="name"` to the link or button; it replaces the `out:` name. Nothing else is needed: one click listener in `site.js` reads it.

**Every click is a hit.** Three clicks on the template link are three `template` events; GoatCounter shows the total and the number of distinct visitors. A plain click, Ctrl/Cmd-click, keyboard activation and a middle click (`auxclick`) are all counted. Right-click → "Open in new tab" isn't visible to a page, so it isn't. On-site links aren't events: the next page's visit counts them.

### Campaigns (Jordan, 2026-12-01)

Tag a link you post with `?campaign=aoc26&ref=<channel>` (or the `utm_campaign`/`utm_source` spellings). GoatCounter reads campaigns from the `q` parameter ([pixel docs](https://www.goatcounter.com/help/pixel), [campaigns](https://www.goatcounter.com/help/campaigns)); `site.js` sends only the keys `utm_campaign`, `utm_source`, `campaign`, `ref`, `src` and `source`, then removes them from the address bar (`history.replaceState`) so a visitor who copies the URL doesn't credit the campaign with their own share. Before 2026-12-01 `q` wasn't sent, so tags were dropped.

Campaign hits are attributed to the page path without the query (`p` is `location.pathname`), so a tagged link doesn't split a page into several rows.

**Prefer the short links: `/powertools-and-parens/go/<slug>/`** (Jordan, 2026-12-01). A `?ref=` URL survives only as long as nothing rewrites it, and LinkedIn's link card dropped it: the card follows the page's `og:url`, which is untagged. A `/go/` page carries the tag in its path, sets its own `og:url`, and forwards (meta refresh) to the target with `?campaign=…&ref=…`. `site.js` sends nothing from a `/go/` page, so the hop isn't a visit, and counts the next page as a landing with no referrer. The links are `:go/links` in [`data/site.edn`](../data/site.edn) ([`nooks.pages.go`](../src/nooks/pages/go.clj)); add one per channel. The pages are `noindex` and English only.

## What's sent, and what isn't

Each hit is one request to `https://<code>.goatcounter.com/count`, using the parameters GoatCounter documents as stable ([pixel docs](https://www.goatcounter.com/help/pixel)): `p` (path or event name), `t` (title), `r` (referrer, for page visits only), `q` (campaign keys only, for page visits that carry them), `e` (event flag), `b` (bot flag, for WebDriver browsers) and `rnd` (a cache buster).

- **No cookies, and nothing is stored on the device.** GoatCounter doesn't set any. It tells visits apart with a hash it rotates server-side; see [GoatCounter's privacy notes](https://www.goatcounter.com/help/privacy) [unverified: Claude didn't read that page in this session].
- **Never sent:** what's typed in the Workbench, screen size, the language switch or shortcut setting, any identifier, any query-string key other than the six campaign keys.
- **Nothing is loaded from GoatCounter.** The script is our own, same-origin; GoatCounter's `count.js` isn't used. The CSP gains the GoatCounter origin in `connect-src` (for `sendBeacon`) and `img-src` (for the image fallback) only.
- **Not sent at all** when the browser sends Do Not Track or Global Privacy Control, from `localhost`/`127.*` (so `bb dev` and `bb test:browser` send nothing), or while a page is prerendered.

## Guards

- `bb check` fails a page with a link to the template repo's front page that lacks `data-count="template"` (`check-template-counted`), so the activation count can't quietly undercount again. Before 2026-12-01 only the Learn page's "Get the template" was counted; the landing intro, Start, the tutorial, the AI setup guide and the announcement weren't.
- `bb check` fails a page whose CSP names any off-site origin except `https://www.youtube-nocookie.com` and the configured GoatCounter origin (`check-csp-origins` in [`check.clj`](../src/nooks/check.clj)). Adding another service means changing that list on purpose.
- The site code is checked against `[a-z0-9][a-z0-9-]*` before it goes into the CSP; anything else fails the build (`layout/analytics-origin`).

## Turning it on

1. Create a free GoatCounter account at <https://www.goatcounter.com/signup> and choose a site code (the `<code>` in `<code>.goatcounter.com`). GoatCounter is free for non-commercial use.
2. In GoatCounter's site settings, consider turning on "Make dashboard viewable by anyone" only if you want public numbers.
3. **Update the README's "Privacy and security" section** (it currently says "no analytics"; that's Jordan's copy to write).
4. Set `:analytics/goatcounter "<code>"` in `data/site.edn`, run `bb check`, open a PR. The next deploy turns counting on; setting it back to `nil` turns it off.

## Alternatives considered

| Option | Why not |
|---|---|
| Cloudflare Web Analytics (the earlier candidate in [decisions](decisions.md)) | Loads Cloudflare's script on every page, and Claude didn't find custom click events in it, so interactions wouldn't be counted [unverified] |
| Plausible | Cookieless with events, but about $9 a month hosted [unverified], or a server to run |
| None | Was the rule until 2026-11-28. Slack joins, Discord, YouTube views and repo traffic are still worth reading alongside these counts |
