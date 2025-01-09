package cn.com.wucheer.yicheng.module.system.service.doc;

import cn.com.wucheer.yicheng.module.bpm.event.BpmProcessInstanceStatusEvent;
import cn.com.wucheer.yicheng.module.bpm.event.BpmProcessInstanceStatusEventListener;
import cn.hutool.core.util.StrUtil;

import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;

/**
 * 在线文档审批的结果的监听器实现类
 * 
 * 监听器实现原理及逻辑：类似广播模式（观察者模式），最后一个节点审批完成后，会进行“广播”，所有的“监听器”收到广播后，进行处理。
 * 如果发现是发给自己的（判断依据 目前是PROCESS_KEY），就进行处理，否则不处理。  
 * 
 * add by kanen 2025-01-09
 *
 * @author kanen
 */
@Component
public class BpmDOCLeaveStatusListener extends BpmProcessInstanceStatusEventListener {

    @Resource
    private DocService docService;

    @Override
    protected String getProcessDefinitionKey() {
//        return DocServiceImpl.PROCESS_KEY;
        return "";
    }

    @Override
    protected void onEvent(BpmProcessInstanceStatusEvent event) {
    	if (!StrUtil.equals(event.getProcessDefinitionKey(), getProcessDefinitionKey())) {
  	      return;
  	  	}
    	docService.updateDocStatus(Long.parseLong(event.getBusinessKey()), event.getStatus());
    }

}
