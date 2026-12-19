import { Capacitor } from '@capacitor/core';
import { Share } from '@capacitor/share';

const isNative = Capacitor.isNativePlatform();
const platform = Capacitor.getPlatform();

document.documentElement.classList.toggle('native-app', isNative);
document.documentElement.dataset.platform = platform;

/**
 * A small, explicit bridge for native capabilities.
 * Do not expose secrets or backend credentials through this object.
 */
window.VaultNative = Object.freeze({
  isNative,
  platform,

  async shareText({ title = 'VAULT', text, dialogTitle = 'اشتراک‌گذاری' } = {}) {
    if (!text || typeof text !== 'string') {
      throw new TypeError('متن اشتراک‌گذاری معتبر نیست.');
    }

    return Share.share({
      title,
      text,
      dialogTitle
    });
  }
});

console.info(`[VAULT] runtime=${platform}; native=${isNative}`);
