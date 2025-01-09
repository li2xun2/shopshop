package cn.com.wucheer.yicheng.module.crm.service.receivable.listener;

import cn.com.wucheer.yicheng.module.bpm.event.BpmProcessInstanceStatusEvent;
import cn.com.wucheer.yicheng.module.bpm.event.BpmProcessInstanceStatusEventListener;
import cn.com.wucheer.yicheng.module.crm.service.receivable.CrmReceivableService;
import cn.com.wucheer.yicheng.module.crm.service.receivable.CrmReceivableServiceImpl;
import cn.hutool.core.util.StrUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

/**
 * 回款审批的结果的监听器实现类
 *
 * @author HUIHUI
 */
@Component
public class CrmReceivableStatusListener extends BpmProcessInstanceStatusEventListener {

    @Resource
    private CrmReceivableService receivableService;

    @Override
    public String getProcessDefinitionKey() {
        return CrmReceivableServiceImpl.BPM_PROCESS_DEFINITION_KEY;
    }

    @Override
    public void onEvent(BpmProcessInstanceStatusEvent event) {
    	if (!StrUtil.equals(event.getProcessDefinitionKey(), getProcessDefinitionKey())) {
	      return;
	  	}
        receivableService.updateReceivableAuditStatus(Long.parseLong(event.getBusinessKey()), event.getStatus());
    }

}
