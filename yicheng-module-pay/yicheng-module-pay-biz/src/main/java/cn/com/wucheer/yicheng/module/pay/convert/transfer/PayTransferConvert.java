package cn.com.wucheer.yicheng.module.pay.convert.transfer;

import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.framework.pay.core.client.dto.transfer.PayTransferUnifiedReqDTO;
import cn.com.wucheer.yicheng.module.pay.api.transfer.dto.PayTransferCreateReqDTO;
import cn.com.wucheer.yicheng.module.pay.controller.admin.demo.vo.transfer.PayDemoTransferCreateReqVO;
import cn.com.wucheer.yicheng.module.pay.controller.admin.transfer.vo.PayTransferCreateReqVO;
import cn.com.wucheer.yicheng.module.pay.controller.admin.transfer.vo.PayTransferPageItemRespVO;
import cn.com.wucheer.yicheng.module.pay.controller.admin.transfer.vo.PayTransferRespVO;
import cn.com.wucheer.yicheng.module.pay.dal.dataobject.transfer.PayTransferDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

@Mapper
public interface PayTransferConvert {

    PayTransferConvert INSTANCE = Mappers.getMapper(PayTransferConvert.class);

    PayTransferDO convert(PayTransferCreateReqDTO dto);

    PayTransferUnifiedReqDTO convert2(PayTransferDO dto);

    PayTransferCreateReqDTO convert(PayTransferCreateReqVO vo);

    PayTransferCreateReqDTO convert(PayDemoTransferCreateReqVO vo);

    PayTransferRespVO convert(PayTransferDO bean);

    PageResult<PayTransferPageItemRespVO> convertPage(PageResult<PayTransferDO> pageResult);

}
