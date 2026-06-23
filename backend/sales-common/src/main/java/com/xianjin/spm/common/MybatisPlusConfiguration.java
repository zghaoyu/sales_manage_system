package com.xianjin.spm.common;

import com.baomidou.mybatisplus.core.handlers.MetaObjectHandler;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.OptimisticLockerInnerInterceptor;
import java.time.LocalDateTime;
import org.apache.ibatis.reflection.MetaObject;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus 公共配置。
 *
 * <p>WHY: 各业务服务共享乐观锁拦截器和字段自动填充；放在 sales-common 由依赖它的服务扫描加载。
 * 仅当 classpath 存在 BaseMapper（即引入 MyBatis-Plus）时生效，避免无数据源的纯 Web 模块加载失败。</p>
 *
 * <p>边界: 分页拦截器 PaginationInnerInterceptor 在 MyBatis-Plus 3.5.9 拆分到独立的
 * mybatis-plus-jsqlparser 模块；当前 org/ai 均无 selectPage 分页查询，暂不引入该依赖，
 * 待首个分页列表接口落地时再加 mybatis-plus-jsqlparser 并注册 PaginationInnerInterceptor。</p>
 */
@Configuration
@ConditionalOnClass(BaseMapper.class)
public class MybatisPlusConfiguration {

    /**
     * 注册乐观锁拦截器，配合实体 {@code @Version} 字段实现并发更新控制。
     *
     * @return MyBatis-Plus 拦截器链
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
        return interceptor;
    }

    /**
     * 自动填充 create_by/update_by/create_time/update_time。
     *
     * <p>WHY: 写操作经 MyBatis-Plus 自动填充，统一从 UserContext 取当前用户 ID，
     * 避免业务代码手工赋值标准审计字段。</p>
     *
     * @return 字段自动填充处理器
     */
    @Bean
    public MetaObjectHandler metaObjectHandler() {
        return new MetaObjectHandler() {
            @Override
            public void insertFill(MetaObject metaObject) {
                LocalDateTime now = LocalDateTime.now();
                Long userId = UserContext.currentUserId();
                strictInsertFill(metaObject, "createBy", Long.class, userId);
                strictInsertFill(metaObject, "updateBy", Long.class, userId);
                strictInsertFill(metaObject, "createTime", LocalDateTime.class, now);
                strictInsertFill(metaObject, "updateTime", LocalDateTime.class, now);
            }

            @Override
            public void updateFill(MetaObject metaObject) {
                strictUpdateFill(metaObject, "updateBy", Long.class, UserContext.currentUserId());
                strictUpdateFill(metaObject, "updateTime", LocalDateTime.class, LocalDateTime.now());
            }
        };
    }
}
