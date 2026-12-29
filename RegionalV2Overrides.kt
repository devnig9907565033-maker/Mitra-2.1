package com.example.data.model

internal fun regionalV2Copy(language: AppLanguage): MitraV2Copy {
    val base = englishV2Copy()
    return when (language) {
        AppLanguage.GUJARATI -> base.copy(
            navHome = "હોમ",
            navSearch = "શોધો",
            navFavorites = "પસંદીદા",
            navMembership = "સદસ્યતા",
            navProfile = "પ્રોફાઇલ",
            ownerRoleTitle = "રૂમ માલિક (Room Owner)",
            ownerRoleSubtitle = "તમારો રૂમ લિસ્ટ કરો • 1લો રૂમ ફ્રી",
            tenantRoleTitle = "ભાડુઆત (Kirayedar)",
            tenantRoleSubtitle = "નજીકના રૂમ શોધો અને માલિક સાથે વાત કરો",
            sadasyataBannerTitle = "મિત્ર સદસ્યતા • ₹10 પાસ",
            sadasyataBannerSubtitle = "ખાલી રૂમની વિગત, ફોન નંબર અને ચેટ અનલોક કરો",
            sadasyataBannerCta = "પ્લાન જુઓ",
            quickSupportTitle = "24x7 ગ્રાહക સહાય",
            quickSupportSubtitle = "કોઈપણ ભાષામાં મદਦ અથવા ફરિયાद",
            favoritesEmptyTitle = "કોઈ પસંદીદા રૂમ નથી",
            searchRoomsButton = "રૂમ શોધો",
            addPhotosButton = "ફોટા ઉમેરો",
            facilitiesTitle = "રૂમની સુવિધાઓ",
            membershipTitle = "સદસ્યતા પ્લાન",
            profileTitle = "મારી પ્રોફાઇલ",
            helpCenterMenuTitle = "સહાય અને સપોર્ટ",
            reportFraudMenuTitle = "ફરિયાદ / સૂચન મોકલો",
            supportTitle = "મદદ અને સપોર્ટ",
            submitReportButton = "ફરિયાદ / સૂચન સબમિટ કરો"
        )
        AppLanguage.TAMIL -> base.copy(
            navHome = "முகப்பு",
            navSearch = "தேடு",
            navFavorites = "பிடித்தவை",
            navMembership = "திட்டம்",
            navProfile = "சுயவிவரம்",
            ownerRoleTitle = "அறை உரிமையாளர் (Owner)",
            ownerRoleSubtitle = "அறையைப் பதிவிடு • 1வது அறை இலவசம்",
            tenantRoleTitle = "வாடகைதாரர் (Kirayedar)",
            tenantRoleSubtitle = "அருகிலுள்ள அறைகளைத் தேடிப் பேசுங்கள்",
            sadasyataBannerTitle = "மித்ரா உறுப்பினர் • ₹10 பாஸ்",
            sadasyataBannerSubtitle = "காலி அறை விவரம், எண் & அரட்டை திறக்கவும்",
            sadasyataBannerCta = "திட்டங்கள்",
            quickSupportTitle = "24x7 வாடிக்கையாளர் உதவி",
            quickSupportSubtitle = "எந்த மொழியிலும் உதவி அல்லது புகார்",
            favoritesEmptyTitle = "சேமித்த அறைகள் இல்லை",
            searchRoomsButton = "அறைகளைத் தேடு",
            addPhotosButton = "புகைப்படம் சேர்",
            facilitiesTitle = "அறை வசதிகள்",
            membershipTitle = "உறுப்பினர் திட்டங்கள்",
            profileTitle = "என் சுயவிவரம்",
            helpCenterMenuTitle = "உதவி மையം",
            reportFraudMenuTitle = "புகார் / ஆலோசனை அனுப்பு",
            supportTitle = "உதவி & ஆதரவு",
            submitReportButton = "புகார் / ஆலோசனை அனுப்பு"
        )
        AppLanguage.MARATHI -> base.copy(
            navHome = "होम",
            navSearch = "शोधा",
            navFavorites = "आवडते",
            navMembership = "सदस्यत्व",
            navProfile = "प्रोफाइल",
            ownerRoleTitle = "रूम मालक (Room Owner)",
            ownerRoleSubtitle = "तुमची रूम लिस्ट करा • पहिली रूम फ्री",
            tenantRoleTitle = "भाडेकरू (Kirayedar)",
            tenantRoleSubtitle = "जवळपासच्या रूम्स शोधा आणि संपर्क साधा",
            sadasyataBannerTitle = "मित्र सदस्यत्व • ₹10 पास",
            sadasyataBannerSubtitle = "रिकाम्या रूमची माहिती, नंबर व चॅट अनलॉक करा",
            sadasyataBannerCta = "प्लॅन पहा",
            quickSupportTitle = "24x7 ग्राहक सहाय्य",
            quickSupportSubtitle = "तक्रार किंवा सूचना थेट पाठवा",
            favoritesEmptyTitle = "आवडती रूम निवडलेली नाही",
            searchRoomsButton = "रूम्स शोधा",
            addPhotosButton = "फोटो जोडा",
            facilitiesTitle = "सुविधा",
            membershipTitle = "सदस्यत्व प्लॅन",
            profileTitle = "माझी प्रोफाइल",
            helpCenterMenuTitle = "मदत व सपोर्ट",
            reportFraudMenuTitle = "तक्रार / सूचना पाठवा",
            supportTitle = "मदत केंद्र",
            submitReportButton = "तक्रार / सूचना सबमिट करा"
        )
        AppLanguage.BENGALI -> base.copy(
            navHome = "হোম",
            navSearch = "খুঁজুন",
            navFavorites = "পছন্দ",
            navMembership = "প্ল্যান",
            navProfile = "প্রোফাইল",
            ownerRoleTitle = "রুম মালিক (Room Owner)",
            ownerRoleSubtitle = "রুম পোস্ট করুন • ১ম রুম ফ্রি",
            tenantRoleTitle = "ভাড়াটিয়া (Kirayedar)",
            tenantRoleSubtitle = "কাছাকাছি রুম খুঁজুন ও মালিকের সাথে কথা বলুন",
            sadasyataBannerTitle = "মিত্র সদস্যতা • ₹10 পাস",
            sadasyataBannerSubtitle = "খালি রুমের তথ্য, নম্বর ও চ্যাট আনলক করুন",
            sadasyataBannerCta = "প্ল্যান দেখুন",
            quickSupportTitle = "24x7 গ্রাহক সহায়তা",
            quickSupportSubtitle = "অভিযোগ বা পরামর্শ পাঠান",
            favoritesEmptyTitle = "কোনো পছন্দ করা রুম নেই",
            searchRoomsButton = "রুম খুঁজুন",
            addPhotosButton = "ছবি যোগ করুন",
            facilitiesTitle = "রুমের সুবিধা",
            membershipTitle = "সদস্যতা প্ল্যান",
            profileTitle = "আমার প্রোফাইল",
            helpCenterMenuTitle = "সাহায্য ও সাপোর্ট",
            reportFraudMenuTitle = "অভিযোগ / পরামর্শ পাঠান",
            supportTitle = "সাহায্য কেন্দ্র",
            submitReportButton = "অভিযোগ / পরামর্শ জমা দিন"
        )
        AppLanguage.TELUGU -> base.copy(
            navHome = "హోమ్",
            navSearch = "వెతకండి",
            navFavorites = "ఇష్టమైనవి",
            navMembership = "ప్లాన్",
            navProfile = "ప్రొఫైల్",
            ownerRoleTitle = "రూమ్ యజమాని (Owner)",
            ownerRoleSubtitle = "గది పోస్ట్ చేయండి • 1వ గది ఫ్రీ",
            tenantRoleTitle = "అద్దెదారు (Kirayedar)",
            tenantRoleSubtitle = "సమీప గదులు వెతికి యజమానితో మాట్లాడండి",
            sadasyataBannerTitle = "మిత్ర సభ్యత్వం • ₹10 పాస్",
            sadasyataBannerSubtitle = "ఖాళీ గది వివరాలు, ఫోన్ & చాట్ అన్‌లాక్ చేయండి",
            sadasyataBannerCta = "ప్లాన్లు",
            quickSupportTitle = "24x7 కస్టమర్ సపోర్ట్",
            quickSupportSubtitle = "ఫిర్యాదు లేదా సూచన పంపండి",
            favoritesEmptyTitle = "సేవ్ చేసిన గదులు లేవు",
            searchRoomsButton = "గదులు వెతకండి",
            addPhotosButton = "ఫోటోలు చేర్చండి",
            facilitiesTitle = "గది సౌకర్యాలు",
            membershipTitle = "సభ్యత్వ ప్లాన్లు",
            profileTitle = "నా ప్రొఫైల్",
            helpCenterMenuTitle = "సహాయం & సపోర్ట్",
            reportFraudMenuTitle = "ఫిర్యాదు / సూచన పంపండి",
            supportTitle = "సహాయ కేంద్రం",
            submitReportButton = "ఫిర్యాదు / సూచన పంపండి"
        )
        AppLanguage.KANNADA -> base.copy(
            navHome = "ಹೋಮ್",
            navSearch = "ಹುಡುಕಿ",
            navFavorites = "ಆಯ್ಕೆ",
            navMembership = "ಪ್ಲಾನ್",
            navProfile = "ಪ್ರೊಫೈಲ್",
            ownerRoleTitle = "ರೂಮ್ ಮಾಲೀಕ (Owner)",
            ownerRoleSubtitle = "ಕೊಠಡಿ ಪೋಸ್ಟ್ ಮಾಡಿ • 1ನೇ ಕೊಠಡಿ ಫ್ರೀ",
            tenantRoleTitle = "ಬಾಡಿಗೆದಾರ (Kirayedar)",
            tenantRoleSubtitle = "ಹತ್ತಿರದ ಕೊಠಡಿ ಹುಡುಕಿ ಮಾಲೀಕರೊಂದಿಗೆ ಮಾತನಾಡಿ",
            sadasyataBannerTitle = "ಮಿತ್ರ ಸದಸ್ಯತ್ವ • ₹10 ಪಾಸ್",
            sadasyataBannerSubtitle = "ಖಾಲಿ ಕೊಠಡಿ ವಿವರ, ಫೋನ್ & ಚಾಟ್ ಅನ್‌ಲಾಕ್ ಮಾಡಿ",
            sadasyataBannerCta = "ಪ್ಲಾನ್ ನೋಡಿ",
            quickSupportTitle = "24x7 ಗ್ರಾಹಕ ಬೆಂಬಲ",
            quickSupportSubtitle = "ದೂರು ಅಥವಾ ಸಲಹೆ ಕಳುಹಿಸಿ",
            favoritesEmptyTitle = "ಉಳಿಸಿದ ಕೊಠಡಿಗಳಿಲ್ಲ",
            searchRoomsButton = "ಕೊಠಡಿ ಹುಡುಕಿ",
            addPhotosButton = "ಫೋಟೋ ಸೇರಿಸಿ",
            facilitiesTitle = "ಸೌಲಭ್ಯಗಳು",
            membershipTitle = "ಸದಸ್ಯತ್ವ ಪ್ಲಾನ್",
            profileTitle = "ನನ್ನ ಪ್ರೊಫೈಲ್",
            helpCenterMenuTitle = "ಸಹಾಯ ಮತ್ತು ಬೆಂಬಲ",
            reportFraudMenuTitle = "ದೂರು / ಸಲಹೆ ಕಳುಹಿಸಿ",
            supportTitle = "ಸಹಾಯ ಕೇಂದ್ರ",
            submitReportButton = "ದೂರು / ಸಲಹೆ ಸಲ್ಲಿಸಿ"
        )
        AppLanguage.PUNJABI -> base.copy(
            navHome = "ਹੋਮ",
            navSearch = "ਖੋਜੋ",
            navFavorites = "ਪਸੰਦ",
            navMembership = "ਪਲਾਨ",
            navProfile = "ਪ੍ਰੋਫਾਈਲ",
            ownerRoleTitle = "ਕਮਰਾ ਮਾਲਕ (Owner)",
            ownerRoleSubtitle = "ਕਮਰਾ ਪੋਸਟ ਕਰੋ • ਪਹਿਲਾ ਕਮਰਾ ਫ੍ਰੀ",
            tenantRoleTitle = "ਕਿਰਾਏਦਾਰ (Kirayedar)",
            tenantRoleSubtitle = "ਨੇੜਲੇ ਕਮਰੇ ਲੱਭੋ ਤੇ ਮਾਲਕ ਨਾਲ ਗੱਲ ਕਰੋ",
            sadasyataBannerTitle = "ਮਿੱਤਰ ਮੈਂਬਰਸ਼ਿਪ • ₹10 ਪਾਸ",
            sadasyataBannerSubtitle = "ਖਾਲੀ ਕਮਰੇ ਦੀ ਜਾਣਕਾਰੀ, ਨੰਬਰ ਤੇ ਚੈਟ ਅਨਲਾਕ ਕਰੋ",
            sadasyataBannerCta = "ਪਲਾਨ ਵੇਖੋ",
            quickSupportTitle = "24x7 ਗਾਹਕ ਸਹਾਇਤਾ",
            quickSupportSubtitle = "ਸ਼ਿਕਾਇਤ ਜਾਂ ਸੁਝਾਅ ਭੇਜੋ",
            favoritesEmptyTitle = "ਕੋਈ ਪਸੰਦੀਦਾ ਕਮਰਾ ਨਹੀਂ",
            searchRoomsButton = "ਕਮਰੇ ਖੋਜੋ",
            addPhotosButton = "ਫੋਟੋਆਂ ਜੋੜੋ",
            facilitiesTitle = "ਸਹੂਲਤਾਂ",
            membershipTitle = "ਮੈਂਬਰਸ਼ਿਪ ਪਲਾਨ",
            profileTitle = "ਮੇਰਾ ਪ੍ਰੋਫਾਈਲ",
            helpCenterMenuTitle = "ਮਦਦ ਅਤੇ ਸਪੋਰਟ",
            reportFraudMenuTitle = "ਸ਼ਿਕਾਇਤ / ਸੁਝਾਅ ਭੇਜੋ",
            supportTitle = "ਸਹਾਇਤਾ ਕੇਂਦਰ",
            submitReportButton = "ਸ਼ਿਕਾਇਤ / ਸੁਝਾਅ ਜਮ੍ਹਾਂ ਕਰੋ"
        )
        AppLanguage.MALAYALAM -> base.copy(
            navHome = "ഹോം",
            navSearch = "തിരയുക",
            navFavorites = "പ്രിയപ്പെട്ടവ",
            navMembership = "പ്ലാൻ",
            navProfile = "പ്രൊഫൈൽ",
            ownerRoleTitle = "മുറി ഉടമ (Owner)",
            ownerRoleSubtitle = "മുറി പോസ്റ്റ് ചെയ്യൂ • 1-ാം മുറി ഫ്രീ",
            tenantRoleTitle = "വാടകക്കാരൻ (Kirayedar)",
            tenantRoleSubtitle = "സമീപ മുറികൾ കണ്ടെത്തി ഉടമയോട് സംസാരിക്കൂ",
            sadasyataBannerTitle = "മിത്ര അംഗത്വം • ₹10 പാസ്",
            sadasyataBannerSubtitle = "ഒഴിഞ്ഞ മുറി വിവരവും നമ്പറും ചാറ്റും തുറക്കൂ",
            sadasyataBannerCta = "പ്ലാനുകൾ",
            quickSupportTitle = "24x7 ഉപഭോക്തൃ സഹായം",
            quickSupportSubtitle = "പരാതിയോ നിർദ്ദേശമോ അയയ്ക്കൂ",
            favoritesEmptyTitle = "സേവ് ചെയ്ത മുറികളില്ല",
            searchRoomsButton = "മുറികൾ തിരയുക",
            addPhotosButton = "ഫോട്ടോ ചേർക്കുക",
            facilitiesTitle = "സൗകര്യങ്ങൾ",
            membershipTitle = "അംഗത്വ പ്ലാനുകൾ",
            profileTitle = "എന്റെ പ്രൊഫൈൽ",
            helpCenterMenuTitle = "സഹായവും സപ്പോർട്ടും",
            reportFraudMenuTitle = "പരാതി / നിർദ്ദേശം അയയ്ക്കുക",
            supportTitle = "സഹായ കേന്ദ്രം",
            submitReportButton = "പരാതി / നിർദ്ദേശം സമർപ്പിക്കുക"
        )
        else -> base
    }
}

internal fun paymentCopyForNewLanguages(language: AppLanguage, base: PaymentCopy): PaymentCopy = when (language) {
    AppLanguage.TELUGU -> base.copy(
        unlockCta = "నంబర్ & చాట్ కోసం ₹10 చెల్లించండి",
        bookRoomButton = "అపాయింట్‌మెంట్ బుక్ చేయండి",
        bookedBadge = "అపాయింట్‌మెంట్ బుక్ అయింది ✓",
        paymentSheetTitle = "₹10 QR చెల్లింపు",
        ownerPassRequiredNote = "1వ గది పోస్ట్ ఉచితం! 2 నుండి 5 గదులకు ₹10 ప్రతి పోస్ట్‌కు.",
        verifyUnlockButton = "ధృవీకరించి అన్‌లాక్ చేయండి",
        verifyPublishButton = "₹10 ధృవీకరించి గది పోస్ట్ చేయండి",
        paymentSuccessSnackbar = "₹10 ధృవీకరించబడింది! ఖాళీ గదుల వివరాలు తెరవబడ్డాయి."
    )
    AppLanguage.KANNADA -> base.copy(
        unlockCta = "ನಂಬರ್ & ಚಾಟ್‌ಗಾಗಿ ₹10 ಪಾವತಿಸಿ",
        bookRoomButton = "ಅಪಾಯಿಂಟ್‌ಮೆಂಟ್ ಬುಕ್ ಮಾಡಿ",
        bookedBadge = "ಅಪಾಯಿಂಟ್‌ಮೆಂಟ್ ಬುಕ್ ಆಗಿದೆ ✓",
        paymentSheetTitle = "₹10 QR ಪಾವತಿ",
        ownerPassRequiredNote = "1ನೇ ಕೊಠಡಿ ಪೋಸ್ಟ್ ಉಚಿತ! 2–5 ಕೊಠಡಿಗಳಿಗೆ ₹10 ಪ್ರತಿ ಪೋಸ್ಟ್‌ಗೆ.",
        verifyUnlockButton = "ಪರಿಶೀಲಿಸಿ ಅನ್‌ಲಾಕ್ ಮಾಡಿ",
        verifyPublishButton = "₹10 ಪರಿಶೀಲಿಸಿ ಕೊಠಡಿ ಪೋಸ್ಟ್ ಮಾಡಿ",
        paymentSuccessSnackbar = "₹10 ಪರಿಶೀಲಿಸಲಾಗಿದೆ! ಖಾಲಿ ಕೊಠಡಿ ವಿವರಗಳು ತೆರೆದಿವೆ."
    )
    AppLanguage.PUNJABI -> base.copy(
        unlockCta = "ਨੰਬਰ ਤੇ ਚੈਟ ਲਈ ₹10 ਭੁਗਤਾਨ ਕਰੋ",
        bookRoomButton = "ਅਪਾਇੰਟਮੈਂਟ ਬੁੱਕ ਕਰੋ",
        bookedBadge = "ਅਪਾਇੰਟਮੈਂਟ ਬੁੱਕ ਹੋਈ ✓",
        paymentSheetTitle = "₹10 QR ਭੁਗਤਾਨ",
        ownerPassRequiredNote = "ਪਹਿਲਾ ਕਮਰਾ ਫ੍ਰੀ! 2 ਤੋਂ 5 ਕਮਰੇ ₹10 ਪ੍ਰਤੀ ਪੋਸਟ।",
        verifyUnlockButton = "ਤਸਦੀਕ ਕਰਕੇ ਅਨਲਾਕ ਕਰੋ",
        verifyPublishButton = "₹10 ਤਸਦੀਕ ਕਰਕੇ ਕਮਰਾ ਪੋਸਟ ਕਰੋ",
        paymentSuccessSnackbar = "₹10 ਤਸਦੀਕ ਹੋ ਗਿਆ! ਖਾਲੀ ਕਮਰੇ ਅਨਲਾਕ ਹੋ ਗਏ।"
    )
    AppLanguage.MALAYALAM -> base.copy(
        unlockCta = "നമ്പറിനും ചാറ്റിനും ₹10 അടയ്ക്കുക",
        bookRoomButton = "അപ്പോയിന്റ്മെന്റ് ബുക്ക് ചെയ്യുക",
        bookedBadge = "അപ്പോയിന്റ്മെന്റ് ബുക്ക് ചെയ്തു ✓",
        paymentSheetTitle = "₹10 QR പേയ്‌മെന്റ്",
        ownerPassRequiredNote = "1-ാം മുറി സൗജന്യം! 2–5 മുറികൾക്ക് ₹10 വീതം.",
        verifyUnlockButton = "സ്ഥിരീകരിച്ച് അൺലോക്ക് ചെയ്യുക",
        verifyPublishButton = "₹10 സ്ഥിരീകരിച്ച് മുറി പോസ്റ്റ് ചെയ്യുക",
        paymentSuccessSnackbar = "₹10 സ്ഥിരീകരിച്ചു! ഒഴിഞ്ഞ മുറികളുടെ വിവരങ്ങൾ തുറന്നു."
    )
    else -> base
}

internal fun multilingualInputHint(language: AppLanguage): String = when (language) {
    AppLanguage.HINDI -> "आप अपनी भाषा (हिन्दी, गुजराती, तमिल, मराठी, तेलुगु आदि) में पूरी जानकारी लिख सकते हैं।"
    AppLanguage.GUJARATI -> "તમે તમારી ભાષા (ગુજરાતી, હિન્દી, અંગ્રેજી વગેરે) માં વિગતો લખી શકો છો."
    AppLanguage.TAMIL -> "உங்கள் தாய்மொழியில் (தமிழ், இந்தி, ஆங்கிலம்...) விவரங்களை உள்ளிடலாம்."
    AppLanguage.MARATHI -> "तुम्ही तुमच्या भाषेत (मराठी, हिंदी, इंग्रजी इ.) माहिती लिहू शकता."
    AppLanguage.BENGALI -> "আপনি আপনার ভাষায় (বাংলা, হিন্দি, ইংরেজি ইত্যাদি) তথ্য লিখতে পারেন।"
    AppLanguage.TELUGU -> "మీరు మీ భాషలో (తెలుగు, హిందీ, ఇంగ్లీష్...) వివరాలు నమోదు చేయవచ్చు."
    AppLanguage.KANNADA -> "ನೀವು ನಿಮ್ಮ ಭಾಷೆಯಲ್ಲಿ (ಕನ್ನಡ, ಹಿಂದಿ, ಇಂಗ್ಲಿಷ್...) ವಿವರಗಳನ್ನು ಬರೆಯಬಹುದು."
    AppLanguage.PUNJABI -> "ਤੁਸੀਂ ਆਪਣੀ ਭਾਸ਼ਾ (ਪੰਜਾਬੀ, ਹਿੰਦੀ, ਅੰਗਰੇਜ਼ੀ ਆਦਿ) ਵਿੱਚ ਵੇਰਵੇ ਲਿਖ ਸਕਦੇ ਹੋ।"
    AppLanguage.MALAYALAM -> "നിങ്ങളുടെ ഭാഷയിൽ (മലയാളം, ഹിന്ദി, ഇംഗ്ലീഷ്...) വിവരങ്ങൾ രേഖപ്പെടുത്താം."
    AppLanguage.ENGLISH -> "You can enter details in your own language (Hindi, Gujarati, Tamil, Marathi, Telugu, Kannada, Bengali, Punjabi, Malayalam or English)."
}
