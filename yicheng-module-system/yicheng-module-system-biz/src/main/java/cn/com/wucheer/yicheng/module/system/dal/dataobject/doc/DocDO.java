package cn.com.wucheer.yicheng.module.system.dal.dataobject.doc;

import lombok.*;
import java.util.*;
import java.time.LocalDateTime;
import com.baomidou.mybatisplus.annotation.*;
import cn.com.wucheer.yicheng.framework.mybatis.core.dataobject.BaseDO;
import cn.com.wucheer.yicheng.module.bpm.enums.task.BpmTaskStatusEnum;

/**
 * 在线文档 DO
 *
 * @author 管理员
 */
@TableName("system_doc")
@KeySequence("system_doc_seq") // 用于 Oracle、PostgreSQL、Kingbase、DB2、H2 数据库的主键自增。如果是 MySQL 等数据库，可不写。
@Data
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper = true)
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocDO extends BaseDO {

    /**
     * ID
     */
    @TableId
    private Long id;
    /**
     * 创建人ID
     */
    private Long createuserid;
    /**
     * 创建人名称
     */
    private String createrusername;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 文档内容
     */
    private String content;
    /**
     * 标题
     */
    private String title;
    /**
     * 扩展1
     */
    private String ext1;
    /**
     * 扩展2
     */
    private String ext2;
    /**
     * 扩展3
     */
    private String ext3;
    /**
     * 扩展4
     */
    private String ext4;
    /**
     * 扩展5
     */
    private String ext5;
    /**
     * 文档类型
     */
    private String doctype;
    /**
     * 文档后缀
     */
    private String docsubfix;
    /**
     * 文档名称
     */
    private String docname;
    /**
     * 所属分类
     */
    private String docclass;
    /**
     * 所属项目
     */
    private String docproject;
    
    /**
     * 对应的流程编号
     *
     * 关联 ProcessInstance 的 id 属性
     */
    private String processInstanceId;
    
    /**
     * 审批结果
     *
     * 枚举 {@link BpmTaskStatusEnum}
     * 考虑到简单，所以直接复用了 BpmProcessInstanceStatusEnum 枚举，也可以自己定义一个枚举哈
     */
    private Integer status;

}