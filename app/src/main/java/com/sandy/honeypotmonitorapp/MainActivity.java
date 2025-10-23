package com.sandy.honeypotmonitorapp;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;


import com.google.firebase.database.ChildEventListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class MainActivity extends AppCompatActivity {
    private static final String TAG = "MainActivity";
    private static final String CHANNEL_ID = "honeypot_alerts_channel";

    private TextView tvProfile, tvLastAlert;
    private Button btnMorph;
    private RecyclerView rvLogs;
    private LogAdapter adapter;

    private DatabaseReference logsRef;
    private DatabaseReference alertsRef;
    private DatabaseReference commandsRef;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        tvProfile = findViewById(R.id.tv_profile);
        tvLastAlert = findViewById(R.id.tv_last_alert);
        btnMorph = findViewById(R.id.btn_morph);
        rvLogs = findViewById(R.id.rv_logs);

        adapter = new LogAdapter();
        rvLogs.setLayoutManager(new LinearLayoutManager(this));
        rvLogs.setAdapter(adapter);

        // Firebase refs
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        // No path specified here; your DB root is configured by google-services.json
        logsRef = database.getReference("honeypot_logs");
        alertsRef = database.getReference("honeypot_alerts");
        commandsRef = database.getReference("commands");

        createNotificationChannel();

        // Listen for new logs
        logsRef.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, String prevChildKey) {
                try {
                    HoneypotLog log = snapshot.getValue(HoneypotLog.class);
                    if (log != null) {
                        adapter.addItem(log);
                        // update profile text if present
                        if (log.profile != null) tvProfile.setText(log.profile);
                    }
                } catch (Exception ex) {
                    Log.w(TAG, "log parse failed", ex);
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, String prevChildKey) {
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, String prevChildKey) {
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.w(TAG, "logsRef cancelled: " + error);
            }
        });

        // Listen for alerts and show notification
        alertsRef.addChildEventListener(new ChildEventListener() {
            @Override
            public void onChildAdded(@NonNull DataSnapshot snapshot, String prevChildKey) {
                try {
                    String msg = "";
                    if (snapshot.child("message").exists())
                        msg = snapshot.child("message").getValue(String.class);
                    else if (snapshot.child("alert").exists())
                        msg = snapshot.child("alert").getValue(String.class);
                    else msg = snapshot.toString();
                    tvLastAlert.setText(msg);
                    showLocalNotification("Honeypot Alert", msg);
                    Toast.makeText(MainActivity.this, "Alert: " + msg, Toast.LENGTH_SHORT).show();
                } catch (Exception ex) {
                    Log.w(TAG, "alert parse failed", ex);
                }
            }

            @Override
            public void onChildChanged(@NonNull DataSnapshot snapshot, String prevChildKey) {
            }

            @Override
            public void onChildRemoved(@NonNull DataSnapshot snapshot) {
            }

            @Override
            public void onChildMoved(@NonNull DataSnapshot snapshot, String prevChildKey) {
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Log.w(TAG, "alertsRef cancelled: " + error);
            }
        });

        // Morph button writes a command under /commands/morph
        btnMorph.setOnClickListener(v -> {
            long ts = System.currentTimeMillis() / 1000L;
            // write a small object; ESP should watch for this and act
            commandsRef.child("morph").setValue(ts)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(MainActivity.this, "Morph command sent", Toast.LENGTH_SHORT).show();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(MainActivity.this, "Failed to send morph: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });
        });
    }

    private void showLocalNotification(String title, String message) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManagerCompat manager = NotificationManagerCompat.from(this);
        if (ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            // TODO: Consider calling
            //    ActivityCompat#requestPermissions
            // here to request the missing permissions, and then overriding
            //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
            //                                          int[] grantResults)
            // to handle the case where the user grants the permission. See the documentation
            // for ActivityCompat#requestPermissions for more details.
            return;
        }
        manager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void createNotificationChannel(){
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            CharSequence name = "Honeypot Alerts";
            String description = "Notifications for honeypot alerts";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID,name,importance);
            channel.setDescription(description);
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(channel);
        }
    }
}
