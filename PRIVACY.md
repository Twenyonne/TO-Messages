# سیاست حفظ حریم خصوصی (Privacy Policy) — TO Messages

آخرین به‌روزرسانی: ۲۰۲۶  
شناسه بسته: `com.aistudio.tomessages.rkvxnq`  
ایمیل پشتیبانی: `arsin.2123.44@gmail.com`  
تلگرام توسعه‌دهنده: [@Espierz](https://t.me/Espierz)  
مخزن کد منبع (GPL-3.0): [osvald21/TO-Messages](https://github.com/osvald21/TO-Messages)

---

## نسخه فارسی

اپلیکیشن **TO Messages** یک پیام‌رسان متن‌باز و **کاملاً آفلاین** برای مدیریت پیامک‌های سیم‌کارت (SMS/MMS) است. هیچ تبلیغات، ردیاب، آنالیتیکس یا سرور خارجی در این برنامه وجود ندارد و تمامی اطلاعات منحصراً در دستگاه شما ذخیره می‌شوند.

### ۱. جمع‌آوری و ارسال داده
- این اپلیکیشن **هیچ‌گونه** اطلاعات شخصی، پیامک، فهرست مخاطبین یا موقعیت مکانی را به هیچ سرور یا شخص ثالثی ارسال نمی‌کند.
- نسخه منتشرشده در کافه‌بازار و مایکت حتی دسترسی `INTERNET` را نیز در مانیفست خود ندارد و به‌صورت ۱۰۰٪ آفلاین کار می‌کند.

### ۲. دلیل درخواست هر دسترسی
- **پیامک و چندرسانه‌ای (`READ_SMS`, `SEND_SMS`, `RECEIVE_SMS`, `RECEIVE_MMS`, `RECEIVE_WAP_PUSH`):** صرفاً برای خواندن، نمایش، ارسال، زمان‌بندی و مدیریت پیامک‌ها به‌عنوان برنامه پیش‌فرض پیامک (Default SMS App).
- **مخاطبین (`READ_CONTACTS`):** فقط به‌صورت محلی برای نمایش نام و تصویر مخاطب در لیست گفتگوها و انتخاب مخاطب جهت ارسال کارت تماس در پیامک.
- **وضعیت تلفن (`READ_PHONE_STATE`):** فقط برای شناسایی سیم‌کارت‌های فعال گوشی و امکان انتخاب سیم‌کارت ۱ یا ۲ هنگام ارسال پیامک.
- **اعلان و لرزش (`POST_NOTIFICATIONS`, `VIBRATE`):** برای نمایش اعلان دریافت پیامک جدید و پاسخ سریع از روی اعلان.
- **موقعیت مکانی (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` — کاملاً اختیاری):** تنها در صورتی درخواست می‌شود که کاربر به‌صورت دستی در صفحه چت منوی `+` و گزینه «لوکیشن» را انتخاب کند تا لینک موقعیت فعلی خودش را داخل متن پیامک قرار دهد. هیچ ردیابی در پس‌زمینه انجام نمی‌شود.

### ۳. نگهداری و حذف اطلاعات
- پیامک‌ها از دیتابیس سیستمی اندروید خوانده می‌شوند و تنظیمات ظاهری، گفتگوهای زمان‌بندی‌شده و نشانگر واکنش‌ها در حافظه محلی گوشی (Room / DataStore) نگهداری می‌شوند که با حذف برنامه یا پاک‌کردن داده‌های اپ کاملاً پاک می‌شوند.

---

## English Version

**TO Messages** is an open-source, privacy-first Default SMS replacement for Android. It contains zero ads, zero analytics, and zero external servers—everything stays strictly on your device.

### 1. Data Collection & Sharing
- TO Messages **does not** collect, transmit, or share your messages, contacts, phone numbers, or location with any external server or third party.
- The Cafe Bazaar & Myket build omits the `INTERNET` permission completely and runs 100% offline.

### 2. Permissions Used
- **SMS / MMS (`READ_SMS`, `SEND_SMS`, `RECEIVE_SMS`, `RECEIVE_MMS`, `RECEIVE_WAP_PUSH`):** Strictly required to function as your Default SMS handler (reading, displaying, receiving, and sending carrier SMS messages).
- **Contacts (`READ_CONTACTS`):** Used locally on-device to show contact names/avatars and allow sharing a contact card via text message.
- **Phone State (`READ_PHONE_STATE`):** Used locally to detect active Dual-SIM cards so you can choose SIM 1 or SIM 2 per message.
- **Notifications & Vibration (`POST_NOTIFICATIONS`, `VIBRATE`):** Used to display incoming SMS notifications with inline reply and custom chimes.
- **Location (`ACCESS_FINE_LOCATION`, `ACCESS_COARSE_LOCATION` — Optional):** Requested only at runtime when the user explicitly taps **Location** in the `+` menu to insert a map link into a draft SMS. Never accessed in the background.

### 3. Contact
For privacy questions or support, email **arsin.2123.44@gmail.com** or contact **@Espierz**.
