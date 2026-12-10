package com.example.wallet.ui.main;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import com.example.wallet.R;
import com.example.wallet.ui.base.BaseActivity;
import com.example.wallet.ui.generator.PasswordGeneratorFragment;
import com.example.wallet.ui.settings.SettingsFragment;
import com.example.wallet.ui.vault.HomeFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);

        if (savedInstanceState == null) {
            loadFragment(new HomeFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_vault) {
                loadFragment(new HomeFragment());
                return true;
            } else if (id == R.id.nav_generator) {
                loadFragment(new PasswordGeneratorFragment());
                return true;
            } else if (id == R.id.nav_settings) {
                loadFragment(new SettingsFragment());
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment) {
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, fragment)
                .commit();
    }
}
