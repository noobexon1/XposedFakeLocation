import React from 'react';
import clsx from 'clsx';
import styles from './FeaturesSection.module.css';

type Feature = {
  icon: string;
  title: string;
  description: string;
};

const FEATURES: Feature[] = [
  {
    icon: '🎯',
    title: 'Per-app spoofing',
    description: 'Choose exactly which apps receive the fake location. Everything else keeps its real GPS.',
  },
  {
    icon: '⚙️',
    title: 'System-level hooks',
    description: 'Extend spoofing into system_server and the phone process with a single toggle.',
  },
  {
    icon: '🛣️',
    title: 'Routes & road following',
    description: 'Build a route on the map and play it back along real roads at a configurable speed.',
  },
  {
    icon: '🕹️',
    title: 'Joystick',
    description: 'Steer your fake location live as a floating overlay while another app is open.',
  },
  {
    icon: '📶',
    title: 'Wi-Fi identity',
    description: 'Spoof SSID, BSSID and RSSI alongside GPS so network-based location is covered too.',
  },
  {
    icon: '🛰️',
    title: 'GNSS / NMEA spoofing',
    description: 'A full fake satellite sky and NMEA stream that match the spoofed position.',
  },
];

function FeatureCard({icon, title, description}: Feature): JSX.Element {
  return (
    <div className={clsx('card', styles.featureCard)}>
      <div className={styles.icon}>{icon}</div>
      <h3 className={styles.cardTitle}>{title}</h3>
      <p className={styles.cardDesc}>{description}</p>
    </div>
  );
}

export default function FeaturesSection(): JSX.Element {
  return (
    <section className={styles.features}>
      <div className="container">
        <h2 className={styles.heading}>Everything you need to spoof your location</h2>
        <div className={styles.grid}>
          {FEATURES.map((f) => (
            <FeatureCard key={f.title} {...f} />
          ))}
        </div>
      </div>
    </section>
  );
}
