package com.example.secondactivity;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class EditUser extends AppCompatActivity {

    private EditText etNewName, etNewPassword, CardInfo;
    private Button SaveChanges;
    private String activeEmail;
    private JSONArray usersArray;// den her og den under er det "nye" added for faktisk og kunne få user til og virke med card info i stedet for testeren der var før
    private int activeUserIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_user);

        etNewName = findViewById(R.id.etNewName);
        etNewPassword = findViewById(R.id.etNewPassword);
        SaveChanges = findViewById(R.id.SaveChanges);
        CardInfo = findViewById(R.id.CardInfo);

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        activeEmail = prefs.getString("active_user_email", "");
        String usersJson = prefs.getString("users_list", "[]");


        if (activeEmail.isEmpty()) {
            Toast.makeText(this, "no user found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        try {
            usersArray = new JSONArray(usersJson);

            for (int i = 0; i < usersArray.length(); i++) {
                JSONObject user = usersArray.getJSONObject(i);
                if (activeEmail.equalsIgnoreCase(user.optString("email"))) {
                    activeUserIndex = i;
                    etNewName.setText(user.optString("name", ""));
                    CardInfo.setText(user.optString("card_info", ""));
                    break;
                }
            }
        } catch (JSONException e) {
            e.printStackTrace();
            usersArray = new JSONArray();
        }
            SaveChanges.setOnClickListener(v -> {
                String updatedName = etNewName.getText().toString().trim();
                String updatedPassword = etNewPassword.getText().toString().trim();
                String updatedCard = CardInfo.getText().toString().trim();

                if (!updatedPassword.isEmpty() && updatedPassword.length() < 6) {
                    etNewPassword.setError("Password must be at least 6 characters");
                    return;
                }
                if (activeUserIndex < 0 || activeUserIndex >= usersArray.length()) {
                    Toast.makeText(this, "Kunne ikke gemme ændringer", Toast.LENGTH_SHORT).show();
                    return;
                }

                try {
                    JSONObject user = usersArray.getJSONObject(activeUserIndex);

                    if (!updatedName.isEmpty()) {
                        user.put("name", updatedName);
                    }

                    if (!updatedPassword.isEmpty()) {
                        user.put("password", updatedPassword);
                    }

                    if (!updatedCard.isEmpty()) {
                        user.put("card_info", updatedCard);
                    } else {
                        user.remove("card_info");
                    }

                    usersArray.put(activeUserIndex, user);

                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("users_list", usersArray.toString());
                    if (!updatedName.isEmpty()) {
                        editor.putString("active_user_name", updatedName);
                    }
                    editor.apply();

                    Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
                    finish();
                } catch (JSONException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Fejl ved opdatering", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }





