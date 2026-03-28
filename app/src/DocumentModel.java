package com.example.docformatter;

public class DocumentModel {
    public String id;
    public String userId;
    public String fileName;
    public String fileUrl;
    public String modifiedFileUrl;
    public String reportUrl;
    public String status;
    public long timestamp;
    public double complianceScore;

    public DocumentModel() { }

    public DocumentModel(String id, String userId, String fileName, String fileUrl, String modifiedFileUrl, String reportUrl, String status, long timestamp, double complianceScore) {
        this.id = id;
        this.userId = userId;
        this.fileName = fileName;
        this.fileUrl = fileUrl;
        this.modifiedFileUrl = modifiedFileUrl;
        this.reportUrl = reportUrl;
        this.status = status;
        this.timestamp = timestamp;
        this.complianceScore = complianceScore;
    }
}
