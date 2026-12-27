<div align="center">
  <img src="docs/app_icon.png" width="96" height="96" alt="TO Messages icon" />
  <h1>TO Messages</h1>
  <p>
    A fast, privacy-first default SMS messenger for Android with an iOS-inspired frosted-glass design, full Dual-SIM control, and native English &amp; Persian (RTL) support.
  </p>

  <p>
    <a href="https://github.com/Twenyonne/TO-Messages/releases/latest">
      <img src="https://img.shields.io/github/v/release/Twenyonne/TO-Messages?label=Release&color=007AFF" alt="Latest Release" />
    </a>
    <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-34C759" alt="Min SDK 24" />
    <img src="https://img.shields.io/badge/Kotlin-Jetpack%20Compose-7F52FF" alt="Kotlin & Jetpack Compose" />
    <a href="LICENSE">
      <img src="https://img.shields.io/badge/License-GPL--3.0-orange" alt="License GPL-3.0" />
    </a>
    <a href="https://t.me/Espierz">
      <img src="https://img.shields.io/badge/Developer-%40Espierz-26A5E4" alt="Developer Telegram @Espierz" />
    </a>
  </p>
</div>

---

## About

**TO Messages** (`com.aistudio.tomessages.rkvxnq`) is a modern Android default SMS replacement built with **Kotlin** and **Jetpack Compose**. It combines clean iOS-style frosted glass visuals, crisp bilingual typography (**Inter** for English and **Vazirmatn** for Persian), and real cellular SIM reliability with zero ads, zero analytics, and 100% on-device privacy.

---

## Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center">
        <img src="docs/screenshots/inbox_dark.png" width="230" alt="TO Messages Inbox Dark Mode" /><br />
        <sub><b>Inbox &amp; Pinned Threads (Dark)</b></sub>
      </td>
      <td align="center">
        <img src="docs/screenshots/chat_dark.png" width="230" alt="TO Messages Chat Tapbacks Dual SIM" /><br />
        <sub><b>Chat, Tapbacks &amp; Dual-SIM</b></sub>
      </td>
      <td align="center">
        <img src="docs/screenshots/settings_light.png" width="230" alt="TO Messages Settings Light Mode" /><br />
        <sub><b>Settings &amp; Personalization (Light)</b></sub>
      </td>
    </tr>
  </table>
</div>

---

## Highlights & Features

### Messaging & Dual-SIM
- **Default SMS App Role:** Full incoming/outgoing SMS handling via carrier SIMs, multi-message notification stacking, silent `"You" / "شما"` inline notification replies on the incoming SIM, and **Mark as Read** actions.
- **Smart Dual-SIM Control:** Shows your custom OS SIM card names, automatically switches the reply SIM to match the latest incoming message, reveals each message's SIM card below its timestamp on swipe-left, and retries failed messages on the alternate SIM with one tap.
- **Failed Message Recovery:** Human-friendly error reasons, **Try Again**, **Switch SIM**, **Edit & Resend**, and **Delete**.
- **Scheduled SMS:** Queue messages for later (*In 1 hour*, *Tomorrow 9:00 AM*, or custom date & time) with instant **Send Now** and **Cancel** controls.
- **Quick Attachments (`+` Menu):** Share contact cards, attach your current GPS coordinates cleanly, apply send effects (*Slam*, *Gentle*, *Confetti*, *Hearts*), or insert quick replies.
- **Clickable Links & Location Cards:** Web links (`https://`) and map links open directly; standalone location messages render as clean single-line map cards.

### Replies, Reactions & Navigation
- **Tapbacks & Inline Quotes:** Long-press any bubble for quick emoji reactions (including Tapback removal sync) and swipe/double-tap to quote-reply with readable SMS fallback formatting.
- **Telegram-Style Jump & Glow:** Tap any reply quote—or receive a new reaction—to smoothly scroll to the target message with an animated rainbow sweep aura.
- **Fluid Gestures & Controls:** Interactive swipe-back across chats, settings, filters, and contact details (preserving inbox scroll position); swipe-to-reveal timestamps + SIM labels; frosted draggable glass scrollbar with floating date pill; and a floating **Jump to Latest** button.

### Search, Customization & Audio
- **Global & In-Chat Search:** Instant normalized search (Persian/Arabic character & digit aware) across both conversation titles and full message history, with match counter and prev/next jump arrows.
- **Organization Filters:** Filter threads by *All*, *Unread*, *Known Senders*, *Unknown Senders*, and *Pinned*.
- **Personalization:** System/Light/Dark themes, iOS Blue or Classic Green bubbles, incoming bubble styles, per-contact custom nicknames/avatars/chat wallpapers, and **Lite Glass Mode** (auto-enabled on lower-RAM phones for smooth 60fps scrolling).
- **Channel-Routed Notification Chimes:** Built-in chimes (*Tri-Tone*, *Crystal Note*, *Aurora*) plus custom `.mp3`/`.wav` picker routed via dedicated Android notification channels (playing reliably over lockscreen/Doze and stopping immediately on swipe/dismissal).

---

## معرفی کوتاه (فارسی)

**TO Messages** یک پیام‌رسان پیش‌فرض پیامک برای اندروید با طراحی شیشه‌ای الهام‌گرفته از آیفون، پشتیبانی کامل از دو سیم‌کارت و زبان فارسی (با فونت **Vazirmatn** برای فارسی و **Inter** برای انگلیسی) است.

- **امکانات کلیدی:** ارسال و دریافت واقعی پیامک دو سیم‌کارت (نمایش نام سفارشی سیم‌کارت از تنظیمات گوشی، انتخاب خودکار سیم‌کارت پاسخ بر اساس آخرین پیام و نمایش سیم‌کارت زیر ساعت)، نوتیفیکیشن دسته‌بندی‌شده با پاسخ مستقیم تحت عنوان «شما» و صدای اختصاصی کانال اعلان، زمان‌بندی پیامک، ارسال موقعیت مکانی و مخاطب، لینک‌های قابل کلیک، ری‌اکشن (و حذف آن) و ریپلای با پرش انیمیشنی، جست‌وجوی پیشرفته درون‌چتی و سراسری، اسکرول‌بار شیشه‌ای با حفظ موقعیت لیست گفتگوها و بازگشت سراسری با کشیدن انگشت.
- **حریم خصوصی:** کاملاً آفلاین و محلی روی گوشی، بدون تبلیغات و بدون ارسال داده‌ها به سرور خارجی (نسخه‌های کافه‌بازار و مایکت بدون هیچ دسترسی اینترنت منتشر می‌شوند).

---

## Releases & Updates

Pre-built signed APKs & AABs are published automatically in [**GitHub Releases**](https://github.com/Twenyonne/TO-Messages/releases) on pushes to `main`/`master` (using `versionName` from `app/build.gradle.kts`, e.g. `v1.9.0`) or whenever a version tag (`v*`) is pushed, including both the GitHub build (`TO-Messages-<tag>.apk`) and the offline Cafe Bazaar / Myket build (`TO-Messages-Bazaar-Myket-<tag>.apk` & `.aab` with zero `INTERNET` permission).

Inside the GitHub build, you can also open **Settings → Check for Updates** to compare your installed version against the latest GitHub release tag.

---

## Building & Automated Release Workflow

### Tech Stack
- **UI:** Jetpack Compose, Material 3, Haze frosted glass
- **Storage:** Android `Telephony.Sms` + Room local cache (`cached_conversations`, `message_meta`, `thread_meta`, `scheduled_messages`)
- **Architecture:** MVVM with Kotlin Coroutines & StateFlow

### GitHub Actions CI/CD
The workflow at `.github/workflows/android-build.yml`:
1. Runs on pushes to `main`/`master`, version tags (`v*`), or manual dispatch.
2. Builds and signs a minified release APK (`isMinifyEnabled = true`, `isShrinkResources = true`) using repository signing secrets:
   - `ANDROID_KEYSTORE_BASE64`
   - `STORE_PASSWORD`
   - `KEY_PASSWORD`
3. Verifies the APK signature via `apksigner` and uploads the build artifact.
4. Automatically creates or updates the **GitHub Release** (`v<versionName>` or the pushed tag) with the signed `TO-Messages-<tag>.apk` attached.

---

## Copyright, License & Forking Policy

**Copyright © 2026 [Twenyonne](https://github.com/Twenyonne) ([@Espierz](https://t.me/Espierz)). All rights reserved under the [GNU General Public License v3.0 (GPL-3.0)](LICENSE).**

### Usage Terms
- **Personal & End-User Use:** You may freely download, install, and use **TO Messages** for personal or organizational messaging at no cost.
- **No Warranty:** This software is provided *"AS IS"* without warranties of any kind. Standard carrier SMS/MMS charges apply when sending cellular messages.

### Forking, Redistribution & Contribution Rules
Forks, bug fixes, and pull requests are welcome, provided you strictly follow these rules:
1. **Stay Open Source (GPL-3.0):** Any fork, derivative work, or compiled APK distributed publicly **must** also be licensed under **GNU GPL v3.0** with its full, matching source code made publicly available. Closed-source or proprietary redistribution is strictly prohibited.
2. **Preserve Copyright & Attribution:** Original copyright headers and attribution to **Twenyonne (@Espierz)** and the upstream repository (`Twenyonne/TO-Messages`) must be kept intact.
3. **Document Changes & Rebrand Forks:** If you distribute modified APKs or builds based on this project, you **must**:
   - Clearly state what was changed and when.
   - Change the app name, launcher icon, `applicationId` (`com.aistudio.tomessages.rkvxnq`), and signing keystore so your fork is not mistaken for an official release.
4. **No Impersonation:** You may not publish unmodified or modified clones under the **TO Messages** branding or claim affiliation with `@Espierz` on app stores, Telegram channels, or mirror sites.

### قوانین کپی‌رایت، فورک و استفاده (فارسی)
تمامی حقوق مادی و معنوی این پروژه متعلق به توسعه‌دهنده (**Twenyonne / [@Espierz](https://t.me/Espierz)**) بوده و تحت مجوز **[GNU GPL v3.0](LICENSE)** منتشر شده است:
- **استفاده شخصی:** نصب و استفاده از نسخه رسمی **TO Messages** برای همه کاربران کاملاً رایگان است (بدون گارانتی و با تعرفه عادی پیامک اپراتور).
- **قوانین فورک و انتشار مجدد:**
  - هرگونه فورک یا نسخه تغییر‌یافته که به‌صورت عمومی منتشر شود، **باید** متن‌باز (تحت همین مجوز **GPL-3.0**) باقی بماند و منبع کد آن در دسترس باشد؛ استفاده تجاری انحصاری یا بسته‌کردن سورس‌کد مجاز نیست.
  - حفظ نام سازنده اصلی (**Twenyonne / @Espierz**) و ذکر تغییرات انجام‌شده در فورک الزامی است.
  - در صورت انتشار نسخه تغییر‌یافته (APK)، تغییر نام اپلیکیشن، آیکون، شناسه پکیج (`applicationId`) و کلید امضا الزامی است تا به‌عنوان نسخه رسمی جا زده نشود.

---

## Contact

- **Developer:** [@Espierz](https://t.me/Espierz) (Telegram)
- **Repository:** [Twenyonne/TO-Messages](https://github.com/Twenyonne/TO-Messages)
