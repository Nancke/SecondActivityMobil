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

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class LoginUser extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button Login;

    private ImageView Back;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login_user);

        etEmail = findViewById(R.id.etLoginEmail);
        etPassword = findViewById(R.id.etLoginPassword);
        Login = findViewById(R.id.DoLogin);
        Back = findViewById(R.id.goback);

        Login.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                etEmail.setError("Email is required");
                return;
            }
            if (TextUtils.isEmpty(password)) {
                etPassword.setError("Password is required");
                return;
            }

            loginUser(email, password);
        });
        Back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(LoginUser.this, MainActivity.class);
                startActivity(intent);
            }
        });
    }

    private void loginUser(String email, String password) {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String usersJson = prefs.getString("users_list", "[]");


        try {
            JSONArray usersArray = new JSONArray(usersJson);

            for (int i = 0; i < usersArray.length(); i++) {
                JSONObject user = usersArray.getJSONObject(i);
                String savedEmail = user.optString("email");
                String savedPassword = user.optString("password");
                String savedName = user.optString("name");

                if (email.equalsIgnoreCase(savedEmail) && password.equals(savedPassword)) {
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("active_user_name", savedName);
                    editor.putString("active_user_email", savedEmail);
                    editor.putBoolean("is_logged_in", true);
                    editor.apply();

                    Toast.makeText(this, "Velkommen tilbage, " + savedName, Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(LoginUser.this, SecoundActivity.class);
                    startActivity(intent);
                    finish();
                    return;
                }
            }

            Toast.makeText(this, "Forkert email eller password", Toast.LENGTH_SHORT).show();

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Fejl ved læsning af brugere", Toast.LENGTH_SHORT).show(); //im so confussed it talks a lot about toast and tiramizu it works, and i somewhat get it.  but i know i wont rember any of this in a day or two
        }
    }
}