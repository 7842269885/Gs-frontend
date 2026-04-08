package com.simats.growsmart

import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.button.MaterialButton
import com.simats.growsmart.OnboardingAdapter
import com.simats.growsmart.OnboardingItem

class OnboardingActivity : AppCompatActivity() {

    private lateinit var onboardingAdapter: OnboardingAdapter
    private lateinit var layoutIndicators: LinearLayout
    private lateinit var viewPager: ViewPager2
    private lateinit var btnNext: MaterialButton
    private lateinit var tvSkip: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding)

        layoutIndicators = findViewById(R.id.layout_indicators)
        viewPager = findViewById(R.id.viewPager)
        btnNext = findViewById(R.id.btn_next)
        tvSkip = findViewById(R.id.tv_skip)

        setupOnboardingItems()
        setupIndicators()
        setCurrentIndicator(0)

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                setCurrentIndicator(position)
                if (position == onboardingAdapter.itemCount - 1) {
                    btnNext.text = "Get Started"
                    btnNext.icon = null
                } else {
                    btnNext.text = "Next"
                    btnNext.icon = ContextCompat.getDrawable(this@OnboardingActivity, R.drawable.ic_arrow_right)
                }
            }
        })

        btnNext.setOnClickListener {
            if (viewPager.currentItem + 1 < onboardingAdapter.itemCount) {
                viewPager.currentItem += 1
            } else {
                navigateToMain()
            }
        }

        tvSkip.setOnClickListener {
            navigateToMain()
        }
    }

    private fun setupOnboardingItems() {
        val onboardingItems = listOf(
            OnboardingItem(
                imageResId = R.drawable.ic_plant_sprout,
                title = "Smart Gardening",
                description = "Get AI-powered seed recommendations tailored to your location, soil type, and growing conditions"
            ),
            OnboardingItem(
                imageResId = R.drawable.ic_plant_sprout, // Reusing same asset since 2nd wasn't specific
                title = "Weather Tracking",
                description = "Monitor real-time weather conditions and receive hyper-localized alerts protecting your harvest"
            ),
            OnboardingItem(
                imageResId = R.drawable.ic_plant_sprout,
                title = "Expert Advisory",
                description = "Connect with horticulture specialists to solve disease outbreaks and maximize your garden's yield"
            )
        )

        onboardingAdapter = OnboardingAdapter(onboardingItems)
        viewPager.adapter = onboardingAdapter
    }

    private fun setupIndicators() {
        val indicators = arrayOfNulls<ImageView>(onboardingAdapter.itemCount)
        val layoutParams: LinearLayout.LayoutParams = LinearLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT)
        layoutParams.setMargins(8, 0, 8, 0)

        for (i in indicators.indices) {
            indicators[i] = ImageView(applicationContext)
            indicators[i].apply {
                this?.setImageDrawable(ContextCompat.getDrawable(applicationContext, R.drawable.ic_dot_inactive))
                this?.layoutParams = layoutParams
            }
            layoutIndicators.addView(indicators[i])
        }
    }

    private fun setCurrentIndicator(index: Int) {
        val childCount = layoutIndicators.childCount
        for (i in 0 until childCount) {
            val imageView = layoutIndicators.getChildAt(i) as ImageView
            if (i == index) {
                imageView.setImageDrawable(ContextCompat.getDrawable(applicationContext, R.drawable.ic_dot_active))
            } else {
                imageView.setImageDrawable(ContextCompat.getDrawable(applicationContext, R.drawable.ic_dot_inactive))
            }
        }
    }

    private fun navigateToMain() {
        startActivity(Intent(applicationContext, LoginActivity::class.java))
        finish()
    }
}
