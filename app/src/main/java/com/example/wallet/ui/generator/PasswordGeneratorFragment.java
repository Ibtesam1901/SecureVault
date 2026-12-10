package com.example.wallet.ui.generator;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.wallet.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.slider.Slider;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PasswordGeneratorFragment extends Fragment {

    private static final String UPPERCASE = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
    private static final String LOWERCASE = "abcdefghijklmnopqrstuvwxyz";
    private static final String NUMBERS = "0123456789";
    private static final String SYMBOLS = "!@#$%^&*()_+-=[]{}|;:,.<>?";

    private TextView tvGeneratedPassword;
    private TextView tvLengthValue;
    private Slider sliderLength;
    private MaterialSwitch switchUppercase;
    private MaterialSwitch switchLowercase;
    private MaterialSwitch switchNumbers;
    private MaterialSwitch switchSymbols;
    private MaterialButton btnCopy;
    private MaterialButton btnGenerate;

    private final SecureRandom random = new SecureRandom();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_password_generator, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        tvGeneratedPassword = view.findViewById(R.id.tv_generated_password);
        tvLengthValue = view.findViewById(R.id.tv_length_value);
        sliderLength = view.findViewById(R.id.slider_length);
        switchUppercase = view.findViewById(R.id.switch_uppercase);
        switchLowercase = view.findViewById(R.id.switch_lowercase);
        switchNumbers = view.findViewById(R.id.switch_numbers);
        switchSymbols = view.findViewById(R.id.switch_symbols);
        btnCopy = view.findViewById(R.id.btn_copy_password);
        btnGenerate = view.findViewById(R.id.btn_generate);

        sliderLength.addOnChangeListener((slider, value, fromUser) -> {
            int length = (int) value;
            tvLengthValue.setText(String.valueOf(length));
            generatePassword();
        });

        View.OnClickListener switchListener = v -> generatePassword();
        switchUppercase.setOnClickListener(switchListener);
        switchLowercase.setOnClickListener(switchListener);
        switchNumbers.setOnClickListener(switchListener);
        switchSymbols.setOnClickListener(switchListener);

        btnGenerate.setOnClickListener(v -> generatePassword());

        btnCopy.setOnClickListener(v -> {
            String password = tvGeneratedPassword.getText().toString();
            if (!password.isEmpty()) {
                ClipboardManager clipboard = (ClipboardManager) requireContext().getSystemService(Context.CLIPBOARD_SERVICE);
                ClipData clip = ClipData.newPlainText("SecureVault Password", password);
                if (clipboard != null) {
                    clipboard.setPrimaryClip(clip);
                    Toast.makeText(getContext(), "Password copied to clipboard!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        generatePassword();
    }

    private void generatePassword() {
        int length = (int) sliderLength.getValue();
        boolean useUpper = switchUppercase.isChecked();
        boolean useLower = switchLowercase.isChecked();
        boolean useNums = switchNumbers.isChecked();
        boolean useSyms = switchSymbols.isChecked();

        if (!useUpper && !useLower && !useNums && !useSyms) {
            Toast.makeText(getContext(), "Please select at least one character set.", Toast.LENGTH_SHORT).show();
            tvGeneratedPassword.setText("");
            return;
        }

        StringBuilder charPool = new StringBuilder();
        List<Character> passwordChars = new ArrayList<>();

        if (useUpper) {
            charPool.append(UPPERCASE);
            passwordChars.add(UPPERCASE.charAt(random.nextInt(UPPERCASE.length())));
        }
        if (useLower) {
            charPool.append(LOWERCASE);
            passwordChars.add(LOWERCASE.charAt(random.nextInt(LOWERCASE.length())));
        }
        if (useNums) {
            charPool.append(NUMBERS);
            passwordChars.add(NUMBERS.charAt(random.nextInt(NUMBERS.length())));
        }
        if (useSyms) {
            charPool.append(SYMBOLS);
            passwordChars.add(SYMBOLS.charAt(random.nextInt(SYMBOLS.length())));
        }

        String pool = charPool.toString();
        while (passwordChars.size() < length) {
            passwordChars.add(pool.charAt(random.nextInt(pool.length())));
        }

        Collections.shuffle(passwordChars, random);

        StringBuilder result = new StringBuilder();
        for (char c : passwordChars) {
            result.append(c);
        }

        tvGeneratedPassword.setText(result.toString());
    }
}
