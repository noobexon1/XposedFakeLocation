# Website Design Spec — XposedFakeLocation
**Date:** 2026-11-30  
**Status:** Approved  

---

## Overview

Build a Docusaurus website for XposedFakeLocation that serves two audiences:
1. **New users** — discover the project, see features and screenshots, decide to install
2. **Existing users / contributors** — guides, wiki, FAQ, contributing docs

Live at: `https://xposedfakelocation.app`

---

## Stack & Hosting

| Concern | Decision |
|---|---|
| Framework | Docusaurus (TypeScript config) |
| Location in repo | `/website` subfolder of existing repo |
| Hosting | GitHub Pages (`gh-pages` branch) |
| Domain | `xposedfakelocation.app` via Cloudflare Registrar (~$8.57/yr) |
| HTTPS | Enforced by `.app` TLD + GitHub Pages Let's Encrypt |
| Deploy trigger | Push to `master` affecting `website/**` + manual dispatch |

---

## Repository Structure

```
XposedFakeLocation/
├── website/
│   ├── docusaurus.config.ts          # url: https://xposedfakelocation.app, baseUrl: /
│   ├── sidebars.ts
│   ├── package.json
│   ├── tsconfig.json
│   ├── static/
│   │   ├── img/
│   │   │   ├── logo.webp             # existing app logo
│   │   │   ├── og-image.png          # 1200×630 social share image
│   │   │   └── screenshots/          # app screenshots for gallery
│   │   └── CNAME                     # xposedfakelocation.app
│   ├── src/
│   │   ├── pages/
│   │   │   └── index.tsx             # landing page
│   │   ├── components/
│   │   │   ├── FeatureCard/
│   │   │   ├── ScreenshotGallery/
│   │   │   └── FaqAccordion/
│   │   └── css/
│   │       └── custom.css            # theme: dark/light, colors match app
│   └── docs/
│       ├── intro.md
│       ├── installation.md
│       ├── first-spoof.md
│       ├── usage/
│       │   ├── basic-spoofing.md
│       │   ├── routes.md
│       │   ├── joystick.md
│       │   ├── wifi-identity.md
│       │   └── headless-control.md   # content from docs/EXTERNAL_CONTROL.md
│       ├── faq.md
│       └── contributing.md           # content from CONTRIBUTING.md
└── .github/
    └── workflows/
        └── deploy-website.yml
```

> `docs/EXTERNAL_CONTROL.md` and `CONTRIBUTING.md` stay in place — existing GitHub links remain valid. Wiki pages reference the same content.

---

## Landing Page (`src/pages/index.tsx`)

### Hero Section
- Full-width dark background (matches app dark theme)
- Centered app logo
- **Headline:** "Spoof your location — no mock location needed"
- **Sub-headline:** one-liner explaining per-app spoofing without developer options
- **CTAs (side by side):**
  - `⬇ Download v0.5.0` → latest GitHub release
  - `★ Star on GitHub` → repo
- **Badges row:** stars · total downloads · LSPosed downloads · latest release (reuse README badges)

### Features Grid
6 cards, 3×2 on desktop / 1 column on mobile. Each card: icon + title + one-liner.

| # | Title | One-liner |
|---|---|---|
| 1 | Per-app spoofing | Choose exactly which apps receive the fake location |
| 2 | System-level hooks | Extend spoofing into system_server and the phone process |
| 3 | Routes & road following | Play back a route along real roads at configurable speed |
| 4 | Joystick | Steer your fake location live while another app is open |
| 5 | Wi-Fi identity | Spoof SSID, BSSID and RSSI alongside GPS |
| 6 | GNSS / NMEA spoofing | Full satellite sky and NMEA stream match the fake position |

### Screenshots Section
- Horizontal scrollable gallery
- App screenshots: map view, route mode, target apps screen, settings
- Caption under each screenshot
- Sourced from `static/img/screenshots/`

### FAQ Section
Accordion (expand/collapse). Entries:

1. **How is this different from mock location in developer options?**  
   No "mock location" flag is set — apps that detect mock location won't see it. Spoofing happens at the framework level.

2. **Which Android versions are supported?**  
   Android 10 (API 29) and above.

3. **Which LSPosed version do I need?**  
   A recent build supporting the libxposed API (Xposed API 101+). Download from t.me/LSPosed.

4. **Do I need to manage the LSPosed scope manually?**  
   No. The module manages its own scope automatically based on your Target Apps selection.

5. **What happens to other apps when I start spoofing?**  
   Only the apps you added in Target Apps are affected. All other apps keep their real location.

6. **Can I control the module without opening the UI?**  
   Yes — headless mode via broadcast intents is available. See the [Headless Control](docs/usage/headless-control) guide.

### Footer
Links: GitHub · Releases · LSPosed Repo · License · Contributing  
"Built with Docusaurus"

---

## Wiki / Docs Sidebar

### Getting Started
- `intro.md` — what the module is; how it differs from mock location; compatibility table (Android version × root method × LSPosed version)
- `installation.md` — download APK → enable in LSPosed → reboot → scope is auto-managed; system-level hooks toggle
- `first-spoof.md` — quickstart: pick a location, add a target app, hit play

### Guides
- `usage/basic-spoofing.md` — per-app vs system-level, accuracy/altitude/noise/randomization settings
- `usage/routes.md` — building routes, road following, speed per segment, looping, offline playback
- `usage/joystick.md` — setup, "Display over other apps" permission, speed presets
- `usage/wifi-identity.md` — SSID/BSSID/RSSI spoofing, what it covers and what it doesn't
- `usage/headless-control.md` — broadcast intent reference, migrated from `docs/EXTERNAL_CONTROL.md`
- `faq.md` — expanded version of landing page FAQ
- `contributing.md` — build from source, project structure, PR process; migrated from `CONTRIBUTING.md`

---

## CI/CD — GitHub Actions

**File:** `.github/workflows/deploy-website.yml`

```yaml
name: Deploy website
on:
  push:
    branches: [master]
    paths: ['website/**']
  workflow_dispatch:

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-node@v4
        with:
          node-version: 20
          cache: npm
          cache-dependency-path: website/package-lock.json
      - run: npm ci
        working-directory: website
      - run: npm run build
        working-directory: website
      - uses: peaceiris/actions-gh-pages@v4
        with:
          github_token: ${{ secrets.GITHUB_TOKEN }}
          publish_dir: website/build
```

**Local dev:**
```bash
cd website
npm install
npm start    # hot-reload at localhost:3000
```

---

## Custom Domain Setup

1. Buy `xposedfakelocation.app` on [Cloudflare Registrar](https://www.cloudflare.com/products/registrar/)
2. Add DNS record in Cloudflare: `CNAME @ → noobexon1.github.io`
3. `website/static/CNAME` file contains: `xposedfakelocation.app`
4. In repo Settings → Pages → Custom domain: `xposedfakelocation.app`, enable "Enforce HTTPS"
5. `docusaurus.config.ts`: `url: 'https://xposedfakelocation.app'`, `baseUrl: '/'`
6. Update README homepage badge to `https://xposedfakelocation.app`

---

## Docusaurus Config Highlights

```ts
// docusaurus.config.ts (key fields)
const config: Config = {
  title: 'XposedFakeLocation',
  tagline: 'Spoof your location — no mock location needed',
  url: 'https://xposedfakelocation.app',
  baseUrl: '/',
  favicon: 'img/logo.webp',
  organizationName: 'noobexon1',
  projectName: 'XposedFakeLocation',
  themeConfig: {
    navbar: {
      title: 'XposedFakeLocation',
      logo: { src: 'img/logo.webp' },
      items: [
        { to: '/docs/intro', label: 'Docs', position: 'left' },
        { href: 'https://github.com/noobexon1/XposedFakeLocation/releases/latest', label: 'Download', position: 'right' },
        { href: 'https://github.com/noobexon1/XposedFakeLocation', label: 'GitHub', position: 'right' },
      ],
    },
    colorMode: { defaultMode: 'dark', respectPrefersColorScheme: true },
  },
};
```

---

## Out of Scope

- Blog / news section (not requested)
- Server-side rendering or dynamic features
- Internationalization (English only for now)
- Analytics (can be added later via Docusaurus plugin)
