package com.example.domain.model

/**
 * Default store-owned Help Center FAQ articles and Policies for NAHID Zone.
 * Used as baseline defaults and can be overridden/managed dynamically by the Store Owner in Firestore.
 */
object StoreContentDefaults {

    fun defaultHelpArticles(): List<HelpArticle> = listOf(
        HelpArticle(
            id = "help_my_account_1",
            category = HelpCategory.MY_ACCOUNT.name,
            titleBn = "NAHID Zone-এ কীভাবে অ্যাকাউন্ট খুলব বা সাইন ইন করব?",
            titleEn = "How do I create an account or sign in to NAHID Zone?",
            bodyBn = "NAHID Zone শুধুমাত্র নিরাপদ Google Sign-In ব্যবহার করে। প্রোফাইল বা চেকআউটে 'Google দিয়ে সাইন ইন করুন' বাটনে ট্যাপ করলেই আপনার অ্যাকাউন্ট তৈরি হয়ে যাবে। পাসওয়ার্ড মনে রাখার ঝামেলা নেই।",
            bodyEn = "NAHID Zone uses secure Google Sign-In only. Tap 'Sign in with Google' on Profile or Checkout to sign in with your verified Google account immediately.",
            sortOrder = 1L,
            active = true
        ),
        HelpArticle(
            id = "help_my_account_2",
            category = HelpCategory.MY_ACCOUNT.name,
            titleBn = "নাম, ফোন নম্বর, লিঙ্গ বা জন্মতারিখ কীভাবে পরিবর্তন করব?",
            titleEn = "How can I update my name, phone number, gender, or date of birth?",
            bodyBn = "সেটিংস > অ্যাকাউন্ট তথ্য (Account Information) পেজ থেকে আপনার পুরো নাম, মোবাইল নম্বর, লিঙ্গ এবং জন্মতারিখ নিরাপদভাবে আপডেট করতে পারবেন। Google ইমেইল নিরাপত্তার কারণে পরিবর্তনযোগ্য নয়।",
            bodyEn = "Go to Settings > Account Information to securely update your Full Name, Phone Number, Gender, and Date of Birth. Your Google Sign-In email remains verified and fixed.",
            sortOrder = 2L,
            active = true
        ),
        HelpArticle(
            id = "help_security_1",
            category = HelpCategory.ACCOUNT_SECURITY.name,
            titleBn = "আমার NAHID Zone অ্যাকাউন্ট কীভাবে সুরক্ষিত রাখা হয়?",
            titleEn = "How is my NAHID Zone account protected?",
            bodyBn = "আপনার অ্যাকাউন্ট Google-এর OAuth টোকেন ও Firebase Security Rules দ্বারা সুরক্ষিত। অন্য কোনো ব্যবহারকারী আপনার ঠিকানা, অর্ডার বা ব্যক্তিগত তথ্য দেখতে পারেন না।",
            bodyEn = "Your account is protected by Google authentication and strict Firebase Security Rules. Only you and authorized store administration (for order fulfillment) can view your order details.",
            sortOrder = 3L,
            active = true
        ),
        HelpArticle(
            id = "help_privacy_1",
            category = HelpCategory.PRIVACY_SECURITY.name,
            titleBn = "আমার ব্যক্তিগত তথ্য ও ঠিকানা কীভাবে ব্যবহৃত হয়?",
            titleEn = "How are my personal details and delivery addresses used?",
            bodyBn = "আপনার নাম, ফোন এবং ঠিকানা শুধুমাত্র অর্ডার ডেলিভারি ও গ্রাহক সহায়তার জন্য ব্যবহৃত হয়। আমরা কোনো তৃতীয় পক্ষের কাছে আপনার তথ্য বিক্রি করি না।",
            bodyEn = "Your name, phone number, and addresses are used solely to fulfill your orders and provide direct support from NAHID Zone.",
            sortOrder = 4L,
            active = true
        ),
        HelpArticle(
            id = "help_order_place_1",
            category = HelpCategory.ORDER_PLACEMENT.name,
            titleBn = "কীভাবে 'Order করুন' বা কার্ট থেকে অর্ডার করব?",
            titleEn = "How do I place an order using 'Order করুন' or Cart?",
            bodyBn = "যেকোনো পণ্যের পেজে গিয়ে সরাসরি কিনতে 'Order করুন' বাটনে চাপ দিন অথবা একাধিক পণ্যের জন্য 'কার্টে যোগ' ব্যবহার করুন। এরপর নাম, ফোন, ঠিকানা ও পেমেন্ট মাধ্যম দিয়ে অর্ডার নিশ্চিত করুন।",
            bodyEn = "Tap 'Order করুন' / 'Buy Now' on a product to buy it directly without altering your cart, or add multiple items to Cart and complete Checkout with your Bangladesh delivery address.",
            sortOrder = 5L,
            active = true
        ),
        HelpArticle(
            id = "help_order_mgmt_1",
            category = HelpCategory.ORDER_MANAGEMENT.name,
            titleBn = "অর্ডার বাতিল বা ট্র্যাকিং কীভাবে দেখব?",
            titleEn = "How can I track or cancel an order?",
            bodyBn = "প্রোফাইল > আমার অর্ডার ও ট্র্যাকিং থেকে রিয়েল-টাইমে অর্ডারের অবস্থান (Pending → Confirmed → Packed → Shipped → Delivered) দেখতে পারবেন। অর্ডার 'Pending' থাকা অবস্থায় বাতিল করা যায়।",
            bodyEn = "Open My Orders & Tracking to view real-time status updates. You can cancel an order while its status is still Pending.",
            sortOrder = 6L,
            active = true
        ),
        HelpArticle(
            id = "help_rating_1",
            category = HelpCategory.RATING_REVIEWS.name,
            titleBn = "পণ্যের রেটিং ও মতামত কীভাবে জানাব?",
            titleEn = "How do product ratings and customer feedback work?",
            bodyBn = "ডেলিভারি পাওয়ার পর পণ্যের গুণমান বা অভিজ্ঞতা সম্পর্কে কাস্টমার সার্ভিসে 'অভিযোগ ও মতামত' বিভাগে আপনার অর্ডার নম্বরসহ রিভিউ পাঠাতে পারেন।",
            bodyEn = "You can share feedback or report product quality experience after delivery via Customer Service using your Order Number.",
            sortOrder = 7L,
            active = true
        ),
        HelpArticle(
            id = "help_shipping_1",
            category = HelpCategory.SHIPPING_JOURNEY.name,
            titleBn = "সারাদেশে ডেলিভারি সময় ও চার্জ কত?",
            titleEn = "What are the delivery timeline and area charges?",
            bodyBn = "NAHID Zone বাংলাদেশের ৮ বিভাগ ও ৬৪ জেলায় হোম ডেলিভারি দেয়। ঢাকায় সাধারণত ১-২ দিন এবং ঢাকার বাইরে ২-৪ দিন সময় লাগে। চেকআউটে আপনার এলাকা অনুযায়ী সঠিক ডেলিভারি চার্জ দেখানো হয়।",
            bodyEn = "We deliver across all 8 divisions and 64 districts in Bangladesh. Typical delivery is 1–2 days inside Dhaka and 2–4 days outside Dhaka, with area charges shown transparently at checkout.",
            sortOrder = 8L,
            active = true
        ),
        HelpArticle(
            id = "help_payment_1",
            category = HelpCategory.PAYMENT.name,
            titleBn = "কী কী পেমেন্ট মাধ্যম গ্রহণ করা হয়?",
            titleEn = "Which payment methods are accepted?",
            bodyBn = "আপনি ক্যাশ অন ডেলিভারি (COD) অথবা স্টোর মালিকের নির্ধারিত bKash / Nagad / Rocket নম্বরে পেমেন্ট করে TrxID দিয়ে অর্ডার করতে পারবেন।",
            bodyEn = "You can pay via Cash on Delivery (COD) or configured manual bKash / Nagad / Rocket transfer with Transaction ID verification.",
            sortOrder = 9L,
            active = true
        ),
        HelpArticle(
            id = "help_refund_1",
            category = HelpCategory.REFUND_POLICY.name,
            titleBn = "রিফান্ড কীভাবে ও কত দিনে পাওয়া যায়?",
            titleEn = "How does the refund process work and how long does it take?",
            bodyBn = "অগ্রিম MFS পেমেন্টকৃত অর্ডার বাতিল বা রিটার্ন অনুমোদিত হলে যাচাই শেষে ৩-৫ কর্মদিবসের মধ্যে আপনার প্রেরিত bKash/Nagad/Rocket নম্বরে রিফান্ড পাঠানো হয়।",
            bodyEn = "Once a cancelled or returned prepaid MFS order is approved, refunds are processed back to your verified mobile financial service number within 3–5 business days.",
            sortOrder = 10L,
            active = true
        ),
        HelpArticle(
            id = "help_return_1",
            category = HelpCategory.RETURN_POLICY.name,
            titleBn = "পণ্য রিটার্ন করার নিয়ম কী?",
            titleEn = "What is the product return policy and process?",
            bodyBn = "ভুল, ক্ষতিগ্রস্ত বা ত্রুটিপূর্ণ পণ্য পেলে ডেলিভারির ৪৮ ঘণ্টার মধ্যে অর্ডার নম্বর ও সমস্যার বিবরণসহ কাস্টমার সার্ভিসে অনুরোধ জানান। ব্যবহৃত বা সিল-ভাঙা ব্যক্তিগত পণ্য রিটার্নযোগ্য নয়।",
            bodyEn = "If you receive a damaged, defective, or incorrect item, contact Customer Service within 48 hours of delivery with your Order Number. Items must be unused with original packaging.",
            sortOrder = 11L,
            active = true
        ),
        HelpArticle(
            id = "help_warranty_1",
            category = HelpCategory.WARRANTY_POLICY.name,
            titleBn = "অফিসিয়াল ওয়ারেন্টি কীভাবে ক্লেইম করব?",
            titleEn = "How do I claim product warranty?",
            bodyBn = "ওয়ারেন্টিযুক্ত পণ্যের ক্ষেত্রে আপনার অর্ডার নম্বর ও ইনভয়েস সংরক্ষণ করুন। ওয়ারেন্টি মেয়াদের মধ্যে সমস্যা দেখা দিলে কাস্টমার সার্ভিস ওনার টিকেট খুলুন।",
            bodyEn = "Keep your NAHID Zone Order Number for products carrying a warranty. Submit a Customer Service ticket with your Order Number to initiate inspection or replacement.",
            sortOrder = 12L,
            active = true
        )
    )

    fun defaultPolicies(): List<StorePolicyDoc> = listOf(
        StorePolicyDoc(
            id = PolicyKey.ABOUT_US.name,
            policyKey = PolicyKey.ABOUT_US.name,
            titleBn = "আমাদের সম্পর্কে (NAHID Zone)",
            titleEn = "About NAHID Zone",
            bodyBn = "NAHID Zone (নাহিদ জোন) একটি সিঙ্গেল-ভেন্ডর ব্যক্তিগত অনলাইন শপিং স্টোর — শুধুমাত্র আমাদের নিজস্ব স্টোর। এখানে কোনো তৃতীয় পক্ষের বিক্রেতা নেই; প্রতিটি পণ্য সরাসরি স্টোর মালিকের তত্ত্বাবধানে যাচাইকৃত, সঠিক মূল্য ও স্টক নিশ্চিত করে সারাদেশে (৬৪ জেলা) পৌঁছে দেওয়া হয়।",
            bodyEn = "NAHID Zone is a single-vendor personal online store operated exclusively by our own store team with zero third-party sellers. Every item is curated, priced, and fulfilled directly to customers across all 64 districts of Bangladesh.",
            sortOrder = 1L,
            active = true
        ),
        StorePolicyDoc(
            id = PolicyKey.PRIVACY_POLICY.name,
            policyKey = PolicyKey.PRIVACY_POLICY.name,
            titleBn = "গোপনীয়তা নীতি",
            titleEn = "Privacy Policy",
            bodyBn = "১. সংগ্রহকৃত তথ্য: Google Sign-In থেকে আপনার নাম, ইমেইল, প্রোফাইল ছবি এবং আপনার দেওয়া ফোন নম্বর, জন্মতারিখ, লিঙ্গ ও ডেলিভারি ঠিকানা নিরাপদভাবে Firebase Firestore-এ সংরক্ষণ করা হয়।\n২. ব্যবহারের উদ্দেশ্য: অর্ডার প্রক্রিয়াকরণ, ডেলিভারি সমন্বয়, নোটিফিকেশন ও গ্রাহক সহায়তা।\n৩. ডাটা সংরক্ষণ ও মুছে ফেলা: সেটিংস > অ্যাকাউন্ট মুছে ফেলার অনুরোধ থেকে যেকোনো সময় আপনার ব্যক্তিগত ডাটা ও অ্যাকাউন্ট মুছে ফেলার আবেদন করতে পারবেন। চলমান অর্ডার সম্পন্ন না হওয়া পর্যন্ত অর্ডার-সংক্রান্ত রেকর্ড সংরক্ষিত থাকে এবং এরপর অ্যানোনিমাইজ করা হয়।",
            bodyEn = "1. Data Collected: Your Google Sign-In identity (name, email, photo) and profile/delivery info (phone, gender, date of birth, Bangladesh addresses) are stored securely in Firebase.\n2. Purpose: Used solely for order processing, delivery, notifications, and support.\n3. Retention & Deletion: You can request account deletion anytime from Settings. Active orders must conclude first; completed order ledgers are retained/anonymized per accounting requirements while personal profile and saved lists are erased.",
            sortOrder = 2L,
            active = true
        ),
        StorePolicyDoc(
            id = PolicyKey.RETURN_REFUND_POLICY.name,
            policyKey = PolicyKey.RETURN_REFUND_POLICY.name,
            titleBn = "রিটার্ন ও রিফান্ড নীতি",
            titleEn = "Return and Refund Policy",
            bodyBn = "• ডেলিভারির সময় ডেলিভারি ম্যানের সামনে পণ্য যাচাই করার সুযোগ রয়েছে।\n• ত্রুটিপূর্ণ বা ভুল পণ্য পেলে ৪৮ ঘণ্টার মধ্যে অর্ডার নম্বরসহ হেল্প সেন্টার বা কাস্টমার সার্ভিসে যোগাযোগ করুন।\n• পণ্য অব্যবহৃত ও মূল প্যাকেজিং অক্ষত থাকলে ৭ দিনের মধ্যে রিটার্ন বা পরিবর্তন করা যাবে।\n• রিফান্ড অনুমোদনের ৩-৫ কর্মদিবসের মধ্যে প্রদত্ত bKash / Nagad / Rocket নম্বরে অর্থ ফেরত দেওয়া হবে।",
            bodyEn = "• Inspect your parcel upon delivery.\n• Report defective, damaged, or wrong items within 48 hours via Help Center / Customer Service with your Order Number.\n• Eligible unused items with intact packaging may be returned within 7 days.\n• Approved MFS refunds are issued within 3–5 business days.",
            sortOrder = 3L,
            active = true
        ),
        StorePolicyDoc(
            id = PolicyKey.COOKIES_POLICY.name,
            policyKey = PolicyKey.COOKIES_POLICY.name,
            titleBn = "কুকি ও লোকাল ডাটা নীতি",
            titleEn = "Cookies & Local Data Policy",
            bodyBn = "অ্যাপের ভাষা পছন্দ (বাংলা/English) মনে রাখতে ডিভাইসের নিরাপদ Preferences ও লগইন সেশনের জন্য Google Firebase Authentication ব্যবহার করা হয়। বিজ্ঞাপন ফিচার মালিক কর্তৃক চালু থাকলে Google AdMob নন-সেন্সিটিভ স্ক্রিনে সীমিত বিজ্ঞাপন টোকেন ব্যবহার করতে পারে।",
            bodyEn = "NAHID Zone uses secure on-device DataStore for language preferences and Firebase Auth tokens to keep your session signed in. When store-owner AdMob controls are enabled, Google Mobile Ads SDK handles ad delivery strictly on allowed storefront screens.",
            sortOrder = 4L,
            active = true
        ),
        StorePolicyDoc(
            id = PolicyKey.WARRANTY_POLICY.name,
            policyKey = PolicyKey.WARRANTY_POLICY.name,
            titleBn = "ওয়ারেন্টি নীতি",
            titleEn = "Warranty Policy",
            bodyBn = "যেসব ইলেকট্রনিক্স বা গ্যাজেটে নির্দিষ্ট ওয়ারেন্টি উল্লেখ থাকে, সেগুলোতে অর্ডার ইনভয়েস তারিখ থেকে ওয়ারেন্টি কার্যকর হবে। শারীরিক ক্ষতি, পানি ঢোকা বা অননুমোদিত মেরামতের কারণে ক্ষতি ওয়ারেন্টির আওতাভুক্ত নয়।",
            bodyEn = "Products specifying a warranty are covered from the invoice/delivery date using your Order Number. Physical breakage, liquid damage, or unauthorized tampering voids warranty coverage.",
            sortOrder = 5L,
            active = true
        ),
        StorePolicyDoc(
            id = PolicyKey.EMI_POLICY.name,
            policyKey = PolicyKey.EMI_POLICY.name,
            titleBn = "EMI কিস্তি নীতি",
            titleEn = "EMI Policy",
            bodyBn = "স্টোর মালিক কর্তৃক EMI সুবিধা চালু থাকলে নির্ধারিত শর্তসাপেক্ষে কিস্তি সুবিধা প্রযোজ্য হবে। বিস্তারিত শর্ত অর্ডার করার আগে কাস্টমার সার্ভিসে নিশ্চিত করে নিন।",
            bodyEn = "When EMI is enabled by the store owner, installment eligibility applies per listed minimum order value and approved payment terms.",
            sortOrder = 6L,
            active = true
        ),
        StorePolicyDoc(
            id = PolicyKey.TERMS_CONDITIONS.name,
            policyKey = PolicyKey.TERMS_CONDITIONS.name,
            titleBn = "ব্যবহারের শর্তাবলী",
            titleEn = "Terms & Conditions",
            bodyBn = "• NAHID Zone-এ সকল পণ্যের মূল্য বাংলাদেশী টাকায় (৳) প্রদর্শিত হয়।\n• স্টক ও মূল্য স্টোর মালিক কর্তৃক যেকোনো সময় হালনাগাদ হতে পারে।\n• ভুয়া বা অসম্পূর্ণ MFS TrxID দিলে অর্ডার বাতিল করার অধিকার স্টোর কর্তৃপক্ষ সংরক্ষণ করে।\n• অর্ডার ডেলিভারি নিশ্চিত করতে সঠিক নাম, ফোন ও ঠিকানা প্রদান বাধ্যতামূলক।",
            bodyEn = "• All prices are listed in BDT (৳).\n• Stock and pricing are maintained live by the store owner.\n• Providing valid contact info and genuine MFS Transaction IDs is mandatory; invalid or fraudulent submissions may be cancelled.",
            sortOrder = 7L,
            active = true
        ),
        StorePolicyDoc(
            id = PolicyKey.APP_DOWNLOAD_INFO.name,
            policyKey = PolicyKey.APP_DOWNLOAD_INFO.name,
            titleBn = "অ্যাপ ডাউনলোড ও ভার্সন তথ্য",
            titleEn = "App Download & Version Information",
            bodyBn = "অফিসিয়াল NAHID Zone Android অ্যাপ শুধুমাত্র আমাদের নিজস্ব স্টোর চ্যানেল ও বিশ্বস্ত অ্যাপ স্টোর থেকে সংগ্রহ করুন। নিয়মিত নিরাপত্তা ও ফিচার আপডেটের জন্য সর্বশেষ ভার্সন ব্যবহার করুন।",
            bodyEn = "Download the official NAHID Zone Android app only from verified store channels. Keep the app updated to receive the latest features and security improvements.",
            sortOrder = 8L,
            active = true
        )
    )
}
