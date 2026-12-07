
package com.campus.lostfound.dto;

import com.campus.lostfound.entity.Item;

public class ItemResponseDTO {

    private Long id;
    private String itemName;
    private String description;
    private String category;
    private String location;
    private String status;
    private String imageUrl;

    private Long reportedByUserId;
    private String reportedByName;

    public ItemResponseDTO(Item item) {

        this.id = item.getId();
        this.itemName = item.getItemName();
        this.description = item.getDescription();
        this.category = item.getCategory();
        this.location = item.getLocation();
        this.status = item.getStatus();
        this.imageUrl = item.getImageUrl();

        if (item.getReportedBy() != null) {
            this.reportedByUserId = item.getReportedBy().getId();
            this.reportedByName = item.getReportedBy().getName();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getItemName() {
        return itemName;
    }

    public void setItemName(String itemName) {
        this.itemName = itemName;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Long getReportedByUserId() {
        return reportedByUserId;
    }

    public void setReportedByUserId(Long reportedByUserId) {
        this.reportedByUserId = reportedByUserId;
    }

    public String getReportedByName() {
        return reportedByName;
    }

    public void setReportedByName(String reportedByName) {
        this.reportedByName = reportedByName;
    }
}
