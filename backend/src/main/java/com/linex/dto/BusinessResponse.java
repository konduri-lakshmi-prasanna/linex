
package com.linex.dto;

import java.time.LocalDateTime;

import com.linex.entity.Business;

public class BusinessResponse {

    private Long id;
    private String businessName;
    private String category;
    private String address;
    private String city;
    private String state;
    private String pincode;
    private String contactNumber;
    private String status;
    private LocalDateTime createdAt;

    public BusinessResponse(Business business) {

        this.id = business.getId();
        this.businessName = business.getBusinessName();
        this.category = business.getCategory().name();
        this.address = business.getAddress();
        this.city = business.getCity();
        this.state = business.getState();
        this.pincode = business.getPincode();
        this.contactNumber = business.getContactNumber();
        this.status = business.getStatus().name();
        this.createdAt = business.getCreatedAt();
    }

    public Long getId() {
        return id;
    }

    public String getBusinessName() {
        return businessName;
    }

    public String getCategory() {
        return category;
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

    public String getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
