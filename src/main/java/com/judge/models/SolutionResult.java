package com.judge.models;

public class SolutionResult {
    private int id;
    private int solutionId;
    private int testcaseId;
    private String status;
    private int executionTime;
    private int memoryUsed;
    private String errorMessage;

    public SolutionResult() {}

    public SolutionResult(int id, int solutionId, int testcaseId, String status, int executionTime, int memoryUsed, String errorMessage) {
        this.id = id;
        this.solutionId = solutionId;
        this.testcaseId = testcaseId;
        this.status = status;
        this.executionTime = executionTime;
        this.memoryUsed = memoryUsed;
        this.errorMessage = errorMessage;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getSolutionId() { return solutionId; }
    public void setSolutionId(int solutionId) { this.solutionId = solutionId; }
    
    public int getTestcaseId() { return testcaseId; }
    public void setTestcaseId(int testcaseId) { this.testcaseId = testcaseId; }
    
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    
    public int getExecutionTime() { return executionTime; }
    public void setExecutionTime(int executionTime) { this.executionTime = executionTime; }
    
    public int getMemoryUsed() { return memoryUsed; }
    public void setMemoryUsed(int memoryUsed) { this.memoryUsed = memoryUsed; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
}
