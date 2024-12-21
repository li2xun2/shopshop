package cn.com.wucheer.yicheng.module.product.convert.brand;

import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.module.product.controller.admin.brand.vo.ProductBrandCreateReqVO;
import cn.com.wucheer.yicheng.module.product.controller.admin.brand.vo.ProductBrandRespVO;
import cn.com.wucheer.yicheng.module.product.controller.admin.brand.vo.ProductBrandSimpleRespVO;
import cn.com.wucheer.yicheng.module.product.controller.admin.brand.vo.ProductBrandUpdateReqVO;
import cn.com.wucheer.yicheng.module.product.dal.dataobject.brand.ProductBrandDO;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 品牌 Convert
 *
 * @author kanen
 */
@Mapper
public interface ProductBrandConvert {

    ProductBrandConvert INSTANCE = Mappers.getMapper(ProductBrandConvert.class);

    ProductBrandDO convert(ProductBrandCreateReqVO bean);

    ProductBrandDO convert(ProductBrandUpdateReqVO bean);

    ProductBrandRespVO convert(ProductBrandDO bean);

    List<ProductBrandSimpleRespVO> convertList1(List<ProductBrandDO> list);

    List<ProductBrandRespVO> convertList(List<ProductBrandDO> list);

    PageResult<ProductBrandRespVO> convertPage(PageResult<ProductBrandDO> page);

}
