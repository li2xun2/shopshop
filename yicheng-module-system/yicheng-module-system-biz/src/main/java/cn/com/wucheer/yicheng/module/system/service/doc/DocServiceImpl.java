package cn.com.wucheer.yicheng.module.system.service.doc;

import org.springframework.stereotype.Service;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import cn.com.wucheer.yicheng.module.system.controller.admin.doc.vo.*;
import cn.com.wucheer.yicheng.module.system.dal.dataobject.doc.DocDO;
import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.framework.common.pojo.PageParam;
import cn.com.wucheer.yicheng.framework.common.util.object.BeanUtils;

import cn.com.wucheer.yicheng.module.system.dal.mysql.doc.DocMapper;

import static cn.com.wucheer.yicheng.framework.common.exception.util.ServiceExceptionUtil.exception;
import static cn.com.wucheer.yicheng.module.system.enums.ErrorCodeConstants.*;

/**
 * 在线文档 Service 实现类
 *
 * @author 管理员
 */
@Service
@Validated
public class DocServiceImpl implements DocService {

    @Resource
    private DocMapper docMapper;

    @Override
    public Long createDoc(DocSaveReqVO createReqVO) {
        // 插入
        DocDO doc = BeanUtils.toBean(createReqVO, DocDO.class);
        docMapper.insert(doc);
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
    public PageResult<DocDO> getDocPage(DocPageReqVO pageReqVO) {
        return docMapper.selectPage(pageReqVO);
    }

}