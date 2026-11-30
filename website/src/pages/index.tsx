import React from 'react';
import Layout from '@theme/Layout';
import HeroSection from '../components/HeroSection';
import FeaturesSection from '../components/FeaturesSection';
import ScreenshotsSection from '../components/ScreenshotsSection';
import FaqSection from '../components/FaqSection';

export default function Home(): JSX.Element {
  return (
    <Layout
      title="XposedFakeLocation"
      description="Spoof your Android location without mock location — per-app, system-level, routes, joystick and more.">
      <HeroSection />
      <main>
        <FeaturesSection />
        <ScreenshotsSection />
        <FaqSection />
      </main>
    </Layout>
  );
}
