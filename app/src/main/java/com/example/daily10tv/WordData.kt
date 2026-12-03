package com.example.daily10tv

data class DailyWord(
    val id: Int,
    val word: String,
    val phonetic: String,
    val meaningAr: String,
    val exampleEn: String,
    val exampleAr: String
)

object WordRepository {
    val sampleWords: List<DailyWord> = listOf(
        DailyWord(1, "Resilient", "/rɪˈzɪl.i.ənt/", "مرن وقادر على التعافي بسرعة", "She is resilient after tough challenges.", "هي مرنة وقادرة على تجاوز التحديات الصعبة."),
        DailyWord(2, "Curiosity", "/ˌkjʊr.iˈɑː.sə.t̬i/", "فضول وحب الاستطلاع", "Curiosity drives scientific discovery.", "الفضول يدفع للاكتشاف العلمي."),
        DailyWord(3, "Essential", "/ɪˈsen.ʃəl/", "أساسي أو ضروري للغاية", "Sleep is essential for memory.", "النوم ضروري جداً للذاكرة."),
        DailyWord(4, "Achieve", "/əˈtʃiːv/", "يحقق أو ينجز", "Small daily habits help you achieve goals.", "العادات اليومية الصغيرة تساعدك على تحقيق الأهداف."),
        DailyWord(5, "Diligent", "/ˈdɪl.ə.dʒənt/", "مجتهد ومثابر", "A diligent learner improves every day.", "المتعلم المثابر يتحسن كل يوم."),
        DailyWord(6, "Clarity", "/ˈkler.ə.t̬i/", "وضوح وصفاء", "Clarity of thought saves time.", "وضوح الفكر يوفر الوقت."),
        DailyWord(7, "Gratitude", "/ˈɡræt.ə.tuːd/", "امتنان وشكر", "Gratitude improves daily mood.", "الامتنان يحسن المزاج اليومي."),
        DailyWord(8, "Adapt", "/əˈdæpt/", "يتكيف أو يتأقلم", "We adapt quickly to new tools.", "نحن نتكيف بسرعة مع الأدوات الجديدة."),
        DailyWord(9, "Insight", "/ˈɪn.saɪt/", "بصيرة أو فهم عميق", "Reading gives deep insight.", "القراءة تمنح بصيرة عميقة."),
        DailyWord(10, "Persist", "/pərˈsɪst/", "يستمر أو يثابر رغم الصعوبات", "Persist until you master the skill.", "استمر حتى تتقن المهارة."),
        DailyWord(11, "Abundant", "/əˈbʌn.dənt/", "وفير أو غزير", "They have abundant resources.", "لديهم موارد وفيرة."),
        DailyWord(12, "Concise", "/kənˈsaɪs/", "موجز ومختصر بوضوح", "Keep your explanation concise.", "اجعل شرحك موجزاً وواضحاً."),
        DailyWord(13, "Empathy", "/ˈem.pə.θi/", "تعاطف وفهم مشاعر الآخرين", "Empathy strengthens relationships.", "التعاطف يقوي العلاقات."),
        DailyWord(14, "Foster", "/ˈfɑː.stər/", "يعزز أو ينمي", "Games can foster teamwork.", "الألعاب يمكن أن تعزز العمل الجماعي."),
        DailyWord(15, "Genuine", "/ˈdʒen.ju.ɪn/", "حقيقي أو صادق", "He gave genuine advice.", "قدم نصيحة صادقة."),
        DailyWord(16, "Humble", "/ˈhʌm.bəl/", "متواضع", "Stay humble as you grow.", "ابقَ متواضعاً كلما تطورت."),
        DailyWord(17, "Initiate", "/ɪˈnɪʃ.i.eɪt/", "يبادر أو يبدأ", "She decided to initiate the project.", "قررت أن تبادر ببدء المشروع."),
        DailyWord(18, "Lucid", "/ˈluː.sɪd/", "واضح وسهل الفهم", "The speaker gave a lucid talk.", "ألقى المتحدث كلمة واضحة وسهلة الفهم."),
        DailyWord(19, "Nuance", "/ˈnuː.ɑːns/", "فارق دقيق", "Notice the nuance in meaning.", "لاحظ الفارق الدقيق في المعنى."),
        DailyWord(20, "Outcome", "/ˈaʊt.kʌm/", "نتيجة أو مآل", "Practice shapes the final outcome.", "التدريب يشكل النتيجة النهائية.")
    )

    fun getWordsForDay(dayIndex: Int): List<DailyWord> {
        if (sampleWords.isEmpty()) return emptyList()
        val start = ((dayIndex - 1).coerceAtLeast(0) * 10) % sampleWords.size
        return (0 until 10).map { offset ->
            sampleWords[(start + offset) % sampleWords.size]
        }
    }
}
