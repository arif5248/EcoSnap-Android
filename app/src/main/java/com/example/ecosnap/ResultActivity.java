package com.example.ecosnap;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Matrix;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.exifinterface.media.ExifInterface;

import java.io.IOException;

public class ResultActivity extends AppCompatActivity {

    private TextView btnDone;
    private ImageView imgCaptured;
    private TextView tvCategory;
    private TextView tvConfidence;
    private TextView tvInstruction;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_result);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnDone = findViewById(R.id.btnDone);
        imgCaptured = findViewById(R.id.imgCaptured);
        tvCategory = findViewById(R.id.tvCategory);
        tvConfidence = findViewById(R.id.tvConfidence);
        tvInstruction = findViewById(R.id.tvInstruction);

        String imagePath = getIntent().getStringExtra("imagePath");
        String category = getIntent().getStringExtra("category");
        String confidence = getIntent().getStringExtra("confidence");
        String instruction = getIntent().getStringExtra("instruction");
        HistoryStorage.saveScan(
                this,
                imagePath,
                category,
                confidence,
                instruction
        );

        if (imagePath != null) {
            Bitmap bitmap = getCorrectlyOrientedBitmap(imagePath);
            imgCaptured.setImageBitmap(bitmap);
        }

        tvCategory.setText(category);
        tvConfidence.setText(confidence + " Confidence");
        tvInstruction.setText(instruction);

        btnDone.setOnClickListener(v -> finish());
    }

    private Bitmap getCorrectlyOrientedBitmap(String imagePath) {
        Bitmap bitmap = BitmapFactory.decodeFile(imagePath);

        try {
            ExifInterface exif = new ExifInterface(imagePath);
            int orientation = exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL
            );

            Matrix matrix = new Matrix();

            if (orientation == ExifInterface.ORIENTATION_ROTATE_90) {
                matrix.postRotate(90);
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_180) {
                matrix.postRotate(180);
            } else if (orientation == ExifInterface.ORIENTATION_ROTATE_270) {
                matrix.postRotate(270);
            }

            return Bitmap.createBitmap(
                    bitmap,
                    0,
                    0,
                    bitmap.getWidth(),
                    bitmap.getHeight(),
                    matrix,
                    true
            );

        } catch (IOException e) {
            e.printStackTrace();
            return bitmap;
        }
    }
}