package com.example.saiyancontacts;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.widget.Button;
import android.widget.Toast;
import android.widget.ToggleButton;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class MainActivity extends AppCompatActivity {

    private TextInputLayout nameLayout, phoneLayout, emailLayout;
    private TextInputEditText nameInput, phoneInput, emailInput;
    private ToggleButton editToggle;
    private Button saveButton;

    private SharedPreferences prefs;
    private static final String PREFS_NAME = "SaiyanContactsPrefs";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Bind views
        nameLayout = findViewById(R.id.nameLayout);
        phoneLayout = findViewById(R.id.phoneLayout);
        emailLayout = findViewById(R.id.emailLayout);
        nameInput = findViewById(R.id.nameInput);
        phoneInput = findViewById(R.id.phoneInput);
        emailInput = findViewById(R.id.emailInput);
        editToggle = findViewById(R.id.editToggle);
        saveButton = findViewById(R.id.saveButton);

        prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        // Load saved contact info
        loadContact();

        // Toggle edit/view mode
        editToggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            nameInput.setEnabled(isChecked);
            phoneInput.setEnabled(isChecked);
            emailInput.setEnabled(isChecked);
        });

        // Real-time validation
        setupValidation();

        // Save button
        saveButton.setOnClickListener(v -> saveContact());
    }

    private void setupValidation() {
        nameInput.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) { validateName(); }
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        phoneInput.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) { validatePhone(); }
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });

        emailInput.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) { validateEmail(); }
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
        });
    }

    private boolean validateName() {
        String name = nameInput.getText().toString().trim();
        if (name.isEmpty() || !name.matches("[a-zA-Z ]+")) {
            nameLayout.setError("Name must contain only letters");
            return false;
        } else {
            nameLayout.setError(null);
            return true;
        }
    }

    private boolean validatePhone() {
        String phone = phoneInput.getText().toString().trim();
        if (!phone.matches("\\d{10}")) { // Example: 10-digit number
            phoneLayout.setError("Enter a valid 10-digit phone number");
            return false;
        } else {
            phoneLayout.setError(null);
            return true;
        }
    }

    private boolean validateEmail() {
        String email = emailInput.getText().toString().trim();
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailLayout.setError("Enter a valid email");
            return false;
        } else {
            emailLayout.setError(null);
            return true;
        }
    }

    private void saveContact() {
        boolean isNameValid = validateName();
        boolean isPhoneValid = validatePhone();
        boolean isEmailValid = validateEmail();

        if (isNameValid && isPhoneValid && isEmailValid) {
            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("name", nameInput.getText().toString().trim());
            editor.putString("phone", phoneInput.getText().toString().trim());
            editor.putString("email", emailInput.getText().toString().trim());
            editor.apply();
            Toast.makeText(this, "Contact saved successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Please fix validation errors", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadContact() {
        nameInput.setText(prefs.getString("name", ""));
        phoneInput.setText(prefs.getString("phone", ""));
        emailInput.setText(prefs.getString("email", ""));
        // Default to view mode
        editToggle.setChecked(false);
        nameInput.setEnabled(false);
        phoneInput.setEnabled(false);
        emailInput.setEnabled(false);
    }
}
