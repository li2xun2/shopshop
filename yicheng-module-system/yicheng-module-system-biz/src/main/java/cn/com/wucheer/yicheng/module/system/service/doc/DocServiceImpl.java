package cn.com.wucheer.yicheng.module.system.service.doc;

import static cn.com.wucheer.yicheng.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.com.wucheer.yicheng.module.system.enums.ErrorCodeConstants.DOC_NOT_EXISTS;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.framework.common.util.object.BeanUtils;
import cn.com.wucheer.yicheng.module.bpm.api.task.BpmProcessInstanceApi;
import cn.com.wucheer.yicheng.module.bpm.api.task.dto.BpmProcessInstanceCreateReqDTO;
import cn.com.wucheer.yicheng.module.system.controller.admin.doc.vo.DocPageReqVO;
import cn.com.wucheer.yicheng.module.system.controller.admin.doc.vo.DocSaveReqVO;
import cn.com.wucheer.yicheng.module.system.dal.dataobject.doc.DocDO;
import cn.com.wucheer.yicheng.module.system.dal.mysql.doc.DocMapper;
import jakarta.annotation.Resource;

/**
 * 在线文档 Service 实现类
 *
 * @author 管理员
 */
@Service
@Validated
public class DocServiceImpl implements DocService {
	
	/**
     * 在线文档对应的流程定义 KEY
     */
    public static final String PROCESS_KEY = "B1";

    @Resource
    private DocMapper docMapper;
    
    @Resource
    private BpmProcessInstanceApi processInstanceApi;

    @Override
    public Long createDoc(DocSaveReqVO createReqVO) {
        // 插入
        DocDO doc = BeanUtils.toBean(createReqVO, DocDO.class);
        docMapper.insert(doc);
        
        
        // 发起 BPM 流程
        Map<String, Object> processInstanceVariables = new HashMap<>();
        String processInstanceId = processInstanceApi.createProcessInstance(createReqVO.getCreateuserid(),
                new BpmProcessInstanceCreateReqDTO().setProcessDefinitionKey(PROCESS_KEY)
                        .setVariables(processInstanceVariables).setBusinessKey(String.valueOf(doc.getId()))
                        );

        // 将工作流的编号，更新到 OA 请假单中
        docMapper.updateById(new DocDO().setId(doc.getId()).setProcessInstanceId(processInstanceId));
        // 返回
        return doc.getId();
    }

    @Override
    public void updateDoc(DocSaveReqVO updateReqVO) {
        // 校验存在
        validateDocExists(updateReqVO.getId());
        // 更新
        DocDO updateObj = BeanUtils.toBean(updateReqVO, DocDO.class);
        docMapper.updateById(updateObj);
    }

    @Override
    public void deleteDoc(Long id) {
        // 校验存在
        validateDocExists(id);
        // 删除
        docMapper.deleteById(id);
    }

    private void validateDocExists(Long id) {
        if (docMapper.selectById(id) == null) {
            throw exception(DOC_NOT_EXISTS);
        }
    }

    @Override
    public DocDO getDoc(Long id) {
        return docMapper.selectById(id);
    }
    
    @Override
    public DocDO getDocByIntancesId(String id) {
        return docMapper.selectOne("process_instance_id", id);
    }

    @Override
    public PageResult<DocDO> getDocPage(DocPageReqVO pageReqVO) {
        return docMapper.selectPage(pageReqVO);
    }
    
    @Override
    public void updateDocStatus(Long id, Integer status) {
    	validateDocExists(id);
    	docMapper.updateById(new DocDO().setId(id).setStatus(status));
    }

}