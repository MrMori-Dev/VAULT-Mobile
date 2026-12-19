# VAULT Mobile — Phase 1 (Android shell)

این پوشه، نسخه فعلی VAULT را در یک پروژه Vite + Capacitor قرار می‌دهد تا به اپ اندروید تبدیل شود.

## آنچه در این فاز آماده شده

- انتقال آخرین داشبورد VAULT با دستیار صوتی آزمایشی به پروژه Vite.
- تنظیم Capacitor با شناسه `ir.bladeflow.vault`.
- اضافه شدن Capacitor Share برای باز کردن Android Sharesheet.
- دکمه «اشتراک گزارش» برای فرستادن خلاصه اسناد فیلترشده به Telegram، SMS، Notes و اپ‌های سازگار دیگر از طریق Sharesheet.
- سازگاری حفظ‌شده با کلیدهای LocalStorage قبلی (`sarafi-premium-v3`، `sarafi-pro-v2` و `sarafi-mvp-v1`).

## پیش‌نیازها

- Node.js 24 یا جدیدتر (نسخه پیشنهادی فعلی: 24 LTS).
- Android Studio و Android SDK.
- گوشی اندرویدی با USB debugging فعال، یا Android Emulator.

طبق مستندات جاری Capacitor، نسخه 9 به Node.js 24 یا جدیدتر نیاز دارد. Vite 8 نیز باید روی نسخه Node پشتیبانی‌شده نصب شود.

## راه‌اندازی در Windows PowerShell

1. ZIP را Extract کن و وارد پوشه `VAULT-Mobile` شو.
2. نسخه Node را بررسی کن:

   ```powershell
   node -v
   npm -v
   ```

3. وابستگی‌ها را نصب کن:

   ```powershell
   npm install
   ```

4. ابتدا نسخه وب را اجرا و بررسی کن:

   ```powershell
   npm run dev
   ```

   آدرس را در مرورگر باز کن: `http://localhost:5173`

5. برای ساخت پروژه Native اندروید (فقط بار اول):

   ```powershell
   npm run build
   npm run android:add
   ```

6. برای همگام‌سازی فایل‌های وب با پروژه اندروید:

   ```powershell
   npm run android:sync
   ```

7. باز کردن Android Studio:

   ```powershell
   npm run android:open
   ```

8. در Android Studio اجازه بده Gradle Sync کامل شود، گوشی را وصل کن یا Emulator را اجرا کن و دکمه Run را بزن.

## روال توسعه بعدی

هر بار که HTML/CSS/JS را تغییر دادی:

```powershell
npm run android:sync
npm run android:open
```

برای ساخت APK از Android Studio از مسیر Build > Build Bundle(s) / APK(s) > Build APK(s) استفاده کن.

## نکات مهم این فاز

- این خروجی یک Starter Project است؛ پوشه `android/` بعد از اجرای `npm run android:add` توسط Capacitor ایجاد می‌شود. به همین دلیل داخل ZIP وجود ندارد.
- Sharesheet برای انتخاب برنامه مقصد آماده است؛ ارسال مستقیم و بی‌واسطه SMS هنوز پیاده‌سازی نشده است.
- ورودی صوتی فعلی از Web Speech API مرورگر استفاده می‌کند. اتصال Android SpeechRecognizer در فاز Native Voice انجام می‌شود؛ در WebView ممکن است Web Speech API پشتیبانی نشود.
- parser فعلی گفتار آزمایشی است و به مدل هوش مصنوعی واقعی وصل نیست.
- اطلاعات فعلی همچنان LocalStorage هستند. مهاجرت به SQLite و Laravel API در فاز بعد انجام می‌شود.
- هیچ توکن Telegram یا کلید AI نباید در فایل‌های frontend، APK یا متغیرهای `VITE_*` قرار بگیرد. این اسرار فقط باید در بک‌اند نگهداری شوند.
- برای SMS مستقیم، باید مجوزها، سیاست Google Play، نسخه Android و روش انتشار (نصب خصوصی یا Play Store) جداگانه بررسی شوند.

## بسته‌های اصلی

- Capacitor Core / Android / CLI: 9.2.x
- Capacitor Share: 9.0.2
- Vite: 8.4.x

پیش از انتشار، نسخه‌های دقیق نصب‌شده در `package-lock.json` ثبت و همان فایل در کنترل نسخه نگهداری شود.
