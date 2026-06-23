package com.xianjin.spm.process.repository;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.process.dto.SfaCustomerResponse;
import com.xianjin.spm.process.dto.SfaCustomerSyncRequest;
import com.xianjin.spm.process.dto.SfaVisitResponse;
import com.xianjin.spm.process.dto.SfaVisitSyncRequest;
import com.xianjin.spm.process.entity.CrmCustomer;
import com.xianjin.spm.process.entity.CrmVisitRecord;
import com.xianjin.spm.process.mapper.CrmCustomerMapper;
import com.xianjin.spm.process.mapper.CrmVisitRecordMapper;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class SfaRepository {
    private final CrmCustomerMapper customerMapper;
    private final CrmVisitRecordMapper visitRecordMapper;

    public SfaRepository(CrmCustomerMapper customerMapper, CrmVisitRecordMapper visitRecordMapper) {
        this.customerMapper = customerMapper;
        this.visitRecordMapper = visitRecordMapper;
    }

    public List<SfaCustomerResponse> customers(DataPermission permission, Integer customerType) {
        LambdaQueryWrapper<CrmCustomer> wrapper = new LambdaQueryWrapper<CrmCustomer>()
                .orderByDesc(CrmCustomer::getUpdateTime)
                .last("limit 100");
        if (customerType != null) {
            wrapper.eq(CrmCustomer::getCustomerType, customerType);
        }
        if (!applyCustomerScope(wrapper, permission)) {
            return List.of();
        }
        return customerMapper.selectList(wrapper).stream().map(this::toCustomer).toList();
    }

    public List<SfaVisitResponse> visits(DataPermission permission, Long customerId) {
        LambdaQueryWrapper<CrmVisitRecord> wrapper = new LambdaQueryWrapper<CrmVisitRecord>()
                .orderByDesc(CrmVisitRecord::getVisitTime)
                .last("limit 100");
        if (customerId != null && customerId > 0) {
            wrapper.eq(CrmVisitRecord::getCustomerId, customerId);
        }
        if (!applyVisitScope(wrapper, permission)) {
            return List.of();
        }
        return visitRecordMapper.selectList(wrapper).stream().map(this::toVisit).toList();
    }

    public Long upsertCustomer(SfaCustomerSyncRequest request) {
        CrmCustomer entity = customerMapper.selectOne(new LambdaQueryWrapper<CrmCustomer>()
                .eq(CrmCustomer::getCustomerCode, request.customerCode()).last("limit 1"));
        boolean created = entity == null;
        if (created) {
            entity = new CrmCustomer();
            entity.setCustomerCode(request.customerCode());
        }
        entity.setCustomerName(request.customerName());
        entity.setCustomerType(defaultInt(request.customerType(), 1));
        entity.setDivisionId(defaultLong(request.divisionId()));
        entity.setOfficeId(defaultLong(request.officeId()));
        entity.setOwnerUserId(defaultLong(request.ownerUserId()));
        entity.setCity(request.city());
        entity.setDistrict(request.district());
        entity.setAddress(request.address());
        entity.setMonthlySalesEstimate(request.monthlySalesEstimate());
        entity.setCooperationStatus(defaultInt(request.cooperationStatus(), 0));
        if (created) {
            customerMapper.insert(entity);
        } else {
            customerMapper.updateById(entity);
        }
        return entity.getId();
    }

    public Long upsertVisit(SfaVisitSyncRequest request) {
        CrmVisitRecord entity = visitRecordMapper.selectOne(new LambdaQueryWrapper<CrmVisitRecord>()
                .eq(CrmVisitRecord::getVisitNo, request.visitNo()).last("limit 1"));
        boolean created = entity == null;
        if (created) {
            entity = new CrmVisitRecord();
            entity.setVisitNo(request.visitNo());
        }
        entity.setCustomerId(request.customerId());
        entity.setUserId(request.userId());
        entity.setDivisionId(defaultLong(request.divisionId()));
        entity.setOfficeId(defaultLong(request.officeId()));
        entity.setVisitTime(request.visitTime());
        entity.setVisitType(defaultInt(request.visitType(), 1));
        entity.setVisitContent(request.visitContent());
        entity.setVisitResult(request.visitResult());
        entity.setNextAction(request.nextAction());
        entity.setLocation(request.location());
        entity.setVisitStatus(1);
        if (created) {
            visitRecordMapper.insert(entity);
        } else {
            visitRecordMapper.updateById(entity);
        }
        return entity.getId();
    }

    private boolean applyCustomerScope(LambdaQueryWrapper<CrmCustomer> wrapper, DataPermission permission) {
        DataPermission p = safePermission(permission);
        if (p.scope() == DataScope.ALL || p.scope() == DataScope.MARKETING) {
            return true;
        }
        if (p.scope() == DataScope.DIVISION && p.divisionId() != null && p.divisionId() > 0) {
            wrapper.eq(CrmCustomer::getDivisionId, p.divisionId());
            return true;
        }
        if (p.scope() == DataScope.OFFICE && p.officeId() != null && p.officeId() > 0) {
            wrapper.eq(CrmCustomer::getOfficeId, p.officeId());
            return true;
        }
        if (p.scope() == DataScope.CUSTOM && p.hasCustomUsers()) {
            wrapper.in(CrmCustomer::getOwnerUserId, p.customUserIds());
            return true;
        }
        wrapper.eq(CrmCustomer::getOwnerUserId, p.userId());
        return true;
    }

    private boolean applyVisitScope(LambdaQueryWrapper<CrmVisitRecord> wrapper, DataPermission permission) {
        DataPermission p = safePermission(permission);
        if (p.scope() == DataScope.ALL || p.scope() == DataScope.MARKETING) {
            return true;
        }
        if (p.scope() == DataScope.DIVISION && p.divisionId() != null && p.divisionId() > 0) {
            wrapper.eq(CrmVisitRecord::getDivisionId, p.divisionId());
            return true;
        }
        if (p.scope() == DataScope.OFFICE && p.officeId() != null && p.officeId() > 0) {
            wrapper.eq(CrmVisitRecord::getOfficeId, p.officeId());
            return true;
        }
        if (p.scope() == DataScope.CUSTOM && p.hasCustomUsers()) {
            wrapper.in(CrmVisitRecord::getUserId, p.customUserIds());
            return true;
        }
        wrapper.eq(CrmVisitRecord::getUserId, p.userId());
        return true;
    }

    private DataPermission safePermission(DataPermission permission) {
        return permission == null ? DataPermission.self(0L) : permission;
    }

    private SfaCustomerResponse toCustomer(CrmCustomer c) {
        return new SfaCustomerResponse(c.getId(), c.getCustomerCode(), c.getCustomerName(), c.getCustomerType(),
                c.getDivisionId(), c.getOfficeId(), c.getOwnerUserId(), c.getCity(), c.getDistrict(),
                c.getAddress(), c.getMonthlySalesEstimate(), c.getCooperationStatus());
    }

    private SfaVisitResponse toVisit(CrmVisitRecord v) {
        return new SfaVisitResponse(v.getId(), v.getVisitNo(), v.getCustomerId(), v.getUserId(), v.getDivisionId(),
                v.getOfficeId(), v.getVisitTime(), v.getVisitType(), v.getVisitContent(), v.getVisitResult(),
                v.getNextAction(), v.getLocation(), v.getVisitStatus());
    }

    private Long defaultLong(Long value) {
        return value == null ? 0L : value;
    }

    private Integer defaultInt(Integer value, Integer defaultValue) {
        return value == null ? defaultValue : value;
    }
}
