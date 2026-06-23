package com.xianjin.spm.common;

import java.util.List;

/**
 * 分页结果，对应 05-api-standard 的统一分页返回结构。
 *
 * @param total 总记录数
 * @param pageNo 当前页码
 * @param pageSize 每页条数
 * @param records 当前页记录
 * @param <T> 记录类型
 */
public record PageResult<T>(long total, int pageNo, int pageSize, List<T> records) {
}
