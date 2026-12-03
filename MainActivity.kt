package com.example.daily10tv

import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.Locale

class MainActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var streakManager: StreakManager
    private lateinit var todayWords: List<DailyWord>
    private var currentIndex = 0
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    private lateinit var tvHeaderTitle: TextView
    private lateinit var tvProgressBadge: TextView
    private lateinit var tvStreakBadge: TextView
    private lateinit var tvWordEn: TextView
    private lateinit var tvPhonetic: TextView
    private lateinit var tvMeaningAr: TextView
    private lateinit var tvExampleEn: TextView
    private lateinit var tvExampleAr: TextView
    private lateinit var btnPrev: Button
    private lateinit var btnSpeak: Button
    private lateinit var btnComplete: Button
    private lateinit var btnNext: Button
    private lateinit var wordSlotsContainer: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        streakManager = StreakManager(this)
        tts = TextToSpeech(this, this)

        bindViews()
        loadTodaySession()
        setupControls()
        renderAll()
        btnComplete.requestFocus()
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val result = tts?.setLanguage(Locale.US)
            ttsReady = result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED
        }
    }

    private fun bindViews() {
        tvHeaderTitle = findViewById(R.id.tvHeaderTitle)
        tvProgressBadge = findViewById(R.id.tvProgressBadge)
        tvStreakBadge = findViewById(R.id.tvStreakBadge)
        tvWordEn = findViewById(R.id.tvWordEn)
        tvPhonetic = findViewById(R.id.tvPhonetic)
        tvMeaningAr = findViewById(R.id.tvMeaningAr)
        tvExampleEn = findViewById(R.id.tvExampleEn)
        tvExampleAr = findViewById(R.id.tvExampleAr)
        btnPrev = findViewById(R.id.btnPrev)
        btnSpeak = findViewById(R.id.btnSpeak)
        btnComplete = findViewById(R.id.btnComplete)
        btnNext = findViewById(R.id.btnNext)
        wordSlotsContainer = findViewById(R.id.wordSlotsContainer)
    }

    private fun loadTodaySession() {
        val state = streakManager.refreshAndGetState()
        todayWords = WordRepository.getWordsForDay(state.dayPackNumber)
        currentIndex = 0
    }

    private fun setupControls() {
        btnPrev.setOnClickListener {
            if (todayWords.isNotEmpty()) {
                currentIndex = if (currentIndex - 1 < 0) todayWords.lastIndex else currentIndex - 1
                renderWordCard()
                renderSlots()
            }
        }

        btnNext.setOnClickListener {
            if (todayWords.isNotEmpty()) {
                currentIndex = (currentIndex + 1) % todayWords.size
                renderWordCard()
                renderSlots()
            }
        }

        btnSpeak.setOnClickListener {
            val word = todayWords.getOrNull(currentIndex) ?: return@setOnClickListener
            if (ttsReady) {
                tts?.speak("${word.word}. ${word.exampleEn}", TextToSpeech.QUEUE_FLUSH, null, "word_${word.id}")
            }
        }

        btnComplete.setOnClickListener {
            val word = todayWords.getOrNull(currentIndex) ?: return@setOnClickListener
            streakManager.toggleWordCompleted(word.id)
            renderAll()
        }
    }

    private fun renderAll() {
        val state = streakManager.refreshAndGetState()
        tvHeaderTitle.text = "Daily 10 TV • المجموعة ${state.dayPackNumber}"
        tvProgressBadge.text = "اليوم: ${state.completedTodayCount} / 10"
        val goalTag = if (state.goalReachedToday) " (اكتمل الهدف!)" else ""
        tvStreakBadge.text = "🔥 ستريك: ${state.currentStreak} يوم$goalTag"

        renderWordCard()
        renderSlots()
    }

    private fun renderWordCard() {
        val word = todayWords.getOrNull(currentIndex) ?: return
        val done = streakManager.isWordCompletedToday(word.id)

        tvWordEn.text = "${currentIndex + 1}. ${word.word}"
        tvPhonetic.text = word.phonetic
        tvMeaningAr.text = word.meaningAr
        tvExampleEn.text = word.exampleEn
        tvExampleAr.text = word.exampleAr

        btnComplete.text = if (done) "✓ تم حفظها (اضغط لإلغاء)" else "✓ تم حفظ الكلمة"
    }

    private fun renderSlots() {
        wordSlotsContainer.removeAllViews()
        todayWords.forEachIndexed { idx, item ->
            val done = streakManager.isWordCompletedToday(item.id)
            val isSelected = idx == currentIndex

            val slot = TextView(this).apply {
                text = "${idx + 1}. ${item.word}${if (done) " ✓" else ""}"
                textSize = 18f
                gravity = Gravity.CENTER
                isFocusable = true
                isFocusableInTouchMode = true
                setBackgroundResource(R.drawable.tv_focus_card)
                setPadding(24, 14, 24, 14)
                setTextColor(
                    when {
                        done -> 0xFF4ADE80.toInt()
                        isSelected -> 0xFF38BDF8.toInt()
                        else -> 0xFFE2E8F0.toInt()
                    }
                )
                setOnClickListener {
                    currentIndex = idx
                    renderWordCard()
                    renderSlots()
                }
            }

            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = 12
            }
            wordSlotsContainer.addView(slot, params)
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
