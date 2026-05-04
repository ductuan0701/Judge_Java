package com.judge.models;

public class ModelSolution {
    private int id;
    private int problemId;
    private String sourceCode;
    private String language;
    private String expectedVerdict;
    private String actualVerdict;
    private boolean isAiGenerated;
    private int executionTime;

    public ModelSolution() {}

    public ModelSolution(int id, int problemId, String sourceCode, String language, String expectedVerdict, String actualVerdict, boolean isAiGenerated, int executionTime) {
        this.id = id;
        this.problemId = problemId;
        this.sourceCode = sourceCode;
        this.language = language;
        this.expectedVerdict = expectedVerdict;
        this.actualVerdict = actualVerdict;
        this.isAiGenerated = isAiGenerated;
        this.executionTime = executionTime;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getProblemId() { return problemId; }
    public void setProblemId(int problemId) { this.problemId = problemId; }
    
    public String getSourceCode() { return sourceCode; }
    public void setSourceCode(String sourceCode) { this.sourceCode = sourceCode; }
    
    public String getLanguage() { return language; }
    public void setLanguage(String language) { this.language = language; }
    
    public String getExpectedVerdict() { return expectedVerdict; }
    public void setExpectedVerdict(String expectedVerdict) { this.expectedVerdict = expectedVerdict; }
    
    public String getActualVerdict() { return actualVerdict; }
    public void setActualVerdict(String actualVerdict) { this.actualVerdict = actualVerdict; }
    
    public boolean isAiGenerated() { return isAiGenerated; }
    public void setAiGenerated(boolean isAiGenerated) { this.isAiGenerated = isAiGenerated; }
    
    public int getExecutionTime() { return executionTime; }
    public void setExecutionTime(int executionTime) { this.executionTime = executionTime; }
}
