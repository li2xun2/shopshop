package cn.com.wucheer.yicheng.module.member.convert.address;

import cn.com.wucheer.yicheng.framework.ip.core.utils.AreaUtils;
import cn.com.wucheer.yicheng.module.member.api.address.dto.MemberAddressRespDTO;
import cn.com.wucheer.yicheng.module.member.controller.admin.address.vo.AddressRespVO;
import cn.com.wucheer.yicheng.module.member.controller.app.address.vo.AppAddressCreateReqVO;
import cn.com.wucheer.yicheng.module.member.controller.app.address.vo.AppAddressRespVO;
import cn.com.wucheer.yicheng.module.member.controller.app.address.vo.AppAddressUpdateReqVO;
import cn.com.wucheer.yicheng.module.member.dal.dataobject.address.MemberAddressDO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * 用户收件地址 Convert
 *
 * @author kanen
 */
@Mapper
public interface AddressConvert {

    AddressConvert INSTANCE = Mappers.getMapper(AddressConvert.class);

    MemberAddressDO convert(AppAddressCreateReqVO bean);

    MemberAddressDO convert(AppAddressUpdateReqVO bean);

    @Mapping(source = "areaId", target = "areaName",  qualifiedByName = "convertAreaIdToAreaName")
    AppAddressRespVO convert(MemberAddressDO bean);

    List<AppAddressRespVO> convertList(List<MemberAddressDO> list);

    MemberAddressRespDTO convert02(MemberAddressDO bean);

    @Named("convertAreaIdToAreaName")
    default String convertAreaIdToAreaName(Integer areaId) {
        return AreaUtils.format(areaId);
    }

    List<AddressRespVO> convertList2(List<MemberAddressDO> list);

}
