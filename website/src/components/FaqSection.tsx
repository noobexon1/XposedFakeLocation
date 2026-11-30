import React, {useState} from 'react';
import styles from './FaqSection.module.css';

type FaqItem = {
  question: string;
  answer: string;
};

const FAQ_ITEMS: FaqItem[] = [
  {
    question: 'How is this different from mock location in developer options?',
    answer:
      'Mock location sets a system flag that many apps detect and block. XposedFakeLocation hooks into the Android location framework itself — apps never see the mock flag and cannot distinguish the spoofed coordinates from real GPS.',
  },
  {
    question: 'Which Android versions are supported?',
    answer: 'Android 10 (API 29) and above on a 64-bit or 32-bit ARM device.',
  },
  {
    question: 'Which LSPosed version do I need?',
    answer:
      'A recent LSPosed build that supports the libxposed API (Xposed API 101+). Download the latest from the official Telegram channel: t.me/LSPosed. Legacy EdXposed and older LSPosed managers are not supported.',
  },
  {
    question: 'Do I need to manage the LSPosed scope manually?',
    answer:
      'No. Open XposedFakeLocation, go to Target Apps and select your apps. The module scope updates automatically — you never touch LSPosed scope by hand.',
  },
  {
    question: 'What happens to other apps when I start spoofing?',
    answer:
      'Only the apps listed in Target Apps receive the fake location. Every other app continues to see the real GPS coordinates.',
  },
  {
    question: 'Can I control the module without opening the UI?',
    answer:
      'Yes — enable Headless mode in Settings and then drive it from another app or adb shell via broadcast intents. See the Headless Control guide for the full intent reference.',
  },
];

function FaqItem({question, answer}: FaqItem): JSX.Element {
  const [open, setOpen] = useState(false);
  return (
    <div className={styles.item}>
      <button
        className={styles.question}
        onClick={() => setOpen((o) => !o)}
        aria-expanded={open}>
        <span>{question}</span>
        <span className={styles.chevron}>{open ? '▲' : '▼'}</span>
      </button>
      {open && <div className={styles.answer}>{answer}</div>}
    </div>
  );
}

export default function FaqSection(): JSX.Element {
  return (
    <section className={styles.faq}>
      <div className="container">
        <h2 className={styles.heading}>Frequently Asked Questions</h2>
        <div className={styles.list}>
          {FAQ_ITEMS.map((item) => (
            <FaqItem key={item.question} {...item} />
          ))}
        </div>
      </div>
    </section>
  );
}
