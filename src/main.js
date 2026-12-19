import { Capacitor, registerPlugin } from "@capacitor/core";
import { Share } from "@capacitor/share";

const isNative = Capacitor.isNativePlatform();
const platform = Capacitor.getPlatform();

const VaultShare = registerPlugin("VaultShare");

document.documentElement.classList.toggle("native-app", isNative);
document.documentElement.dataset.platform = platform;

window.VaultNative = Object.freeze({
  isNative,
  platform,

  async shareText({
    title = "VAULT",
    text,
    dialogTitle = "اشتراک‌گذاری",
  } = {}) {
    if (!text || typeof text !== "string") {
      throw new TypeError("متن اشتراک‌گذاری معتبر نیست.");
    }

    return Share.share({
      title,
      text,
      dialogTitle,
    });
  },

  async getPendingSharedText() {
    if (!isNative) {
      return null;
    }

    const result = await VaultShare.getPendingSharedText();

    return result?.text || null;
  },
});

console.info(`[VAULT] runtime=${platform}; native=${isNative}`);
