package com.xianjin.spm.dashboard.repository;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.common.PageRequest;
import com.xianjin.spm.common.PageResult;
import com.xianjin.spm.dashboard.dto.RankingResponse;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
import org.springframework.stereotype.Repository;

@Repository
public class RankingRepository {
    private static final List<String> POINT_PERIOD_COLUMNS = List.of("point_period", "period_code");
    private static final List<String> POINT_VALUE_COLUMNS = List.of(
            "total_points",
            "total_point",
            "point_total",
            "point_value",
            "point_amount",
            "points",
            "point",
            "available_points",
            "available_point",
            "current_points",
            "current_point"
    );

    private final NamedParameterJdbcOperations jdbcOperations;

    public RankingRepository(NamedParameterJdbcOperations jdbcOperations) {
        this.jdbcOperations = jdbcOperations;
    }

    public int refreshSnapshots(String periodCode, String rankingType, LocalDate snapshotDate, Long operatorId) {
        PointSource source = resolvePointSource();
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("periodCode", periodCode)
                .addValue("rankingType", rankingType)
                .addValue("snapshotDate", snapshotDate)
                .addValue("operatorId", valueOrZero(operatorId));

        markExistingDeleted(params);
        upsertUserRanking(source, params);
        upsertOfficeRanking(source, params);
        upsertDivisionRanking(source, params);
        return countActiveSnapshots(params);
    }

    public PageResult<RankingResponse> findRankings(
            String periodCode,
            String rankingType,
            Integer scopeType,
            DataPermission permission,
            PageRequest pageRequest) {
        MapSqlParameterSource params = baseQueryParams(periodCode, rankingType, scopeType, permission)
                .addValue("limit", pageRequest.pageSize())
                .addValue("offset", pageRequest.offset());
        String where = rankingWhere(scopeType, permission);
        Long total = jdbcOperations.queryForObject("""
                select count(1)
                from ranking_snapshot rs
                where rs.period_code = :periodCode
                  and rs.ranking_type = :rankingType
                  and rs.is_deleted = 0
                """ + where, params, Long.class);
        List<RankingResponse> records = jdbcOperations.query("""
                select rs.id, rs.period_code, rs.ranking_type, rs.scope_type, rs.scope_id,
                       rs.scope_name, rs.parent_scope_id, rs.rank_no, rs.score_value,
                       rs.compare_rate, rs.snapshot_date
                from ranking_snapshot rs
                where rs.period_code = :periodCode
                  and rs.ranking_type = :rankingType
                  and rs.is_deleted = 0
                """ + where + """
                order by rs.rank_no asc, rs.scope_id asc
                limit :limit offset :offset
                """, params, (rs, rowNum) -> new RankingResponse(
                rs.getLong("id"),
                rs.getString("period_code"),
                rs.getString("ranking_type"),
                rs.getInt("scope_type"),
                rs.getLong("scope_id"),
                rs.getString("scope_name"),
                rs.getLong("parent_scope_id"),
                rs.getInt("rank_no"),
                rs.getBigDecimal("score_value"),
                rs.getBigDecimal("compare_rate"),
                rs.getDate("snapshot_date").toLocalDate()
        ));
        return new PageResult<>(total == null ? 0L : total, pageRequest.pageNo(), pageRequest.pageSize(), records);
    }

    public Optional<RankingResponse> findMyRank(String periodCode, String rankingType, Long userId) {
        MapSqlParameterSource params = new MapSqlParameterSource()
                .addValue("periodCode", periodCode)
                .addValue("rankingType", rankingType)
                .addValue("userId", userId);
        List<RankingResponse> rankings = jdbcOperations.query("""
                select rs.id, rs.period_code, rs.ranking_type, rs.scope_type, rs.scope_id,
                       rs.scope_name, rs.parent_scope_id, rs.rank_no, rs.score_value,
                       rs.compare_rate, rs.snapshot_date
                from ranking_snapshot rs
                where rs.period_code = :periodCode
                  and rs.ranking_type = :rankingType
                  and rs.scope_type = 1
                  and rs.scope_id = :userId
                  and rs.is_deleted = 0
                limit 1
                """, params, (rs, rowNum) -> new RankingResponse(
                rs.getLong("id"),
                rs.getString("period_code"),
                rs.getString("ranking_type"),
                rs.getInt("scope_type"),
                rs.getLong("scope_id"),
                rs.getString("scope_name"),
                rs.getLong("parent_scope_id"),
                rs.getInt("rank_no"),
                rs.getBigDecimal("score_value"),
                rs.getBigDecimal("compare_rate"),
                rs.getDate("snapshot_date").toLocalDate()
        ));
        return rankings.stream().findFirst();
    }

    private int markExistingDeleted(MapSqlParameterSource params) {
        return jdbcOperations.update("""
                update ranking_snapshot
                set is_deleted = 1,
                    update_by = :operatorId,
                    update_time = current_timestamp
                where period_code = :periodCode
                  and ranking_type = :rankingType
                  and is_deleted = 0
                """, params);
    }

    private int countActiveSnapshots(MapSqlParameterSource params) {
        Integer count = jdbcOperations.queryForObject("""
                select count(1)
                from ranking_snapshot
                where period_code = :periodCode
                  and ranking_type = :rankingType
                  and is_deleted = 0
                """, params, Integer.class);
        return count == null ? 0 : count;
    }

    private int upsertUserRanking(PointSource source, MapSqlParameterSource params) {
        return jdbcOperations.update("""
                insert into ranking_snapshot
                (period_code, ranking_type, scope_type, scope_id, scope_name, parent_scope_id,
                 rank_no, score_value, compare_rate, snapshot_date, create_by, update_by, is_deleted)
                select :periodCode, :rankingType, 1, ranked.user_id, ranked.username, ranked.office_id,
                       ranked.rank_no, ranked.score_value, 0, :snapshotDate, :operatorId, :operatorId, 0
                from (
                    select p.user_id, u.username, u.office_id, p.score_value,
                           dense_rank() over (order by p.score_value desc, u.id asc) as rank_no
                    from (
                        """ + source.pointSelectSql() + """
                    ) p
                    join sys_user u on u.id = p.user_id and u.user_status = 1 and u.is_deleted = 0
                ) ranked
                on duplicate key update
                    scope_name = values(scope_name),
                    parent_scope_id = values(parent_scope_id),
                    rank_no = values(rank_no),
                    score_value = values(score_value),
                    compare_rate = values(compare_rate),
                    snapshot_date = values(snapshot_date),
                    update_by = values(update_by),
                    update_time = current_timestamp,
                    is_deleted = 0
                """, params);
    }

    private int upsertOfficeRanking(PointSource source, MapSqlParameterSource params) {
        return jdbcOperations.update("""
                insert into ranking_snapshot
                (period_code, ranking_type, scope_type, scope_id, scope_name, parent_scope_id,
                 rank_no, score_value, compare_rate, snapshot_date, create_by, update_by, is_deleted)
                select :periodCode, :rankingType, 3, ranked.office_id, ranked.office_name, ranked.division_id,
                       ranked.rank_no, ranked.score_value, 0, :snapshotDate, :operatorId, :operatorId, 0
                from (
                    select office_totals.office_id, office_totals.office_name, office_totals.division_id,
                           office_totals.score_value,
                           dense_rank() over (order by office_totals.score_value desc, office_totals.office_id asc) as rank_no
                    from (
                        select u.office_id, coalesce(d.dept_name, concat('办事处-', u.office_id)) as office_name,
                               u.division_id, sum(p.score_value) as score_value
                        from (
                            """ + source.pointSelectSql() + """
                        ) p
                        join sys_user u on u.id = p.user_id and u.office_id > 0 and u.user_status = 1 and u.is_deleted = 0
                        left join sys_dept d on d.id = u.office_id and d.is_deleted = 0
                        group by u.office_id, office_name, u.division_id
                    ) office_totals
                ) ranked
                on duplicate key update
                    scope_name = values(scope_name),
                    parent_scope_id = values(parent_scope_id),
                    rank_no = values(rank_no),
                    score_value = values(score_value),
                    compare_rate = values(compare_rate),
                    snapshot_date = values(snapshot_date),
                    update_by = values(update_by),
                    update_time = current_timestamp,
                    is_deleted = 0
                """, params);
    }

    private int upsertDivisionRanking(PointSource source, MapSqlParameterSource params) {
        return jdbcOperations.update("""
                insert into ranking_snapshot
                (period_code, ranking_type, scope_type, scope_id, scope_name, parent_scope_id,
                 rank_no, score_value, compare_rate, snapshot_date, create_by, update_by, is_deleted)
                select :periodCode, :rankingType, 4, ranked.division_id, ranked.division_name, 0,
                       ranked.rank_no, ranked.score_value, 0, :snapshotDate, :operatorId, :operatorId, 0
                from (
                    select division_totals.division_id, division_totals.division_name, division_totals.score_value,
                           dense_rank() over (order by division_totals.score_value desc, division_totals.division_id asc) as rank_no
                    from (
                        select u.division_id, coalesce(d.dept_name, concat('事业部-', u.division_id)) as division_name,
                               sum(p.score_value) as score_value
                        from (
                            """ + source.pointSelectSql() + """
                        ) p
                        join sys_user u on u.id = p.user_id and u.division_id > 0 and u.user_status = 1 and u.is_deleted = 0
                        left join sys_dept d on d.id = u.division_id and d.is_deleted = 0
                        group by u.division_id, division_name
                    ) division_totals
                ) ranked
                on duplicate key update
                    scope_name = values(scope_name),
                    parent_scope_id = values(parent_scope_id),
                    rank_no = values(rank_no),
                    score_value = values(score_value),
                    compare_rate = values(compare_rate),
                    snapshot_date = values(snapshot_date),
                    update_by = values(update_by),
                    update_time = current_timestamp,
                    is_deleted = 0
                """, params);
    }

    private PointSource resolvePointSource() {
        return pointSource("point_summary")
                .or(() -> pointSource("point_detail"))
                .orElseThrow(() -> new BusinessException(500, "point summary tables are not ready"));
    }

    private Optional<PointSource> pointSource(String tableName) {
        Set<String> columns = columns(tableName);
        if (!columns.contains("user_id")) {
            return Optional.empty();
        }
        Optional<String> periodColumn = POINT_PERIOD_COLUMNS.stream()
                .filter(columns::contains)
                .findFirst();
        if (periodColumn.isEmpty()) {
            return Optional.empty();
        }
        return POINT_VALUE_COLUMNS.stream()
                .filter(columns::contains)
                .findFirst()
                .map(pointColumn -> new PointSource(
                        tableName,
                        periodColumn.get(),
                        pointExpression(tableName, pointColumn, columns),
                        sourceCondition(columns)));
    }

    private String pointExpression(String tableName, String pointColumn, Set<String> columns) {
        if ("point_detail".equals(tableName) && columns.contains("point_direction")) {
            return "case when point_direction = 2 then -" + pointColumn + " else " + pointColumn + " end";
        }
        return pointColumn;
    }

    private String sourceCondition(Set<String> columns) {
        StringBuilder condition = new StringBuilder();
        if (columns.contains("is_deleted")) {
            condition.append(" and is_deleted = 0");
        }
        if (columns.contains("summary_status")) {
            condition.append(" and summary_status = 1");
        }
        return condition.toString();
    }

    private Set<String> columns(String tableName) {
        List<String> columns = jdbcOperations.queryForList("""
                select lower(column_name)
                from information_schema.columns
                where table_schema = database()
                  and table_name = :tableName
                """, new MapSqlParameterSource("tableName", tableName), String.class);
        return columns.stream().collect(Collectors.toSet());
    }

    private MapSqlParameterSource baseQueryParams(
            String periodCode,
            String rankingType,
            Integer scopeType,
            DataPermission permission) {
        return new MapSqlParameterSource()
                .addValue("periodCode", periodCode)
                .addValue("rankingType", rankingType)
                .addValue("scopeType", scopeType)
                .addValue("userId", permission.userId())
                .addValue("officeId", permission.officeId())
                .addValue("divisionId", permission.divisionId())
                .addValue("customUserIds", permission.customUserIds());
    }

    private String rankingWhere(Integer scopeType, DataPermission permission) {
        Map<String, String> conditions = new LinkedHashMap<>();
        if (scopeType != null) {
            conditions.put("scopeType", " and rs.scope_type = :scopeType\n");
        }
        conditions.put("permission", permissionWhere(permission));
        return String.join("", conditions.values());
    }

    private String permissionWhere(DataPermission permission) {
        DataScope scope = permission.scope();
        if (scope == DataScope.ALL || scope == DataScope.MARKETING) {
            return "";
        }
        if (scope == DataScope.OFFICE) {
            return """
                    and (
                        (rs.scope_type = 1 and exists (
                            select 1 from sys_user u
                            where u.id = rs.scope_id and u.office_id = :officeId
                              and u.user_status = 1 and u.is_deleted = 0
                        ))
                        or (rs.scope_type = 3 and rs.scope_id = :officeId)
                    )
                    """;
        }
        if (scope == DataScope.DIVISION) {
            return """
                    and (
                        (rs.scope_type = 1 and exists (
                            select 1 from sys_user u
                            where u.id = rs.scope_id and u.division_id = :divisionId
                              and u.user_status = 1 and u.is_deleted = 0
                        ))
                        or (rs.scope_type = 3 and rs.parent_scope_id = :divisionId)
                        or (rs.scope_type = 4 and rs.scope_id = :divisionId)
                    )
                    """;
        }
        if (scope == DataScope.CUSTOM && permission.hasCustomUsers()) {
            return " and rs.scope_type = 1 and rs.scope_id in (:customUserIds)\n";
        }
        return " and rs.scope_type = 1 and rs.scope_id = :userId\n";
    }

    private Long valueOrZero(Long value) {
        return value == null ? 0L : value;
    }

    private record PointSource(String tableName, String periodColumn, String pointExpression, String condition) {
        String pointSelectSql() {
            return "select user_id, sum(" + pointExpression + ") as score_value from " + tableName
                    + " where " + periodColumn + " = :periodCode" + condition + " group by user_id";
        }
    }
}
