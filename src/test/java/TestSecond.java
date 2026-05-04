import com.judge.services.AiService;

public class TestSecond {
    public static void main(String[] args) {
        String prompt = "Test prompt";
        System.out.println("First call...");
        System.out.println(AiService.generateContent(prompt));
        System.out.println("Second call...");
        System.out.println(AiService.generateContent(prompt));
    }
}
