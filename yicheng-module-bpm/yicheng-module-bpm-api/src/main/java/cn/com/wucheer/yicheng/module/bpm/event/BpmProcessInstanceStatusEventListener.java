package cn.com.wucheer.yicheng.module.bpm.event;

import cn.hutool.core.util.StrUtil;
import org.springframework.context.ApplicationListener;

/**
 * {@link BpmProcessInstanceStatusEvent} 的监听器
 *
 * @author kanen
 */
public abstract class BpmProcessInstanceStatusEventListener
        implements ApplicationListener<BpmProcessInstanceStatusEvent> {

    @Override
    public final void onApplicationEvent(BpmProcessInstanceStatusEvent event) {
    	
    	//为了 不用在代码中写死 processKey -- add by hanmanyi 2025-01-08
    	// 该校验放到每个监听的实现器里去（onEvent方法中）
//        if (!StrUtil.equals(event.getProcessDefinitionKey(), getProcessDefinitionKey())) {
//            return;
//        }
        onEvent(event);
    }

    /**
     * @return 返回监听的流程定义 Key
     */
    protected abstract String getProcessDefinitionKey();

    /**
     * 处理事件
     *
     * @param event 事件
     */
    protected abstract void onEvent(BpmProcessInstanceStatusEvent event);

}
