import {themes as prismThemes} from 'prism-react-renderer';
import type {Config} from '@docusaurus/types';
import type * as Preset from '@docusaurus/preset-classic';

const config: Config = {
  title: 'XposedFakeLocation',
  tagline: 'Spoof your location — no mock location needed',
  favicon: 'img/logo.webp',
  url: 'https://xposedfakelocation.app',
  baseUrl: '/',
  organizationName: 'noobexon1',
  projectName: 'XposedFakeLocation',
  onBrokenLinks: 'throw',
  onBrokenMarkdownLinks: 'warn',
  i18n: {
    defaultLocale: 'en',
    locales: ['en'],
  },
  presets: [
    [
      'classic',
      {
        docs: {
          sidebarPath: './sidebars.ts',
          editUrl: 'https://github.com/noobexon1/XposedFakeLocation/edit/master/website/',
        },
        blog: false,
        theme: {
          customCss: './src/css/custom.css',
        },
      } satisfies Preset.Options,
    ],
  ],
  themeConfig: {
    image: 'img/og-image.png',
    colorMode: {
      defaultMode: 'dark',
      respectPrefersColorScheme: true,
    },
    navbar: {
      title: 'XposedFakeLocation',
      logo: {
        alt: 'XposedFakeLocation Logo',
        src: 'img/logo.webp',
      },
      items: [
        {
          type: 'docSidebar',
          sidebarId: 'wikiSidebar',
          position: 'left',
          label: 'Docs',
        },
        {
          href: 'https://github.com/noobexon1/XposedFakeLocation/releases/latest',
          label: 'Download',
          position: 'right',
        },
        {
          href: 'https://github.com/noobexon1/XposedFakeLocation',
          label: 'GitHub',
          position: 'right',
        },
      ],
    },
    footer: {
      style: 'dark',
      links: [
        {
          title: 'Docs',
          items: [
            {label: 'Getting Started', to: '/docs/intro'},
            {label: 'Installation', to: '/docs/installation'},
            {label: 'FAQ', to: '/docs/faq'},
          ],
        },
        {
          title: 'Project',
          items: [
            {label: 'GitHub', href: 'https://github.com/noobexon1/XposedFakeLocation'},
            {label: 'Releases', href: 'https://github.com/noobexon1/XposedFakeLocation/releases'},
            {label: 'LSPosed Module Repo', href: 'https://github.com/Xposed-Modules-Repo/com.noobexon.xposedfakelocation'},
          ],
        },
        {
          title: 'Legal',
          items: [
            {label: 'License (MIT)', href: 'https://github.com/noobexon1/XposedFakeLocation/blob/master/LICENSE'},
            {label: 'Contributing', to: '/docs/contributing'},
          ],
        },
      ],
      copyright: `Copyright © ${new Date().getFullYear()} noobexon1. Built with Docusaurus.`,
    },
    prism: {
      theme: prismThemes.github,
      darkTheme: prismThemes.dracula,
      additionalLanguages: ['kotlin', 'bash'],
    },
  } satisfies Preset.ThemeConfig,
};

export default config;
