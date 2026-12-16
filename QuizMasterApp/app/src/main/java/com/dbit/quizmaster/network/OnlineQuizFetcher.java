package com.dbit.quizmaster.network;

import android.os.Handler;
import android.os.Looper;
import android.text.Html;
import com.dbit.quizmaster.models.QuizConfig;
import com.dbit.quizmaster.models.QuizQuestion;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Browses the searched topic online via OpenTDB and Wikipedia APIs
 * and builds a ready-to-play quiz matching the user's configuration.
 */
public class OnlineQuizFetcher {

    public interface Callback {
        void onSuccess(List<QuizQuestion> questions, String topicSummary, String sourceNote);
        void onError(String message);
    }

    private static final Map<String, Integer> OPENTDB_CATEGORIES = new HashMap<>();
    static {
        OPENTDB_CATEGORIES.put("general knowledge", 9);
        OPENTDB_CATEGORIES.put("books", 10);
        OPENTDB_CATEGORIES.put("film", 11);
        OPENTDB_CATEGORIES.put("movies", 11);
        OPENTDB_CATEGORIES.put("music", 12);
        OPENTDB_CATEGORIES.put("television", 14);
        OPENTDB_CATEGORIES.put("video games", 15);
        OPENTDB_CATEGORIES.put("science", 17);
        OPENTDB_CATEGORIES.put("nature", 17);
        OPENTDB_CATEGORIES.put("computers", 18);
        OPENTDB_CATEGORIES.put("computer science", 18);
        OPENTDB_CATEGORIES.put("mathematics", 19);
        OPENTDB_CATEGORIES.put("math", 19);
        OPENTDB_CATEGORIES.put("mythology", 20);
        OPENTDB_CATEGORIES.put("sports", 21);
        OPENTDB_CATEGORIES.put("geography", 22);
        OPENTDB_CATEGORIES.put("history", 23);
        OPENTDB_CATEGORIES.put("politics", 24);
        OPENTDB_CATEGORIES.put("art", 25);
        OPENTDB_CATEGORIES.put("animals", 27);
        OPENTDB_CATEGORIES.put("vehicles", 28);
        OPENTDB_CATEGORIES.put("anime", 31);
    }

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "the", "and", "for", "that", "with", "this", "from", "they", "have", "were",
            "been", "which", "their", "about", "there", "would", "other", "into", "more",
            "some", "could", "these", "first", "after", "where", "most", "such", "when",
            "also", "many", "between", "through", "during", "before", "under", "while",
            "called", "known", "using", "often", "within", "because", "since", "however",
            "although", "including", "several", "around", "another", "usually", "system"
    ));

    public static void fetchQuiz(QuizConfig config, Callback callback) {
        Handler mainHandler = new Handler(Looper.getMainLooper());
        new Thread(() -> {
            try {
                String topic = config.getTopic().trim();
                List<QuizQuestion> questions = new ArrayList<>();
                StringBuilder sourcesUsed = new StringBuilder();
                String topicSummary = "";

                Integer categoryId = matchOpenTdbCategory(topic);
                if (categoryId != null) {
                    List<QuizQuestion> tdbQuestions = fetchFromOpenTdb(categoryId, config);
                    questions.addAll(tdbQuestions);
                    if (!tdbQuestions.isEmpty()) {
                        sourcesUsed.append("Open Trivia DB");
                    }
                }

                // Always fetch Wikipedia summary & generate Wikipedia questions for any custom topic
                // or to top up if OpenTDB returned fewer than requested
                WikiResult wikiResult = fetchFromWikipedia(topic, config);
                topicSummary = wikiResult.summary;

                int needed = config.getNumQuestions() - questions.size();
                if (needed > 0 && !wikiResult.questions.isEmpty()) {
                    int take = Math.min(needed, wikiResult.questions.size());
                    questions.addAll(wikiResult.questions.subList(0, take));
                    if (sourcesUsed.length() > 0) sourcesUsed.append(" + ");
                    sourcesUsed.append("Wikipedia Live Search");
                }

                if (questions.isEmpty()) {
                    mainHandler.post(() -> callback.onError(
                            "Could not generate enough questions for \"" + topic + "\". Try a slightly broader topic or check your internet connection."));
                    return;
                }

                Collections.shuffle(questions);
                if (questions.size() > config.getNumQuestions()) {
                    questions = new ArrayList<>(questions.subList(0, config.getNumQuestions()));
                }

                final List<QuizQuestion> finalQuestions = questions;
                final String finalSummary = topicSummary.isEmpty()
                        ? "Online quiz generated for \"" + topic + "\"."
                        : topicSummary;
                final String finalSource = sourcesUsed.toString();

                mainHandler.post(() -> callback.onSuccess(finalQuestions, finalSummary, finalSource));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Network error: " + e.getMessage()));
            }
        }).start();
    }

    private static Integer matchOpenTdbCategory(String topic) {
        String lower = topic.toLowerCase(Locale.ROOT).trim();
        if (OPENTDB_CATEGORIES.containsKey(lower)) {
            return OPENTDB_CATEGORIES.get(lower);
        }
        return null;
    }

    private static List<QuizQuestion> fetchFromOpenTdb(int categoryId, QuizConfig config) {
        List<QuizQuestion> list = new ArrayList<>();
        try {
            StringBuilder urlStr = new StringBuilder("https://opentdb.com/api.php?amount=")
                    .append(config.getNumQuestions())
                    .append("&category=").append(categoryId);

            if (!"mixed".equalsIgnoreCase(config.getDifficulty())) {
                urlStr.append("&difficulty=").append(config.getDifficulty().toLowerCase(Locale.ROOT));
            }
            if (!"mixed".equalsIgnoreCase(config.getQuestionType())) {
                urlStr.append("&type=").append(config.getQuestionType().toLowerCase(Locale.ROOT));
            }

            String jsonText = httpGet(urlStr.toString());
            JSONObject root = new JSONObject(jsonText);
            if (root.optInt("response_code", 1) != 0) {
                return list;
            }
            JSONArray results = root.getJSONArray("results");
            for (int i = 0; i < results.length(); i++) {
                JSONObject item = results.getJSONObject(i);
                String qText = decodeHtml(item.getString("question"));
                String correct = decodeHtml(item.getString("correct_answer"));
                JSONArray incorrectArr = item.getJSONArray("incorrect_answers");

                List<String> options = new ArrayList<>();
                options.add(correct);
                for (int j = 0; j < incorrectArr.length(); j++) {
                    options.add(decodeHtml(incorrectArr.getString(j)));
                }
                if ("boolean".equals(item.optString("type"))) {
                    options = Arrays.asList("True", "False");
                } else {
                    Collections.shuffle(options);
                }
                int correctIdx = options.indexOf(correct);
                String explanation = "Correct answer: " + correct + " (Category: "
                        + decodeHtml(item.optString("category", "General")) + ")";
                list.add(new QuizQuestion(qText, options, correctIdx, explanation, "OpenTDB"));
            }
        } catch (Exception ignored) {
        }
        return list;
    }

    private static class WikiResult {
        String summary = "";
        List<QuizQuestion> questions = new ArrayList<>();
    }

    private static WikiResult fetchFromWikipedia(String topic, QuizConfig config) {
        WikiResult result = new WikiResult();
        try {
            String encoded = URLEncoder.encode(topic, StandardCharsets.UTF_8.name());
            String searchUrl = "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch="
                    + encoded + "&srlimit=5&format=json";
            JSONObject searchRoot = new JSONObject(httpGet(searchUrl));
            JSONArray searchHits = searchRoot.getJSONObject("query").getJSONArray("search");
            if (searchHits.length() == 0) {
                return result;
            }

            List<String> titles = new ArrayList<>();
            for (int i = 0; i < searchHits.length(); i++) {
                titles.add(searchHits.getJSONObject(i).getString("title"));
            }
            String joinedTitles = URLEncoder.encode(String.join("|", titles), StandardCharsets.UTF_8.name());
            String extractUrl = "https://en.wikipedia.org/w/api.php?action=query&prop=extracts&explaintext=1&exsectionformat=plain&titles="
                    + joinedTitles + "&format=json";

            JSONObject extractRoot = new JSONObject(httpGet(extractUrl));
            JSONObject pages = extractRoot.getJSONObject("query").getJSONObject("pages");

            List<String> allSentences = new ArrayList<>();
            Map<String, String> sentenceSource = new HashMap<>();

            Iterator<String> keys = pages.keys();
            while (keys.hasNext()) {
                String key = keys.next();
                JSONObject page = pages.getJSONObject(key);
                String pageTitle = page.optString("title", topic);
                String extract = page.optString("extract", "");
                if (extract.isEmpty()) continue;

                // Clean up citations/newlines
                extract = extract.replaceAll("\\[\\d+\\]", "").replaceAll("\\s+", " ").trim();
                List<String> sentences = splitIntoSentences(extract);
                if (result.summary.isEmpty() && !sentences.isEmpty()) {
                    int count = Math.min(2, sentences.size());
                    result.summary = String.join(" ", sentences.subList(0, count));
                }

                for (String s : sentences) {
                    if (isGoodFactSentence(s)) {
                        allSentences.add(s);
                        sentenceSource.put(s, "Wikipedia: " + pageTitle);
                    }
                }
            }

            if (allSentences.isEmpty()) {
                return result;
            }

            // Extract candidate keywords & years from the fetched articles for smart distractors
            List<String> keywordPool = extractKeywordPool(allSentences);
            List<String> yearPool = extractYearPool(allSentences);

            Collections.shuffle(allSentences);
            Random rng = new Random();
            String qType = config.getQuestionType().toLowerCase(Locale.ROOT);
            String diff = config.getDifficulty().toLowerCase(Locale.ROOT);

            int target = config.getNumQuestions() + 5;
            for (String sentence : allSentences) {
                if (result.questions.size() >= target) break;

                boolean makeBoolean = "boolean".equals(qType)
                        || ("mixed".equals(qType) && rng.nextInt(4) == 0);

                QuizQuestion q = makeBoolean
                        ? buildTrueFalseQuestion(sentence, keywordPool, yearPool, sentenceSource.get(sentence), rng)
                        : buildMcqQuestion(sentence, diff, keywordPool, yearPool, sentenceSource.get(sentence), rng);

                if (q != null) {
                    result.questions.add(q);
                }
            }
        } catch (Exception ignored) {
        }
        return result;
    }

    private static List<String> splitIntoSentences(String text) {
        List<String> out = new ArrayList<>();
        String[] parts = text.split("(?<=[.!?])\\s+(?=[A-Z0-9])");
        for (String p : parts) {
            String trimmed = p.trim();
            if (!trimmed.isEmpty()) {
                out.add(trimmed);
            }
        }
        return out;
    }

    private static boolean isGoodFactSentence(String s) {
        if (s.length() < 50 || s.length() > 210) return false;
        if (s.contains("==") || s.contains("ISBN") || s.contains("http")) return false;
        String lower = s.toLowerCase(Locale.ROOT);
        if (lower.startsWith("see also") || lower.startsWith("for other uses")) return false;
        return Character.isUpperCase(s.charAt(0)) && s.endsWith(".");
    }

    private static List<String> extractKeywordPool(List<String> sentences) {
        Set<String> pool = new LinkedHashSet<>();
        Pattern wordPattern = Pattern.compile("\\b[A-Za-z][A-Za-z0-9-]{4,18}\\b");
        for (String s : sentences) {
            Matcher m = wordPattern.matcher(s);
            while (m.find()) {
                String w = m.group();
                if (!STOP_WORDS.contains(w.toLowerCase(Locale.ROOT))) {
                    pool.add(w);
                }
            }
        }
        return new ArrayList<>(pool);
    }

    private static List<String> extractYearPool(List<String> sentences) {
        Set<String> years = new LinkedHashSet<>();
        Pattern yearPattern = Pattern.compile("\\b(1[5-9]\\d{2}|20[0-2]\\d)\\b");
        for (String s : sentences) {
            Matcher m = yearPattern.matcher(s);
            while (m.find()) {
                years.add(m.group());
            }
        }
        return new ArrayList<>(years);
    }

    private static QuizQuestion buildMcqQuestion(
            String sentence, String difficulty, List<String> keywordPool,
            List<String> yearPool, String source, Random rng) {

        // Find candidate targets in this sentence
        List<String> candidates = new ArrayList<>();
        Pattern p = Pattern.compile("\\b([A-Za-z][A-Za-z0-9-]{4,18}|1[5-9]\\d{2}|20[0-2]\\d)\\b");
        Matcher m = p.matcher(sentence);
        while (m.find()) {
            String token = m.group();
            // Avoid blanking out the very first word of the sentence if avoidable
            if (m.start() > 0 && !STOP_WORDS.contains(token.toLowerCase(Locale.ROOT))) {
                candidates.add(token);
            }
        }
        if (candidates.isEmpty()) return null;

        // Sort candidates by length to match difficulty
        candidates.sort((a, b) -> Integer.compare(a.length(), b.length()));
        String answer;
        if ("easy".equals(difficulty)) {
            answer = candidates.get(0);
        } else if ("hard".equals(difficulty)) {
            answer = candidates.get(candidates.size() - 1);
        } else {
            answer = candidates.get(rng.nextInt(candidates.size()));
        }

        String blanked = sentence.replaceFirst("\\b" + Pattern.quote(answer) + "\\b", "________");
        if (blanked.equals(sentence)) return null;

        List<String> options = new ArrayList<>();
        options.add(answer);

        boolean isYear = answer.matches("\\d{4}");
        List<String> sourcePool = isYear && yearPool.size() >= 4 ? yearPool : keywordPool;
        List<String> shuffledPool = new ArrayList<>(sourcePool);
        Collections.shuffle(shuffledPool, rng);

        for (String cand : shuffledPool) {
            if (options.size() >= 4) break;
            if (!cand.equalsIgnoreCase(answer) && !options.contains(cand)) {
                options.add(cand);
            }
        }

        // If year pool didn't have 4, generate nearby years
        if (isYear) {
            int y = Integer.parseInt(answer);
            int[] offsets = {-12, 7, -4, 15, 22};
            for (int off : offsets) {
                if (options.size() >= 4) break;
                String alt = String.valueOf(y + off);
                if (!options.contains(alt)) options.add(alt);
            }
        }

        if (options.size() < 4) return null;

        Collections.shuffle(options, rng);
        int correctIdx = options.indexOf(answer);
        String prompt = "Fill in the blank:\n" + blanked;
        return new QuizQuestion(prompt, options, correctIdx, sentence, source);
    }

    private static QuizQuestion buildTrueFalseQuestion(
            String sentence, List<String> keywordPool, List<String> yearPool,
            String source, Random rng) {

        boolean makeTrue = rng.nextBoolean();
        List<String> options = Arrays.asList("True", "False");

        if (makeTrue) {
            return new QuizQuestion("True or False:\n" + sentence, options, 0,
                    "True! Fact: " + sentence, source);
        }

        // Create a false statement by swapping a keyword or year
        Matcher ym = Pattern.compile("\\b(1[5-9]\\d{2}|20[0-2]\\d)\\b").matcher(sentence);
        if (ym.find()) {
            String origYear = ym.group();
            int fakeYear = Integer.parseInt(origYear) + (rng.nextBoolean() ? 14 : -11);
            String mutated = sentence.replaceFirst("\\b" + origYear + "\\b", String.valueOf(fakeYear));
            return new QuizQuestion("True or False:\n" + mutated, options, 1,
                    "False! Actual fact: " + sentence, source);
        }

        if (keywordPool.size() >= 5) {
            Matcher wm = Pattern.compile("\\b[A-Za-z][A-Za-z0-9-]{5,16}\\b").matcher(sentence);
            List<String> words = new ArrayList<>();
            while (wm.find()) {
                String w = wm.group();
                if (wm.start() > 0 && !STOP_WORDS.contains(w.toLowerCase(Locale.ROOT))) {
                    words.add(w);
                }
            }
            if (!words.isEmpty()) {
                String target = words.get(rng.nextInt(words.size()));
                String replacement = null;
                for (int i = 0; i < 10; i++) {
                    String cand = keywordPool.get(rng.nextInt(keywordPool.size()));
                    if (!cand.equalsIgnoreCase(target)) {
                        replacement = cand;
                        break;
                    }
                }
                if (replacement != null) {
                    String mutated = sentence.replaceFirst("\\b" + Pattern.quote(target) + "\\b", replacement);
                    if (!mutated.equals(sentence)) {
                        return new QuizQuestion("True or False:\n" + mutated, options, 1,
                                "False! Actual fact: " + sentence, source);
                    }
                }
            }
        }

        return new QuizQuestion("True or False:\n" + sentence, options, 0,
                "True! Fact: " + sentence, source);
    }

    private static String httpGet(String urlStr) throws Exception {
        URL url = new URL(urlStr);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");
        conn.setConnectTimeout(10000);
        conn.setReadTimeout(10000);
        conn.setRequestProperty("User-Agent", "QuizMasterAndroid/1.0 (Educational App)");

        int code = conn.getResponseCode();
        if (code != HttpURLConnection.HTTP_OK) {
            throw new Exception("HTTP " + code);
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
            return sb.toString();
        } finally {
            conn.disconnect();
        }
    }

    private static String decodeHtml(String text) {
        return Html.fromHtml(text, Html.FROM_HTML_MODE_LEGACY).toString();
    }
}
