package com.example.wallet.ui.base;

import android.content.Intent;
import android.os.Bundle;
import android.view.WindowManager;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.wallet.security.SessionManager;
import com.example.wallet.ui.auth.LockActivity;

public abstract class BaseActivity extends AppCompatActivity {

    protected SessionManager sessionManager;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        // Security requirement: Set FLAG_SECURE on activities to block screenshots and screen recording
        getWindow().setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE
        );
        sessionManager = SessionManager.getInstance(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (shouldCheckAutoLock()) {
            if (sessionManager.isLoggedIn()) {
                if (sessionManager.isAppLocked() || sessionManager.isTimedOut()) {
                    sessionManager.setAppLocked(true);
                    Intent intent = new Intent(this, LockActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                } else {
                    sessionManager.updateLastActiveTime();
                }
            }
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (sessionManager != null && sessionManager.isLoggedIn()) {
            sessionManager.updateLastActiveTime();
        }
    }

    protected boolean shouldCheckAutoLock() {
        return !(this instanceof LockActivity);
    }
}
