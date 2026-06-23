package com.xianjin.spm.gateway.controller;

import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 网关文档入口。
 *
 * <p>WHY: AGENTSV5.0 要求 gateway 支持 /doc.html；SpringDoc WebFlux 默认入口是
 * /swagger-ui.html，因此这里做一个轻量重定向，不承载业务接口。</p>
 */
@RestController
public class DocsController {
    /**
     * 将 Knife4j 约定入口重定向到 gateway 的 Swagger UI 聚合页。
     *
     * @return 302 重定向响应
     */
    @GetMapping("/doc.html")
    public ResponseEntity<Void> docHtml() {
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create("/swagger-ui.html"))
                .build();
    }
}
