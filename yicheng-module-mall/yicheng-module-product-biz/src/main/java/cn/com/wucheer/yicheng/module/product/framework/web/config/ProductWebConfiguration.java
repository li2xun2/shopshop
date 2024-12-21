package cn.com.wucheer.yicheng.module.product.framework.web.config;

import cn.com.wucheer.yicheng.framework.swagger.config.YichengSwaggerAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * product 模块的 web 组件的 Configuration
 *
 * @author kanen
 */
@Configuration(proxyBeanMethods = false)
public class ProductWebConfiguration {

    /**
     * product 模块的 API 分组
     */
    @Bean
    public GroupedOpenApi productGroupedOpenApi() {
        return YichengSwaggerAutoConfiguration.buildGroupedOpenApi("product");
    }

}
