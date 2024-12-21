package cn.com.wucheer.yicheng.module.trade.job.order;

import cn.com.wucheer.yicheng.framework.quartz.core.handler.JobHandler;
import cn.com.wucheer.yicheng.framework.tenant.core.job.TenantJob;
import cn.com.wucheer.yicheng.module.trade.service.order.TradeOrderUpdateService;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 交易订单的自动过期 Job
 *
 * @author kanen
 */
@Component
public class TradeOrderAutoCancelJob implements JobHandler {

    @Resource
    private TradeOrderUpdateService tradeOrderUpdateService;

    @Override
    @TenantJob
    public String execute(String param) {
        int count = tradeOrderUpdateService.cancelOrderBySystem();
        return String.format("过期订单 %s 个", count);
    }

}
