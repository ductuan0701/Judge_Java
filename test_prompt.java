import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import org.json.JSONArray;
import org.json.JSONObject;
import java.time.Duration;

public class test_prompt {
    public static void main(String[] args) throws Exception {
        String API_KEY = "AIzaSyDz4Ulhyv0s8zibM_jFE6AeA57gAOhuzX4";
        String prompt = "Đề bài:\nTính tổng 2 số A và B\n\nHãy sinh ra 2 testcase cực khó (edge cases) để kiểm tra các lỗi phổ biến (tràn số, Time Limit, lỗi logic). Trả về KẾT QUẢ ĐÚNG CHUẨN JSON ARRAY gồm các object: [{\"input\": \"...\", \"output\": \"...\", \"explanation\": \"...\"}]. Chỉ trả về JSON, không kèm bất kỳ markdown hay text nào khác.";
        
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

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + API_KEY))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
                .build();
        HttpClient client = HttpClient.newHttpClient();
        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
        
        if (response.statusCode() == 200) {
            JSONObject jsonResponse = new JSONObject(response.body());
            JSONArray cands = jsonResponse.getJSONArray("candidates");
            String responseText = cands.getJSONObject(0).getJSONObject("content").getJSONArray("parts").getJSONObject(0).getString("text");
            System.out.println("RAW:");
            System.out.println(responseText);
            
            String cleanJson = responseText;
            int start = cleanJson.indexOf('[');
            int end = cleanJson.lastIndexOf(']');
            if (start >= 0 && end > start) {
                cleanJson = cleanJson.substring(start, end + 1);
            }
            System.out.println("CLEAN:");
            System.out.println(cleanJson);
        } else {
            System.out.println("ERR: " + response.statusCode());
            System.out.println(response.body());
        }
    }
}
