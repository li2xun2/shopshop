package cn.com.wucheer.yicheng.module.trade.convert.delivery;

import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.module.trade.controller.admin.delivery.vo.express.*;
import cn.com.wucheer.yicheng.module.trade.controller.admin.delivery.vo.express.DeliveryExpressCreateReqVO;
import cn.com.wucheer.yicheng.module.trade.controller.admin.delivery.vo.express.DeliveryExpressExcelVO;
import cn.com.wucheer.yicheng.module.trade.controller.admin.delivery.vo.express.DeliveryExpressRespVO;
import cn.com.wucheer.yicheng.module.trade.controller.admin.delivery.vo.express.DeliveryExpressUpdateReqVO;
import cn.com.wucheer.yicheng.module.trade.controller.app.delivery.vo.express.AppDeliveryExpressRespVO;
import cn.com.wucheer.yicheng.module.trade.dal.dataobject.delivery.DeliveryExpressDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper
public interface DeliveryExpressConvert {

    DeliveryExpressConvert INSTANCE = Mappers.getMapper(DeliveryExpressConvert.class);

    DeliveryExpressDO convert(DeliveryExpressCreateReqVO bean);

    DeliveryExpressDO convert(DeliveryExpressUpdateReqVO bean);

    DeliveryExpressRespVO convert(DeliveryExpressDO bean);

    List<DeliveryExpressRespVO> convertList(List<DeliveryExpressDO> list);

    PageResult<DeliveryExpressRespVO> convertPage(PageResult<DeliveryExpressDO> page);

    List<DeliveryExpressExcelVO> convertList02(List<DeliveryExpressDO> list);

    List<DeliveryExpressSimpleRespVO> convertList1(List<DeliveryExpressDO> list);

    List<AppDeliveryExpressRespVO> convertList03(List<DeliveryExpressDO> list);

}
