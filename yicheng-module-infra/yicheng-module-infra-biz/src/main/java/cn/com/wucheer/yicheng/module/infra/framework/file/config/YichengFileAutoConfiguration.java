package cn.com.wucheer.yicheng.module.infra.framework.file.config;

import cn.com.wucheer.yicheng.module.infra.framework.file.core.client.FileClientFactory;
import cn.com.wucheer.yicheng.module.infra.framework.file.core.client.FileClientFactoryImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 文件配置类
 *
 * @author kanen
 */
@Configuration(proxyBeanMethods = false)
public class YichengFileAutoConfiguration {

    @Bean
    public FileClientFactory fileClientFactory() {
        return new FileClientFactoryImpl();
    }

}
