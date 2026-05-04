package com.judge.services;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class AiService {

    private static final String GEMINI_API_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=";
    // Điền API Key của bạn vào đây
    private static final String API_KEY = "AIzaSyDz4Ulhyv0s8zibM_jFE6AeA57gAOhuzX4"; 

    /**
     * Gọi Gemini API để sinh nội dung dựa trên prompt.
     * @param prompt Nội dung yêu cầu AI
     * @return Câu trả lời dạng text của AI, hoặc chuỗi báo lỗi nếu thất bại.
     */
    public static String generateContent(String prompt) {
        if (API_KEY == null || API_KEY.trim().isEmpty()) {
            return "Lỗi: Chưa nhập API Key trong AiService.java!";
        }

        try {
            System.setProperty("java.net.preferIPv4Stack", "true"); // Fix lỗi IPv6 timeout

            // Tạo payload JSON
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

            URL url = new URL(GEMINI_API_URL + API_KEY);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("Connection", "close"); // Tắt connection pooling để tránh lỗi gọi lần 2
            conn.setConnectTimeout(30000); // 30s
            conn.setReadTimeout(60000);    // 60s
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
            } else {
                return "Lỗi API: " + statusCode + " - " + responseBody;
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "Lỗi kết nối AI: " + e.getMessage();
        }
    }
}
