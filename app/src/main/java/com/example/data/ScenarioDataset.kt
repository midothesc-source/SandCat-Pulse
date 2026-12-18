package com.example.data

import com.example.model.DrillCategory
import com.example.model.ScenarioItem
import com.example.model.ScenarioOption
import com.example.model.ScenarioPack
import com.example.model.ToneGoal

/**
 * Offline B1–B1+ Situational English Dataset (15 scenarios: 3 per category; 10 Free + 5 VIP).
 */
object ScenarioDataset {

    val allScenarios: List<ScenarioItem> = listOf(
        // ==================== COMPLAINTS (الشكاوى) ====================
        ScenarioItem(
            id = "cmp-1",
            category = DrillCategory.COMPLAINTS,
            packId = ScenarioPack.FREE,
            toneGoal = ToneGoal.FIRM,
            titleEn = "Delayed Online Order",
            titleAr = "تأخر طلب أونلاين",
            situationEn = "Your delivery is 2 hours late and customer support hasn't updated you. You want a clear status or refund.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "I’ve been waiting two hours with no update. Could you confirm my delivery time or process a refund?",
                    isCorrect = true,
                    toneTag = "Firm & Polite",
                    feedbackAr = "ممتاز! حازم ومباشر من غير قلة ذوق، وبيحدد حل واضح (تأكيد الموعد أو استرجاع).",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "Whatever, maybe the driver got lost or something, no big deal.",
                    isCorrect = false,
                    toneTag = "Too Casual",
                    feedbackAr = "ضعيف جدًا في موقف شكوى؛ بيضيع حقك ومش مناسب لمستوى B1–B1+.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "You people are completely useless and I demand your immediate termination.",
                    isCorrect = false,
                    toneTag = "Aggressive",
                    feedbackAr = "هجومي بزيادة ومش عملي؛ خدمة العملاء بتستجيب أسرع للطلب الواضح.",
                ),
            ),
        ),
        ScenarioItem(
            id = "cmp-2",
            category = DrillCategory.COMPLAINTS,
            packId = ScenarioPack.FREE,
            toneGoal = ToneGoal.FIRM,
            titleEn = "Wrong Item in Bag",
            titleAr = "صنف غلط في الكيس",
            situationEn = "You got home and noticed the shop gave you the wrong size item. You want an exchange.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "Hi, I received the wrong size on my receipt. Can I exchange it for the right one?",
                    isCorrect = true,
                    toneTag = "Firm & Polite",
                    feedbackAr = "واضح وعملي جدًا؛ ربطت المشكلة بالريسيت وطلبت استبدال مباشر.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "Guess I live with it now.",
                    isCorrect = false,
                    toneTag = "Too Passive",
                    feedbackAr = "استسلام سريع ومش مناسب لموقف خدمة عملاء.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "You scammed me, give me double money.",
                    isCorrect = false,
                    toneTag = "Unreasonable",
                    feedbackAr = "مبالغة بتخلي الموقف يقفّل ومفيش حل يطلع.",
                ),
            ),
        ),
        ScenarioItem(
            id = "cmp-3",
            category = DrillCategory.COMPLAINTS,
            packId = ScenarioPack.VIP,
            toneGoal = ToneGoal.FIRM,
            titleEn = "Recurring Service Issue",
            titleAr = "شكوى متكررة من خدمة",
            situationEn = "This is the second time a subscription feature stopped working right before a deadline.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "This is the second outage this week. Please escalate this and credit the downtime.",
                    isCorrect = true,
                    toneTag = "Firm & Specific",
                    feedbackAr = "قوي جدًا: ذكر تكرار المشكلة وطلب تصعيد وتعويض منطقي.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "Maybe tomorrow it'll magically fix itself.",
                    isCorrect = false,
                    toneTag = "Passive",
                    feedbackAr = "غير عملي في موقف متكرر.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "I'm canceling and posting insults everywhere.",
                    isCorrect = false,
                    toneTag = "Reactive",
                    feedbackAr = "انفعالي أكتر من اللازم.",
                ),
            ),
        ),

        // ==================== INTERVIEWS (مقابلات العمل) ====================
        ScenarioItem(
            id = "int-1",
            category = DrillCategory.INTERVIEWS,
            packId = ScenarioPack.FREE,
            toneGoal = ToneGoal.NATURAL,
            titleEn = "Handling a Tough Question",
            titleAr = "الرد على سؤال محرج في المقابلة",
            situationEn = "An interviewer asks: 'What is your biggest weakness?' You want to sound honest yet self-aware.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "I sometimes over-prepare on details, so I’ve started using timeboxes to keep deliverables on schedule.",
                    isCorrect = true,
                    toneTag = "Natural & Confident",
                    feedbackAr = "رد ذكي وواقعي: اعترف بنقطة حقيقية وبيّن خطة عملية بتعالجها.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "I don’t have weaknesses, I work too hard.",
                    isCorrect = false,
                    toneTag = "Cliché",
                    feedbackAr = "جملة محفوظة ومستهلكة؛ بتدي انطباع إنك مش بتراجع نفسك.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "I hate deadlines and usually miss them.",
                    isCorrect = false,
                    toneTag = "Unprofessional",
                    feedbackAr = "صراحة بتضرك في المقابلة؛ مفيش أي إطار تحسن أو مسؤولية.",
                ),
            ),
        ),
        ScenarioItem(
            id = "int-2",
            category = DrillCategory.INTERVIEWS,
            packId = ScenarioPack.FREE,
            toneGoal = ToneGoal.NATURAL,
            titleEn = "Explaining a Gap or Shift",
            titleAr = "شرح تغيير المسار",
            situationEn = "You're asked why you shifted focus toward practical projects instead of only theory.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "Theory gave me the foundation, and building real projects helped me apply it under deadlines.",
                    isCorrect = true,
                    toneTag = "Natural & Confident",
                    feedbackAr = "إجابة ناضجة جدًا: احترام للأساس النظري مع إبراز التطبيق العملي.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "Books are boring so I stopped reading.",
                    isCorrect = false,
                    toneTag = "Dismissive",
                    feedbackAr = "صياغة عشوائية بتدي انطباع سلبي في المقابلة.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "I don't know, someone told me to.",
                    isCorrect = false,
                    toneTag = "Uncertain",
                    feedbackAr = "بيضعف حضورك جدًا قدام اللي بيقابلك.",
                ),
            ),
        ),
        ScenarioItem(
            id = "int-3",
            category = DrillCategory.INTERVIEWS,
            packId = ScenarioPack.VIP,
            toneGoal = ToneGoal.NATURAL,
            titleEn = "Asking About Expectations",
            titleAr = "السؤال عن توقعات الدور",
            situationEn = "At the end of an interview, you want to know what success looks like in the first month.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "What would success look like for someone in this role during the first 30 days?",
                    isCorrect = true,
                    toneTag = "Sharp & Natural",
                    feedbackAr = "سؤال ذهبي بيبيّن إنك بتفكر في النتائج من أول يوم.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "How easy is the job?",
                    isCorrect = false,
                    toneTag = "Casual",
                    feedbackAr = "يوحي إنك بتدور على أقل مجهود.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "Do I have to work?",
                    isCorrect = false,
                    toneTag = "Off-putting",
                    feedbackAr = "غير مناسب تمامًا لمقابلة.",
                ),
            ),
        ),

        // ==================== REQUESTS (الطلبات) ====================
        ScenarioItem(
            id = "req-1",
            category = DrillCategory.REQUESTS,
            packId = ScenarioPack.FREE,
            toneGoal = ToneGoal.POLITE,
            titleEn = "Extending a Deadline",
            titleAr = "طلب مد مهلة تسليم",
            situationEn = "You need one extra day to finish a group presentation without losing credibility.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "Would it be possible to submit my part tomorrow morning so I can keep the quality high?",
                    isCorrect = true,
                    toneTag = "Polite",
                    feedbackAr = "أرقى صياغة؛ ربطت الطلب بالجودة وحددت وقت بديل دقيق.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "Send me the slides later, I’m not done yet.",
                    isCorrect = false,
                    toneTag = "Blunt",
                    feedbackAr = "ناشف ومباشر أكتر من اللازم، خصوصًا مع فريق أو مشرف.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "I might do it next week if I feel like it.",
                    isCorrect = false,
                    toneTag = "Unreliable",
                    feedbackAr = "بيقلل الثقة في التزامك جدًا ومش مناسب لـ B1+.",
                ),
            ),
        ),
        ScenarioItem(
            id = "req-2",
            category = DrillCategory.REQUESTS,
            packId = ScenarioPack.FREE,
            toneGoal = ToneGoal.POLITE,
            titleEn = "Asking for Clarification",
            titleAr = "طلب توضيح تعليمات",
            situationEn = "A task brief is unclear and you don't want to redo the work later.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "Could you clarify the expected format before I start so I don't miss anything?",
                    isCorrect = true,
                    toneTag = "Polite",
                    feedbackAr = "ممتاز؛ بيوضح إنك حريص على الدقة مش متكاسل.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "Explain again, I didn't get it.",
                    isCorrect = false,
                    toneTag = "Blunt",
                    feedbackAr = "أمر مباشر زيادة عن اللزوم.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "I'll just guess and hope it works.",
                    isCorrect = false,
                    toneTag = "Careless",
                    feedbackAr = "مخاطرة غير محسوبة في الشغل أو الدراسة.",
                ),
            ),
        ),
        ScenarioItem(
            id = "req-3",
            category = DrillCategory.REQUESTS,
            packId = ScenarioPack.VIP,
            toneGoal = ToneGoal.POLITE,
            titleEn = "Requesting Honest Feedback",
            titleAr = "طلب نقد صريح",
            situationEn = "You want blunt feedback on a draft before publishing it.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "Could you point out the weakest part of this draft? Blunt feedback helps most.",
                    isCorrect = true,
                    toneTag = "Direct & Respectful",
                    feedbackAr = "ممتاز؛ فتح الباب لنقد حقيقي من غير إحراج.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "Just say it's good.",
                    isCorrect = false,
                    toneTag = "Avoidant",
                    feedbackAr = "يضيع فايدة المراجعة.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "Tear it apart if you hate me.",
                    isCorrect = false,
                    toneTag = "Dramatic",
                    feedbackAr = "نبرة درامية زيادة عن اللزوم.",
                ),
            ),
        ),

        // ==================== APOLOGIES (الاعتذار) ====================
        ScenarioItem(
            id = "apo-1",
            category = DrillCategory.APOLOGIES,
            packId = ScenarioPack.FREE,
            toneGoal = ToneGoal.FORMAL,
            titleEn = "Missing a Scheduled Call",
            titleAr = "الاعتذار عن تفويت مكالمة",
            situationEn = "An internet outage made you miss a scheduled mentor call. You’re sending a quick message.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "I sincerely apologize for missing our call due to an outage. Could we reschedule at your convenience?",
                    isCorrect = true,
                    toneTag = "Formal & Accountable",
                    feedbackAr = "مضبوط جدًا: اعتذار واضح، سبب مختصر، واقتراح لإعادة الجدولة.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "Sorry, Wi-Fi died, whatever.",
                    isCorrect = false,
                    toneTag = "Dismissive",
                    feedbackAr = "كلمة whatever بتبوّظ الاعتذار كله وبتبان استهتار.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "It wasn’t my fault at all, you should have called earlier.",
                    isCorrect = false,
                    toneTag = "Defensive",
                    feedbackAr = "دفاعي وبيقلب الترابيزة على الطرف التاني.",
                ),
            ),
        ),
        ScenarioItem(
            id = "apo-2",
            category = DrillCategory.APOLOGIES,
            packId = ScenarioPack.FREE,
            toneGoal = ToneGoal.FORMAL,
            titleEn = "Late Reply to an Email",
            titleAr = "الاعتذار عن تأخر الرد",
            situationEn = "You're replying to an important message 3 days late.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "Sorry for the delay in getting back to you. Here is the update you requested.",
                    isCorrect = true,
                    toneTag = "Polite & Direct",
                    feedbackAr = "مناسب جدًا وبيخش في الموضوع على طول بعد الاعتذار.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "You should check your spam folder, not blame me.",
                    isCorrect = false,
                    toneTag = "Defensive",
                    feedbackAr = "دفاعي ومش بيحل التأخير.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "Busy life, bye.",
                    isCorrect = false,
                    toneTag = "Abrupt",
                    feedbackAr = "مقتضب جدًا وغير لائق.",
                ),
            ),
        ),
        ScenarioItem(
            id = "apo-3",
            category = DrillCategory.APOLOGIES,
            packId = ScenarioPack.VIP,
            toneGoal = ToneGoal.FORMAL,
            titleEn = "Owning a Mistake",
            titleAr = "تحمل مسؤولية خطأ",
            situationEn = "You sent an outdated file to a client and already prepared the corrected version.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "That was my mistake—I sent an outdated version. Here is the final file attached.",
                    isCorrect = true,
                    toneTag = "Accountable",
                    feedbackAr = "نموذجي: اعتراف صريح بالخطأ + حل فوري جاهز.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "The file named itself wrong.",
                    isCorrect = false,
                    toneTag = "Evasive",
                    feedbackAr = "تهرب واضح من المسؤولية.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "Don't open the old one, whatever.",
                    isCorrect = false,
                    toneTag = "Careless",
                    feedbackAr = "غير احترافي بالمرة.",
                ),
            ),
        ),

        // ==================== DEBATES (النقاشات) ====================
        ScenarioItem(
            id = "deb-1",
            category = DrillCategory.DEBATES,
            packId = ScenarioPack.FREE,
            toneGoal = ToneGoal.NATURAL,
            titleEn = "Disagreeing in a Discussion",
            titleAr = "الاختلاف في الرأي باحترام",
            situationEn = "A classmate claims memorization alone is enough for speaking fluency.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "I see your point about vocabulary, though real practice under pressure matters just as much.",
                    isCorrect = true,
                    toneTag = "Balanced",
                    feedbackAr = "أسلوب نقاش قوي: اعترفت بجزء من كلامه وبعدين قدّمت حجتك.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "That’s totally wrong and makes zero sense.",
                    isCorrect = false,
                    toneTag = "Combative",
                    feedbackAr = "صدامي وبيقفل النقاش بدري.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "Maybe you’re right, I don’t really care.",
                    isCorrect = false,
                    toneTag = "Disengaged",
                    feedbackAr = "انسحابي ومفيهوش أي موقف واضح.",
                ),
            ),
        ),
        ScenarioItem(
            id = "deb-2",
            category = DrillCategory.DEBATES,
            packId = ScenarioPack.FREE,
            toneGoal = ToneGoal.NATURAL,
            titleEn = "Adding a Nuance",
            titleAr = "إضافة قيد على رأي",
            situationEn = "Someone says 'Short apps are always better than full courses.'",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "They're great for daily habits, though deep topics still need structured lessons.",
                    isCorrect = true,
                    toneTag = "Balanced",
                    feedbackAr = "صياغة B1+ ممتازة: فرّقت بين الاستخدام السريع والتأسيس العميق.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "Courses are dead forever.",
                    isCorrect = false,
                    toneTag = "Extreme",
                    feedbackAr = "تعميم مبالغ فيه يضعف النقاش.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "No comment.",
                    isCorrect = false,
                    toneTag = "Disengaged",
                    feedbackAr = "تقفيل للنقاش من غير إضافة.",
                ),
            ),
        ),
        ScenarioItem(
            id = "deb-3",
            category = DrillCategory.DEBATES,
            packId = ScenarioPack.VIP,
            toneGoal = ToneGoal.NATURAL,
            titleEn = "Resetting a Heated Topic",
            titleAr = "تهدئة نقاش محتدم",
            situationEn = "A discussion is turning personal and you want to bring it back to the main point.",
            options = listOf(
                ScenarioOption(
                    id = "a",
                    textEn = "Let's step back from who's right and focus on which option actually solves the problem.",
                    isCorrect = true,
                    toneTag = "Constructive",
                    feedbackAr = "قمة النضج في النقاش؛ نقل التركيز من الأشخاص للحل.",
                ),
                ScenarioOption(
                    id = "b",
                    textEn = "You always yell when you're losing.",
                    isCorrect = false,
                    toneTag = "Combative",
                    feedbackAr = "بيصعّد الخلاف أكتر.",
                ),
                ScenarioOption(
                    id = "c",
                    textEn = "Fine, you win, I'm out.",
                    isCorrect = false,
                    toneTag = "Abrupt",
                    feedbackAr = "ينهي الحوار من غير نتيجة.",
                ),
            ),
        ),
    )

    fun byId(id: String): ScenarioItem? = allScenarios.firstOrNull { it.id == id }

    fun unlockedScenarios(
        isVipUnlocked: Boolean,
        category: DrillCategory? = null,
    ): List<ScenarioItem> {
        return allScenarios.filter { scenario ->
            val packAllowed = !scenario.isVip || isVipUnlocked
            val categoryMatches = category == null || scenario.category == category
            packAllowed && categoryMatches
        }
    }
}
