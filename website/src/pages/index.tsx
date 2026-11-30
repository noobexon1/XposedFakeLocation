import React from 'react';
import Layout from '@theme/Layout';
import HeroSection from '../components/HeroSection';
import FeaturesSection from '../components/FeaturesSection';

export default function Home(): JSX.Element {
  return (
    <Layout
      title="XposedFakeLocation"
      description="Spoof your Android location without mock location — per-app, system-level, routes, joystick and more.">
      <HeroSection />
      <main>
        <FeaturesSection />
      </main>
    </Layout>
  );
}
