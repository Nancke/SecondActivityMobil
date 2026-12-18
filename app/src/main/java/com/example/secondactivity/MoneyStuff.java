package com.example.secondactivity;

import static android.telephony.PhoneNumberUtils.formatNumber;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;


public class MoneyStuff extends AppCompatActivity {

    private SharedPreferences prefs;
    private static final String PREFS_NAME = "MoneyPrefs";
    private static final String KEY_ITEMS = "saved_money_items";
    private static final String USER_PREFS_NAME = "UserPrefs";
    private String activeEmail = "";
    @Override
    protected void onCreate(Bundle savedInstanceState)
    {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_money_stuff);

        prefs = getSharedPreferences("", MODE_PRIVATE);

        SharedPreferences userPrefs = getSharedPreferences(USER_PREFS_NAME, MODE_PRIVATE);
        activeEmail = userPrefs.getString("active_user_email", "").trim().toLowerCase();

        ImageView back = findViewById(R.id.goback);
        // forbinder knappen til sin id
        Button Send = findViewById(R.id.Send);
        Button Request = findViewById(R.id.Request);
        TextView SendResult = findViewById(R.id.ResultSend);//dont realy get  used anymore but it bugged if deleted so just keep
        TextView RequestResult = findViewById(R.id.ResultRequest); //dont realy get  used anymore but it bugged if deleted so just keep
        LinearLayout linearlayout = findViewById(R.id.Lineargroup);

        loadSavedEntries(linearlayout);


            Send.setOnClickListener(v -> {
                if (!hasCardInfo()) {
                    showMissingCardDialog();
                    return;
                }
                AlertDialog.Builder builder = new AlertDialog.Builder(MoneyStuff.this);
                builder.setTitle("Send");

                final EditText input = new EditText(MoneyStuff.this);
                input.setHint("Enter amount");
                input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                builder.setView(input);



                builder.setPositiveButton("Confirm", (dialog, which) -> {
                    String amount = input.getText().toString();
                    if (amount.isEmpty()) return;

                    if (!isOnline()) {
                        android.widget.Toast.makeText(MoneyStuff.this, "No internet connection", android.widget.Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String entryText = "sent:" + amount + "kr";
                    addEntryView(linearlayout, entryText);
                    saveEntry(entryText);

                    // ændre på TextView for og vise det rigtige svar

                    showMoneyNotification("Money Sent", "You sent " + amount + " kr");
                    //faktisk viser hvor mange penge man requester med en notification
                    dialog.dismiss();
                });
                builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());

                //pop-op
                builder.show();

        });


        back.setOnClickListener(view -> {
            Intent intent = new Intent(MoneyStuff.this, SecoundActivity.class);
            startActivity(intent);
        });



        Request.setOnClickListener(v -> {
                    if (!hasCardInfo()) {
                        showMissingCardDialog();
                        return;
                    }

                AlertDialog.Builder builder = new AlertDialog.Builder(MoneyStuff.this);
                builder.setTitle("Request");
                final EditText input = new EditText(MoneyStuff.this);
                input.setHint("Enter amount");
                input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                builder.setView(input);

                builder.setPositiveButton("Confirm", (dialog, which) -> {
                    String amount = input.getText().toString();
                    if (amount.isEmpty()) return;

                    if (!isOnline()) {
                        android.widget.Toast.makeText(MoneyStuff.this, "No internet connection", android.widget.Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String entryText = "Requested:" + amount + "kr";
                    addEntryView(linearlayout, entryText);
                    saveEntry(entryText);

                    //ændre på TextView for og vise det rigtige svar

                    showMoneyNotification("Money Requested", "You requested " + amount + " kr");
                    //faktisk viser hvor mange penge man requester med en notification
                    dialog.dismiss();
                });
                builder.setNegativeButton("Cancel", (dialog, which) -> dialog.cancel());


                //pop-op
                builder.show();


        });
    }
    @Override
    protected void onResume() {
        super.onResume();
        SharedPreferences userPrefs = getSharedPreferences(USER_PREFS_NAME, MODE_PRIVATE);
        activeEmail = userPrefs.getString("active_user_email", "").trim().toLowerCase();
        LinearLayout linearlayout = findViewById(R.id.Lineargroup);
        if (linearlayout != null) {
            loadSavedEntries(linearlayout);
        }
    }

    private void showMissingCardDialog() {
        new AlertDialog.Builder(MoneyStuff.this)
                .setTitle("Card info required")
                .setMessage("Please fill out your card info in Edit User before sending or requesting money.")
                .setPositiveButton("Edit User", (dialog, which) -> {
                    Intent intent = new Intent(MoneyStuff.this, EditUser.class);
                    startActivity(intent);
                })
                .setNegativeButton("Cancel", null)
                .show();
    }//added i stedet for tidligere code til info om kort mangler. plus en direkte knap til og ændre det

    private boolean hasCardInfo() {
        if (activeEmail.isEmpty()) {
            return false;
        } // det burde ikke være muligt ikke og have en mail men better safe than sorry

        SharedPreferences userPrefs = getSharedPreferences(USER_PREFS_NAME, MODE_PRIVATE);
        String usersJson = userPrefs.getString("users_list", "[]");
        //tager fra listen af user der blevet lavet i "create user" i stedet for bare kun random users
        try {
            JSONArray usersArray = new JSONArray(usersJson);
            for (int i = 0; i < usersArray.length(); i++) {
                JSONObject user = usersArray.getJSONObject(i);
                String email = user.optString("email", "").trim().toLowerCase(); // bare for og gøre det lidt mere smooth
                if (activeEmail.equals(email)) {
                    String card = user.optString("card_info", "").trim();
                    return !card.isEmpty();
                }
            }
        } catch (JSONException e) {
            e.printStackTrace(); //stadigt lidt usikker med den her men den kode jeg fandt til referance hade det, og løb ind i problmere ved og fjerne det
        }
        return false;
    }

    private String getUserItemsKey() {
        return activeEmail.isEmpty() ? KEY_ITEMS : KEY_ITEMS + "_" + activeEmail;
    }//så det faktisk er unikt for folk ders sende og request historik

    private void addEntryView(LinearLayout linearlayout, String text) {
        TextView textView = new TextView(MoneyStuff.this);
        textView.setText(text);
        styletextview(textView);
        linearlayout.addView(textView);
    }

    private void saveEntry(String entryText) {
        String key = getUserItemsKey();
        String existing = prefs.getString(key, "MoneyTrack");
        String updated = existing.isEmpty() ? entryText : existing + ";;" + entryText;
        prefs.edit().putString(key, updated).apply();
    }

    private void loadSavedEntries(LinearLayout linearlayout) {
        linearlayout.removeAllViews();
        String saved = prefs.getString(getUserItemsKey(), "");
        if (!saved.isEmpty()) {
            String[] items = saved.split(";;");
            for (String item : items) {
                addEntryView(linearlayout, item);
            }
        }
    }

    private void showMoneyNotification(String title, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, "messages")
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
            notificationManager.notify((int) System.currentTimeMillis(), builder.build());
        }
    }

    void styletextview(TextView view) {
        view.setTextSize(16f);
        view.setPadding(0, 5, 0, 5);
    }

    private boolean isOnline() {
        android.net.ConnectivityManager cm = (android.net.ConnectivityManager)
                getSystemService(android.content.Context.CONNECTIVITY_SERVICE);
        if (cm == null) return false;

        android.net.Network active = cm.getActiveNetwork();
        if (active != null) {
            android.net.NetworkCapabilities caps = cm.getNetworkCapabilities(active);
            if (caps != null && caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                return true;
            }
        }

        for (android.net.Network net : cm.getAllNetworks()) {
            android.net.NetworkCapabilities caps = cm.getNetworkCapabilities(net);
            if (caps != null && caps.hasCapability(android.net.NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
                return true;
            }
        }
        return false;
    }
}