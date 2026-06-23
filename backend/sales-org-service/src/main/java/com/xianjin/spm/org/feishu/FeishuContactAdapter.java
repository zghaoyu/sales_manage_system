package com.xianjin.spm.org.feishu;

import com.xianjin.spm.common.BusinessException;
import com.xianjin.spm.org.config.OrgFeishuProperties;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriBuilder;

@Component
public class FeishuContactAdapter {
    private static final int PAGE_SIZE = 50;
    private static final String ROOT_DEPARTMENT_ID = "0";

    private final OrgFeishuProperties properties;
    private final RestClient restClient;

    public FeishuContactAdapter(OrgFeishuProperties properties) {
        this.properties = properties;
        this.restClient = RestClient.builder().baseUrl(properties.normalizedEndpoint()).build();
    }

    public FeishuContactFetchResult fetchContact() {
        validateCredential();

        List<String> failureReasons = new ArrayList<>();
        String tenantAccessToken;
        try {
            tenantAccessToken = tenantAccessToken();
        } catch (FeishuOpenApiException ex) {
            failureReasons.add(ex.getMessage());
            return new FeishuContactFetchResult(properties.normalizedMode(), List.of(), List.of(), failureReasons);
        }

        List<FeishuContactDepartment> departments = fetchDepartments(tenantAccessToken, failureReasons);
        List<String> departmentIds = new ArrayList<>();
        departmentIds.add(ROOT_DEPARTMENT_ID);
        for (FeishuContactDepartment department : departments) {
            String departmentId = firstText(department.openDepartmentId(), department.departmentId());
            if (hasText(departmentId)) {
                departmentIds.add(departmentId);
            }
        }

        List<FeishuContactUser> users = new ArrayList<>();
        for (String departmentId : departmentIds) {
            users.addAll(fetchUsersByDepartment(tenantAccessToken, departmentId, failureReasons));
        }
        return new FeishuContactFetchResult(properties.normalizedMode(), departments, users, failureReasons);
    }

    public boolean appIdConfigured() {
        return properties.appIdConfigured();
    }

    public boolean appSecretConfigured() {
        return properties.appSecretConfigured();
    }

    public String mode() {
        return properties.normalizedMode();
    }

    public String endpoint() {
        return properties.normalizedEndpoint();
    }

    private void validateCredential() {
        if (!properties.appIdConfigured()) {
            throw new BusinessException(400, "org.feishu.app-id is required");
        }
        if (!properties.appSecretConfigured()) {
            throw new BusinessException(400, "org.feishu.app-secret is required");
        }
    }

    private String tenantAccessToken() {
        Map<?, ?> response = restClient.post()
                .uri("/open-apis/auth/v3/tenant_access_token/internal")
                .body(Map.of("app_id", properties.getAppId().trim(), "app_secret", properties.getAppSecret().trim()))
                .retrieve()
                .body(Map.class);
        ensureSuccess(response, "feishu tenant token failed");
        String token = text(response == null ? null : response.get("tenant_access_token"));
        if (!hasText(token)) {
            throw new FeishuOpenApiException("feishu tenant token is empty");
        }
        return token;
    }

    private List<FeishuContactDepartment> fetchDepartments(String tenantAccessToken, List<String> failureReasons) {
        Map<String, FeishuContactDepartment> departments = new LinkedHashMap<>();
        String pageToken = null;
        do {
            try {
                String currentPageToken = pageToken;
                Map<?, ?> response = restClient.get()
                        .uri(uriBuilder -> {
                            UriBuilder builder = uriBuilder
                                    .path("/open-apis/contact/v3/departments/{departmentId}/children")
                                    .queryParam("department_id_type", "open_department_id")
                                    .queryParam("user_id_type", "open_id")
                                    .queryParam("fetch_child", true)
                                    .queryParam("page_size", PAGE_SIZE);
                            if (hasText(currentPageToken)) {
                                builder.queryParam("page_token", currentPageToken);
                            }
                            return builder.build(ROOT_DEPARTMENT_ID);
                        })
                        .header("Authorization", "Bearer " + tenantAccessToken)
                        .retrieve()
                        .body(Map.class);
                Map<?, ?> data = responseData(response, "feishu department fetch failed");
                for (Object item : items(data)) {
                    if (item instanceof Map<?, ?>) {
                        Map<?, ?> map = (Map<?, ?>) item;
                        FeishuContactDepartment department = toDepartment(map);
                        String key = firstText(department.openDepartmentId(), department.departmentId());
                        if (hasText(key)) {
                            departments.putIfAbsent(key, department);
                        }
                    }
                }
                pageToken = nextPageToken(data);
            } catch (RuntimeException ex) {
                failureReasons.add(readableMessage("feishu department fetch failed", ex));
                return new ArrayList<>(departments.values());
            }
        } while (hasText(pageToken));
        return new ArrayList<>(departments.values());
    }

    private List<FeishuContactUser> fetchUsersByDepartment(
            String tenantAccessToken,
            String departmentId,
            List<String> failureReasons) {
        List<FeishuContactUser> users = new ArrayList<>();
        String pageToken = null;
        do {
            try {
                String currentPageToken = pageToken;
                Map<?, ?> response = restClient.get()
                        .uri(uriBuilder -> {
                            UriBuilder builder = uriBuilder
                                    .path("/open-apis/contact/v3/users/find_by_department")
                                    .queryParam("department_id", departmentId)
                                    .queryParam("department_id_type", "open_department_id")
                                    .queryParam("user_id_type", "user_id")
                                    .queryParam("page_size", PAGE_SIZE);
                            if (hasText(currentPageToken)) {
                                builder.queryParam("page_token", currentPageToken);
                            }
                            return builder.build();
                        })
                        .header("Authorization", "Bearer " + tenantAccessToken)
                        .retrieve()
                        .body(Map.class);
                Map<?, ?> data = responseData(response, "feishu user fetch failed");
                for (Object item : items(data)) {
                    if (item instanceof Map<?, ?>) {
                        Map<?, ?> map = (Map<?, ?>) item;
                        users.add(toUser(map, departmentId));
                    }
                }
                pageToken = nextPageToken(data);
            } catch (RuntimeException ex) {
                failureReasons.add(readableMessage("feishu user fetch failed for department " + departmentId, ex));
                return users;
            }
        } while (hasText(pageToken));
        return users;
    }

    private Map<?, ?> responseData(Map<?, ?> response, String message) {
        ensureSuccess(response, message);
        Object data = response == null ? null : response.get("data");
        if (data instanceof Map<?, ?>) {
            Map<?, ?> map = (Map<?, ?>) data;
            return map;
        }
        return Map.of();
    }

    private void ensureSuccess(Map<?, ?> response, String message) {
        if (response == null) {
            throw new FeishuOpenApiException(message + ": empty response");
        }
        Object code = response.get("code");
        if (code != null && parseInt(code, 0) != 0) {
            String msg = text(response.get("msg"));
            throw new FeishuOpenApiException(message + ": code=" + code + (hasText(msg) ? ", msg=" + msg : ""));
        }
    }

    private FeishuContactDepartment toDepartment(Map<?, ?> item) {
        Map<?, ?> status = map(item.get("status"));
        return new FeishuContactDepartment(
                text(item.get("open_department_id")),
                text(item.get("department_id")),
                text(item.get("parent_department_id")),
                text(item.get("name")),
                text(item.get("leader_user_id")),
                booleanValue(status.get("is_deleted")),
                integerValue(item.get("order"))
        );
    }

    private FeishuContactUser toUser(Map<?, ?> item, String fallbackDepartmentId) {
        List<String> departmentIds = stringList(item.get("department_ids"));
        if (departmentIds.isEmpty() && hasText(fallbackDepartmentId)) {
            departmentIds = List.of(fallbackDepartmentId);
        }
        return new FeishuContactUser(
                text(item.get("user_id")),
                text(item.get("open_id")),
                text(item.get("union_id")),
                text(item.get("name")),
                text(item.get("email")),
                text(item.get("mobile")),
                integerValue(item.get("gender")),
                userStatus(item.get("status")),
                departmentIds,
                text(item.get("leader_user_id")),
                text(item.get("employee_no")),
                text(item.get("job_title"))
        );
    }

    private int userStatus(Object value) {
        Map<?, ?> status = map(value);
        if (!status.isEmpty()) {
            if (booleanValue(status.get("is_resigned")) || booleanValue(status.get("is_exited"))) {
                return 2;
            }
            if (booleanValue(status.get("is_frozen"))) {
                return 0;
            }
            Object activated = status.get("is_activated");
            if (activated != null && !booleanValue(activated)) {
                return 0;
            }
            return 1;
        }
        String text = text(value);
        if (!hasText(text)) {
            return 1;
        }
        if ("resigned".equalsIgnoreCase(text) || "exited".equalsIgnoreCase(text)) {
            return 2;
        }
        if ("disabled".equalsIgnoreCase(text) || "frozen".equalsIgnoreCase(text)) {
            return 0;
        }
        return 1;
    }

    private List<?> items(Map<?, ?> data) {
        Object items = data.get("items");
        return items instanceof List<?> ? (List<?>) items : List.of();
    }

    private String nextPageToken(Map<?, ?> data) {
        Object hasMore = data.get("has_more");
        if (hasMore == null || booleanValue(hasMore)) {
            return text(data.get("page_token"));
        }
        return null;
    }

    private Map<?, ?> map(Object value) {
        return value instanceof Map<?, ?> ? (Map<?, ?>) value : Map.of();
    }

    private List<String> stringList(Object value) {
        if (!(value instanceof List<?>)) {
            return List.of();
        }
        List<?> list = (List<?>) value;
        List<String> values = new ArrayList<>();
        for (Object item : list) {
            String text = text(item);
            if (hasText(text)) {
                values.add(text);
            }
        }
        return values;
    }

    private boolean booleanValue(Object value) {
        if (value instanceof Boolean bool) {
            return bool;
        }
        return value != null && Boolean.parseBoolean(value.toString());
    }

    private Integer integerValue(Object value) {
        if (value == null || value.toString().isBlank()) {
            return null;
        }
        return parseInt(value, 0);
    }

    private int parseInt(Object value, int defaultValue) {
        if (value instanceof Number number) {
            return number.intValue();
        }
        try {
            return Integer.parseInt(value.toString());
        } catch (RuntimeException ex) {
            return defaultValue;
        }
    }

    private String readableMessage(String prefix, RuntimeException ex) {
        if (ex instanceof FeishuOpenApiException && hasText(ex.getMessage())) {
            return ex.getMessage();
        }
        return prefix + ": " + (hasText(ex.getMessage()) ? ex.getMessage() : ex.getClass().getSimpleName());
    }

    private String firstText(String first, String second) {
        return hasText(first) ? first.trim() : text(second);
    }

    private String text(Object value) {
        return value == null || value.toString().isBlank() ? null : value.toString().trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
