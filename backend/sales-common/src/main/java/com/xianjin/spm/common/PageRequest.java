package com.xianjin.spm.common;

/**
 * 分页请求参数。
 *
 * <p>WHY: 05-api-standard 统一分页使用 pageNo/pageSize；这里做默认值兜底，
 * 避免各 Controller 重复校验。pageSize 上限 500，防止误调用拉取全量。</p>
 */
public record PageRequest(Integer pageNo, Integer pageSize) {
    public PageRequest {
        pageNo = (pageNo == null || pageNo < 1) ? 1 : pageNo;
        pageSize = (pageSize == null || pageSize < 1) ? 20 : pageSize;
        if (pageSize > 500) {
            pageSize = 500;
        }
    }

    public long offset() {
        return (long) (pageNo - 1) * pageSize;
    }
}
