package com.example.ecosnap;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private View navHome, navTips;
    private TextView tvTotalScans, tvEcoPoints, tvEmptyHistory, btnClearHistory;
    private LinearLayout historyListLayout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_history);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        navHome = findViewById(R.id.navHome);
        navTips = findViewById(R.id.navTips);

        tvTotalScans = findViewById(R.id.tvTotalScans);
        tvEcoPoints = findViewById(R.id.tvEcoPoints);
        tvEmptyHistory = findViewById(R.id.tvEmptyHistory);
        btnClearHistory = findViewById(R.id.btnClearHistory);
        historyListLayout = findViewById(R.id.historyListLayout);

        navHome.setOnClickListener(v -> {
            Intent intent = new Intent(HistoryActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        navTips.setOnClickListener(v -> {
            Intent intent = new Intent(HistoryActivity.this, TipsActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        });

        btnClearHistory.setOnClickListener(v -> {
            HistoryStorage.clearHistory(this);
            loadHistory();
        });

        loadHistory();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHistory();
    }

    private void loadHistory() {
        historyListLayout.removeAllViews();

        JSONArray historyArray = HistoryStorage.getHistory(this);

        int totalScans = historyArray.length();
        int ecoPoints = totalScans * 5;

        tvTotalScans.setText(String.valueOf(totalScans));
        tvEcoPoints.setText(String.valueOf(ecoPoints));

        if (totalScans == 0) {
            tvEmptyHistory.setVisibility(View.VISIBLE);
            btnClearHistory.setVisibility(View.GONE);
            return;
        }

        tvEmptyHistory.setVisibility(View.GONE);
        btnClearHistory.setVisibility(View.VISIBLE);

        for (int i = historyArray.length() - 1; i >= 0; i--) {
            try {
                JSONObject item = historyArray.getJSONObject(i);

                String imagePath = item.optString("imagePath", "");
                String category = item.optString("category", "Unknown");
                String confidence = item.optString("confidence", "0%");
                long time = item.optLong("time", System.currentTimeMillis());

                View historyCard = createHistoryCard(imagePath, category, confidence, time);
                historyListLayout.addView(historyCard);

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private View createHistoryCard(String imagePath, String category, String confidence, long time) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setGravity(android.view.Gravity.CENTER_VERTICAL);
        card.setPadding(dp(24), dp(18), dp(24), dp(18));
        card.setBackgroundResource(R.drawable.card_white);

        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(120)
        );
        cardParams.setMargins(0, dp(18), 0, 0);
        card.setLayoutParams(cardParams);

        ImageView imageView = new ImageView(this);
        LinearLayout.LayoutParams imageParams = new LinearLayout.LayoutParams(dp(86), dp(86));
        imageView.setLayoutParams(imageParams);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);

        Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
        if (bitmap != null) {
            imageView.setImageBitmap(bitmap);
        } else {
            imageView.setImageResource(R.drawable.ic_launcher_foreground);
        }

        LinearLayout textLayout = new LinearLayout(this);
        textLayout.setOrientation(LinearLayout.VERTICAL);
        textLayout.setGravity(android.view.Gravity.CENTER_VERTICAL);
        textLayout.setPadding(dp(22), 0, 0, 0);

        LinearLayout.LayoutParams textParams = new LinearLayout.LayoutParams(
                0,
                LinearLayout.LayoutParams.MATCH_PARENT,
                1
        );
        textLayout.setLayoutParams(textParams);

        TextView title = new TextView(this);
        title.setText(category);
        title.setTextColor(android.graphics.Color.parseColor("#111111"));
        title.setTextSize(21);
        title.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView dateText = new TextView(this);
        dateText.setText(formatTime(time));
        dateText.setTextColor(android.graphics.Color.parseColor("#607468"));
        dateText.setTextSize(15);

        TextView confidenceText = new TextView(this);
        confidenceText.setText(confidence + " confidence");
        confidenceText.setTextColor(android.graphics.Color.parseColor("#007A4D"));
        confidenceText.setTextSize(14);

        textLayout.addView(title);
        textLayout.addView(dateText);
        textLayout.addView(confidenceText);

        LinearLayout rightLayout = new LinearLayout(this);
        rightLayout.setOrientation(LinearLayout.VERTICAL);
        rightLayout.setGravity(android.view.Gravity.CENTER);
        rightLayout.setPadding(dp(10), 0, 0, 0);

        LinearLayout.LayoutParams rightParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.MATCH_PARENT
        );
        rightLayout.setLayoutParams(rightParams);

        TextView points = new TextView(this);
        points.setText("+5 pts");
        points.setTextColor(android.graphics.Color.parseColor("#007A4D"));
        points.setTextSize(18);
        points.setTypeface(null, android.graphics.Typeface.BOLD);

        TextView arrow = new TextView(this);
        arrow.setText("›");
        arrow.setTextColor(android.graphics.Color.parseColor("#607468"));
        arrow.setTextSize(32);
        arrow.setGravity(android.view.Gravity.CENTER);

        rightLayout.addView(points);
        rightLayout.addView(arrow);

        card.addView(imageView);
        card.addView(textLayout);
        card.addView(rightLayout);

        return card;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }

    private String formatTime(long millis) {
        SimpleDateFormat sdf = new SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US);
        return sdf.format(new Date(millis));
    }
}