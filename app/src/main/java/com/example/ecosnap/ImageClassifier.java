package com.example.ecosnap;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import org.tensorflow.lite.Interpreter;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.channels.FileChannel;

public class ImageClassifier {

    private static final int IMAGE_SIZE = 224;
    private static final int NUM_CLASSES = 6;

    private final Interpreter interpreter;

    private final String[] labels = {
            "cardboard",
            "glass",
            "metal",
            "paper",
            "plastic",
            "trash"
    };

    public ImageClassifier(Context context) throws IOException {
        interpreter = new Interpreter(loadModelFile(context));
    }

    private ByteBuffer loadModelFile(Context context) throws IOException {
        FileInputStream fileInputStream =
                new FileInputStream(context.getAssets().openFd("waste_classifier.tflite").getFileDescriptor());

        FileChannel fileChannel = fileInputStream.getChannel();

        long startOffset = context.getAssets().openFd("waste_classifier.tflite").getStartOffset();
        long declaredLength = context.getAssets().openFd("waste_classifier.tflite").getDeclaredLength();

        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    public ClassificationResult classifyImage(String imagePath) {
        Bitmap bitmap = BitmapFactory.decodeFile(imagePath);
        Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, IMAGE_SIZE, IMAGE_SIZE, true);

        ByteBuffer inputBuffer = convertBitmapToByteBuffer(resizedBitmap);

        float[][] output = new float[1][NUM_CLASSES];

        interpreter.run(inputBuffer, output);

        int maxIndex = 0;
        float maxConfidence = output[0][0];

        for (int i = 1; i < NUM_CLASSES; i++) {
            if (output[0][i] > maxConfidence) {
                maxConfidence = output[0][i];
                maxIndex = i;
            }
        }

        String label = labels[maxIndex];
        int confidencePercent = Math.round(maxConfidence * 100);

        return new ClassificationResult(label, confidencePercent);
    }

    private ByteBuffer convertBitmapToByteBuffer(Bitmap bitmap) {
        ByteBuffer byteBuffer = ByteBuffer.allocateDirect(4 * IMAGE_SIZE * IMAGE_SIZE * 3);
        byteBuffer.order(ByteOrder.nativeOrder());

        int[] pixels = new int[IMAGE_SIZE * IMAGE_SIZE];
        bitmap.getPixels(pixels, 0, IMAGE_SIZE, 0, 0, IMAGE_SIZE, IMAGE_SIZE);

        for (int pixel : pixels) {
            int r = (pixel >> 16) & 0xFF;
            int g = (pixel >> 8) & 0xFF;
            int b = pixel & 0xFF;

            byteBuffer.putFloat(r / 255.0f);
            byteBuffer.putFloat(g / 255.0f);
            byteBuffer.putFloat(b / 255.0f);
        }

        return byteBuffer;
    }

    public void close() {
        interpreter.close();
    }

    public static class ClassificationResult {
        public final String label;
        public final int confidence;

        public ClassificationResult(String label, int confidence) {
            this.label = label;
            this.confidence = confidence;
        }
    }
}