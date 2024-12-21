package cn.com.wucheer.yicheng.server;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 项目的启动类
 *
 * 如果你碰到启动的问题，请认真阅读 https://doc.wucheer.com.cn/quick-start/ 文章
 * 如果你碰到启动的问题，请认真阅读 https://doc.wucheer.com.cn/quick-start/ 文章
 * 如果你碰到启动的问题，请认真阅读 https://doc.wucheer.com.cn/quick-start/ 文章
 *
 * @author kanen
 */
@SuppressWarnings("SpringComponentScan") // 忽略 IDEA 无法识别 ${yicheng.info.base-package}
@SpringBootApplication(scanBasePackages = {"${yicheng.info.base-package}.server", "${yicheng.info.base-package}.module"})
public class YichengServerApplication {

    public static void main(String[] args) {
        // 如果你碰到启动的问题，请认真阅读 https://doc.wucheer.com.cn/quick-start/ 文章
        // 如果你碰到启动的问题，请认真阅读 https://doc.wucheer.com.cn/quick-start/ 文章
        // 如果你碰到启动的问题，请认真阅读 https://doc.wucheer.com.cn/quick-start/ 文章

        SpringApplication.run(YichengServerApplication.class, args);
//        new SpringApplicationBuilder(YichengServerApplication.class)
//                .applicationStartup(new BufferingApplicationStartup(20480))
//                .run(args);

        // 如果你碰到启动的问题，请认真阅读 https://doc.wucheer.com.cn/quick-start/ 文章
        // 如果你碰到启动的问题，请认真阅读 https://doc.wucheer.com.cn/quick-start/ 文章
        // 如果你碰到启动的问题，请认真阅读 https://doc.wucheer.com.cn/quick-start/ 文章
    }

}
