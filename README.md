# CoC Village Manager

مشروع Android أولي باسم الحزمة `com.villagemanager.coc`.

## المرحلة الأولى
- واجهة رئيسية.
- التنقل بين Home Village وBuilder Base.
- بطاقات حالة التحليل والموارد وخطة التطوير.
- لا يوجد التقاط شاشة أو تعرّف آلي أو تحكم باللعبة في هذه المرحلة.

## البناء
يتطلب:
- JDK 17
- Android SDK Platform 35
- Android Build Tools 35.0.0
- Gradle 8.9

من مجلد المشروع:
```bash
gradle :app:assembleDebug
```

سيظهر APK في:
`app/build/outputs/apk/debug/app-debug.apk`

## Termux
يمكن استخدام Termux لتحرير الملفات وإدارة Git. بناء APK محليًا على Android قد يحتاج إعداد Android SDK وبيئة Gradle متوافقة؛ لذلك أُضيف GitHub Actions لبناء APK على خادم GitHub عند رفع المشروع إلى مستودع وتشغيل workflow.

## تنبيه
التطبيق في هذه المرحلة لوحة تنظيم وتحليل فقط. لا ينفذ نقرات أو ترقيات داخل Clash of Clans.
