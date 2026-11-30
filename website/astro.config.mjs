import { defineConfig } from 'astro/config';
import starlight from '@astrojs/starlight';

export default defineConfig({
  site: 'https://xposedfakelocation.app',
  integrations: [
    starlight({
      title: 'XposedFakeLocation',
      description: 'Per-app GPS spoofing for Android — no mock location flags, undetectable by apps.',
      logo: {
        src: './src/assets/logo.webp',
        alt: 'XposedFakeLocation',
      },
      social: {
        github: 'https://github.com/noobexon1/XposedFakeLocation',
      },
      sidebar: [
        {
          label: 'Getting Started',
          items: [
            { label: 'Introduction', slug: 'intro' },
            { label: 'Installation', slug: 'installation' },
            { label: 'Your First Spoof', slug: 'first-spoof' },
          ],
        },
        {
          label: 'Guides',
          items: [
            { label: 'Basic Spoofing', slug: 'usage/basic-spoofing' },
            { label: 'Routes', slug: 'usage/routes' },
            { label: 'Joystick', slug: 'usage/joystick' },
            { label: 'Wi-Fi Identity', slug: 'usage/wifi-identity' },
            { label: 'Headless Control', slug: 'usage/headless-control' },
          ],
        },
        { label: 'FAQ', slug: 'faq' },
        { label: 'Contributing', slug: 'contributing' },
      ],
      head: [
        {
          tag: 'meta',
          attrs: { property: 'og:image', content: '/og-image.png' },
        },
      ],
    }),
  ],
});
