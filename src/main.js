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

  onSharedTextReceived(callback) {
    if (!isNative || typeof callback !== "function") {
      return () => {};
    }

    const handler = () => callback();

    window.addEventListener("vaultSharedTextReceived", handler);

    return () => {
      window.removeEventListener("vaultSharedTextReceived", handler);
    };
  },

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

  async getPendingSharedTexts() {
    if (!isNative) {
      return [];
    }

    const result = await VaultShare.getPendingSharedTexts();

    return Array.isArray(result?.messages)
      ? result.messages.filter(
          (message) => typeof message === "string" && message.trim(),
        )
      : [];
  },

  async getPendingSharedText() {
    const messages = await this.getPendingSharedTexts();

    return messages[0] || null;
  },
});

console.info(`[VAULT] runtime=${platform}; native=${isNative}`);
