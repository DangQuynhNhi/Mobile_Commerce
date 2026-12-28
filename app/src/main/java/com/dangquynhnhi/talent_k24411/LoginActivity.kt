package com.dangquynhnhi.talent_k24411

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.card.MaterialCardView
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout

class LoginActivity : AppCompatActivity() {

    private lateinit var logoBadge: View
    private lateinit var tvLoginTitle: View
    private lateinit var tvLoginSubtitle: View
    private lateinit var cardLogin: MaterialCardView
    private lateinit var tilUsername: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etUsername: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnLogin: MaterialButton
    private lateinit var btnClose: MaterialButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        bindViews()
        setupListeners()
        playEntranceAnimations()
    }

    private fun bindViews() {
        logoBadge = findViewById(R.id.logoBadge)
        tvLoginTitle = findViewById(R.id.tvLoginTitle)
        tvLoginSubtitle = findViewById(R.id.tvLoginSubtitle)
        cardLogin = findViewById(R.id.cardLogin)
        tilUsername = findViewById(R.id.tilUsername)
        tilPassword = findViewById(R.id.tilPassword)
        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnLogin = findViewById(R.id.btnLogin)
        btnClose = findViewById(R.id.btnClose)
    }

    private fun setupListeners() {
        btnLogin.setOnClickListener {
            animateButtonPress(it)
            attemptLogin()
        }

        btnClose.setOnClickListener {
            animateButtonPress(it)
            finish()
        }

        etPassword.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                attemptLogin()
                true
            } else {
                false
            }
        }
    }

    private fun playEntranceAnimations() {
        val density = resources.displayMetrics.density

        logoBadge.apply {
            alpha = 0f
            scaleX = 0.6f
            scaleY = 0.6f
            animate()
                .alpha(1f)
                .scaleX(1f)
                .scaleY(1f)
                .setDuration(450)
                .setInterpolator(OvershootInterpolator(1.3f))
                .start()
        }

        tvLoginTitle.apply {
            alpha = 0f
            translationY = -16f * density
            animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(100)
                .setDuration(400)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }

        tvLoginSubtitle.apply {
            alpha = 0f
            translationY = -12f * density
            animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(160)
                .setDuration(400)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }

        cardLogin.apply {
            alpha = 0f
            translationY = 40f * density
            animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(200)
                .setDuration(500)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }

    private fun attemptLogin() {
        tilUsername.error = null
        tilPassword.error = null

        val username = etUsername.text?.toString()?.trim().orEmpty()
        val password = etPassword.text?.toString()?.trim().orEmpty()

        var hasError = false
        if (username.isEmpty()) {
            tilUsername.error = getString(R.string.login_error_username)
            tilUsername.startAnimation(AnimationUtils.loadAnimation(this, R.anim.shake))
            hasError = true
        }
        if (password.isEmpty()) {
            tilPassword.error = getString(R.string.login_error_password)
            tilPassword.startAnimation(AnimationUtils.loadAnimation(this, R.anim.shake))
            hasError = true
        }

        if (hasError) return

        hideSoftKeyboard()
        Toast.makeText(
            this,
            getString(R.string.login_success_welcome, username),
            Toast.LENGTH_SHORT
        ).show()

        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    private fun animateButtonPress(view: View) {
        view.animate()
            .scaleX(0.96f)
            .scaleY(0.96f)
            .setDuration(80)
            .withEndAction {
                view.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
            }
            .start()
    }

    private fun hideSoftKeyboard() {
        currentFocus?.let { view ->
            val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
    }
}
