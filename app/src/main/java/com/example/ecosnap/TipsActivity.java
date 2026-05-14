package com.example.ecosnap;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class TipsActivity extends AppCompatActivity {

    private TextView btnStartScanning;
    private View navHome, navHistory, navTips;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_tips);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnStartScanning = findViewById(R.id.btnStartScanning);
        navHome = findViewById(R.id.navHome);
        navHistory = findViewById(R.id.navHistory);
        navTips = findViewById(R.id.navTips);

        btnStartScanning.setOnClickListener(v -> {
            Intent intent = new Intent(TipsActivity.this, ScanActivity.class);
            startActivity(intent);
        });

        navHome.setOnClickListener(v -> {
            Intent intent = new Intent(TipsActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        navHistory.setOnClickListener(v -> {
            Intent intent = new Intent(TipsActivity.this, HistoryActivity.class);
            startActivity(intent);
        });
    }
}