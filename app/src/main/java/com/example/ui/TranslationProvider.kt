package com.example.ui

import androidx.compose.runtime.Composable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppLanguage(val displayName: String, val nativeName: String) {
  ENGLISH("English", "English"),
  HINDI("Hindi", "हिंदी"),
  BENGALI("Bengali", "বাংলা")
}

object TranslationProvider {
  private val _currentLanguage = MutableStateFlow(AppLanguage.HINDI) // Defaulting to Hindi as requested
  val currentLanguage: StateFlow<AppLanguage> = _currentLanguage.asStateFlow()

  fun setLanguage(language: AppLanguage) {
    _currentLanguage.value = language
  }

  private val translations = mapOf(
    AppLanguage.ENGLISH to mapOf(
      "app_name" to "Bharat Tutor Finder",
      "powered_by" to "Grounded Maps & AI Active",
      "choose_language" to "Select Language / भाषा चुनें",
      "select_lang_btn" to "Language / भाषा",
      
      // Splash
      "splash_tagline" to "Find the Best Teachers & Study Centers Near You",
      "select_role" to "Select Your Role to Continue",
      "i_am_student" to "I am a Student / Parent",
      "i_am_teacher" to "I am a Teacher",
      "student_subtitle" to "Find tutors, libraries & study rooms",
      "teacher_subtitle" to "Register yourself & get student requests",
      
      // OTP
      "otp_title" to "Quick Mobile Verification",
      "otp_subtitle" to "Enter your 10-digit mobile number to verify via simulated secure OTP",
      "phone_label" to "Mobile Number",
      "send_otp" to "Send Verification OTP",
      "enter_otp_label" to "Enter 6-digit OTP",
      "verify_otp" to "Verify OTP & Continue",
      "otp_sent_alert" to "Simulated OTP code is 123456",
      "invalid_phone" to "Please enter a valid 10-digit mobile number.",
      "invalid_otp" to "Invalid OTP! Try 123456.",
      "otp_sent_toast" to "OTP Sent! Check screen for simulated code.",

      // Student Tabs
      "tab_explore" to "Explore Tutors",
      "tab_map" to "Study Map Hub",
      "tab_bookings" to "My Bookings",
      "tab_profile" to "My Profile",

      // Map Hub
      "map_hub_title" to "Nearby Study Map Hub",
      "map_hub_subtitle" to "Google Maps & AI Grounded Radar",
      "search_placeholder" to "Search libraries, coaching centers near you...",
      "search_maps_btn" to "Search Maps",
      "map_mode_google" to "Google Map Mode",
      "map_mode_radar" to "Radar Scan Mode",
      "gemini_fetching" to "Gemini fetching real-time Google Maps data...",
      "get_direction" to "Get Direction",
      "stop_route" to "Stop Route",
      "call_center" to "Call Center",
      "full_profile" to "Full Profile",
      "maps_grounding_active" to "Nearby Study • Maps Grounding Active",
      "tap_pin_info" to "Tap any pin on Google Maps or Radar mode to view details, distance, addresses & call centers directly.",
      "connect_maps_alert" to "Google Maps connected successfully with real locations!",
      "offline_study_centers" to "Showing offline study centers.",
      "maps_success_toast" to "Real study hubs loaded from Google Maps!",

      // Profile / Bookings / General
      "logout" to "Logout",
      "logout_message" to "Are you sure you want to log out?",
      "trial_success" to "Trial class booked successfully!",
      "book_trial_btn" to "Book Free Trial",
      "experience_years" to "Years Experience",
      "verified_badge" to "Verified",
      "qualification" to "Qualification",
      "subjects" to "Subjects",
      "bio" to "Bio",
      "no_bookings" to "No bookings found yet. Book a trial class now!",
      "pending" to "Pending Confirmation",
      "approved" to "Approved & Connected",
      "all_cities_label" to "Filter Region"
    ),

    AppLanguage.HINDI to mapOf(
      "app_name" to "भारत ट्यूटर फाइंडर",
      "powered_by" to "ग्राउंडेड मैप्स और एआई सक्रिय",
      "choose_language" to "भाषा चुनें / Select Language",
      "select_lang_btn" to "भाषा / Language",

      // Splash
      "splash_tagline" to "अपने पास के सर्वश्रेष्ठ शिक्षक और अध्ययन केंद्र खोजें",
      "select_role" to "आगे बढ़ने के लिए अपनी भूमिका चुनें",
      "i_am_student" to "मैं एक छात्र / अभिभावक हूँ",
      "i_am_teacher" to "मैं एक शिक्षक हूँ",
      "student_subtitle" to "ट्यूटर, लाइब्रेरी और स्टडी रूम खोजें",
      "teacher_subtitle" to "अपना पंजीकरण करें और छात्र अनुरोध प्राप्त करें",

      // OTP
      "otp_title" to "त्वरित मोबाइल सत्यापन",
      "otp_subtitle" to "सिम्युलेटेड सुरक्षित ओटीपी के माध्यम से सत्यापित करने के लिए अपना 10-अंकीय मोबाइल नंबर दर्ज करें",
      "phone_label" to "मोबाइल नंबर",
      "send_otp" to "सत्यापन ओटीपी भेजें",
      "enter_otp_label" to "6-अंकीय ओटीपी दर्ज करें",
      "verify_otp" to "ओटीपी सत्यापित करें और आगे बढ़ें",
      "otp_sent_alert" to "सिम्युलेटेड ओटीपी कोड 123456 है",
      "invalid_phone" to "कृपया एक वैध 10-अंकीय मोबाइल नंबर दर्ज करें।",
      "invalid_otp" to "गलत ओटीपी! कृपया 123456 दर्ज करें।",
      "otp_sent_toast" to "ओटीपी भेज दिया गया है! सिम्युलेटेड कोड स्क्रीन पर देखें।",

      // Student Tabs
      "tab_explore" to "शिक्षक खोजें",
      "tab_map" to "स्टडी मैप हब",
      "tab_bookings" to "मेरी बुकिंग्स",
      "tab_profile" to "मेरी प्रोफाइल",

      // Map Hub
      "map_hub_title" to "पास के अध्ययन केंद्र",
      "map_hub_subtitle" to "गूगल मैप्स और एआई ग्राउंडेड रडार",
      "search_placeholder" to "अपने पास की लाइब्रेरी, कोचिंग सेंटर खोजें...",
      "search_maps_btn" to "नक्शा खोजें",
      "map_mode_google" to "गूगल मैप मोड",
      "map_mode_radar" to "रडार स्कैन मोड",
      "gemini_fetching" to "जेमिनी रीयल-टाइम गूगल मैप्स डेटा ला रहा है...",
      "get_direction" to "दिशा-निर्देश",
      "stop_route" to "मार्ग रोकें",
      "call_center" to "कॉल सेंटर",
      "full_profile" to "पूरी प्रोफाइल",
      "maps_grounding_active" to "पास के अध्ययन केंद्र • गूगल मैप्स सक्रिय",
      "tap_pin_info" to "विवरण, दूरी, पता और कॉल सेंटर सीधे देखने के लिए गूगल मैप्स या रडार मोड पर किसी भी पिन पर टैप करें।",
      "connect_maps_alert" to "गूगल मैप्स असली स्थानों के साथ सफलतापूर्वक जुड़ गया है!",
      "offline_study_centers" to "ऑफलाइन अध्ययन केंद्र दिखाए जा रहे हैं।",
      "maps_success_toast" to "गूगल मैप्स से असली स्टडी हब लोड हो गए हैं!",

      // Profile / Bookings / General
      "logout" to "लॉगआउट",
      "logout_message" to "क्या आप वाकई लॉगआउट करना चाहते हैं?",
      "trial_success" to "ट्रायल क्लास सफलतापूर्वक बुक हो गई!",
      "book_trial_btn" to "फ्री ट्रायल बुक करें",
      "experience_years" to "वर्षों का अनुभव",
      "verified_badge" to "सत्यापित",
      "qualification" to "योग्यता",
      "subjects" to "विषय",
      "bio" to "बायो / परिचय",
      "no_bookings" to "अभी तक कोई बुकिंग नहीं मिली है। अभी ट्रायल बुक करें!",
      "pending" to "पुष्टि की प्रतीक्षा",
      "approved" to "स्वीकृत और कनेक्टेड",
      "all_cities_label" to "क्षेत्र चुनें"
    ),

    AppLanguage.BENGALI to mapOf(
      "app_name" to "ভারত টিউটর ফাইন্ডার",
      "powered_by" to "গ্রাউন্ডেড মানচিত্র এবং এআই সক্রিয়",
      "choose_language" to "ভাষা নির্বাচন করুন / Select Language",
      "select_lang_btn" to "ভাষা / Language",

      // Splash
      "splash_tagline" to "আপনার কাছাকাছি সেরা শিক্ষক এবং অধ্যয়ন কেন্দ্রগুলি খুঁজুন",
      "select_role" to "এগিয়ে যাওয়ার জন্য আপনার ভূমিকা চয়ন করুন",
      "i_am_student" to "আমি একজন ছাত্র / অভিভাবক",
      "i_am_teacher" to "আমি একজন শিক্ষক",
      "student_subtitle" to "টিউটর, লাইব্রেরি এবং স্টাडी রুম খুঁজুন",
      "teacher_subtitle" to "নিজেকে নিবন্ধিত করুন এবং ছাত্রদের অনুরোধ পান",

      // OTP
      "otp_title" to "দ্রুত মোবাইল যাচাইকরণ",
      "otp_subtitle" to "সিমুলেটেড সুরক্ষিত ওটিপির মাধ্যমে যাচাই করতে আপনার ১০-সংখ্যার মোবাইল নম্বর লিখুন",
      "phone_label" to "মোবাইল নম্বর",
      "send_otp" to "যাচাইকরণ ওটিপি পাঠান",
      "enter_otp_label" to "৬-সংখ্যার ওটিপি লিখুন",
      "verify_otp" to "ওটিপি যাচাই করুন এবং এগিয়ে যান",
      "otp_sent_alert" to "সিমুলেটেড ওটিপি কোড হল ১২৩৪৫৬",
      "invalid_phone" to "অনুগ্রহ করে একটি সঠিক ১০-সংখ্যার মোবাইল নম্বর লিখুন।",
      "invalid_otp" to "ভুল ওটিপি! অনুগ্রহ করে ১২৩৪৫৬ লিখুন।",
      "otp_sent_toast" to "ওটিপি পাঠানো হয়েছে! স্ক্রিনে সিমুলেটেড কোডটি দেখুন।",

      // Student Tabs
      "tab_explore" to "টিউটর খুঁজুন",
      "tab_map" to "স্টাডি ম্যাপ হাব",
      "tab_bookings" to "আমার বুকিং",
      "tab_profile" to "আমার প্রোফাইল",

      // Map Hub
      "map_hub_title" to "কাছাকাছি অধ্যয়ন কেন্দ্র",
      "map_hub_subtitle" to "গুগল ম্যাপ এবং এআই গ্রাউন্ডেড রাডার",
      "search_placeholder" to "আপনার কাছাকাছি লাইব্রেরি, কোচিং সেন্টার খুঁজুন...",
      "search_maps_btn" to "ম্যাপে খুঁজুন",
      "map_mode_google" to "গুগল ম্যাপ মোড",
      "map_mode_radar" to "রাডার স্ক্যান মোড",
      "gemini_fetching" to "জেমিনি রিয়েল-টাইম গুগল ম্যাপ ডেটা আনছে...",
      "get_direction" to "দিক নির্দেশ করুন",
      "stop_route" to "রুট বন্ধ করুন",
      "call_center" to "কল সেন্টার",
      "full_profile" to "সম্পূর্ণ প্রোফাইল",
      "maps_grounding_active" to "কাছাকাছি অধ্যয়ন • গুগল ম্যাপ সক্রিয়",
      "tap_pin_info" to "সরাসরি বিবরণ, দূরত্ব, ঠিকানা এবং কল সেন্টার দেখতে গুগল ম্যাপ বা রাডার মোডে যেকোনো পিনে আলতো চাপুন।",
      "connect_maps_alert" to "গুগল ম্যাপ সফলভাবে আসল অবস্থানের সাথে যুক্ত হয়েছে!",
      "offline_study_centers" to "অফলাইন অধ্যয়ন কেন্দ্র দেখানো হচ্ছে।",
      "maps_success_toast" to "গুগল ম্যাপ থেকে আসল স্টাডি হাব লোড হয়েছে!",

      // Profile / Bookings / General
      "logout" to "লগ আউট",
      "logout_message" to "আপনি কি নিশ্চিত যে আপনি লগ আউট করতে চান?",
      "trial_success" to "ট্রায়াল ক্লাস সফলভাবে বুক করা হয়েছে!",
      "book_trial_btn" to "ফ্রি ট্রায়াল বুক করুন",
      "experience_years" to "বছরের অভিজ্ঞতা",
      "verified_badge" to "যাচাইকৃত",
      "qualification" to "যোগ্যতা",
      "subjects" to "বিষয়",
      "bio" to "বায়ো / পরিচয়",
      "no_bookings" to "এখনও কোন বুকিং পাওয়া যায়নি। এখনই একটি ট্রায়াল বুক করুন!",
      "pending" to "অনুমোদনের অপেক্ষায়",
      "approved" to "অনুমোদিত ও সংযুক্ত",
      "all_cities_label" to "অঞ্চল ফিল্টার করুন"
    )
  )

  fun translate(key: String, language: AppLanguage): String {
    return translations[language]?.get(key) ?: translations[AppLanguage.ENGLISH]?.get(key) ?: key
  }
}

@Composable
fun stringResourceLocalized(key: String, viewModel: TutorViewModel): String {
  val lang = viewModel.currentLanguage.value
  return TranslationProvider.translate(key, lang)
}
