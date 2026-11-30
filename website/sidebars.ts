import type {SidebarsConfig} from '@docusaurus/plugin-content-docs';

const sidebars: SidebarsConfig = {
  wikiSidebar: [
    {
      type: 'category',
      label: 'Getting Started',
      items: ['intro', 'installation', 'first-spoof'],
      collapsed: false,
    },
    {
      type: 'category',
      label: 'Guides',
      items: [
        'usage/basic-spoofing',
        'usage/routes',
        'usage/joystick',
        'usage/wifi-identity',
        'usage/headless-control',
      ],
      collapsed: false,
    },
    'faq',
    'contributing',
  ],
};

export default sidebars;
