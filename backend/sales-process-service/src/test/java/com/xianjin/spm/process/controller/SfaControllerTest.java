package com.xianjin.spm.process.controller;

import com.xianjin.spm.common.ApiResponse;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.process.dto.SfaCustomerResponse;
import com.xianjin.spm.process.dto.SfaCustomerSyncRequest;
import com.xianjin.spm.process.dto.SfaSalesResponse;
import com.xianjin.spm.process.dto.SfaVisitResponse;
import com.xianjin.spm.process.dto.SfaVisitSyncRequest;
import com.xianjin.spm.process.service.SfaService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/**
 * SFA Controller 契约测试，锁定统一响应结构与数据权限透传。
 */
class SfaControllerTest {
    private final SfaService service = mock(SfaService.class);
    private final SfaController controller = new SfaController(service);

    @Test
    void customersShouldPassDataPermission() {
        DataPermission permission = new DataPermission(6L, DataScope.OFFICE, 10L, 100L, List.of());
        when(service.customers(permission)).thenReturn(List.of(customer()));

        ApiResponse<List<SfaCustomerResponse>> response = controller.customers("6", "OFFICE", "10", "100", null);

        assertThat(response.code()).isZero();
        assertThat(response.data()).hasSize(1);
        verify(service).customers(permission);
    }

    @Test
    void visitsShouldPassCustomerIdAndDataPermission() {
        DataPermission permission = DataPermission.self(6L);
        when(service.visits(permission, 9L)).thenReturn(List.of(visit()));

        ApiResponse<List<SfaVisitResponse>> response = controller.visits(9L, "6", null, null, null, null);

        assertThat(response.data()).hasSize(1);
        verify(service).visits(permission, 9L);
    }

    @Test
    void salesShouldPassDataPermission() {
        DataPermission permission = new DataPermission(5L, DataScope.DIVISION, 10L, 0L, List.of());
        when(service.sales(permission, "202606")).thenReturn(List.of(sales()));

        ApiResponse<List<SfaSalesResponse>> response = controller.sales("202606", "5", "DIVISION", "10", null, null);

        assertThat(response.data()).hasSize(1);
        assertThat(response.data().get(0).mock()).isTrue();
        verify(service).sales(permission, "202606");
    }

    @Test
    void syncCustomerShouldReturnId() {
        SfaCustomerSyncRequest request = customerSyncRequest();
        when(service.syncCustomer(request)).thenReturn(11L);

        ApiResponse<Map<String, Long>> response = controller.syncCustomer(request);

        assertThat(response.data()).containsEntry("id", 11L);
        verify(service).syncCustomer(request);
    }

    @Test
    void syncVisitShouldReturnId() {
        SfaVisitSyncRequest request = visitSyncRequest();
        when(service.syncVisit(request)).thenReturn(12L);

        ApiResponse<Map<String, Long>> response = controller.syncVisit(request);

        assertThat(response.data()).containsEntry("id", 12L);
        verify(service).syncVisit(request);
    }

    private SfaCustomerResponse customer() {
        return new SfaCustomerResponse(1L, "C001", "终端客户", 1, 10L, 100L, 6L,
                "广州", "天河", "体育西路", new BigDecimal("12000.00"), 1);
    }

    private SfaVisitResponse visit() {
        return new SfaVisitResponse(2L, "V001", 1L, 6L, 10L, 100L,
                LocalDateTime.of(2026, 6, 19, 10, 0),
                1, "巡店", "正常", "补货", "广州", 1);
    }

    private SfaSalesResponse sales() {
        return new SfaSalesResponse("S001", LocalDate.of(2026, 6, 19), 10L, 100L, 6L,
                "POWER_TRAIN", new BigDecimal("12000.00"), new BigDecimal("300.00"),
                true, "待真实 SFA 凭证联调");
    }

    private SfaCustomerSyncRequest customerSyncRequest() {
        return new SfaCustomerSyncRequest("C001", "终端客户", 1, 10L, 100L, 6L,
                "广州", "天河", "体育西路", new BigDecimal("12000.00"), 1);
    }

    private SfaVisitSyncRequest visitSyncRequest() {
        return new SfaVisitSyncRequest("V001", 1L, 6L, 10L, 100L,
                LocalDateTime.of(2026, 6, 19, 10, 0),
                1, "巡店", "正常", "补货", "广州");
    }
}
