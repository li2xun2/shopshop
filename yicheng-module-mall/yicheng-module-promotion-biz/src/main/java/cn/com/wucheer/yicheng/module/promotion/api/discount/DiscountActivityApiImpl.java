package cn.com.wucheer.yicheng.module.promotion.api.discount;

import cn.com.wucheer.yicheng.framework.common.util.object.BeanUtils;
import cn.com.wucheer.yicheng.module.promotion.api.discount.dto.DiscountProductRespDTO;
import cn.com.wucheer.yicheng.module.promotion.dal.dataobject.discount.DiscountProductDO;
import cn.com.wucheer.yicheng.module.promotion.service.discount.DiscountActivityService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.Collection;
import java.util.List;

/**
 * 限时折扣 API 实现类
 *
 * @author kanen
 */
@Service
@Validated
public class DiscountActivityApiImpl implements DiscountActivityApi {

    @Resource
    private DiscountActivityService discountActivityService;

    @Override
    public List<DiscountProductRespDTO> getMatchDiscountProductListBySkuIds(Collection<Long> skuIds) {
        List<DiscountProductDO> list = discountActivityService.getMatchDiscountProductListBySkuIds(skuIds);
        return BeanUtils.toBean(list, DiscountProductRespDTO.class);
    }

}
