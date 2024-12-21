package cn.com.wucheer.yicheng.module.system.framework.datapermission.config;

import cn.com.wucheer.yicheng.module.system.dal.dataobject.dept.DeptDO;
import cn.com.wucheer.yicheng.module.system.dal.dataobject.user.AdminUserDO;
import cn.com.wucheer.yicheng.framework.datapermission.core.rule.dept.DeptDataPermissionRuleCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * system 模块的数据权限 Configuration
 *
 * @author kanen
 */
@Configuration(proxyBeanMethods = false)
public class DataPermissionConfiguration {

    @Bean
    public DeptDataPermissionRuleCustomizer sysDeptDataPermissionRuleCustomizer() {
        return rule -> {
            // dept
            rule.addDeptColumn(AdminUserDO.class);
            rule.addDeptColumn(DeptDO.class, "id");
            // user
            rule.addUserColumn(AdminUserDO.class, "id");
        };
    }

}
