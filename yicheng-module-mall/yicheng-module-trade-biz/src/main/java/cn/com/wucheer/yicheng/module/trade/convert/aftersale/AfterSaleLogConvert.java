package cn.com.wucheer.yicheng.module.trade.convert.aftersale;

import cn.com.wucheer.yicheng.module.trade.dal.dataobject.aftersale.AfterSaleLogDO;
import cn.com.wucheer.yicheng.module.trade.service.aftersale.bo.AfterSaleLogCreateReqBO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface AfterSaleLogConvert {

    AfterSaleLogConvert INSTANCE = Mappers.getMapper(AfterSaleLogConvert.class);

    AfterSaleLogDO convert(AfterSaleLogCreateReqBO bean);

}
