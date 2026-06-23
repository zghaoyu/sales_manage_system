package com.xianjin.spm.process.service;

import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.process.dto.SfaCustomerResponse;
import com.xianjin.spm.process.dto.SfaCustomerSyncRequest;
import com.xianjin.spm.process.dto.SfaSalesResponse;
import com.xianjin.spm.process.dto.SfaVisitResponse;
import com.xianjin.spm.process.dto.SfaVisitSyncRequest;
import com.xianjin.spm.process.repository.SfaRepository;
import com.xianjin.spm.process.sfa.SfaAdapter;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class SfaService {
    private final SfaRepository sfaRepository;
    private final SfaAdapter sfaAdapter;

    public SfaService(SfaRepository sfaRepository, SfaAdapter sfaAdapter) {
        this.sfaRepository = sfaRepository;
        this.sfaAdapter = sfaAdapter;
    }

    public List<SfaCustomerResponse> customers(DataPermission permission) {
        return sfaRepository.customers(permission, null);
    }

    public List<SfaCustomerResponse> stores(DataPermission permission) {
        return sfaRepository.customers(permission, null);
    }

    public List<SfaVisitResponse> visits(DataPermission permission, Long customerId) {
        return sfaRepository.visits(permission, customerId);
    }

    public List<SfaSalesResponse> sales(DataPermission permission, String periodCode) {
        DataPermission p = permission == null ? DataPermission.self(0L) : permission;
        return sfaAdapter.sales(periodCode).stream()
                .filter(item -> allowSales(item, p))
                .toList();
    }

    public Long syncCustomer(SfaCustomerSyncRequest request) {
        return sfaRepository.upsertCustomer(request);
    }

    public Long syncVisit(SfaVisitSyncRequest request) {
        return sfaRepository.upsertVisit(request);
    }

    private boolean allowSales(SfaSalesResponse item, DataPermission permission) {
        if (permission.scope() == DataScope.ALL || permission.scope() == DataScope.MARKETING) {
            return true;
        }
        if (permission.scope() == DataScope.DIVISION && permission.divisionId() != null && permission.divisionId() > 0) {
            return permission.divisionId().equals(item.divisionId());
        }
        if (permission.scope() == DataScope.OFFICE && permission.officeId() != null && permission.officeId() > 0) {
            return permission.officeId().equals(item.officeId());
        }
        if (permission.scope() == DataScope.CUSTOM && permission.hasCustomUsers()) {
            return permission.customUserIds().contains(item.userId());
        }
        return permission.userId().equals(item.userId());
    }
}
