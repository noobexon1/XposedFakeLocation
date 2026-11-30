import React from 'react';
import Link from '@docusaurus/Link';
import styles from './HeroSection.module.css';

export default function HeroSection(): JSX.Element {
  return (
    <header className={styles.hero}>
      <div className={styles.inner}>
        <img
          src="/img/logo.webp"
          alt="XposedFakeLocation logo"
          className={styles.logo}
        />
        <h1 className={styles.title}>XposedFakeLocation</h1>
        <p className={styles.tagline}>
          Spoof your location — no mock location needed
        </p>
        <p className={styles.sub}>
          A free, open-source Xposed module that spoofs GPS for the apps you choose,
          at the system level, without touching developer options.
        </p>
        <div className={styles.buttons}>
          <Link
            className="button button--primary button--lg"
            href="https://github.com/noobexon1/XposedFakeLocation/releases/latest">
            ⬇ Download Latest
          </Link>
          <Link
            className="button button--secondary button--lg"
            href="https://github.com/noobexon1/XposedFakeLocation">
            ★ Star on GitHub
          </Link>
        </div>
        <div className={styles.badges}>
          <img alt="Stars" src="https://img.shields.io/github/stars/noobexon1/XposedFakeLocation?style=flat-square&logo=apachespark&color=yellow" />
          <img alt="Downloads" src="https://img.shields.io/github/downloads/noobexon1/XposedFakeLocation/total?style=flat-square&logo=rolldown&color=blue" />
          <img alt="LSPosed Downloads" src="https://img.shields.io/github/downloads/Xposed-Modules-Repo/com.noobexon.xposedfakelocation/total?style=flat-square&color=pink" />
          <img alt="Release" src="https://img.shields.io/github/v/release/noobexon1/XposedFakeLocation?style=flat-square&color=teal" />
        </div>
      </div>
    </header>
  );
}
