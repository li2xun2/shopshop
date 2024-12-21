package cn.com.wucheer.yicheng.framework.signature.config;

import cn.com.wucheer.yicheng.framework.redis.config.YichengRedisAutoConfiguration;
import cn.com.wucheer.yicheng.framework.signature.core.aop.ApiSignatureAspect;
import cn.com.wucheer.yicheng.framework.signature.core.redis.ApiSignatureRedisDAO;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.core.StringRedisTemplate;

/**
 * HTTP API 签名的自动配置类
 *
 * @author Zhougang
 */
@AutoConfiguration(after = YichengRedisAutoConfiguration.class)
public class YichengApiSignatureAutoConfiguration {

    @Bean
    public ApiSignatureAspect signatureAspect(ApiSignatureRedisDAO signatureRedisDAO) {
        return new ApiSignatureAspect(signatureRedisDAO);
    }

    @Bean
    public ApiSignatureRedisDAO signatureRedisDAO(StringRedisTemplate stringRedisTemplate) {
        return new ApiSignatureRedisDAO(stringRedisTemplate);
    }

}
