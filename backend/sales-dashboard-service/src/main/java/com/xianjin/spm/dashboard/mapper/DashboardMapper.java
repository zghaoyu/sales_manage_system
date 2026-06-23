package com.xianjin.spm.dashboard.mapper;

import com.xianjin.spm.dashboard.dto.TeamMemberResponse;
import com.xianjin.spm.dashboard.dto.DivisionDailyReportResponse;
import com.xianjin.spm.dashboard.dto.DivisionOfficeRankingResponse;
import com.xianjin.spm.dashboard.dto.DivisionOfficeResponse;
import com.xianjin.spm.dashboard.dto.DivisionUserResponse;
import com.xianjin.spm.dashboard.dto.DivisionWeeklyReportResponse;
import java.math.BigDecimal;
import java.util.List;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface DashboardMapper {
    @Select("select coalesce(avg(achievement_rate), 0) from target_monthly where user_id = #{userId} and is_deleted = 0")
    BigDecimal avgTargetRateByUser(@Param("userId") Long userId);

    @Select("select coalesce(avg(achievement_rate), 0) from target_monthly where office_id = #{officeId} and is_deleted = 0")
    BigDecimal avgTargetRateByOffice(@Param("officeId") Long officeId);

    @Select("select count(1) from work_plan where user_id = #{userId} and plan_status = 1 and is_deleted = 0")
    Long countPendingPlansByUser(@Param("userId") Long userId);

    @Select("select count(1) from work_result where user_id = #{userId} and audit_status = 0 and is_deleted = 0")
    Long countPendingResultsByUser(@Param("userId") Long userId);

    @Select("select count(1) from work_plan where office_id = #{officeId} and plan_status = 1 and is_deleted = 0")
    Long countPendingPlansByOffice(@Param("officeId") Long officeId);

    @Select("select count(1) from work_result where office_id = #{officeId} and audit_status = 0 and is_deleted = 0")
    Long countPendingResultsByOffice(@Param("officeId") Long officeId);

    @Select("""
            select count(1)
            from sys_user u
            where u.office_id = #{officeId}
              and u.user_status = 1
              and u.is_deleted = 0
              and exists (
                select 1
                from sys_user_role ur
                join sys_role r on r.id = ur.role_id and r.is_deleted = 0
                where ur.user_id = u.id
                  and ur.is_deleted = 0
                  and r.role_code = 'ROLE_SALES_DIRECTOR'
              )
            """)
    Long countTeamMembers(@Param("officeId") Long officeId);

    @Select("""
            select u.id as userId, u.employee_no as employeeNo, u.username as username,
                   coalesce(u.position_name, '销售主任') as roleName,
                   coalesce((
                     select s.final_score
                     from work_score s
                     where s.user_id = u.id and s.is_deleted = 0
                     order by s.create_time desc, s.id desc
                     limit 1
                   ), 0) as score
            from sys_user u
            where u.office_id = #{officeId}
              and u.user_status = 1
              and u.is_deleted = 0
              and exists (
                select 1
                from sys_user_role ur
                join sys_role r on r.id = ur.role_id and r.is_deleted = 0
                where ur.user_id = u.id
                  and ur.is_deleted = 0
                  and r.role_code = 'ROLE_SALES_DIRECTOR'
              )
            order by score desc, u.id
            limit 100
            """)
    List<TeamMemberResponse> findTeamMembers(@Param("officeId") Long officeId);

    @Select("select coalesce(sum(actual_value), 0) from target_monthly where is_deleted = 0")
    BigDecimal sumSalesAmount();

    @Select("select coalesce(avg(achievement_rate), 0) from target_monthly where is_deleted = 0")
    BigDecimal avgTargetRate();

    @Select("select count(distinct division_id) from target_monthly where division_id > 0 and is_deleted = 0")
    Long countDivisions();

    @Select("select count(1) from target_monthly where is_deleted = 0")
    Long countTargets();

    @Select("""
            select count(1)
            from target_monthly
            where division_id = #{divisionId}
              and is_deleted = 0
            """)
    Long countTargetsByDivision(@Param("divisionId") Long divisionId);

    @Select("""
            select coalesce(avg(achievement_rate), 0)
            from target_monthly
            where division_id = #{divisionId}
              and is_deleted = 0
            """)
    BigDecimal avgTargetRateByDivision(@Param("divisionId") Long divisionId);

    @Select("""
            select (
              (select count(1) from work_plan where division_id = #{divisionId} and is_deleted = 0) +
              (select count(1) from work_result where division_id = #{divisionId} and is_deleted = 0)
            )
            """)
    Long countProcessByDivision(@Param("divisionId") Long divisionId);

    @Select("""
            select (
              (select count(1) from work_plan where is_deleted = 0) +
              (select count(1) from work_result where is_deleted = 0)
            )
            """)
    Long countProcess();

    @Select("""
            select count(1)
            from work_plan
            where division_id = #{divisionId}
              and plan_status = 1
              and is_deleted = 0
            """)
    Long countPendingPlansByDivision(@Param("divisionId") Long divisionId);

    @Select("""
            select count(1)
            from work_plan
            where plan_status = 1
              and is_deleted = 0
            """)
    Long countPendingPlans();

    @Select("""
            select count(1)
            from work_result
            where division_id = #{divisionId}
              and audit_status = 0
              and is_deleted = 0
            """)
    Long countPendingResultsByDivision(@Param("divisionId") Long divisionId);

    @Select("""
            select count(1)
            from work_result
            where audit_status = 0
              and is_deleted = 0
            """)
    Long countPendingResults();

    @Select("""
            select o.id as officeId,
                   o.dept_name as officeName,
                   count(t.id) as targetCount,
                   coalesce(avg(t.achievement_rate), 0) as achievementRate,
                   (select count(1) from work_plan p where p.office_id = o.id and p.plan_status = 1 and p.is_deleted = 0) as pendingPlanCount,
                   (select count(1) from work_result r where r.office_id = o.id and r.audit_status = 0 and r.is_deleted = 0) as pendingResultCount
            from sys_dept o
            left join target_monthly t on t.office_id = o.id and t.is_deleted = 0
            where o.parent_id = #{divisionId}
              and o.dept_type = 3
              and o.is_deleted = 0
            group by o.id, o.dept_name
            order by achievementRate desc, o.id
            limit 100
            """)
    List<DivisionOfficeRankingResponse> findDivisionOfficeRanking(@Param("divisionId") Long divisionId);

    @Select("""
            select u.id as userId,
                   u.employee_no as employeeNo,
                   u.username as username,
                   coalesce((
                     select r.role_code
                     from sys_user_role ur
                     join sys_role r on r.id = ur.role_id and r.is_deleted = 0
                     where ur.user_id = u.id and ur.is_deleted = 0
                     order by r.role_type desc, r.id
                     limit 1
                   ), '') as roleCode,
                   coalesce((
                     select r.role_name
                     from sys_user_role ur
                     join sys_role r on r.id = ur.role_id and r.is_deleted = 0
                     where ur.user_id = u.id and ur.is_deleted = 0
                     order by r.role_type desc, r.id
                     limit 1
                   ), '') as roleName,
                   coalesce(u.position_name, u.job_title, '') as positionName,
                   u.division_id as divisionId,
                   coalesce(divi.dept_name, '') as divisionName,
                   u.office_id as officeId,
                   coalesce(offi.dept_name, '') as officeName,
                   u.manager_user_id as managerUserId,
                   coalesce(manager.username, '') as managerName,
                   u.user_status as userStatus
            from sys_user u
            left join sys_dept divi on divi.id = u.division_id and divi.is_deleted = 0
            left join sys_dept offi on offi.id = u.office_id and offi.is_deleted = 0
            left join sys_user manager on manager.id = u.manager_user_id and manager.is_deleted = 0
            where u.id = #{userId}
              and u.is_deleted = 0
            limit 1
            """)
    DivisionUserResponse findUserProfile(@Param("userId") Long userId);

    @Select("""
            with recursive dept_tree as (
              select id, dept_name, parent_id, dept_type, leader_user_id, sort_no
              from sys_dept
              where id = #{divisionId} and is_deleted = 0 and dept_status = 1
              union all
              select d.id, d.dept_name, d.parent_id, d.dept_type, d.leader_user_id, d.sort_no
              from sys_dept d
              join dept_tree t on d.parent_id = t.id
              where d.is_deleted = 0 and d.dept_status = 1
            )
            select o.id as officeId,
                   o.dept_name as officeName,
                   coalesce(nullif(o.leader_user_id, 0), (
                     select u.id
                     from sys_user u
                     join sys_user_role ur on ur.user_id = u.id and ur.is_deleted = 0
                     join sys_role r on r.id = ur.role_id and r.is_deleted = 0
                     where u.office_id = o.id
                       and u.is_deleted = 0
                       and u.user_status = 1
                       and r.role_code = 'ROLE_OFFICE_MANAGER'
                     order by u.id
                     limit 1
                   ), 0) as managerUserId,
                   coalesce(leader.username, (
                     select u.username
                     from sys_user u
                     join sys_user_role ur on ur.user_id = u.id and ur.is_deleted = 0
                     join sys_role r on r.id = ur.role_id and r.is_deleted = 0
                     where u.office_id = o.id
                       and u.is_deleted = 0
                       and u.user_status = 1
                       and r.role_code = 'ROLE_OFFICE_MANAGER'
                     order by u.id
                     limit 1
                   ), '') as managerName,
                   (
                     select count(1)
                     from sys_user su
                     join sys_user_role ur on ur.user_id = su.id and ur.is_deleted = 0
                     join sys_role r on r.id = ur.role_id and r.is_deleted = 0
                     where su.office_id = o.id
                       and su.division_id = #{divisionId}
                       and su.is_deleted = 0
                       and su.user_status = 1
                       and r.role_code = 'ROLE_SALES_DIRECTOR'
                   ) as salesDirectorCount
            from dept_tree o
            left join sys_user leader on leader.id = o.leader_user_id and leader.is_deleted = 0
            where o.dept_type = 3
            order by o.sort_no, o.id
            limit 200
            """)
    List<DivisionOfficeResponse> findDivisionOffices(@Param("divisionId") Long divisionId);

    @Select("""
            <script>
            with recursive dept_tree as (
              select id from sys_dept where id = #{divisionId} and is_deleted = 0 and dept_status = 1
              union all
              select d.id
              from sys_dept d
              join dept_tree t on d.parent_id = t.id
              where d.is_deleted = 0 and d.dept_status = 1
            )
            select u.id as userId,
                   u.employee_no as employeeNo,
                   u.username as username,
                   r.role_code as roleCode,
                   r.role_name as roleName,
                   coalesce(u.position_name, u.job_title, '') as positionName,
                   u.division_id as divisionId,
                   coalesce(divi.dept_name, '') as divisionName,
                   u.office_id as officeId,
                   coalesce(offi.dept_name, '') as officeName,
                   u.manager_user_id as managerUserId,
                   coalesce(manager.username, '') as managerName,
                   u.user_status as userStatus
            from sys_user u
            join sys_user_role ur on ur.user_id = u.id and ur.is_deleted = 0
            join sys_role r on r.id = ur.role_id and r.is_deleted = 0
            left join sys_dept divi on divi.id = u.division_id and divi.is_deleted = 0
            left join sys_dept offi on offi.id = u.office_id and offi.is_deleted = 0
            left join sys_user manager on manager.id = u.manager_user_id and manager.is_deleted = 0
            where u.is_deleted = 0
              and u.user_status = 1
              and u.division_id = #{divisionId}
              and r.role_code = #{roleCode}
              and (u.dept_id in (select id from dept_tree) or u.office_id in (select id from dept_tree) or u.division_id = #{divisionId})
              <if test="officeId != null and officeId &gt; 0">
                and u.office_id = #{officeId}
              </if>
              <if test="keyword != null and keyword != ''">
                and (u.username like concat('%', #{keyword}, '%') or u.employee_no like concat('%', #{keyword}, '%'))
              </if>
            order by u.office_id, u.manager_user_id, u.id
            limit 300
            </script>
            """)
    List<DivisionUserResponse> findDivisionUsersByRole(@Param("divisionId") Long divisionId,
                                                        @Param("roleCode") String roleCode,
                                                        @Param("officeId") Long officeId,
                                                        @Param("keyword") String keyword);

    @Select("""
            <script>
            select dr.id as id,
                   dr.report_no as reportNo,
                   dr.user_id as userId,
                   dr.employee_no as employeeNo,
                   coalesce(u.username, dr.employee_no) as username,
                   coalesce((
                     select r.role_name
                     from sys_user_role ur
                     join sys_role r on r.id = ur.role_id and r.is_deleted = 0
                     where ur.user_id = dr.user_id and ur.is_deleted = 0
                       and r.role_code in ('ROLE_OFFICE_MANAGER', 'ROLE_SALES_DIRECTOR')
                     order by r.role_code
                     limit 1
                   ), '') as roleName,
                   dr.office_id as officeId,
                   coalesce(o.dept_name, '') as officeName,
                   dr.report_date as reportDate,
                   dr.work_summary as workSummary,
                   dr.problem_desc as problemDesc,
                   dr.support_content as supportContent,
                   dr.submit_time as submitTime,
                   case dr.report_status
                     when 0 then '草稿'
                     when 1 then '待审核'
                     when 2 then '已通过'
                     when 3 then '已驳回'
                     when 4 then '补交'
                     else '未知'
                   end as reportStatus
            from daily_report dr
            left join sys_user u on u.id = dr.user_id and u.is_deleted = 0
            left join sys_dept o on o.id = dr.office_id and o.is_deleted = 0
            where dr.is_deleted = 0
              and dr.division_id = #{divisionId}
              <if test="officeId != null and officeId &gt; 0">
                and dr.office_id = #{officeId}
              </if>
              <if test="userId != null and userId &gt; 0">
                and dr.user_id = #{userId}
              </if>
            order by dr.report_date desc, dr.submit_time desc, dr.id desc
            limit 200
            </script>
            """)
    List<DivisionDailyReportResponse> findDivisionDailyReports(@Param("divisionId") Long divisionId,
                                                                @Param("officeId") Long officeId,
                                                                @Param("userId") Long userId);

    @Select("""
            <script>
            select wr.id as id,
                   wr.report_no as reportNo,
                   wr.period_code as periodCode,
                   wr.user_id as userId,
                   coalesce(u.username, '') as username,
                   coalesce((
                     select r.role_name
                     from sys_user_role ur
                     join sys_role r on r.id = ur.role_id and r.is_deleted = 0
                     where ur.user_id = wr.user_id and ur.is_deleted = 0
                       and r.role_code in ('ROLE_OFFICE_MANAGER', 'ROLE_SALES_DIRECTOR')
                     order by r.role_code
                     limit 1
                   ), '') as roleName,
                   wr.office_id as officeId,
                   coalesce(o.dept_name, '') as officeName,
                   wr.week_start_date as weekStartDate,
                   wr.week_end_date as weekEndDate,
                   wr.target_summary as targetSummary,
                   wr.work_summary as workSummary,
                   wr.achievement_summary as achievementSummary,
                   wr.problem_summary as problemSummary,
                   wr.next_week_plan as nextWeekPlan,
                   wr.submit_time as submitTime,
                   case wr.report_status
                     when 0 then '草稿'
                     when 1 then '已提交'
                     when 2 then '已点评'
                     when 3 then '驳回'
                     else '未知'
                   end as reportStatus,
                   wr.manager_comment as managerComment
            from weekly_report wr
            left join sys_user u on u.id = wr.user_id and u.is_deleted = 0
            left join sys_dept o on o.id = wr.office_id and o.is_deleted = 0
            where wr.is_deleted = 0
              and wr.division_id = #{divisionId}
              <if test="officeId != null and officeId &gt; 0">
                and wr.office_id = #{officeId}
              </if>
              <if test="userId != null and userId &gt; 0">
                and wr.user_id = #{userId}
              </if>
            order by wr.week_start_date desc, wr.submit_time desc, wr.id desc
            limit 200
            </script>
            """)
    List<DivisionWeeklyReportResponse> findDivisionWeeklyReports(@Param("divisionId") Long divisionId,
                                                                  @Param("officeId") Long officeId,
                                                                  @Param("userId") Long userId);

    @Select("""
            select (
              (select count(1) from work_plan where plan_status in (1, 3) and is_deleted = 0) +
              (select count(1) from work_result where audit_status in (0, 3) and is_deleted = 0)
            )
            """)
    Long countRisks();
}
