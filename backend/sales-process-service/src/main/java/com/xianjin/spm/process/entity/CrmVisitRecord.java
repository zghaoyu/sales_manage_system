package com.xianjin.spm.process.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.xianjin.spm.common.BaseEntity;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@TableName("crm_visit_record")
public class CrmVisitRecord extends BaseEntity {
    private String visitNo;
    private Long customerId;
    private Long userId;
    private Long divisionId;
    private Long officeId;
    private LocalDateTime visitTime;
    private Integer visitType;
    private String visitContent;
    private String visitResult;
    private String nextAction;
    private Long relatedPlanId;
    private Long relatedResultId;
    private String location;
    private BigDecimal longitude;
    private BigDecimal latitude;
    private Integer photoCount;
    private Integer visitStatus;

    public String getVisitNo() { return visitNo; }
    public void setVisitNo(String visitNo) { this.visitNo = visitNo; }
    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getDivisionId() { return divisionId; }
    public void setDivisionId(Long divisionId) { this.divisionId = divisionId; }
    public Long getOfficeId() { return officeId; }
    public void setOfficeId(Long officeId) { this.officeId = officeId; }
    public LocalDateTime getVisitTime() { return visitTime; }
    public void setVisitTime(LocalDateTime visitTime) { this.visitTime = visitTime; }
    public Integer getVisitType() { return visitType; }
    public void setVisitType(Integer visitType) { this.visitType = visitType; }
    public String getVisitContent() { return visitContent; }
    public void setVisitContent(String visitContent) { this.visitContent = visitContent; }
    public String getVisitResult() { return visitResult; }
    public void setVisitResult(String visitResult) { this.visitResult = visitResult; }
    public String getNextAction() { return nextAction; }
    public void setNextAction(String nextAction) { this.nextAction = nextAction; }
    public Long getRelatedPlanId() { return relatedPlanId; }
    public void setRelatedPlanId(Long relatedPlanId) { this.relatedPlanId = relatedPlanId; }
    public Long getRelatedResultId() { return relatedResultId; }
    public void setRelatedResultId(Long relatedResultId) { this.relatedResultId = relatedResultId; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public BigDecimal getLongitude() { return longitude; }
    public void setLongitude(BigDecimal longitude) { this.longitude = longitude; }
    public BigDecimal getLatitude() { return latitude; }
    public void setLatitude(BigDecimal latitude) { this.latitude = latitude; }
    public Integer getPhotoCount() { return photoCount; }
    public void setPhotoCount(Integer photoCount) { this.photoCount = photoCount; }
    public Integer getVisitStatus() { return visitStatus; }
    public void setVisitStatus(Integer visitStatus) { this.visitStatus = visitStatus; }
}
