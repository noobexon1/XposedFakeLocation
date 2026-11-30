import React from 'react';
import styles from './ScreenshotsSection.module.css';

type Screenshot = {
  src: string;
  alt: string;
  caption: string;
};

const SCREENSHOTS: Screenshot[] = [
  {src: '/img/screenshots/map-view.webp', alt: 'Map view with fake location pin', caption: 'Drop a pin anywhere on the map'},
  {src: '/img/screenshots/route-mode.webp', alt: 'Route mode with waypoints', caption: 'Build routes with real road following'},
  {src: '/img/screenshots/target-apps.webp', alt: 'Target Apps selection screen', caption: 'Choose exactly which apps are spoofed'},
  {src: '/img/screenshots/settings.webp', alt: 'Settings screen', caption: 'Fine-tune accuracy, altitude, Wi-Fi identity and more'},
];

export default function ScreenshotsSection(): JSX.Element {
  return (
    <section className={styles.screenshots}>
      <div className="container">
        <h2 className={styles.heading}>See it in action</h2>
        <div className={styles.scroll}>
          {SCREENSHOTS.map((s) => (
            <figure key={s.src} className={styles.item}>
              <img src={s.src} alt={s.alt} className={styles.img} />
              <figcaption className={styles.caption}>{s.caption}</figcaption>
            </figure>
          ))}
        </div>
      </div>
    </section>
  );
}
