
package com.linex.dto;

import java.time.LocalDateTime;

import com.linex.entity.Branch;

public class BranchResponse {

    private Long id;
    private String branchName;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String contactNumber;
    private Double latitude;
    private Double longitude;
    private boolean active;
    private Long businessId;
    private LocalDateTime createdAt;

    public BranchResponse(Branch branch) {
        this.id = branch.getId();
        this.branchName = branch.getBranchName();
        this.address = branch.getAddress();
        this.city = branch.getCity();
        this.state = branch.getState();
        this.pincode = branch.getPincode();
        this.contactNumber = branch.getContactNumber();
        this.latitude = branch.getLatitude();
        this.longitude = branch.getLongitude();
        this.active = branch.isActive();
        this.businessId = branch.getBusiness().getId();
        this.createdAt = branch.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getBranchName() {
        return branchName;
    }

    public String getAddress() {
        return address;
    }

    public String getCity() {
        return city;
    }

    public String getState() {
        return state;
    }

    public String getPincode() {
        return pincode;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public boolean isActive() {
        return active;
    }

    public Long getBusinessId() {
        return businessId;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
