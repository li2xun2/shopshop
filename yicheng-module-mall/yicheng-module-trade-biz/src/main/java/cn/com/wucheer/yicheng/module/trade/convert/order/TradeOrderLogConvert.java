package cn.com.wucheer.yicheng.module.trade.convert.order;

import cn.com.wucheer.yicheng.module.trade.dal.dataobject.order.TradeOrderLogDO;
import cn.com.wucheer.yicheng.module.trade.service.order.bo.TradeOrderLogCreateReqBO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface TradeOrderLogConvert {

    TradeOrderLogConvert INSTANCE = Mappers.getMapper(TradeOrderLogConvert.class);

    TradeOrderLogDO convert(TradeOrderLogCreateReqBO bean);

}
