package com.campus.lostfound.dto;

public class ClaimContactDTO {

    private String reporterName;
    private String reporterContactNumber;

    private String claimantName;
    private String claimantContactNumber;

    public ClaimContactDTO(
            String reporterName,
            String reporterContactNumber,
            String claimantName,
            String claimantContactNumber) {

        this.reporterName = reporterName;
        this.reporterContactNumber = reporterContactNumber;
        this.claimantName = claimantName;
        this.claimantContactNumber = claimantContactNumber;
    }

    public String getReporterName() {
        return reporterName;
    }

    public String getReporterContactNumber() {
        return reporterContactNumber;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public String getClaimantContactNumber() {
        return claimantContactNumber;
    }
}