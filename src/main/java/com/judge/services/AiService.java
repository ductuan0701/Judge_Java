package com.judge.services;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Base64;
import java.util.Properties;

public class AiService {

    private static String API_KEY;
    private static String MODEL;

    private static boolean USE_OPENROUTER = false;
    private static String[] GEMINI_ALTERNATIVES = new String[0];
    static {
        // Phase 3: Đọc API Key từ config.properties thay vì hardcode
        try (InputStream is = AiService.class.getResourceAsStream("/config.properties")) {
            Properties props = new Properties();
            if (is != null) {
                props.load(is);
            }

            // Prefer OpenRouter key if provided in config or env
            String orKey = props.getProperty("openrouter.api.key", "");
            if (orKey == null) orKey = "";
            // Ignore obvious placeholder values like YOUR_OPENROUTER_API_KEY or very short keys
            if (!orKey.trim().isEmpty()) {
                String low = orKey.trim();
                if (low.startsWith("YOUR_") || low.toLowerCase().contains("your_") || low.toLowerCase().contains("replace") || low.length() < 16) {
                    orKey = "";
                }
            }
            if (orKey.isEmpty()) orKey = System.getenv("OPENROUTER_API_KEY");

            // Fallback to Gemini
            String gemKey = props.getProperty("gemini.api.key", "");
            if (gemKey == null || gemKey.isEmpty()) gemKey = System.getenv("GEMINI_API_KEY");

            if (orKey != null && !orKey.trim().isEmpty()) {
                API_KEY = orKey.trim();
                MODEL = props.getProperty("openrouter.model", "gpt-4o-mini");
                USE_OPENROUTER = true;
                System.out.println("✅ Using OpenRouter API (model=" + MODEL + ")");
            } else if (gemKey != null && !gemKey.trim().isEmpty()) {
                API_KEY = gemKey.trim();
                MODEL = props.getProperty("gemini.model", "gemini-flash-latest");
                String alt = props.getProperty("gemini.alternative.models", "");
                if (alt != null && !alt.trim().isEmpty()) {
                    GEMINI_ALTERNATIVES = alt.split(",");
                    for (int i = 0; i < GEMINI_ALTERNATIVES.length; i++) GEMINI_ALTERNATIVES[i] = GEMINI_ALTERNATIVES[i].trim();
                }
                USE_OPENROUTER = false;
                System.out.println("✅ Using Gemini API (model=" + MODEL + ")");
            } else {
                System.err.println("⚠ Không tìm thấy cả OpenRouter và Gemini API keys. Hãy cấu hình OPENROUTER_API_KEY hoặc GEMINI_API_KEY.");
                API_KEY = null;
                MODEL = "";
            }
        } catch (Exception e) {
            System.err.println("⚠ Lỗi đọc config: " + e.getMessage());
            API_KEY = System.getenv("OPENROUTER_API_KEY");
            if (API_KEY != null && !API_KEY.isEmpty()) {
                USE_OPENROUTER = true;
                MODEL = "gpt-4o-mini";
            } else {
                API_KEY = System.getenv("GEMINI_API_KEY");
                MODEL = "gemini-flash-latest";
                USE_OPENROUTER = false;
            }
        }
    }

    private static String getApiUrl() {
        if (USE_OPENROUTER) {
            return "https://api.openrouter.ai/v1/chat/completions"; // Bearer auth
        } else {
            return "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL + ":generateContent?key=" + API_KEY;
        }
    }

    /**
     * Gọi Gemini API để sinh nội dung dựa trên prompt.
     * @param prompt Nội dung yêu cầu AI
     * @return Câu trả lời dạng text của AI, hoặc chuỗi báo lỗi nếu thất bại.
     */
    public static String generateContent(String prompt) {
        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            return "Lỗi: Chưa cấu hình API Key! Hãy đặt trong src/main/resources/config.properties hoặc biến môi trường OPENROUTER_API_KEY / GEMINI_API_KEY.";
        }
        // Safeguard: truncate extremely long prompts to avoid huge token usage
        int PROMPT_MAX_CHARS = 8000;
        if (prompt != null && prompt.length() > PROMPT_MAX_CHARS) {
            System.out.println("[AiService] Prompt too long (" + prompt.length() + " chars). Truncating to " + PROMPT_MAX_CHARS + " chars.");
            prompt = prompt.substring(0, PROMPT_MAX_CHARS) + "\n\n[TRUNCATED]";
        }
        int maxRetries = 5;
        boolean attemptedFallback = false;
        // Prepare ordered list of Gemini models to try (primary first, then alternatives)
        String[] geminiTryModels = null;
        int geminiModelIndex = 0;
        if (!USE_OPENROUTER) {
            if (GEMINI_ALTERNATIVES != null && GEMINI_ALTERNATIVES.length > 0) {
                geminiTryModels = new String[GEMINI_ALTERNATIVES.length + 1];
                geminiTryModels[0] = MODEL;
                for (int i = 0; i < GEMINI_ALTERNATIVES.length; i++) geminiTryModels[i+1] = GEMINI_ALTERNATIVES[i];
            } else {
                geminiTryModels = new String[]{MODEL};
            }
        }
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                System.setProperty("java.net.preferIPv4Stack", "true");

                JSONObject payload = new JSONObject();

                URL url = new URL(getApiUrl());
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Connection", "close");
                if (USE_OPENROUTER) {
                    conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
                }
                conn.setConnectTimeout(30000);
                conn.setReadTimeout(60000);
                conn.setDoOutput(true);

                if (USE_OPENROUTER) {
                    payload.put("model", MODEL);
                    JSONArray messages = new JSONArray();
                    JSONObject userMsg = new JSONObject();
                    userMsg.put("role", "user");
                    userMsg.put("content", prompt);
                    messages.put(userMsg);
                    payload.put("messages", messages);
                } else {
                    JSONArray contents = new JSONArray();
                    JSONObject content = new JSONObject();
                    JSONArray parts = new JSONArray();
                    JSONObject part = new JSONObject();

                    part.put("text", prompt);
                    parts.put(part);
                    content.put("parts", parts);
                    contents.put(content);
                    payload.put("contents", contents);
                }

                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = payload.toString().getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                int statusCode = conn.getResponseCode();
                String retryAfter = conn.getHeaderField("Retry-After");
                StringBuilder responseBuilder = new StringBuilder();

                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(statusCode >= 200 && statusCode < 300 ? conn.getInputStream() : conn.getErrorStream(), "utf-8"))) {
                    String responseLine = null;
                    while ((responseLine = br.readLine()) != null) {
                        responseBuilder.append(responseLine.trim());
                    }
                }

                String responseBody = responseBuilder.toString();
                System.out.println("[AiService] URL=" + url + " status=" + statusCode);
                if (!responseBody.isEmpty()) System.out.println("[AiService] response=" + responseBody);

                if (statusCode == 200) {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    if (USE_OPENROUTER) {
                        // OpenRouter / Chat Completions format
                        if (jsonResponse.has("choices")) {
                            JSONArray choices = jsonResponse.getJSONArray("choices");
                            if (choices.length() > 0) {
                                JSONObject first = choices.getJSONObject(0);
                                if (first.has("message")) {
                                    JSONObject message = first.getJSONObject("message");
                                    if (message.has("content")) {
                                        return message.getString("content");
                                    }
                                } else if (first.has("text")) {
                                    return first.getString("text");
                                }
                            }
                        }
                        return "Lỗi: Không thể phân tích phản hồi từ OpenRouter.";
                    } else {
                        JSONArray candidates = jsonResponse.getJSONArray("candidates");
                        if (candidates.length() > 0) {
                            JSONObject firstCandidate = candidates.getJSONObject(0);
                            JSONObject resContent = firstCandidate.getJSONObject("content");
                            JSONArray resParts = resContent.getJSONArray("parts");
                            if (resParts.length() > 0) {
                                return resParts.getJSONObject(0).getString("text");
                            }
                        }
                        return "Lỗi: Không thể phân tích phản hồi từ AI.";
                    }
                } else if ((statusCode == 429 || statusCode == 503 || statusCode == 404 || statusCode == 400) && attempt < maxRetries) {
                    // If Gemini quota exhausted or model not found, try next alternative model (if any)
                    if (!USE_OPENROUTER && geminiTryModels != null && geminiModelIndex < geminiTryModels.length - 1) {
                        geminiModelIndex++;
                        MODEL = geminiTryModels[geminiModelIndex];
                        System.out.println("[AiService] Gemini error (" + statusCode + ") — switching to alternative model: " + MODEL);
                        // immediately retry with new model
                        continue;
                    }
                    long waitMs = 0L;
                    if (retryAfter != null && !retryAfter.isEmpty()) {
                        try { waitMs = (long)(Double.parseDouble(retryAfter) * 1000L); } catch (Exception ex) { try { waitMs = Long.parseLong(retryAfter) * 1000L; } catch (Exception ex2) { waitMs = 0L; } }
                    }
                    if (waitMs <= 0) {
                        long base = 1000L * (1L << (attempt-1)); // 1s,2s,4s...
                        long jitter = (long)(Math.random() * 1000L);
                        waitMs = base + jitter;
                    }
                    System.out.println("⏳ API rate/availability ("+statusCode+"), retry " + attempt + "/" + maxRetries + " sau " + waitMs/1000 + "s...");
                    Thread.sleep(waitMs);
                    continue;
                } else if (USE_OPENROUTER && (statusCode == 401 || statusCode == 403)) {
                    // Auth error on OpenRouter -> try fallback to Gemini once
                    System.err.println("[AiService] OpenRouter auth failed ("+statusCode+"). Falling back to Gemini if configured.");
                    // attempt to load gemini key
                    try (InputStream is2 = AiService.class.getResourceAsStream("/config.properties")) {
                        Properties props2 = new Properties();
                        if (is2 != null) props2.load(is2);
                        String gemKey = props2.getProperty("gemini.api.key", "");
                        if (gemKey == null || gemKey.isEmpty()) gemKey = System.getenv("GEMINI_API_KEY");
                        if (gemKey != null && !gemKey.trim().isEmpty()) {
                            API_KEY = gemKey.trim();
                            USE_OPENROUTER = false;
                            MODEL = props2.getProperty("gemini.model", MODEL);
                            String alt = props2.getProperty("gemini.alternative.models", "");
                            if (alt != null && !alt.trim().isEmpty()) {
                                GEMINI_ALTERNATIVES = alt.split(",");
                                for (int i = 0; i < GEMINI_ALTERNATIVES.length; i++) GEMINI_ALTERNATIVES[i] = GEMINI_ALTERNATIVES[i].trim();
                            }
                            if (GEMINI_ALTERNATIVES != null && GEMINI_ALTERNATIVES.length > 0) {
                                geminiTryModels = new String[GEMINI_ALTERNATIVES.length + 1];
                                geminiTryModels[0] = MODEL;
                                for (int i = 0; i < GEMINI_ALTERNATIVES.length; i++) geminiTryModels[i+1] = GEMINI_ALTERNATIVES[i];
                            } else {
                                geminiTryModels = new String[]{MODEL};
                            }
                            System.out.println("[AiService] Switched to Gemini model="+MODEL);
                            // immediately retry
                            continue;
                        } else {
                            return "Lỗi API: " + statusCode + " - " + responseBody;
                        }
                    } catch (Exception ex) {
                        return "Lỗi API: " + statusCode + " - " + responseBody;
                    }
                } else {
                    return "Lỗi API: " + statusCode + " - " + responseBody;
                }

            } catch (Exception e) {
                e.printStackTrace();
                // If using OpenRouter and we haven't yet tried Gemini, attempt fallback on network/auth errors
                if (USE_OPENROUTER && !attemptedFallback) {
                    System.err.println("[AiService] Connection error with OpenRouter: " + e.getMessage() + " — attempting Gemini fallback.");
                    try (InputStream is2 = AiService.class.getResourceAsStream("/config.properties")) {
                        Properties props2 = new Properties();
                        if (is2 != null) props2.load(is2);
                        String gemKey = props2.getProperty("gemini.api.key", "");
                        if (gemKey == null || gemKey.isEmpty()) gemKey = System.getenv("GEMINI_API_KEY");
                        if (gemKey != null && !gemKey.trim().isEmpty()) {
                            API_KEY = gemKey.trim();
                            USE_OPENROUTER = false;
                            MODEL = props2.getProperty("gemini.model", MODEL);
                            String alt = props2.getProperty("gemini.alternative.models", "");
                            if (alt != null && !alt.trim().isEmpty()) {
                                GEMINI_ALTERNATIVES = alt.split(",");
                                for (int i = 0; i < GEMINI_ALTERNATIVES.length; i++) GEMINI_ALTERNATIVES[i] = GEMINI_ALTERNATIVES[i].trim();
                            }
                            if (GEMINI_ALTERNATIVES != null && GEMINI_ALTERNATIVES.length > 0) {
                                geminiTryModels = new String[GEMINI_ALTERNATIVES.length + 1];
                                geminiTryModels[0] = MODEL;
                                for (int i = 0; i < GEMINI_ALTERNATIVES.length; i++) geminiTryModels[i+1] = GEMINI_ALTERNATIVES[i];
                            } else {
                                geminiTryModels = new String[]{MODEL};
                            }
                            attemptedFallback = true;
                            System.out.println("[AiService] Switched to Gemini model="+MODEL+" after OpenRouter connection error.");
                            // retry immediately with new settings
                            continue;
                        }
                    } catch (Exception ex) {
                        // fall through to normal retry behavior
                    }
                }

                if (attempt < maxRetries) {
                    try { Thread.sleep(2000L); } catch (InterruptedException ie) { }
                    continue;
                }
                return "Lỗi kết nối AI: " + e.getMessage();
            }
        }
        return "Lỗi: Đã thử " + maxRetries + " lần nhưng API vẫn không phản hồi. Vui lòng đợi 1 phút rồi thử lại.";
    }

    /**
     * Gọi Gemini API với cả text và ảnh (multimodal).
     * @param prompt Nội dung text
     * @param imageData Dữ liệu ảnh dạng byte[]
     * @param mimeType MIME type của ảnh (vd: image/png, image/jpeg)
     * @return Câu trả lời của AI
     */
    public static String generateContentWithImage(String prompt, byte[] imageData, String mimeType) {
        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            return "Lỗi: Chưa cấu hình API Key!";
        }
        if (imageData == null || imageData.length == 0) {
            return generateContent(prompt);
        }

        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                System.setProperty("java.net.preferIPv4Stack", "true");

                String base64Image = Base64.getEncoder().encodeToString(imageData);

                JSONObject payload = new JSONObject();
                
                if (USE_OPENROUTER) {
                    payload.put("model", MODEL);
                    JSONArray messages = new JSONArray();
                    JSONObject userMsg = new JSONObject();
                    userMsg.put("role", "user");
                    
                    JSONArray contentArray = new JSONArray();
                    
                    JSONObject textPart = new JSONObject();
                    textPart.put("type", "text");
                    textPart.put("text", prompt);
                    contentArray.put(textPart);
                    
                    JSONObject imagePart = new JSONObject();
                    imagePart.put("type", "image_url");
                    JSONObject imageUrl = new JSONObject();
                    imageUrl.put("url", "data:" + mimeType + ";base64," + base64Image);
                    imagePart.put("image_url", imageUrl);
                    contentArray.put(imagePart);
                    
                    userMsg.put("content", contentArray);
                    messages.put(userMsg);
                    payload.put("messages", messages);
                } else {
                    JSONArray contents = new JSONArray();
                    JSONObject content = new JSONObject();
                    JSONArray parts = new JSONArray();

                    // Text part
                    JSONObject textPart = new JSONObject();
                    textPart.put("text", prompt);
                    parts.put(textPart);

                    // Image part
                    JSONObject imagePart = new JSONObject();
                    JSONObject inlineData = new JSONObject();
                    inlineData.put("mime_type", mimeType);
                    inlineData.put("data", base64Image);
                    imagePart.put("inline_data", inlineData);
                    parts.put(imagePart);

                    content.put("parts", parts);
                    contents.put(content);
                    payload.put("contents", contents);
                }

                URL url = new URL(getApiUrl());
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Connection", "close");
                if (USE_OPENROUTER) {
                    conn.setRequestProperty("Authorization", "Bearer " + API_KEY);
                }
                conn.setConnectTimeout(30000);
                conn.setReadTimeout(60000);
                conn.setDoOutput(true);

                try (OutputStream os = conn.getOutputStream()) {
                    byte[] input = payload.toString().getBytes("utf-8");
                    os.write(input, 0, input.length);
                }

                int statusCode = conn.getResponseCode();
                StringBuilder responseBuilder = new StringBuilder();

                try (BufferedReader br = new BufferedReader(
                        new InputStreamReader(statusCode >= 200 && statusCode < 300 ? conn.getInputStream() : conn.getErrorStream(), "utf-8"))) {
                    String responseLine;
                    while ((responseLine = br.readLine()) != null) {
                        responseBuilder.append(responseLine.trim());
                    }
                }

                String responseBody = responseBuilder.toString();

                if (statusCode == 200) {
                    JSONObject jsonResponse = new JSONObject(responseBody);
                    if (USE_OPENROUTER) {
                        if (jsonResponse.has("choices")) {
                            JSONArray choices = jsonResponse.getJSONArray("choices");
                            if (choices.length() > 0) {
                                JSONObject first = choices.getJSONObject(0);
                                if (first.has("message")) {
                                    JSONObject message = first.getJSONObject("message");
                                    if (message.has("content")) {
                                        return message.getString("content");
                                    }
                                } else if (first.has("text")) {
                                    return first.getString("text");
                                }
                            }
                        }
                        return "Lỗi: Không thể phân tích phản hồi từ OpenRouter.";
                    } else {
                        JSONArray candidates = jsonResponse.getJSONArray("candidates");
                        if (candidates.length() > 0) {
                            JSONObject firstCandidate = candidates.getJSONObject(0);
                            JSONObject resContent = firstCandidate.getJSONObject("content");
                            JSONArray resParts = resContent.getJSONArray("parts");
                            if (resParts.length() > 0) {
                                return resParts.getJSONObject(0).getString("text");
                            }
                        }
                        return "Lỗi: Không thể phân tích phản hồi từ AI.";
                    }
                } else if ((statusCode == 429 || statusCode == 503) && attempt < maxRetries) {
                    long waitMs = attempt * 10000L;
                    System.out.println("⏳ API rate limit (" + statusCode + "), retry " + attempt + "/" + maxRetries + " sau " + waitMs / 1000 + "s...");
                    Thread.sleep(waitMs);
                    continue;
                } else {
                    return "Lỗi API: " + statusCode + " - " + responseBody;
                }

            } catch (Exception e) {
                e.printStackTrace();
                if (attempt < maxRetries) {
                    try { Thread.sleep(2000L); } catch (InterruptedException ie) { }
                    continue;
                }
                return "Lỗi kết nối AI: " + e.getMessage();
            }
        }
        return "Lỗi: Đã thử " + maxRetries + " lần nhưng API vẫn không phản hồi.";
    }
}
