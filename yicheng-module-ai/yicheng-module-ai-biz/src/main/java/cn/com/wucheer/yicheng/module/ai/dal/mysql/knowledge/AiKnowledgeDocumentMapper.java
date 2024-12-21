package cn.com.wucheer.yicheng.module.ai.dal.mysql.knowledge;

import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.framework.mybatis.core.mapper.BaseMapperX;
import cn.com.wucheer.yicheng.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.com.wucheer.yicheng.module.ai.controller.admin.knowledge.vo.document.AiKnowledgeDocumentPageReqVO;
import cn.com.wucheer.yicheng.module.ai.dal.dataobject.knowledge.AiKnowledgeDocumentDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * AI 知识库-文档 Mapper
 *
 * @author xiaoxin
 */
@Mapper
public interface AiKnowledgeDocumentMapper extends BaseMapperX<AiKnowledgeDocumentDO> {

    default PageResult<AiKnowledgeDocumentDO> selectPage(AiKnowledgeDocumentPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<AiKnowledgeDocumentDO>()
                .likeIfPresent(AiKnowledgeDocumentDO::getName, reqVO.getName())
                .orderByDesc(AiKnowledgeDocumentDO::getId));
    }

}
