package cn.com.wucheer.yicheng.module.system.dal.mysql.doc;

import java.util.*;

import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.com.wucheer.yicheng.framework.mybatis.core.mapper.BaseMapperX;
import cn.com.wucheer.yicheng.module.system.dal.dataobject.doc.DocDO;
import org.apache.ibatis.annotations.Mapper;
import cn.com.wucheer.yicheng.module.system.controller.admin.doc.vo.*;

/**
 * 在线文档 Mapper
 *
 * @author 管理员
 */
@Mapper
public interface DocMapper extends BaseMapperX<DocDO> {

    default PageResult<DocDO> selectPage(DocPageReqVO reqVO) {
        return selectPage(reqVO, new LambdaQueryWrapperX<DocDO>()
                .likeIfPresent(DocDO::getCreaterusername, reqVO.getCreaterusername())
                .betweenIfPresent(DocDO::getCreatetime, reqVO.getCreatetime())
                .eqIfPresent(DocDO::getTitle, reqVO.getTitle())
                .orderByDesc(DocDO::getId));
    }

}