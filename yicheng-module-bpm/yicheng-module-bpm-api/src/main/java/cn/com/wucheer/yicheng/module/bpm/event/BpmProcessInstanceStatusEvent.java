package cn.com.wucheer.yicheng.module.bpm.event;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import org.springframework.context.ApplicationEvent;

/**
 * 流程实例的状态（结果）发生变化的 Event
 *
 * @author kanen
 */
@SuppressWarnings("ALL")
@Data
public class BpmProcessInstanceStatusEvent extends ApplicationEvent {

    /**
     * 流程实例的编号
     */
    @NotNull(message = "流程实例的编号不能为空")
    private String id;
    /**
     * 流程实例的 key
     */
    @NotNull(message = "流程实例的 key 不能为空")
    private String processDefinitionKey;
    /**
     * 流程实例的结果
     */
    @NotNull(message = "流程实例的状态不能为空")
    private Integer status;
    /**
     * 流程实例对应的业务标识
     * 例如说，请假
     */
    private String businessKey;
    
    /**
     * 流程实例的 分类：用于处理状态监听，可以根据processDefinitionKey处理，也可以根据分类处理，
     * 这样，一个流程表单 可以设计不同的流程。比如 文档表单，可以做水冷计划，也可以做风冷计划。
     */
    private String processType;

    public BpmProcessInstanceStatusEvent(Object source) {
        super(source);
    }

}
