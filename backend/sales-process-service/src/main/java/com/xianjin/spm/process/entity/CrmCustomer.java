package com.xianjin.spm.process.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("crm_customer")
public class CrmCustomer extends BaseEntity {
    private String customerCode;
    private String customerName;
    private Integer customerType;
    private String customerLevel;
    private Integer customerStatus;
    private Long divisionId;
    private Long officeId;
    private Long ownerUserId;
    private String province;
    private String city;
    private String district;
    private String address;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private BigDecimal monthlySalesEstimate;
    private Integer cooperationStatus;
    private LocalDateTime lastVisitTime;
    private LocalDateTime nextVisitTime;
    private String remark;

    public String getCustomerCode() { return customerCode; }
    public void setCustomerCode(String customerCode) { this.customerCode = customerCode; }
    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }
    public Integer getCustomerType() { return customerType; }
    public void setCustomerType(Integer customerType) { this.customerType = customerType; }
    public String getCustomerLevel() { return customerLevel; }
    public void setCustomerLevel(String customerLevel) { this.customerLevel = customerLevel; }
    public Integer getCustomerStatus() { return customerStatus; }
    public void setCustomerStatus(Integer customerStatus) { this.customerStatus = customerStatus; }
    public Long getDivisionId() { return divisionId; }
    public void setDivisionId(Long divisionId) { this.divisionId = divisionId; }
    public Long getOfficeId() { return officeId; }
    public void setOfficeId(Long officeId) { this.officeId = officeId; }
    public Long getOwnerUserId() { return ownerUserId; }
    public void setOwnerUserId(Long ownerUserId) { this.ownerUserId = ownerUserId; }
    public String getProvince() { return province; }
    public void setProvince(String province) { this.province = province; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public BigDecimal getMonthlySalesEstimate() { return monthlySalesEstimate; }
    public void setMonthlySalesEstimate(BigDecimal monthlySalesEstimate) { this.monthlySalesEstimate = monthlySalesEstimate; }
    public Integer getCooperationStatus() { return cooperationStatus; }
    public void setCooperationStatus(Integer cooperationStatus) { this.cooperationStatus = cooperationStatus; }
    public LocalDateTime getLastVisitTime() { return lastVisitTime; }
    public void setLastVisitTime(LocalDateTime lastVisitTime) { this.lastVisitTime = lastVisitTime; }
    public LocalDateTime getNextVisitTime() { return nextVisitTime; }
    public void setNextVisitTime(LocalDateTime nextVisitTime) { this.nextVisitTime = nextVisitTime; }
    public String getRemark() { return remark; }
    public void setRemark(String remark) { this.remark = remark; }
}
