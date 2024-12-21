package cn.com.wucheer.yicheng.module.trade.framework.web.config;

import cn.com.wucheer.yicheng.framework.swagger.config.YichengSwaggerAutoConfiguration;
import org.springdoc.core.models.GroupedOpenApi;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * trade 模块的 web 组件的 Configuration
 *
 * @author kanen
 */
@Configuration(proxyBeanMethods = false)
public class TradeWebConfiguration {

    /**
     * trade 模块的 API 分组
     */
    @Bean
    public GroupedOpenApi tradeGroupedOpenApi() {
        return YichengSwaggerAutoConfiguration.buildGroupedOpenApi("trade");
    }

}
