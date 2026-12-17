package com.example.secondactivity;



import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class CreateUser extends AppCompatActivity {

    private EditText etNavn, enMail, etPassword, etKort;
    private Button RegisterBruger;

    private ImageView Back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_user); //måden du linker xml til koden, bruger du ikke den fucker det lidt

        etNavn=findViewById(R.id.etName); //link Det til hvad det er. skal gøres med alle komponenter
        enMail=findViewById(R.id.enMail);
        etPassword=findViewById(R.id.etPassword);
        Back = findViewById(R.id.goback);

        RegisterBruger=findViewById(R.id.Register);

        RegisterBruger.setOnClickListener(v ->
        {
            String name = etNavn.getText().toString().trim();
            String email = enMail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            if (TextUtils.isEmpty(name)) {
                etNavn.setError("Name is required");
                return;
            }
            if (TextUtils.isEmpty(email)) {
                enMail.setError("Email is required");
                return;
            }
            if (password.length() < 6) {
                etPassword.setError("Password must be at least 6 characters");
                return;
            }
            if (password.length() < 6) {
                etKort.setError("Password must be at least 6 characters");
                return;
            }

            // Input is valid: sender data til database
            registerUser(name, email, password);
        });
        Back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(CreateUser.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }


    private void registerUser(String name, String email, String password) {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String usersJson = prefs.getString("users_list", "[]");

        try {
            JSONArray usersArray = new JSONArray(usersJson);

            // Tjek om mailen allerede findes
            for (int i = 0; i < usersArray.length(); i++) {
                JSONObject existingUser = usersArray.getJSONObject(i);
                if (email.equalsIgnoreCase(existingUser.optString("email"))) {
                    enMail.setError("Email is already registered");
                    return;
                }
            }

            // Opret ny bruger og gem i listen
            JSONObject newUser = new JSONObject();
            newUser.put("name", name);
            newUser.put("email", email);
            newUser.put("password", password);
            usersArray.put(newUser);

            SharedPreferences.Editor editor = prefs.edit();
            editor.putString("users_list", usersArray.toString());
            editor.putString("active_user_name", name);
            editor.putString("active_user_email", email);
            editor.putBoolean("is_logged_in", true);
            editor.apply();

            Toast.makeText(this, "Bruger oprettet!", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(CreateUser.this, SecoundActivity.class);
            startActivity(intent);
            finish();

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Kunne ikke gemme bruger", Toast.LENGTH_SHORT).show();
        }
    }
}
