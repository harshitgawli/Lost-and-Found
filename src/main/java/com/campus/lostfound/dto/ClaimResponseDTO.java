
package com.campus.lostfound.dto;

import com.campus.lostfound.entity.Claim;
import java.time.LocalDateTime;

public class ClaimResponseDTO {

    private Long id;
    private Long itemId;
    private String itemName;
    private Long claimantId;
    private String claimantName;
    private String claimReason;
    private String status;
    private LocalDateTime createdAt;

    public ClaimResponseDTO(Claim claim) {

        this.id = claim.getId();

        this.itemId = claim.getItem().getId();
        this.itemName = claim.getItem().getItemName();

        this.claimantId = claim.getClaimant().getId();
        this.claimantName = claim.getClaimant().getName();

        this.claimReason = claim.getClaimReason();
        this.status = claim.getStatus().name();
        this.createdAt = claim.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public Long getItemId() {
        return itemId;
    }

    public String getItemName() {
        return itemName;
    }

    public Long getClaimantId() {
        return claimantId;
    }

    public String getClaimantName() {
        return claimantName;
    }

    public String getClaimReason() {
        return claimReason;
    }

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
