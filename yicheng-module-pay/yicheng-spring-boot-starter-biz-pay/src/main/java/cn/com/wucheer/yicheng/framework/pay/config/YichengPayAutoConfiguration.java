package cn.com.wucheer.yicheng.framework.pay.config;

import cn.com.wucheer.yicheng.framework.pay.core.client.PayClientFactory;
import cn.com.wucheer.yicheng.framework.pay.core.client.impl.PayClientFactoryImpl;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;

/**
 * 支付配置类
 *
 * @author kanen
 */
@AutoConfiguration
public class YichengPayAutoConfiguration {

    @Bean
    public PayClientFactory payClientFactory() {
        return new PayClientFactoryImpl();
    }

}
