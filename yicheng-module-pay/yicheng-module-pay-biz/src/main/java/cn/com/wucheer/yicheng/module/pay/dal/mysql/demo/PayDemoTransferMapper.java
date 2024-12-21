package cn.com.wucheer.yicheng.module.pay.dal.mysql.demo;

import cn.com.wucheer.yicheng.framework.common.pojo.PageParam;
import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.framework.mybatis.core.mapper.BaseMapperX;
import cn.com.wucheer.yicheng.framework.mybatis.core.query.LambdaQueryWrapperX;
import cn.com.wucheer.yicheng.module.pay.dal.dataobject.demo.PayDemoTransferDO;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface PayDemoTransferMapper extends BaseMapperX<PayDemoTransferDO> {

    default  PageResult<PayDemoTransferDO> selectPage(PageParam pageParam){
        return selectPage(pageParam, new LambdaQueryWrapperX<PayDemoTransferDO>()
                .orderByDesc(PayDemoTransferDO::getId));
    }
}