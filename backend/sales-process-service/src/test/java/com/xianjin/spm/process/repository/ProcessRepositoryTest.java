package com.xianjin.spm.process.repository;

import com.xianjin.spm.process.entity.WorkPlan;
import com.xianjin.spm.process.entity.WorkResult;
import com.xianjin.spm.process.mapper.DailyReportMapper;
import com.xianjin.spm.process.mapper.WeeklyReportMapper;
import com.xianjin.spm.process.mapper.WorkPlanChangeMapper;
import com.xianjin.spm.process.mapper.WorkPlanMapper;
import com.xianjin.spm.process.mapper.WorkResultMapper;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProcessRepositoryTest {
    private final WorkPlanMapper workPlanMapper = mock(WorkPlanMapper.class);
    private final WorkResultMapper workResultMapper = mock(WorkResultMapper.class);
    private final DailyReportMapper dailyReportMapper = mock(DailyReportMapper.class);
    private final WeeklyReportMapper weeklyReportMapper = mock(WeeklyReportMapper.class);
    private final WorkPlanChangeMapper workPlanChangeMapper = mock(WorkPlanChangeMapper.class);
    private final ProcessRepository repository = new ProcessRepository(
            workPlanMapper, workResultMapper, dailyReportMapper, weeklyReportMapper, workPlanChangeMapper);

    @Test
    void approveWorkPlanShouldUpdateStatusUserAndTime() {
        when(workPlanMapper.updateById(org.mockito.Mockito.any(WorkPlan.class))).thenReturn(1);

        assertThat(repository.approveWorkPlan(10L, 2, 5L, null)).isTrue();

        ArgumentCaptor<WorkPlan> captor = ArgumentCaptor.forClass(WorkPlan.class);
        verify(workPlanMapper).updateById(captor.capture());
        WorkPlan updated = captor.getValue();
        assertThat(updated.getId()).isEqualTo(10L);
        assertThat(updated.getPlanStatus()).isEqualTo(2);
        assertThat(updated.getApproveUserId()).isEqualTo(5L);
        assertThat(updated.getApproveTime()).isNotNull();
    }

    @Test
    void auditWorkResultShouldUpdateStatusUserTimeAndRemark() {
        when(workResultMapper.updateById(org.mockito.Mockito.any(WorkResult.class))).thenReturn(1);

        assertThat(repository.auditWorkResult(20L, 2, 5L, "客户照片缺失")).isTrue();

        ArgumentCaptor<WorkResult> captor = ArgumentCaptor.forClass(WorkResult.class);
        verify(workResultMapper).updateById(captor.capture());
        WorkResult updated = captor.getValue();
        assertThat(updated.getId()).isEqualTo(20L);
        assertThat(updated.getAuditStatus()).isEqualTo(2);
        assertThat(updated.getAuditUserId()).isEqualTo(5L);
        assertThat(updated.getAuditTime()).isNotNull();
        assertThat(updated.getAuditRemark()).isEqualTo("客户照片缺失");
    }
}
