package com.dbit.quizmaster.data;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.dbit.quizmaster.models.QuizAttempt;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class QuizStatsDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "quizmaster_stats.db";
    private static final int DB_VERSION = 1;
    private static final String TABLE_ATTEMPTS = "quiz_attempts";
    private static final String PREFS_NAME = "quizmaster_profile";
    private static final String KEY_USER_NAME = "user_name";

    private final Context appContext;

    public QuizStatsDbHelper(Context context) {
        super(context.getApplicationContext(), DB_NAME, null, DB_VERSION);
        this.appContext = context.getApplicationContext();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_ATTEMPTS + " ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "topic TEXT NOT NULL,"
                + "difficulty TEXT NOT NULL,"
                + "total_questions INTEGER NOT NULL,"
                + "correct_count INTEGER NOT NULL,"
                + "time_taken_seconds INTEGER NOT NULL,"
                + "xp_earned INTEGER NOT NULL,"
                + "timestamp INTEGER NOT NULL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ATTEMPTS);
        onCreate(db);
    }

    public String getUserName() {
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getString(KEY_USER_NAME, "Quiz Explorer");
    }

    public void setUserName(String name) {
        SharedPreferences prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_USER_NAME, name.trim().isEmpty() ? "Quiz Explorer" : name.trim()).apply();
    }

    public void recordAttempt(String topic, String difficulty, int totalQuestions,
                              int correctCount, int timeTakenSeconds, int xpEarned) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("topic", topic);
        cv.put("difficulty", difficulty);
        cv.put("total_questions", totalQuestions);
        cv.put("correct_count", correctCount);
        cv.put("time_taken_seconds", timeTakenSeconds);
        cv.put("xp_earned", xpEarned);
        cv.put("timestamp", System.currentTimeMillis());
        db.insert(TABLE_ATTEMPTS, null, cv);
    }

    public List<QuizAttempt> getRecentAttempts(int limit) {
        List<QuizAttempt> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT id, topic, difficulty, total_questions, correct_count, time_taken_seconds, xp_earned, timestamp "
                        + "FROM " + TABLE_ATTEMPTS + " ORDER BY timestamp DESC LIMIT ?",
                new String[]{String.valueOf(limit)})) {
            while (c.moveToNext()) {
                list.add(new QuizAttempt(
                        c.getLong(0), c.getString(1), c.getString(2),
                        c.getInt(3), c.getInt(4), c.getInt(5),
                        c.getInt(6), c.getLong(7)));
            }
        }
        return list;
    }

    public static class UserStats {
        public int totalQuizzes;
        public int totalQuestions;
        public int totalCorrect;
        public int overallAccuracy;
        public int bestScorePercent;
        public int totalXp;
        public int level;
        public String favoriteTopic = "None yet";
        public Map<String, Integer> difficultyAccuracy = new LinkedHashMap<>();
    }

    public UserStats getUserStats() {
        UserStats stats = new UserStats();
        SQLiteDatabase db = getReadableDatabase();

        try (Cursor c = db.rawQuery(
                "SELECT COUNT(*), COALESCE(SUM(total_questions),0), COALESCE(SUM(correct_count),0), "
                        + "COALESCE(SUM(xp_earned),0), COALESCE(MAX(CAST(correct_count * 100.0 / total_questions AS INTEGER)),0) "
                        + "FROM " + TABLE_ATTEMPTS, null)) {
            if (c.moveToFirst()) {
                stats.totalQuizzes = c.getInt(0);
                stats.totalQuestions = c.getInt(1);
                stats.totalCorrect = c.getInt(2);
                stats.totalXp = c.getInt(3);
                stats.bestScorePercent = c.getInt(4);
                stats.overallAccuracy = stats.totalQuestions == 0
                        ? 0 : Math.round((stats.totalCorrect * 100f) / stats.totalQuestions);
                stats.level = 1 + (stats.totalXp / 100);
            }
        }

        try (Cursor c = db.rawQuery(
                "SELECT topic, COUNT(*) as cnt FROM " + TABLE_ATTEMPTS
                        + " GROUP BY LOWER(topic) ORDER BY cnt DESC LIMIT 1", null)) {
            if (c.moveToFirst()) {
                stats.favoriteTopic = c.getString(0) + " (" + c.getInt(1) + "x)";
            }
        }

        try (Cursor c = db.rawQuery(
                "SELECT difficulty, SUM(correct_count), SUM(total_questions) FROM "
                        + TABLE_ATTEMPTS + " GROUP BY difficulty", null)) {
            while (c.moveToNext()) {
                String diff = c.getString(0);
                int corr = c.getInt(1);
                int tot = c.getInt(2);
                int acc = tot == 0 ? 0 : Math.round((corr * 100f) / tot);
                stats.difficultyAccuracy.put(diff, acc);
            }
        }

        return stats;
    }

    public void clearAllStats() {
        getWritableDatabase().delete(TABLE_ATTEMPTS, null, null);
    }
}
