package com.example.ecosnap;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AnalyzeActivity extends AppCompatActivity {

    private TextView tvAnalyzeStatus;
    private Handler handler = new Handler(Looper.getMainLooper());

    private String imagePath;
    private String predictedCategory = "Unknown";
    private int predictedConfidence = 0;
    private String instruction = "Please check local recycling rules for this item.";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_analyze);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvAnalyzeStatus = findViewById(R.id.tvAnalyzeStatus);
        imagePath = getIntent().getStringExtra("imagePath");

        handler.postDelayed(() ->
                tvAnalyzeStatus.setText("Uploading image to cloud server..."), 600);

        handler.postDelayed(() ->
                tvAnalyzeStatus.setText("Running waste classification model..."), 1600);

        handler.postDelayed(() -> {
            runModelPrediction();
            tvAnalyzeStatus.setText("Generating recycling instruction...");
        }, 2600);

        handler.postDelayed(() -> {
            Intent intent = new Intent(AnalyzeActivity.this, ResultActivity.class);

            intent.putExtra("imagePath", imagePath);
            intent.putExtra("category", formatCategory(predictedCategory));
            intent.putExtra("confidence", predictedConfidence + "%");
            intent.putExtra("instruction", instruction);

            startActivity(intent);
            finish();
        }, 4200);
    }

    private void runModelPrediction() {
        try {
            ImageClassifier classifier = new ImageClassifier(this);
            ImageClassifier.ClassificationResult result = classifier.classifyImage(imagePath);

            predictedCategory = result.label;
            predictedConfidence = result.confidence;
            instruction = getInstructionForCategory(predictedCategory);

            System.out.println("MODEL RESULT = " + predictedCategory + " " + predictedConfidence);

            classifier.close();

        } catch (Exception e) {
            e.printStackTrace();
            predictedCategory = "Unknown";
            predictedConfidence = 0;
            instruction = "Model could not classify this item. Please try again with a clearer photo.";
        }
    }

    private String formatCategory(String category) {
        if (category == null || category.isEmpty()) {
            return "Unknown Item";
        }

        switch (category.toLowerCase()) {
            case "cardboard":
                return "Cardboard";
            case "glass":
                return "Glass";
            case "metal":
                return "Metal";
            case "paper":
                return "Paper";
            case "plastic":
                return "Plastic";
            case "trash":
                return "Trash";
            default:
                return category;
        }
    }

    private String getInstructionForCategory(String category) {
        if (category == null) {
            return "Please check local recycling rules for this item.";
        }

        switch (category.toLowerCase()) {
            case "cardboard":
                return "Flatten the cardboard and remove any food residue before placing it in the recycling bin.";
            case "glass":
                return "Rinse the glass container and place it in the glass recycling bin if available.";
            case "metal":
                return "Rinse the metal can or container before recycling. Remove food residue when possible.";
            case "paper":
                return "Keep paper clean and dry. Do not recycle paper contaminated with food or grease.";
            case "plastic":
                return "Rinse the plastic item and check the recycling number before placing it in the recycling bin.";
            case "trash":
                return "This item may not be recyclable. Dispose of it in the trash bin unless local rules say otherwise.";
            default:
                return "Please check local recycling rules for this item.";
        }
    }
}