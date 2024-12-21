package cn.com.wucheer.yicheng.module.infra.convert.file;

import cn.com.wucheer.yicheng.module.infra.controller.admin.file.vo.config.FileConfigSaveReqVO;
import cn.com.wucheer.yicheng.module.infra.dal.dataobject.file.FileConfigDO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

/**
 * 文件配置 Convert
 *
 * @author kanen
 */
@Mapper
public interface FileConfigConvert {

    FileConfigConvert INSTANCE = Mappers.getMapper(FileConfigConvert.class);

    @Mapping(target = "config", ignore = true)
    FileConfigDO convert(FileConfigSaveReqVO bean);

}
