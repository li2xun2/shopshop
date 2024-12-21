package cn.com.wucheer.yicheng.module.pay.convert.wallet;

import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.framework.common.util.collection.CollectionUtils;
import cn.com.wucheer.yicheng.framework.common.util.collection.MapUtils;
import cn.com.wucheer.yicheng.framework.common.util.object.BeanUtils;
import cn.com.wucheer.yicheng.framework.dict.core.DictFrameworkUtils;
import cn.com.wucheer.yicheng.module.pay.controller.app.wallet.vo.recharge.AppPayWalletRechargeCreateRespVO;
import cn.com.wucheer.yicheng.module.pay.controller.app.wallet.vo.recharge.AppPayWalletRechargeRespVO;
import cn.com.wucheer.yicheng.module.pay.dal.dataobject.order.PayOrderDO;
import cn.com.wucheer.yicheng.module.pay.dal.dataobject.wallet.PayWalletRechargeDO;
import cn.com.wucheer.yicheng.module.pay.enums.DictTypeConstants;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.Map;

@Mapper
public interface PayWalletRechargeConvert {

    PayWalletRechargeConvert INSTANCE = Mappers.getMapper(PayWalletRechargeConvert.class);

    @Mapping(target = "totalPrice", expression = "java( payPrice + bonusPrice)")
    PayWalletRechargeDO convert(Long walletId, Integer payPrice, Integer bonusPrice, Long packageId);

    AppPayWalletRechargeCreateRespVO convert(PayWalletRechargeDO bean);

    default PageResult<AppPayWalletRechargeRespVO> convertPage(PageResult<PayWalletRechargeDO> pageResult,
                                                               List<PayOrderDO> payOrderList) {
        PageResult<AppPayWalletRechargeRespVO> voPageResult = BeanUtils.toBean(pageResult, AppPayWalletRechargeRespVO.class);
        Map<Long, PayOrderDO> payOrderMap = CollectionUtils.convertMap(payOrderList, PayOrderDO::getId);
        voPageResult.getList().forEach(recharge -> {
            recharge.setPayChannelName(DictFrameworkUtils.getDictDataLabel(
                    DictTypeConstants.CHANNEL_CODE, recharge.getPayChannelCode()));
            MapUtils.findAndThen(payOrderMap, recharge.getPayOrderId(),
                    order -> recharge.setPayOrderChannelOrderNo(order.getChannelOrderNo()));
        });
        return voPageResult;
    }

}
