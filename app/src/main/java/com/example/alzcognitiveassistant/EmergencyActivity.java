package com.example.alzcognitiveassistant;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.telephony.SmsManager;
import android.widget.Button;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.RequiresPermission;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import android.annotation.SuppressLint;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.tasks.CancellationTokenSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EmergencyActivity extends AppCompatActivity {

    private Button sendLocationBtn, callCaregiverBtn;
    private FusedLocationProviderClient fused;
    // TODO: put the real caregiver number here (country code optional, no spaces)
    private static final String CAREGIVER_NUMBER = "9999999999";

    private final ActivityResultLauncher<String[]> permLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(),
                    (Map<String, Boolean> result) -> {
                        if (hasAllRequiredPermissions()) {
                            getLocationAndSendSms();
                        } else {
                            Toast.makeText(this, "Permissions denied. Cannot send location.", Toast.LENGTH_LONG).show();
                        }
                    });

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency); // make sure this layout exists

        sendLocationBtn  = findViewById(R.id.sendLocationBtn);
        callCaregiverBtn = findViewById(R.id.callCaregiverBtn);

        fused = LocationServices.getFusedLocationProviderClient(this);

        sendLocationBtn.setOnClickListener(v -> {
            if (hasAllRequiredPermissions()) {
                if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED || ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                getLocationAndSendSms();
            } else {
                requestRequiredPermissions();
            }
        });

        callCaregiverBtn.setOnClickListener(v -> {
            Intent dial = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + CAREGIVER_NUMBER));
            startActivity(dial);
        });
    }

    private boolean hasAllRequiredPermissions() {
        String[] req = getRequiredPermissions();
        for (String p : req) {
            if (ContextCompat.checkSelfPermission(this, p) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    private String[] getRequiredPermissions() {
        List<String> list = new ArrayList<>();
        list.add(Manifest.permission.ACCESS_FINE_LOCATION);
        list.add(Manifest.permission.ACCESS_COARSE_LOCATION);
        list.add(Manifest.permission.SEND_SMS);
        if (Build.VERSION.SDK_INT >= 33) {
            list.add(Manifest.permission.POST_NOTIFICATIONS);
        }
        return list.toArray(new String[0]);
    }

    private void requestRequiredPermissions() {
        permLauncher.launch(getRequiredPermissions());
    }

    @SuppressLint("MissingPermission") // safe because we guard below
    private void getLocationAndSendSms() {
        // 🔒 Local guard to satisfy Lint and prevent SecurityException
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestRequiredPermissions();  // your launcher that asks the user
            return;                        // stop; we'll retry after grant
        }

        // now it's safe to call the fused location API
        CancellationTokenSource cts = new CancellationTokenSource();

        // If you're using LocationRequest constants (no Priority import):
        fused.getCurrentLocation(LocationRequest.PRIORITY_HIGH_ACCURACY, cts.getToken())
                .addOnSuccessListener(loc -> {
                    if (loc != null) {
                        sendSmsWithLocation(loc);
                    } else {
                        fused.getLastLocation()
                                .addOnSuccessListener(last -> {
                                    if (last != null) sendSmsWithLocation(last);
                                    else Toast.makeText(this, "Unable to get location. Turn on GPS.", Toast.LENGTH_LONG).show();
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Location error: " + e.getMessage(), Toast.LENGTH_LONG).show());
                    }
                })
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Location error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }




    private void sendSmsWithLocation(@NonNull Location loc) {
        String lat = String.format("%.6f", loc.getLatitude());
        String lon = String.format("%.6f", loc.getLongitude());
        String mapsLink = "https://maps.google.com/?q=" + lat + "," + lon;
        String msg = "EMERGENCY! My current location: " + lat + "," + lon + " " + mapsLink;

        try {
            SmsManager sms = SmsManager.getDefault();
            sms.sendTextMessage(CAREGIVER_NUMBER, null, msg, null, null);
            Toast.makeText(this, "Location sent via SMS.", Toast.LENGTH_LONG).show();
        } catch (SecurityException se) {
            Toast.makeText(this, "SMS permission missing.", Toast.LENGTH_LONG).show();
        } catch (Exception ex) {
            Toast.makeText(this, "Failed to send SMS: " + ex.getMessage(), Toast.LENGTH_LONG).show();
}
}
}
