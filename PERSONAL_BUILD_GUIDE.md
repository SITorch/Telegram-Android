# Telegram-Custom — راهنمای بیلد شخصی (رسمی و بهینه)

این پروژه بر پایه سورس **رسمی و متن‌باز `DrKLO/Telegram` (نسخه `13.4.6`)** ساخته شده و هیچ دور زدن محدودیت یا پچ Premium ندارد.

## بهینه‌سازی‌های اعمال‌شده (مخصوص گوشی‌های کم‌رم مثل `UMS9230E / 3.7 GB`)
1. **`PersonalTweaks.java` و صفحه تنظیمات `Settings → Personal Turbo & UI`:**
   - تشخیص خودکار `ActivityManager.isLowRamDevice()` و `memoryClass <= 128 MB`.
   - گزینه **Low-RAM Performance Profile** (اصلاح مشکل تلگرام که `UMS9230E` را به اشتباه `AVERAGE` تشخیص می‌داد).
   - گزینه **Disable Heavy Real-Time Blur** (خاموش کردن بلور سنگین GPU در چت).
   - گزینه **Lean Bitmap & Lottie Cache** (کاهش سقف `memCache` و `lottieMemCache` برای جلوگیری از GC سنگین و کرش `OutOfMemoryError`).
   - گزینه **High-Throughput Downloads (512 KB / 8x)** (استفاده از مسیر دانلود سریع‌تر `FileLoadOperation` برای دانلودهای معمولی).
   - دسترسی سریع به Themes، Power Saving و Storage/Cache + نمایش مشخصات زنده سخت‌افزار.
2. **ورکفلوی GitHub Actions (`.github/workflows/build-apk.yml`):**
   - بیلد ابری سریع و امضاشده فقط برای معماری **`arm64-v8a`** (APK سبک‌تر و سریع‌تر).

## مراحل بیلد و امضا با کلید شخصی خودت

### ۱. گرفتن `API_ID` و `API_HASH` رایگان
1. وارد سایت https://my.telegram.org شو.
2. با شماره خودت لاگین کن → **API development tools**.
3. یک اپ بساز و **`api_id`** و **`api_hash`** را یادداشت کن.

### ۲. ساخت کلید امضای شخصی (Keystore)
```bash
keytool -genkeypair -v -keystore personal.keystore \
  -alias personalkey -keyalg RSA -keysize 2048 -validity 10000
base64 -w 0 personal.keystore > personal.keystore.b64
```

### ۳. آپلود روی یک ریپوی خصوصی (Private) در GitHub
1. یک ریپوی جدید در GitHub بساز (پیشنهاد می‌شود **Private** باشد).
2. در **Settings → Secrets and variables → Actions** این Secrets را اضافه کن:
   - `TG_API_ID`
   - `TG_API_HASH`
   - `KEYSTORE_BASE64` (محتوای `personal.keystore.b64`)
   - `KEYSTORE_PASSWORD`
   - `KEY_ALIAS` (`personalkey`)
   - `KEY_PASSWORD`
3. پوشه `/home/anonymous/Telegram-Custom` را روی ریپو push کن.
4. وارد تب **Actions** شو → منتظر بمان بیلد تمام شود → فایل APK امضاشده `arm64-v8a` را دانلود و نصب کن!
