package com.example.ecosnap;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

public class HistoryStorage {

    private static final String PREF_NAME = "ecosnap_history";
    private static final String KEY_HISTORY = "scan_history";

    public static void saveScan(
            Context context,
            String imagePath,
            String category,
            String confidence,
            String instruction
    ) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String oldHistory = prefs.getString(KEY_HISTORY, "[]");

            JSONArray historyArray = new JSONArray(oldHistory);

            JSONObject newItem = new JSONObject();
            newItem.put("imagePath", imagePath);
            newItem.put("category", category);
            newItem.put("confidence", confidence);
            newItem.put("instruction", instruction);
            newItem.put("time", System.currentTimeMillis());

            historyArray.put(newItem);

            prefs.edit()
                    .putString(KEY_HISTORY, historyArray.toString())
                    .apply();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static JSONArray getHistory(Context context) {
        try {
            SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String history = prefs.getString(KEY_HISTORY, "[]");
            return new JSONArray(history);
        } catch (Exception e) {
            e.printStackTrace();
            return new JSONArray();
        }
    }

    public static void clearHistory(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        prefs.edit().remove(KEY_HISTORY).apply();
    }
}