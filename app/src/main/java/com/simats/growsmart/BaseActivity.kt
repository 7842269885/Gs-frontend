package com.simats.growsmart

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.simats.growsmart.data.repo.LocaleHelper
import com.simats.growsmart.data.repo.SessionManager

open class BaseActivity : AppCompatActivity() {

    override fun attachBaseContext(newBase: Context) {
        val sessionManager = SessionManager(newBase)
        val languageCode = sessionManager.getLanguage()
        val wrappedContext = LocaleHelper.wrap(newBase, languageCode)
        super.attachBaseContext(wrappedContext)
    }
}
