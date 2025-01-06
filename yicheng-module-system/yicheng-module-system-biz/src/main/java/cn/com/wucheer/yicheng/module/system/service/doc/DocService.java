package cn.com.wucheer.yicheng.module.system.service.doc;

import java.util.*;
import jakarta.validation.*;
import cn.com.wucheer.yicheng.module.system.controller.admin.doc.vo.*;
import cn.com.wucheer.yicheng.module.system.dal.dataobject.doc.DocDO;
import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.framework.common.pojo.PageParam;

/**
 * 在线文档 Service 接口
 *
 * @author 管理员
 */
public interface DocService {

    /**
     * 创建在线文档
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long createDoc(@Valid DocSaveReqVO createReqVO);
    
    /**
     * 保存并提交在线文档
     *
     * @param createReqVO 创建信息
     * @return 编号
     */
    Long submmitDoc(@Valid DocSaveReqVO createReqVO);


    /**
     * 更新在线文档
     *
     * @param updateReqVO 更新信息
     */
    void updateDoc(@Valid DocSaveReqVO updateReqVO);

    /**
     * 删除在线文档
     *
     * @param id 编号
     */
    void deleteDoc(Long id);

    /**
     * 获得在线文档
     *
     * @param id 编号
     * @return 在线文档
     */
    DocDO getDoc(Long id);
    
    /**
     * 获得在线文档
     *
     * @param id 流程实例ID
     * @return 在线文档
     */
    DocDO getDocByIntancesId(String id);

    /**
     * 获得在线文档分页
     *
     * @param pageReqVO 分页查询
     * @return 在线文档分页
     */
    PageResult<DocDO> getDocPage(DocPageReqVO pageReqVO);
    
    /**
     * 更新申请的状态
     *
     * @param id 编号
     * @param status 结果
     */
    void updateDocStatus(Long id, Integer status);

}