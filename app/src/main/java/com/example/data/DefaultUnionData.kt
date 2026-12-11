package com.example.data

import com.example.data.model.EmergencyCategory
import com.example.data.model.EmergencyService
import com.example.data.model.Notice
import com.example.data.model.NoticeCategory
import com.example.data.model.ServiceGuideItem
import com.example.data.model.UnionInfo
import com.example.data.model.WardInfo

object DefaultUnionData {

    val defaultUnionInfo = UnionInfo(
        id = "main",
        unionName = "৫নং উপাধি উত্তর ইউনিয়ন পরিষদ",
        upazilaName = "মতলব দক্ষিণ উপজেলা",
        districtName = "চাঁদপুর জেলা",
        divisionName = "চট্টগ্রাম বিভাগ",
        chairmanName = "মোঃ শহীদুল্লাহ প্রধান",
        chairmanPhone = "01711000501",
        secretaryName = "মোঃ কামরুল ইসলাম",
        secretaryPhone = "01711000502",
        unoName = "উপজেলা নির্বাহী অফিসার, মতলব দক্ষিণ",
        unoPhone = "01730067040",
        areaSqKm = "১৫.৪২ বর্গ কি.মি.",
        population = "২৬,৪৫০ জন",
        totalVillages = 14L,
        officeAddress = "উপাধি উত্তর ইউনিয়ন পরিষদ কমপ্লেক্স, উপাধি, মতলব দক্ষিণ, চাঁদপুর",
        officeHours = "রবিবার – বৃহস্পতিবার (সকাল ৯:০০ – বিকাল ৪:০০)",
        description = "চাঁদপুর জেলার মতলব দক্ষিণ উপজেলার অন্তর্গত ৫নং উপাধি উত্তর ইউনিয়ন একটি ঐতিহ্যবাহী ও উন্নয়নমুখী জনপদ। কৃষি, মৎস্য, শিক্ষা ও ডিজিটাল নাগরিক সেবা প্রদানের মাধ্যমে স্মার্ট ইউনিয়ন গঠনে ইউনিয়ন পরিষদ নিরলসভাবে কাজ করে যাচ্ছে।",
        published = true
    )

    val defaultWards: List<WardInfo> = listOf(
        WardInfo(
            id = "ward_1",
            wardNumber = 1L,
            title = "১নং ওয়ার্ড — উত্তর উপাধি",
            villages = "উপাধি উত্তর পাড়া, পূর্ব নওগাঁও",
            memberName = "মোঃ আবুল কালাম আজাদ",
            memberPhone = "01712000101",
            femaleMemberName = "মোসাঃ হালিমা বেগম (ওয়ার্ড ১, ২, ৩)",
            femaleMemberPhone = "01812000101",
            gramPoliceName = "মোঃ রফিকুল ইসলাম",
            gramPolicePhone = "01912000101",
            landmarks = "উপাধি উত্তর সরকারি প্রাথমিক বিদ্যালয়, কেন্দ্রীয় জামে মসজিদ"
        ),
        WardInfo(
            id = "ward_2",
            wardNumber = 2L,
            title = "২নং ওয়ার্ড — মধ্য উপাধি",
            villages = "মধ্য উপাধি, কাজীপাড়া, মুন্সী বাড়ি",
            memberName = "মোঃ জাকির হোসেন পাটোয়ারী",
            memberPhone = "01712000102",
            femaleMemberName = "মোসাঃ হালিমা বেগম (ওয়ার্ড ১, ২, ৩)",
            femaleMemberPhone = "01812000101",
            gramPoliceName = "মোঃ সোহেল রানা",
            gramPolicePhone = "01912000102",
            landmarks = "উপাধি বাজার, ইউনিয়ন স্বাস্থ্য উপকেন্দ্র"
        ),
        WardInfo(
            id = "ward_3",
            wardNumber = 3L,
            title = "৩নং ওয়ার্ড — নওগাঁও",
            villages = "দক্ষিণ নওগাঁও, মিয়াজী বাড়ি",
            memberName = "মোঃ দেলোয়ার হোসেন",
            memberPhone = "01712000103",
            femaleMemberName = "মোসাঃ হালিমা বেগম (ওয়ার্ড ১, ২, ৩)",
            femaleMemberPhone = "01812000101",
            gramPoliceName = "মোঃ বাবুল মিয়া",
            gramPolicePhone = "01912000103",
            landmarks = "নওগাঁও উচ্চ বিদ্যালয়, নওগাঁও খালপাড়"
        ),
        WardInfo(
            id = "ward_4",
            wardNumber = 4L,
            title = "৪নং ওয়ার্ড — উপাধি পরিষদ পাড়া",
            villages = "পরিষদ পাড়া, তপাদার বাড়ি, চৌধুরী বাড়ি",
            memberName = "মোঃ মিজানুর রহমান",
            memberPhone = "01712000104",
            femaleMemberName = "মোসাঃ নাজমা আক্তার (ওয়ার্ড ৪, ৫, ৬)",
            femaleMemberPhone = "01812000104",
            gramPoliceName = "মোঃ আলমগীর হোসেন",
            gramPolicePhone = "01912000104",
            landmarks = "৫নং উপাধি উত্তর ইউনিয়ন পরিষদ ভবন, ডাকঘর"
        ),
        WardInfo(
            id = "ward_5",
            wardNumber = 5L,
            title = "৫নং ওয়ার্ড — বোয়ালজুড়ি",
            villages = "বোয়ালজুড়ি, প্রধানিয়া বাড়ি",
            memberName = "মোঃ মোস্তফা কামাল",
            memberPhone = "01712000105",
            femaleMemberName = "মোসাঃ নাজমা আক্তার (ওয়ার্ড ৪, ৫, ৬)",
            femaleMemberPhone = "01812000104",
            gramPoliceName = "মোঃ মনির হোসেন",
            gramPolicePhone = "01912000105",
            landmarks = "বোয়ালজুড়ি সরকারি প্রাথমিক বিদ্যালয়, ঈদগাহ ময়দান"
        ),
        WardInfo(
            id = "ward_6",
            wardNumber = 6L,
            title = "৬নং ওয়ার্ড — ঘিলাতলী",
            villages = "ঘিলাতলী, সরকার বাড়ি, বেপারী পাড়া",
            memberName = "মোঃ আনোয়ার হোসেন",
            memberPhone = "01712000106",
            femaleMemberName = "মোসাঃ নাজমা আক্তার (ওয়ার্ড ৪, ৫, ৬)",
            femaleMemberPhone = "01812000104",
            gramPoliceName = "মোঃ শাহীন মিয়া",
            gramPolicePhone = "01912000106",
            landmarks = "ঘিলাতলী মাদ্রাসা ও এতিমখানা, বাজার মোড়"
        ),
        WardInfo(
            id = "ward_7",
            wardNumber = 7L,
            title = "৭নং ওয়ার্ড — ডিঙ্গাভাঙ্গা উত্তর",
            villages = "ডিঙ্গাভাঙ্গা উত্তর, তালুকদার পাড়া",
            memberName = "মোঃ সাইফুল ইসলাম",
            memberPhone = "01712000107",
            femaleMemberName = "মোসাঃ রোকেয়া বেগম (ওয়ার্ড ৭, ৮, ৯)",
            femaleMemberPhone = "01812000107",
            gramPoliceName = "মোঃ জসিম উদ্দিন",
            gramPolicePhone = "01912000107",
            landmarks = "ডিঙ্গাভাঙ্গা প্রাথমিক বিদ্যালয়, নদীর ঘাট"
        ),
        WardInfo(
            id = "ward_8",
            wardNumber = 8L,
            title = "৮নং ওয়ার্ড — ডিঙ্গাভাঙ্গা দক্ষিণ",
            villages = "ডিঙ্গাভাঙ্গা দক্ষিণ, বকাউল বাড়ি",
            memberName = "মোঃ হাবিবুর রহমান",
            memberPhone = "01712000108",
            femaleMemberName = "মোসাঃ রোকেয়া বেগম (ওয়ার্ড ৭, ৮, ৯)",
            femaleMemberPhone = "01812000107",
            gramPoliceName = "মোঃ ফারুক আহমেদ",
            gramPolicePhone = "01912000108",
            landmarks = "দক্ষিণপাড়া বায়তুল নূর মসজিদ, কৃষি ব্লক কেন্দ্র"
        ),
        WardInfo(
            id = "ward_9",
            wardNumber = 9L,
            title = "৯নং ওয়ার্ড — দগরপুর ও পার্শ্ববর্তী",
            villages = "দগরপুর উত্তর, মল্লিক বাড়ি, খালপাড়",
            memberName = "মোঃ নূরুল আমিন",
            memberPhone = "01712000109",
            femaleMemberName = "মোসাঃ রোকেয়া বেগম (ওয়ার্ড ৭, ৮, ৯)",
            femaleMemberPhone = "01812000107",
            gramPoliceName = "মোঃ ইসমাইল হোসেন",
            gramPolicePhone = "01912000109",
            landmarks = "দগরপুর বাজার, কমিউনিটি ক্লিনিক"
        )
    )

    val defaultEmergencyServices: List<EmergencyService> = listOf(
        EmergencyService(
            id = "em_999",
            title = "জাতীয় জরুরি সেবা (৯৯৯)",
            category = EmergencyCategory.HELPLINE.name,
            phone = "999",
            location = "পুলিশ, ফায়ার সার্ভিস ও অ্যাম্বুলেন্স (টোল ফ্রি)",
            available24x7 = true
        ),
        EmergencyService(
            id = "em_333",
            title = "জাতীয় তথ্য ও সেবা (৩৩৩)",
            category = EmergencyCategory.HELPLINE.name,
            phone = "333",
            location = "সরকারি সেবা ও নাগরিক অভিযোগ হেল্পলাইন",
            available24x7 = true
        ),
        EmergencyService(
            id = "em_109",
            title = "নারী ও শিশু নির্যাতন প্রতিরোধ (১০৯)",
            category = EmergencyCategory.HELPLINE.name,
            phone = "109",
            location = "২৪ ঘণ্টা জরুরি সহায়তা (টোল ফ্রি)",
            available24x7 = true
        ),
        EmergencyService(
            id = "em_16263",
            title = "স্বাস্থ্য বাতায়ন (১৬২৬৩)",
            category = EmergencyCategory.MEDICAL.name,
            phone = "16263",
            location = "সরকারি টেলিমেডিসিন ও অ্যাম্বুলেন্স তথ্য",
            available24x7 = true
        ),
        EmergencyService(
            id = "em_police",
            title = "মতলব দক্ষিণ থানা (ডিউটি অফিসার)",
            category = EmergencyCategory.POLICE.name,
            phone = "01320116498",
            location = "মতলব দক্ষিণ উপজেলা সদর, চাঁদপুর",
            available24x7 = true
        ),
        EmergencyService(
            id = "em_fire",
            title = "মতলব ফায়ার সার্ভিস ও সিভিল ডিফেন্স",
            category = EmergencyCategory.FIRE.name,
            phone = "01730002460",
            location = "মতলব দক্ষিণ স্টেশন, চাঁদপুর",
            available24x7 = true
        ),
        EmergencyService(
            id = "em_health",
            title = "উপজেলা স্বাস্থ্য কমপ্লেক্স, মতলব দক্ষিণ",
            category = EmergencyCategory.MEDICAL.name,
            phone = "01730324778",
            location = "মতলব দক্ষিণ, চাঁদপুর",
            available24x7 = true
        ),
        EmergencyService(
            id = "em_electricity",
            title = "চাঁদপুর পল্লী বিদ্যুৎ সমিতি-২ (অভিযোগ)",
            category = EmergencyCategory.ELECTRICITY.name,
            phone = "01769400555",
            location = "মতলব জোনাল অফিস",
            available24x7 = true
        ),
        EmergencyService(
            id = "em_disaster",
            title = "দুর্যোগের আগাম বার্তা (১০৯০)",
            category = EmergencyCategory.DISASTER.name,
            phone = "1090",
            location = "আবহাওয়া ও দুর্যোগ সতর্কতা (টোল ফ্রি)",
            available24x7 = true
        )
    )

    val serviceGuides: List<ServiceGuideItem> = listOf(
        ServiceGuideItem(
            id = "birth_reg",
            title = "জন্ম নিবন্ধন সনদ",
            subtitle = "নতুন নিবন্ধন, সংশোধন ও প্রতিলিপি সংগ্রহ",
            fee = "সরকারি ফি: ৫০ – ১০০ টাকা (৪৫ দিনের মধ্যে ফ্রি)",
            duration = "৩ – ৭ কর্মদিবস",
            requiredDocs = listOf(
                "হাসপাতাল/ডাক্তারের জন্ম প্রত্যয়নপত্র বা টিকা কার্ড",
                "পিতা ও মাতার জাতীয় পরিচয়পত্র (NID) ও জন্ম নিবন্ধন কপি",
                "হোল্ডিং ট্যাক্স পরিশোধের রশিদ",
                "পাসপোর্ট সাইজের ছবি (প্রযোজ্য ক্ষেত্রে)"
            ),
            steps = listOf(
                "BDRIS পোর্টালে অনলাইন আবেদন সম্পন্ন করে প্রিন্ট কপি নিন।",
                "প্রয়োজনীয় কাগজপত্রসহ ইউনিয়ন ডিজিটাল সেন্টারে (UDC) জমা দিন।",
                "ওয়ার্ড মেম্বারের প্রত্যয়ন ও সচিবের যাচাই শেষে চেয়ারম্যান স্বাক্ষর করবেন।"
            )
        ),
        ServiceGuideItem(
            id = "citizenship",
            title = "নাগরিকত্ব ও চারিত্রিক সনদ",
            subtitle = "পাসপোর্ট, চাকরি, ব্যাংক ও শিক্ষা প্রতিষ্ঠানের জন্য",
            fee = "নির্ধারিত ফি: ২০ – ৫০ টাকা",
            duration = "১ – ২ কর্মদিবস",
            requiredDocs = listOf(
                "আবেদনকারীর জাতীয় পরিচয়পত্র বা জন্ম নিবন্ধন সনদ",
                "সংশ্লিষ্ট ওয়ার্ড সদস্যের (মেম্বার) সুপারিশ/স্বাক্ষর",
                "হালনাগাদ ইউনিয়ন কর পরিশোধের রশিদ"
            ),
            steps = listOf(
                "সংশ্লিষ্ট ওয়ার্ড মেম্বারের কাছ থেকে প্রাথমিক প্রত্যয়ন নিন।",
                "ইউনিয়ন পরিষদ কার্যালয়ে আবেদন ও কাগজপত্র জমা দিন।",
                "যাচাই শেষে চেয়ারম্যানের স্বাক্ষরিত সনদ গ্রহণ করুন।"
            )
        ),
        ServiceGuideItem(
            id = "warish",
            title = "ওয়ারিশ সনদ (উত্তরাধিকার)",
            subtitle = "মৃত ব্যক্তির সম্পত্তি ও ব্যাংক লেনদেনের জন্য",
            fee = "নির্ধারিত ফি: ১০০ – ২০০ টাকা",
            duration = "৩ – ৫ কর্মদিবস",
            requiredDocs = listOf(
                "মৃত ব্যক্তির মৃত্যু নিবন্ধন সনদ",
                "সকল ওয়ারিশগণের জাতীয় পরিচয়পত্র / জন্ম সনদ",
                "ওয়ার্ড মেম্বার কর্তৃক যাচাইকৃত ওয়ারিশ তালিকা"
            ),
            steps = listOf(
                "নির্ধারিত ফরমে সকল ওয়ারিশের নাম ও সম্পর্ক উল্লেখ করে আবেদন করুন।",
                "ওয়ার্ড সদস্য সরেজমিন তদন্ত করে প্রত্যয়ন দেবেন।",
                "সচিব ও চেয়ারম্যানের অনুমোদন সাপেক্ষে চূড়ান্ত সনদ প্রদান করা হয়।"
            )
        ),
        ServiceGuideItem(
            id = "trade_license",
            title = "ট্রেড লাইসেন্স (নতুন ও নবায়ন)",
            subtitle = "দোকান, ব্যবসা ও ক্ষুদ্র উদ্যোক্তাদের জন্য",
            fee = "ব্যবসার ধরন অনুযায়ী: ২০০ – ১,৫০০ টাকা",
            duration = "১ – ৩ কর্মদিবস",
            requiredDocs = listOf(
                "উদ্যোক্তার জাতীয় পরিচয়পত্র ও ২ কপি পাসপোর্ট ছবি",
                "দোকান ভাড়ার চুক্তিপত্র বা জমির দলিলের কপি",
                "হালনাগাদ হোল্ডিং ট্যাক্স রশিদ"
            ),
            steps = listOf(
                "ইউনিয়ন পরিষদে ব্যবসার ধরন উল্লেখ করে ট্রেড লাইসেন্স ফরম পূরণ করুন।",
                "নির্ধারিত সরকারি ফি জমা দিয়ে রশিদ সংগ্রহ করুন।",
                "যাচাই শেষে কিউআর কোড যুক্ত ট্রেড লাইসেন্স গ্রহণ করুন।"
            )
        ),
        ServiceGuideItem(
            id = "death_reg",
            title = "মৃত্যু নিবন্ধন সনদ",
            subtitle = "আইনি ও উত্তরাধিকার সংক্রান্ত কাজে অপরিহার্য",
            fee = "সরকারি ফি: ৪৫ দিনের মধ্যে ফ্রি (পরে ৫০ টাকা)",
            duration = "২ – ৫ কর্মদিবস",
            requiredDocs = listOf(
                "হাসপাতাল/ডাক্তারের মৃত্যু সনদ অথবা ওয়ার্ড মেম্বারের প্রত্যয়ন",
                "মৃত ব্যক্তির NID বা জন্ম সনদের কপি",
                "আবেদনকারীর NID কপি"
            ),
            steps = listOf(
                "অনলাইনে মৃত্যু নিবন্ধন আবেদন করে ইউনিয়ন পরিষদে জমা দিন।",
                "প্রয়োজনীয় তদন্ত ও যাচাই শেষে সনদ প্রিন্ট করে দেওয়া হবে।"
            )
        ),
        ServiceGuideItem(
            id = "social_allowance",
            title = "সামাজিক নিরাপত্তা ভাতা ও কার্ড",
            subtitle = "বয়স্ক, বিধবা, প্রতিবন্ধী ও ভিজিডি/ভিজিএফ সহায়তা",
            fee = "সম্পূর্ণ বিনামূল্যে (কোনো ফি প্রযোজ্য নয়)",
            duration = "সরকারি বরাদ্দ ও যাচাই সাপেক্ষ",
            requiredDocs = listOf(
                "জাতীয় পরিচয়পত্র (বয়স্ক ভাতার জন্য নির্ধারিত বয়সসীমা)",
                "প্রযোজ্য ক্ষেত্রে প্রতিবন্ধী সুবর্ণ নাগরিক কার্ড বা স্বামীর মৃত্যু সনদ",
                "নিজ নামের সচল মোবাইল ব্যাংকিং (নগদ/বিকাশ) নম্বর"
            ),
            steps = listOf(
                "সরকারি বিজ্ঞপ্তি অনুযায়ী সমাজসেবা ওয়ার্ড কমিটির কাছে আবেদন করুন।",
                "ওয়ার্ড পর্যায়ের যাচাই-বাছাইয়ে চূড়ান্ত তালিকায় অন্তর্ভুক্ত হলে ভাতা চালু হবে।"
            )
        )
    )

    val defaultNotices: List<Notice> = listOf(
        Notice(
            id = "default_notice_welcome",
            authorId = "system",
            title = "৫নং উপাধি উত্তর ইউনিয়নের ডিজিটাল সেবা অ্যাপে স্বাগতম",
            body = "আমাদের ৫নং উপাধি উত্তর ইউনিয়নের সকল নাগরিক এখন থেকে নোটিশ বোর্ড, জরুরি যোগাযোগ, নামাজের সময়সূচি, ওয়ার্ড তথ্য, অনলাইন সেবা আবেদন ও অভিযোগ দাখিল সুবিধা ব্যবহার করতে পারবেন।",
            category = NoticeCategory.GENERAL.name,
            pinned = true,
            wardNumber = 0L,
            published = true
        ),
        Notice(
            id = "default_notice_allowance",
            authorId = "system",
            title = "বয়স্ক, বিধবা ও প্রতিবন্ধী ভাতা হালনাগাদ বিজ্ঞপ্তি",
            body = "নতুন ভাতাভোগী তালিকা হালনাগাদ এবং জন্ম নিবন্ধন সংশোধনের জন্য নিজ নিজ ওয়ার্ড মেম্বার ও ইউনিয়ন ডিজিটাল সেন্টারে যোগাযোগ করার অনুরোধ জানানো হলো।",
            category = NoticeCategory.ALLOWANCE.name,
            pinned = false,
            wardNumber = 0L,
            published = true
        ),
        Notice(
            id = "default_notice_health",
            authorId = "system",
            title = "মৌসুমি স্বাস্থ্য সুরক্ষা ও পরিচ্ছন্নতা সচেতনতা",
            body = "ইউনিয়নের প্রতিটি ওয়ার্ডে বাড়ির আশপাশ পরিষ্কার রাখুন এবং জমে থাকা পানি অপসারণ করুন। জরুরি স্বাস্থ্য পরামর্শের জন্য ১৬২৬৩ নম্বরে কল করুন।",
            category = NoticeCategory.HEALTH.name,
            pinned = false,
            wardNumber = 0L,
            published = true
        )
    )
}
