package com.judge;

import com.judge.services.AiService;

public class TestAI {
    public static void main(String[] args) {
        String prompt = "Đề bài:\nTính tổng 2 số A và B\n\nHãy sinh ra 2 testcase cực khó (edge cases) để kiểm tra các lỗi phổ biến (tràn số, Time Limit, lỗi logic). Trả về KẾT QUẢ ĐÚNG CHUẨN JSON ARRAY gồm các object: [{\"input\": \"...\", \"output\": \"...\", \"explanation\": \"...\"}]. Chỉ trả về JSON, không kèm bất kỳ markdown hay text nào khác.";
        String res = AiService.generateContent(prompt);
        System.out.println("RESPONSE FROM AI:");
        System.out.println(res);
    }
}
