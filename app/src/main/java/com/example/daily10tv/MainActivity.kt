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
        tvExampleAr = findViewBy
