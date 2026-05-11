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

    static {
        // Phase 3: Đọc API Key từ config.properties thay vì hardcode
        try (InputStream is = AiService.class.getResourceAsStream("/config.properties")) {
            if (is != null) {
                Properties props = new Properties();
                props.load(is);
                API_KEY = props.getProperty("gemini.api.key", "");
                MODEL = props.getProperty("gemini.model", "gemini-flash-latest");
                System.out.println("✅ Loaded API config: model=" + MODEL);
            } else {
                System.err.println("⚠ config.properties không tìm thấy, dùng env GEMINI_API_KEY");
                API_KEY = System.getenv("GEMINI_API_KEY");
                MODEL = "gemini-flash-latest";
            }
        } catch (Exception e) {
            System.err.println("⚠ Lỗi đọc config: " + e.getMessage());
            API_KEY = System.getenv("GEMINI_API_KEY");
            MODEL = "gemini-flash-latest";
        }
    }

    private static String getApiUrl() {
        return "https://generativelanguage.googleapis.com/v1beta/models/" + MODEL + ":generateContent?key=";
    }

    /**
     * Gọi Gemini API để sinh nội dung dựa trên prompt.
     * @param prompt Nội dung yêu cầu AI
     * @return Câu trả lời dạng text của AI, hoặc chuỗi báo lỗi nếu thất bại.
     */
    public static String generateContent(String prompt) {
        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            return "Lỗi: Chưa cấu hình API Key! Hãy đặt trong src/main/resources/config.properties hoặc biến môi trường GEMINI_API_KEY.";
        }

        int maxRetries = 3;
        for (int attempt = 1; attempt <= maxRetries; attempt++) {
            try {
                System.setProperty("java.net.preferIPv4Stack", "true");

                JSONObject payload = new JSONObject();
                JSONArray contents = new JSONArray();
                JSONObject content = new JSONObject();
                JSONArray parts = new JSONArray();
                JSONObject part = new JSONObject();

                part.put("text", prompt);
                parts.put(part);
                content.put("parts", parts);
                contents.put(content);
                payload.put("contents", contents);

                URL url = new URL(getApiUrl() + API_KEY);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Connection", "close");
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
                    String responseLine = null;
                    while ((responseLine = br.readLine()) != null) {
                        responseBuilder.append(responseLine.trim());
                    }
                }

                String responseBody = responseBuilder.toString();

                if (statusCode == 200) {
                    JSONObject jsonResponse = new JSONObject(responseBody);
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
                } else if ((statusCode == 429 || statusCode == 503) && attempt < maxRetries) {
                    long waitMs = attempt * 10000L; // 10s, 20s
                    System.out.println("⏳ API rate limit ("+statusCode+"), retry " + attempt + "/" + maxRetries + " sau " + waitMs/1000 + "s...");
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

                URL url = new URL(getApiUrl() + API_KEY);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("Connection", "close");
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
