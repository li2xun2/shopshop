package cn.com.wucheer.yicheng.module.system.service.doc;

import cn.com.wucheer.yicheng.module.bpm.event.BpmProcessInstanceStatusEvent;
import cn.com.wucheer.yicheng.module.bpm.event.BpmProcessInstanceStatusEventListener;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 在线文档审批的结果的监听器实现类
 *
 * @author kanen
 */
@Component
public class BpmDOCLeaveStatusListener extends BpmProcessInstanceStatusEventListener {

    @Resource
    private DocService docService;

    @Override
    protected String getProcessDefinitionKey() {
        return DocServiceImpl.PROCESS_KEY;
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
    	docService.updateDocStatus(Long.parseLong(event.getBusinessKey()), event.getStatus());
    }

}
