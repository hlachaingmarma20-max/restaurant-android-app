রেস্টুরেন্ট Android App — প্রাথমিক সোর্স কোড
============================================

এই ZIP-এ Android Studio project-এর প্রাথমিক Kotlin সোর্স আছে। এটি এখনই প্রস্তুত APK নয়। Firebase কনফিগারেশন যোগ করে Android Studio/Gradle দিয়ে APK build করতে হবে।

ধাপ ১: কম্পিউটারে Android Studio ইনস্টল করুন
https://developer.android.com/studio

ধাপ ২: Firebase project তৈরি করুন
https://console.firebase.google.com/
- Add project করুন (Google account লাগবে)
- Android app যোগ করুন
- Package name দিন: com.example.restaurantapp
- google-services.json ডাউনলোড করে RestaurantAndroid/app/ ফোল্ডারে রাখুন।

ধাপ ৩: Firebase Realtime Database চালু করুন
Firebase Console > Build > Realtime Database > Create Database
প্রথমে test mode ব্যবহার না করে Authentication ও নিরাপদ Database Rules সেট করুন। নিচের অস্থায়ী rules কেবল ব্যক্তিগত পরীক্ষার জন্য; production-এ ব্যবহার করবেন না:
{
  "rules": { ".read": "auth != null", ".write": "auth != null" }
}

ধাপ ৪: Authentication যোগ করুন
Firebase Console > Build > Authentication > Sign-in method থেকে Email/Password চালু করুন। এই starter-এ login screen এখনো যোগ করা হয়নি; বাস্তবে ব্যবহারের আগে login ও role-based rules যোগ করতে হবে।

ধাপ ৫: Android Studio-তে ZIP extract করে Open করুন
Gradle Sync সম্পন্ন হলে Build > Build Bundle(s) / APK(s) > Build APK(s) চাপুন।
APK সাধারণত app/build/outputs/apk/debug/app-debug.apk-এ তৈরি হবে।

এই প্রথম কোডে রয়েছে:
- Firebase Realtime Database persistence চালু
- অর্ডার তালিকা শোনা
- নমুনা অর্ডার পাঠানোর বোতাম
- নতুন অর্ডার এলে অ্যাপ খোলা থাকা অবস্থায় স্থানীয় notification
- FCM message গ্রহণের service skeleton

গুরুত্বপূর্ণ সীমাবদ্ধতা:
1) ব্যাকগ্রাউন্ডে স্বয়ংক্রিয় push পাঠাতে trusted server-side sender দরকার। Firebase Cloud Messaging বিনামূল্যে, কিন্তু Cloud Functions Spark plan-এ পাওয়া যায় না। তাই এই starter-এ background push sender কনফিগার করা নেই।
2) Firebase Realtime Database-এ Android disk persistence চালু আছে; নেটওয়ার্ক ফিরলে queued writes sync হতে পারে।
3) একই Wi-Fi-তে সম্পূর্ণ internet ছাড়া একাধিক ফোনে shared database চালাতে স্থানীয় LAN server লাগবে; এই ZIP-এ LAN server সংযুক্ত নয়।
4) এই starter production-ready নয়: Login, নিরাপদ Rules, menu CRUD, table QR, billing, daily reports, conflict handling এবং notification backend পরবর্তী ধাপে যোগ করতে হবে।
5) Spark plan-এ no-cost quotas আছে; সীমা ছাড়ালে ব্যবহার বন্ধ/সীমিত হতে পারে। কোনো billing account যোগ করবেন না।

Official references:
Firebase pricing: https://firebase.google.com/docs/projects/billing/firebase-pricing-plans
Firebase Android offline: https://firebase.google.com/docs/database/android/offline-capabilities
Android build APK: https://developer.android.com/build/building-cmdline
