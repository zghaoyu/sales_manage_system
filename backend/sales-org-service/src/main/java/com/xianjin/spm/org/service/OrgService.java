package com.xianjin.spm.org.service;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.common.DataPermission;
import com.xianjin.spm.common.DataScope;
import com.xianjin.spm.org.dto.DeptNodeResponse;
import com.xianjin.spm.org.dto.FeishuConfigStatusResponse;
import com.xianjin.spm.org.dto.FeishuDeptSyncRequest;
import com.xianjin.spm.org.dto.FeishuOpenApiSyncResponse;
import com.xianjin.spm.org.dto.FeishuOrgSyncRequest;
import com.xianjin.spm.org.dto.FeishuOrgSyncResponse;
import com.xianjin.spm.org.dto.FeishuUserSyncRequest;
import com.xianjin.spm.org.dto.RoleResponse;
import com.xianjin.spm.org.dto.UserResponse;
import com.xianjin.spm.org.feishu.FeishuContactAdapter;
import com.xianjin.spm.org.feishu.FeishuContactDepartment;
import com.xianjin.spm.org.feishu.FeishuContactFetchResult;
import com.xianjin.spm.org.feishu.FeishuContactUser;
import com.xianjin.spm.org.repository.OrgRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * 组织用户查询服务。
 *
 * <p>WHY: Controller 不直接访问 Repository，后续增加数据权限过滤时可以集中放在 Service 层。</p>
 */
@Service
public class OrgService {
    private final OrgRepository orgRepository;
    private final FeishuContactAdapter feishuContactAdapter;

    public OrgService(OrgRepository orgRepository, FeishuContactAdapter feishuContactAdapter) {
        this.orgRepository = orgRepository;
        this.feishuContactAdapter = feishuContactAdapter;
    }

    /**
     * 查询当前用户。
     *
     * @param userIdHeader gateway 透传的用户 ID
     * @return 当前用户信息
     * @throws BusinessException gateway 未透传用户 ID 或用户不存在
     */
    public UserResponse currentUser(String userIdHeader) {
        if (userIdHeader == null || userIdHeader.isBlank()) {
            throw new BusinessException(401, "missing user context");
        }
        return user(Long.valueOf(userIdHeader));
    }

    /**
     * 查询指定用户。
     *
     * @param userId 用户 ID
     * @return 用户信息
     * @throws BusinessException 用户不存在
     */
    public UserResponse user(Long userId) {
        return orgRepository.findUserById(userId)
                .orElseThrow(() -> new BusinessException(404, "user not found"));
    }

    public UserResponse user(Long userId, DataPermission permission) {
        UserResponse user = user(userId);
        if (!visible(user, permission)) {
            throw new BusinessException(403, "data permission denied");
        }
        return user;
    }

    /**
     * 查询用户列表。
     *
     * @param keyword 用户名、工号或手机号关键字
     * @param deptId 部门 ID
     * @param userStatus 用户状态
     * @return 用户列表
     */
    public List<UserResponse> users(String keyword, Long deptId, Integer userStatus) {
        return orgRepository.findUsers(keyword, deptId, userStatus);
    }

    public List<UserResponse> users(String keyword, Long deptId, Integer userStatus, DataPermission permission) {
        return orgRepository.findUsers(keyword, deptId, userStatus, permission);
    }

    /**
     * 查询部门树。
     *
     * @return 部门树
     */
    public List<DeptNodeResponse> deptTree() {
        return orgRepository.findDeptTree();
    }

    public List<DeptNodeResponse> deptTree(DataPermission permission) {
        return orgRepository.findDeptTree(permission);
    }

    public List<DeptNodeResponse> deptChildren(Long parentId, DataPermission permission) {
        return orgRepository.findDeptChildren(parentId, permission);
    }

    /**
     * 查询角色列表。
     *
     * @return 角色列表
     */
    public List<RoleResponse> roles() {
        return orgRepository.findRoles();
    }

    public FeishuOrgSyncResponse syncFeishuOrg(FeishuOrgSyncRequest request) {
        if (request == null) {
            throw new BusinessException(400, "sync request is required");
        }
        for (FeishuDeptSyncRequest dept : request.departments() == null ? List.<FeishuDeptSyncRequest>of() : request.departments()) {
            requireText(dept.deptCode(), "deptCode is required");
            requireText(dept.deptName(), "deptName is required");
        }
        for (FeishuUserSyncRequest user : request.users() == null ? List.<FeishuUserSyncRequest>of() : request.users()) {
            requireText(user.employeeNo(), "employeeNo is required");
            requireText(user.username(), "username is required");
        }
        return orgRepository.syncFeishuOrg(request);
    }

    public FeishuConfigStatusResponse feishuConfigStatus() {
        return new FeishuConfigStatusResponse(
                feishuContactAdapter.mode(),
                feishuContactAdapter.endpoint(),
                feishuContactAdapter.appIdConfigured(),
                feishuContactAdapter.appSecretConfigured());
    }

    public FeishuOpenApiSyncResponse syncFeishuOrgFromOpenApi() {
        FeishuContactFetchResult fetchResult = feishuContactAdapter.fetchContact();
        List<String> failureReasons = new ArrayList<>(fetchResult.failureReasons());
        List<FeishuDeptSyncRequest> departments = toSyncDepartments(fetchResult.departments(), failureReasons);
        Map<String, String> employeeNoByFeishuIdentity = employeeNoByFeishuIdentity(fetchResult.users());
        Map<String, FeishuUserSyncRequest> users = new LinkedHashMap<>();
        int skippedUsers = 0;
        for (FeishuContactUser user : fetchResult.users()) {
            String employeeNo = trimToNull(user.employeeNo());
            if (employeeNo == null) {
                skippedUsers++;
                failureReasons.add("skip feishu user without employee_no: "
                        + firstText(user.userId(), user.openId(), user.name(), "unknown"));
                continue;
            }
            users.putIfAbsent(employeeNo, toSyncUser(user, employeeNo, employeeNoByFeishuIdentity));
        }

        FeishuOrgSyncResponse syncResponse = syncFeishuOrg(
                new FeishuOrgSyncRequest(departments, new ArrayList<>(users.values())));
        return new FeishuOpenApiSyncResponse(
                fetchResult.mode(),
                fetchResult.departments().size(),
                fetchResult.users().size(),
                skippedUsers,
                failureReasons,
                syncResponse.deptCreated(),
                syncResponse.deptUpdated(),
                syncResponse.userCreated(),
                syncResponse.userUpdated());
    }

    private List<FeishuDeptSyncRequest> toSyncDepartments(
            List<FeishuContactDepartment> departments,
            List<String> failureReasons) {
        List<FeishuDeptSyncRequest> requests = new ArrayList<>();
        for (FeishuContactDepartment department : departments) {
            String feishuDeptId = firstText(department.openDepartmentId(), department.departmentId());
            String deptCode = firstText(department.departmentId(), department.openDepartmentId());
            String deptName = trimToNull(department.name());
            if (feishuDeptId == null || deptCode == null || deptName == null) {
                failureReasons.add("skip feishu department with incomplete fields: "
                        + firstText(feishuDeptId, deptCode, deptName, "unknown"));
                continue;
            }
            requests.add(new FeishuDeptSyncRequest(
                    feishuDeptId,
                    deptCode,
                    deptName,
                    trimToNull(department.parentDepartmentId()),
                    null,
                    null,
                    null,
                    department.order(),
                    department.deleted() ? 0 : 1));
        }
        return requests;
    }

    private FeishuUserSyncRequest toSyncUser(
            FeishuContactUser user,
            String employeeNo,
            Map<String, String> employeeNoByFeishuIdentity) {
        return new FeishuUserSyncRequest(
                employeeNo,
                firstText(user.name(), employeeNo),
                trimToNull(user.mobile()),
                trimToNull(user.email()),
                user.gender(),
                trimToNull(user.jobTitle()),
                trimToNull(user.jobTitle()),
                trimToNull(user.userId()),
                trimToNull(user.openId()),
                trimToNull(user.unionId()),
                firstDepartmentId(user.departmentIds()),
                null,
                employeeNoByFeishuIdentity.get(trimToNull(user.leaderUserId())),
                user.userStatus());
    }

    private Map<String, String> employeeNoByFeishuIdentity(List<FeishuContactUser> users) {
        Map<String, String> mapping = new LinkedHashMap<>();
        for (FeishuContactUser user : users == null ? List.<FeishuContactUser>of() : users) {
            String employeeNo = trimToNull(user.employeeNo());
            if (employeeNo == null) {
                continue;
            }
            putIdentity(mapping, user.userId(), employeeNo);
            putIdentity(mapping, user.openId(), employeeNo);
            putIdentity(mapping, user.unionId(), employeeNo);
        }
        return mapping;
    }

    private void putIdentity(Map<String, String> mapping, String identity, String employeeNo) {
        String key = trimToNull(identity);
        if (key != null) {
            mapping.putIfAbsent(key, employeeNo);
        }
    }

    private void requireText(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new BusinessException(400, message);
        }
    }

    private String firstDepartmentId(List<String> departmentIds) {
        if (departmentIds == null || departmentIds.isEmpty()) {
            return null;
        }
        return trimToNull(departmentIds.get(0));
    }

    private String firstText(String... values) {
        for (String value : values) {
            String text = trimToNull(value);
            if (text != null) {
                return text;
            }
        }
        return null;
    }

    private String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private boolean visible(UserResponse user, DataPermission permission) {
        DataPermission safePermission = permission == null ? DataPermission.self(0L) : permission;
        DataScope scope = safePermission.scope() == null ? DataScope.SELF : safePermission.scope();
        return switch (scope) {
            case ALL -> true;
            case MARKETING -> true;
            case DIVISION -> sameId(user.divisionId(), safePermission.divisionId());
            case OFFICE -> sameId(user.officeId(), safePermission.officeId());
            case CUSTOM -> safePermission.hasCustomUsers() && safePermission.customUserIds().contains(user.id());
            case SELF -> sameId(user.id(), safePermission.userId());
        };
    }

    private boolean sameId(Long left, Long right) {
        return left != null && right != null && left > 0 && left.equals(right);
    }
}
