package com.judge.models;

public class Testcase {
    private int id;
    private int problemId;
    private String inputData;
    private String expectedOutput;
    private boolean isHidden;
    private boolean isAiGenerated;
    private String aiExplanation;

    public Testcase() {}

    public Testcase(int id, int problemId, String inputData, String expectedOutput, boolean isHidden, boolean isAiGenerated, String aiExplanation) {
        this.id = id;
        this.problemId = problemId;
        this.inputData = inputData;
        this.expectedOutput = expectedOutput;
        this.isHidden = isHidden;
        this.isAiGenerated = isAiGenerated;
        this.aiExplanation = aiExplanation;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getProblemId() { return problemId; }
    public void setProblemId(int problemId) { this.problemId = problemId; }
    
    public String getInputData() { return inputData; }
    public void setInputData(String inputData) { this.inputData = inputData; }
    
    public String getExpectedOutput() { return expectedOutput; }
    public void setExpectedOutput(String expectedOutput) { this.expectedOutput = expectedOutput; }
    
    public boolean getIsHidden() { return isHidden; }
    public void setIsHidden(boolean isHidden) { this.isHidden = isHidden; }
    
    public boolean getIsAiGenerated() { return isAiGenerated; }
    public void setIsAiGenerated(boolean isAiGenerated) { this.isAiGenerated = isAiGenerated; }
    
    public String getAiExplanation() { return aiExplanation; }
    public void setAiExplanation(String aiExplanation) { this.aiExplanation = aiExplanation; }
}
