package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class Question(
    val subject: String,
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

class JobSolutionRepository(
    private val bookmarkDao: BookmarkDao,
    private val quizAttemptDao: QuizAttemptDao
) {

    // --- Static Question Bank (Matching HTML data precisely) ---
    val allStaticQuestions: List<Question> = listOf(
        // বাংলা ভাষা ও সাহিত্য
        Question(
            subject = "বাংলা ভাষা ও সাহিত্য",
            questionText = "\"আনারস\" শব্দটি কোন ভাষা থেকে আগত?",
            options = listOf("পর্তুগিজ", "আরবি", "ফারসি", "হিন্দি"),
            correctIndex = 0,
            explanation = "\"আনারস\" শব্দটি পর্তুগিজ ভাষা থেকে বাংলায় এসেছে। পর্তুগিজরা বাংলাদেশে ব্যবসা করতে এসে অনেক শব্দ রেখে গেছে।"
        ),
        Question(
            subject = "বাংলা ভাষা ও সাহিত্য",
            questionText = "বাংলা সাহিত্যের প্রথম মহিলা কবি কে?",
            options = listOf("বেগম রোকেয়া", "চন্দ্রাবতী", "সুফিয়া কামাল", "মহাশ্বেতা দেবী"),
            correctIndex = 1,
            explanation = "চন্দ্রাবতী বাংলা সাহিত্যের প্রথম মহিলা কবি হিসেবে স্বীকৃত। তিনি মনসামঙ্গল কাব্য রচনা করেছিলেন।"
        ),
        Question(
            subject = "বাংলা ভাষা ও সাহিত্য",
            questionText = "\"কপালকুণ্ডলা\" উপন্যাসটির রচয়িতা কে?",
            options = listOf("রবীন্দ্রনাথ ঠাকুর", "শরৎচন্দ্র চট্টোপাধ্যায়", "বঙ্কিমচন্দ্র চট্টোপাধ্যায়", "মাইকেল মধুসূদন দত্ত"),
            correctIndex = 2,
            explanation = "\"কপালকুণ্ডলা\" বঙ্কিমচন্দ্র চট্টোপাধ্যায় রচিত একটি বিখ্যাত উপন্যাস। এটি ১৮৬৬ সালে প্রকাশিত হয়।"
        ),
        Question(
            subject = "বাংলা ভাষা ও সাহিত্য",
            questionText = "\"বিষের বাঁশি\" কার রচনা?",
            options = listOf("রবীন্দ্রনাথ ঠাকুর", "কাজী নজরুল ইসলাম", "জীবনানন্দ দাশ", "সুকান্ত ভট্টাচার্য"),
            correctIndex = 1,
            explanation = "\"বিষের বাঁশি\" কাজী নজরুল ইসলামের রচিত কাব্যগ্রন্থ। এটি ১৯২৪ সালে প্রকাশিত হয়।"
        ),
        Question(
            subject = "বাংলা ভাষা ও সাহিত্য",
            questionText = "মুক্তিযুদ্ধভিত্তিক উপন্যাস \"একটি কালো মেয়ের কথা\" এর লেখক কে?",
            options = listOf("সেলিনা হোসেন", "শওকত আলী", "আখতারুজ্জামান ইলিয়াস", "হুমায়ূন আহমেদ"),
            correctIndex = 0,
            explanation = "\"একটি কালো মেয়ের কথা\" সেলিনা হোসেনের রচিত একটি বিখ্যাত মুক্তিযুদ্ধভিত্তিক উপন্যাস।"
        ),

        // English Language
        Question(
            subject = "English Language",
            questionText = "Which one is the correct spelling?",
            options = listOf("Accomodate", "Accommodate", "Acommodate", "Accommodat"),
            correctIndex = 1,
            explanation = "\"Accommodate\" is the correct spelling. It has double \"c\" and double \"m\". This is a commonly misspelled word."
        ),
        Question(
            subject = "English Language",
            questionText = "The passive voice of \"They are building a new house\" is:",
            options = listOf(
                "A new house is built by them",
                "A new house was being built",
                "A new house is being built by them",
                "A new house has been built"
            ),
            correctIndex = 2,
            explanation = "The passive voice of present continuous tense follows the pattern: Object + is/am/are + being + past participle + by + subject."
        ),
        Question(
            subject = "English Language",
            questionText = "Choose the correct synonym of \"Eloquent\":",
            options = listOf("Silent", "Articulate", "Confused", "Rude"),
            correctIndex = 1,
            explanation = "\"Eloquent\" means fluent or persuasive in speaking or writing. \"Articulate\" is its synonym, meaning able to express thoughts clearly."
        ),
        Question(
            subject = "English Language",
            questionText = "\"She has been working here __ 2010.\" Which preposition fits?",
            options = listOf("for", "from", "since", "in"),
            correctIndex = 2,
            explanation = "\"Since\" is used with a specific point in time (2010), while \"for\" is used with a period of time (5 years)."
        ),
        Question(
            subject = "English Language",
            questionText = "The antonym of \"Benevolent\" is:",
            options = listOf("Kind", "Generous", "Malevolent", "Charitable"),
            correctIndex = 2,
            explanation = "\"Benevolent\" means well-meaning and kindly. Its antonym is \"Malevolent\" which means having or showing a wish to do evil to others."
        ),

        // গণিত
        Question(
            subject = "গণিত",
            questionText = "একটি ত্রিভুজের তিনটি কোণের সমষ্টি কত?",
            options = listOf("১৮০°", "৯০°", "২৭০°", "৩৬০°"),
            correctIndex = 0,
            explanation = "একটি ত্রিভুজের তিনটি কোণের সমষ্টি সবসময় ১৮০° হয়। এটি ত্রিভুজের মূল ধর্ম।"
        ),
        Question(
            subject = "গণিত",
            questionText = "৩, ৬, ১২, ২৪ — পরের সংখ্যাটি কী?",
            options = listOf("৩৬", "৪৮", "৩০", "৫০"),
            correctIndex = 1,
            explanation = "প্রতিটি সংখ্যা আগের সংখ্যার দ্বিগুণ। তাই ২৪ × ২ = ৪৮ হবে পরের সংখ্যা।"
        ),
        Question(
            subject = "গণিত",
            questionText = "একটি বর্গের ক্ষেত্রফল ৬৪ বর্গমিটার হলে, পরিসীমা কত?",
            options = listOf("১৬ মিটার", "৩২ মিটার", "৮ মিটার", "২৪ মিটার"),
            correctIndex = 1,
            explanation = "বর্গের ক্ষেত্রফল = বাহু²। তাই বাহু = √৬৪ = ৮ মিটার। পরিসীমা = ৪ × ৮ = ৩২ মিটার।"
        ),
        Question(
            subject = "গণিত",
            questionText = "৩০% এর ৪০% কত?",
            options = listOf("৭০%", "১২", "১২%", "৭০"),
            correctIndex = 2,
            explanation = "৩০% এর ৪০% = ৩০ × ৪০/১০০ = ১২০০/১০০ = ১২। তবে এটি মূল সংখ্যার ১২% প্রকাশ করে।"
        ),
        Question(
            subject = "গণিত",
            questionText = "যদি x + 5 = 12 হয়, তাহলে x এর মান কত?",
            options = listOf("৫", "৭", "১৭", "৬"),
            correctIndex = 1,
            explanation = "x + 5 = 12 সমীকরণ থেকে, x = 12 - 5 = 7।"
        ),

        // বাংলাদেশ বিষয়াবলি
        Question(
            subject = "বাংলাদেশ বিষয়াবলি",
            questionText = "বাংলাদেশের মুক্তিযুদ্ধ কোন সালে সংঘটিত হয়?",
            options = listOf("১৯৬৯", "১৯৭০", "১৯৭১", "১৯৭২"),
            correctIndex = 2,
            explanation = "বাংলাদেশের মহান মুক্তিযুদ্ধ ১৯৭১ সালে সংঘটিত হয়। ২৬ মার্চ ১৯৭১ তারিখে স্বাধীনতা ঘোষণা করা হয়।"
        ),
        Question(
            subject = "বাংলাদেশ বিষয়াবলি",
            questionText = "বাংলাদেশের সংবিধান কোন তারিখে কার্যকর হয়?",
            options = listOf("২৬ মার্চ ১৯৭২", "১৬ ডিসেম্বর ১৯৭২", "৪ নভেম্বর ১৯৭২", "৭ মার্চ ১৯৭২"),
            correctIndex = 1,
            explanation = "বাংলাদেশের সংবিধান ১৬ ডিসেম্বর ১৯৭২ তারিখে কার্যকর হয়, যা বিজয় দিবসের দিন।"
        ),
        Question(
            subject = "বাংলাদেশ বিষয়াবলি",
            questionText = "বাংলাদেশের জাতীয় পাখির নাম কী?",
            options = listOf("ময়না", "দোয়েল", "শালিক", "কোকিল"),
            correctIndex = 1,
            explanation = "দোয়েল বাংলাদেশের জাতীয় পাখি। এটি একটি ছোট কিন্তু সুন্দর পাখি যা সারা দেশে পাওয়া যায়।"
        ),
        Question(
            subject = "বাংলাদেশ বিষয়াবলি",
            questionText = "পদ্মা সেতুর দৈর্ঘ্য কত?",
            options = listOf("৬.১৫ কিমি", "৫.৯০ কিমি", "৬.৫০ কিমি", "৭.০০ কিমি"),
            correctIndex = 0,
            explanation = "পদ্মা সেতুর দৈর্ঘ্য ৬.১৫ কিলোমিটার। এটি বাংলাদেশের সবচেয়ে দীর্ঘ সেতু এবং ২০২২ সালে উদ্বোধন হয়।"
        ),
        Question(
            subject = "বাংলাদেশ বিষয়াবলি",
            questionText = "বাংলাদেশের প্রথম রাষ্ট্রপতি কে ছিলেন?",
            options = listOf("বঙ্গবন্ধু শেখ মুজিবুর রহমান", "সৈয়দ নজরুল ইসলাম", "তাজউদ্দীন আহমদ", "মুহাম্মদুল্লাহ"),
            correctIndex = 0,
            explanation = "বঙ্গবন্ধু শেখ মুজিবুর রহমান বাংলাদেশের প্রথম রাষ্ট্রপতি ছিলেন। তিনি বাংলাদেশের স্বাধীনতার ঘোষক ও জাতির পিতা।"
        ),

        // সাধারণ জ্ঞান
        Question(
            subject = "সাধারণ জ্ঞান",
            questionText = "জাতিসংঘ কোন সালে প্রতিষ্ঠিত হয়?",
            options = listOf("১৯৪৫", "১৯৪৬", "১৯৪৮", "১৯৫০"),
            correctIndex = 0,
            explanation = "জাতিসংঘ (United Nations) ১৯৪৫ সালের ২৪ অক্টোবর প্রতিষ্ঠিত হয়। বর্তমানে এর সদস্য সংখ্যা ১৯৩টি।"
        ),
        Question(
            subject = "সাধারণ জ্ঞান",
            questionText = "পৃথিবীর বৃহত্তম মহাসাগর কোনটি?",
            options = listOf("আটলান্টিক", "ভারত মহাসাগর", "প্রশান্ত মহাসাগর", "আর্কটিক"),
            correctIndex = 2,
            explanation = "প্রশান্ত মহাসাগর (Pacific Ocean) পৃথিবীর বৃহত্তম মহাসাগর। এর আয়তন প্রায় ১৬ কোটি ৫৪ লক্ষ বর্গ কিলোমিটার।"
        ),
        Question(
            subject = "সাধারণ জ্ঞান",
            questionText = "কম্পিউটারের জনক কাকে বলা হয়?",
            options = listOf("বিল গেটস", "স্টিভ জবস", "charles babbage", "অ্যালান টুরিং"),
            correctIndex = 2,
            explanation = "charles babbage (Charles Babbage) কে কম্পিউটারের জনক বলা হয়। তিনি ১৮৩০ দশকে প্রথম গণনাযন্ত্র আবিষ্কার করেন।"
        ),
        Question(
            subject = "সাধারণ জ্ঞান",
            questionText = "আন্তর্জাতিক মাতৃভাষা দিবস কোন তারিখে?",
            options = listOf("২১ ফেব্রুয়ারি", "২৬ মার্চ", "১৬ ডিসেম্বর", "১৪ এপ্রিল"),
            correctIndex = 0,
            explanation = "২১ ফেব্রুয়ারি আন্তর্জাতিক মাতৃভাষা দিবস। ১৯৯৯ সালে UNESCO এই দিনকে আন্তর্জাতিক মাতৃভাষা দিবস হিসেবে ঘোষণা করে।"
        ),
        Question(
            subject = "সাধারণ জ্ঞান",
            questionText = "কোন দেশকে \"উদীয়মান সূর্যের দেশ\" বলা হয়?",
            options = listOf("চীন", "জাপান", "কোরিয়া", "ভিয়েতনমি"),
            correctIndex = 1,
            explanation = "জাপানকে \"উদীয়মান সূর্যের দেশ\" বলা হয়। জাপানের জাতীয় পতাকায় সূর্যের প্রতীক রয়েছে।"
        ),

        // কম্পিউটার ও তথ্যপ্রযুক্তি
        Question(
            subject = "কম্পিউটার ও তথ্যপ্রযুক্তি",
            questionText = "CPU এর পূর্ণরূপ কী?",
            options = listOf("Central Processing Unit", "Computer Processing Unit", "Central Program Unit", "Core Processing Unit"),
            correctIndex = 0,
            explanation = "CPU = Central Processing Unit। এটি কম্পিউটারের প্রধান প্রক্রিয়াকরণ অংশ, যাকে কম্পিউটারের মস্তিষ্ক বলা হয়।"
        ),
        Question(
            subject = "কম্পিউটার ও তথ্যপ্রযুক্তি",
            questionText = "www এর পূর্ণরূপ কী?",
            options = listOf("Wide Web World", "World Wide Web", "World Web Wide", "Web World Wide"),
            correctIndex = 1,
            explanation = "www = World Wide Web। এটি ইন্টারনেটে তথ্য আদান-প্রদানের একটি পদ্ধতি যা Tim Berners-Lee ১৯৮৯ সালে আবিষ্কার করেন।"
        ),
        Question(
            subject = "কম্পিউটার ও তথ্যপ্রযুক্তি",
            questionText = "কোনটি operating system নয়?",
            options = listOf("Windows", "Linux", "Oracle", "Android"),
            correctIndex = 2,
            explanation = "Oracle একটি ডেটাবেজ ম্যানেজমেন্ট সিস্টেম (DBMS), অপারেটিং সিস্টেম নয়। Windows, Linux এবং Android সবই অপারেটিং সিস্টেম।"
        ),
        Question(
            subject = "কম্পিউটার ও তথ্যপ্রযুক্তি",
            questionText = "১ GB সমান কত MB?",
            options = listOf("৫১২ MB", "১০২৪ MB", "২০৪৮ MB", "১০০০ MB"),
            correctIndex = 1,
            explanation = "১ GB = ১০২৪ MB। কম্পিউটারে ডেটা পরিমাপে বাইনারি পদ্ধতিতে ২¹⁰ = ১০২৪ ব্যবহার করা হয়।"
        ),
        Question(
            subject = "কম্পিউটার ও তথ্যপ্রযুক্তি",
            questionText = "HTML এর পূর্ণরূপ কী?",
            options = listOf("Hyper Text Markup Language", "High Text Markup Language", "Hyper Transfer Markup Language", "Hyper Text Making Language"),
            correctIndex = 0,
            explanation = "HTML = HyperText Markup Language। এটি ওয়েব পেজ তৈরির মূল ভাষা। Tim Berners-Lee এটি ১৯৯১ সালে তৈরি করেন।"
        )
    )

    // Fallback/Default Questions for other subjects (যেমন বিজ্ঞান ও প্রযুক্তি, নৈতিকতা ও মূল্যবোধ, বিসিএস, ব্যাংক ইত্যাদি)
    val defaultQuestions: List<Question> = listOf(
        Question(
            subject = "সাধারণ",
            questionText = "বাংলাদেশের রাজধানী কোথায়?",
            options = listOf("চট্টগ্রাম", "ঢাকা", "সিলেট", "রাজশাহী"),
            correctIndex = 1,
            explanation = "ঢাকা বাংলাদেশের রাজধানী। এটি দেশের বৃহত্তম শহর এবং প্রধান বাণিজ্যিক কেন্দ্র।"
        ),
        Question(
            subject = "সাধারণ",
            questionText = "বাংলাদেশ কোন সালে স্বাধীন হয়?",
            options = listOf("১৯৬৯", "১৯৭০", "১৯৭১", "১৯৭২"),
            correctIndex = 2,
            explanation = "বাংলাদেশ ১৯৭১ সালে স্বাধীন হয়। ১৬ ডিসেম্বর ১৯৭১ তারিখে বিজয় অর্জিত হয়।"
        ),
        Question(
            subject = "সাধারণ",
            questionText = "পৃথিবীর সবচেয়ে বড় দেশ কোনটি?",
            options = listOf("চীন", "যুক্তরাষ্ট্র", "রাশিয়া", "কানাডা"),
            correctIndex = 2,
            explanation = "আয়তনের দিক থেকে রাশিয়া পৃথিবীর সবচেয়ে বড় দেশ। এর আয়তন প্রায় ১.৭১ কোটি বর্গ কিলোমিটার।"
        ),
        Question(
            subject = "সাধারণ",
            questionText = "বাংলাদেশের জাতীয় ফুল কোনটি?",
            options = listOf("গোলাপ", "শাপলা", "পদ্ম", "সূর্যমুখী"),
            correctIndex = 1,
            explanation = "শাপলা বাংলাদেশের জাতীয় ফুল। সাদা শাপলা দেশের অনেক জলাশয়ে দেখা যায়।"
        ),
        Question(
            subject = "সাধারণ",
            questionText = "মানুষের শরীরে হাড়ের সংখ্যা কত?",
            options = listOf("২০০", "২০৬", "২১২", "১৯৮"),
            correctIndex = 1,
            explanation = "একজন প্রাপ্তবয়স্ক মানুষের শরীরে ২০৬টি হাড় থাকে। শিশু অবস্থায় হাড়ের সংখ্যা বেশি থাকে।"
        )
    )

    // --- Subject List Mapping and Counts (matching HTML precisely) ---
    val subjectsList = listOf(
        SubjectInfo("বাংলা ভাষা ও সাহিত্য", "📜", 29855),
        SubjectInfo("English Language", "🔤", 22410),
        SubjectInfo("গণিত", "🔢", 18632),
        SubjectInfo("বাংলাদেশ বিষয়াবলি", "🗺️", 31520),
        SubjectInfo("সাধারণ জ্ঞান", "🌍", 25330),
        Question(
            subject = "কম্পিউটার ও তথ্যপ্রযুক্তি",
            questionText = "",
            options = emptyList(),
            correctIndex = 0,
            explanation = ""
        ).let { SubjectInfo("কম্পিউটার ও তথ্যপ্রযুক্তি", "💻", 8750) },
        SubjectInfo("বিজ্ঞান ও প্রযুক্তি", "🔬", 11240),
        SubjectInfo("নৈতিকতা ও মূল্যবোধ", "⚖️", 5430)
    )

    val jobSolutionsList = listOf(
        SubjectInfo("বিসিএস প্রিলিমিনারি", "🏛️", 4834),
        SubjectInfo("ব্যাংক জবস", "🏦", 30932),
        SubjectInfo("শিক্ষক নিয়োগ", "🏫", 12770),
        SubjectInfo("বিভিন্ন মন্ত্রণালয়", "🏢", 48403)
    )

    // --- Functions to Retrieve Questions ---
    fun getQuestionsForSubject(subjectName: String): List<Question> {
        val filtered = allStaticQuestions.filter { it.subject.equals(subjectName, ignoreCase = true) }
        return if (filtered.isEmpty()) {
            // map default questions to have this subject name
            defaultQuestions.map { it.copy(subject = subjectName) }
        } else {
            filtered
        }
    }

    fun searchQuestions(query: String): List<Question> {
        if (query.isBlank()) return emptyList()
        val lowerQuery = query.lowercase().trim()
        return allStaticQuestions.filter {
            it.questionText.lowercase().contains(lowerQuery) ||
                    it.subject.lowercase().contains(lowerQuery) ||
                    it.explanation.lowercase().contains(lowerQuery)
        }
    }

    // --- Bookmarks (Room Integration) ---
    val allBookmarks: Flow<List<Question>> = bookmarkDao.getAllBookmarks().map { entities ->
        entities.map { entity ->
            Question(
                subject = entity.subject,
                questionText = entity.questionText,
                options = entity.optionsString.split("~"),
                correctIndex = entity.correctIndex,
                explanation = entity.explanation
            )
        }
    }

    suspend fun addBookmark(question: Question) {
        bookmarkDao.insertBookmark(
            BookmarkEntity(
                questionText = question.questionText,
                subject = question.subject,
                optionsString = question.options.joinToString("~"),
                correctIndex = question.correctIndex,
                explanation = question.explanation
            )
        )
    }

    suspend fun removeBookmark(questionText: String) {
        bookmarkDao.deleteBookmark(questionText)
    }

    fun isBookmarked(questionText: String): Flow<Boolean> {
        return bookmarkDao.isBookmarked(questionText)
    }

    // --- Quiz Attempts (Room Integration) ---
    val allQuizAttempts: Flow<List<QuizAttemptEntity>> = quizAttemptDao.getAllAttempts()

    suspend fun saveQuizAttempt(subject: String, correct: Int, wrong: Int, skipped: Int, total: Int) {
        quizAttemptDao.insertAttempt(
            QuizAttemptEntity(
                subject = subject,
                correctCount = correct,
                wrongCount = wrong,
                skippedCount = skipped,
                totalCount = total
            )
        )
    }

    suspend fun clearAttempts() {
        quizAttemptDao.clearAllAttempts()
    }
}

data class SubjectInfo(
    val name: String,
    val icon: String,
    val questionCount: Int
)
