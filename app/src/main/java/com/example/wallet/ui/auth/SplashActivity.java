package com.example.wallet.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;

import com.example.wallet.R;
import com.example.wallet.security.SessionManager;
import com.example.wallet.ui.base.BaseActivity;
import com.example.wallet.ui.main.MainActivity;

public class SplashActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            if (sessionManager.isLoggedIn()) {
                // If logged in, require lock screen unlock
                sessionManager.setAppLocked(true);
                Intent intent = new Intent(SplashActivity.this, LockActivity.class);
                startActivity(intent);
            } else {
                Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
                startActivity(intent);
            }
            finish();
        }, 1200);
    }

    @Override
    protected boolean shouldCheckAutoLock() {
        return false;
    }
}
