مصغّر PDF - مشروع أندرويد (نسخة مُصلَحة)

لم يتم بناء APK داخل بيئة Claude لأنها بلا إنترنت وبلا Android SDK. المشروع جاهز للبناء عندك.

الخطوات:
1) شغّل download_libs.bat (ويندوز) أو ./download_libs.sh (لينكس/ماك) مرة واحدة لتنزيل
   pdf.min.js و pdf.worker.min.js و jspdf.umd.min.js إلى app/src/main/assets/libs
   (بعدها يعمل التطبيق بالكامل بدون إنترنت).
2) افتح المجلد في Android Studio (Koala أو أحدث) وانتظر Gradle Sync.
3) Build > Build Bundle(s) / APK(s) > Build APK(s)
   أو من الطرفية: gradle assembleDebug  (يلزم Gradle 8.9 وJDK 17)
4) الناتج: app/build/outputs/apk/debug/app-debug.apk  — انسخه إلى مجلد output.

ما تم إصلاحه:
- استبدال index.html القديم بالواجهة الرسمية الكاملة (الشعار، الأحجام السريعة، السحب والإفلات،
  مستوى 30 DPI، التحقق من نوع الملف، إحصاءات قبل/بعد/توفير) بالعربية الفصحى RTL.
- تحميل المكتبات محليًا بدل CDN، وتعيين مسار worker لـ PDF.js صراحةً.
- تقديم الملفات عبر https://appassets.androidplatform.net بدل file:// (يسمح بعمل Worker)،
  وحجب أي طلب خارجي، وإزالة صلاحية INTERNET.
- حفظ الناتج عبر نافذة Android (ACTION_CREATE_DOCUMENT) بإرسال الملف على دفعات 384KB
  بدل سلسلة Base64 واحدة، فتعمل الملفات الكبيرة.
- اختيار الملف عبر ACTION_OPEN_DOCUMENT مقيّد بـ PDF.
- إضافة Gradle wrapper properties وcompileOptions وأيقونة للتطبيق، وهدف targetSdk 34
  لتفادي تغيّر هوامش الشاشة (edge-to-edge) في أندرويد 15.
