package cn.com.wucheer.yicheng.module.infra.framework.web.config;

import cn.com.wucheer.yicheng.framework.swagger.config.YichengSwaggerAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * infra 模块的 web 组件的 Configuration
 *
 * @author kanen
 */
@Configuration(proxyBeanMethods = false)
public class InfraWebConfiguration {

    /**
     * infra 模块的 API 分组
     */
    @Bean
    public GroupedOpenApi infraGroupedOpenApi() {
        return YichengSwaggerAutoConfiguration.buildGroupedOpenApi("infra");
    }

}
