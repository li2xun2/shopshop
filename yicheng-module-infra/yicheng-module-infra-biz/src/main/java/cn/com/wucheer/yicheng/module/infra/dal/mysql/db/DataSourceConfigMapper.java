package cn.com.wucheer.yicheng.module.infra.dal.mysql.db;

import cn.com.wucheer.yicheng.framework.mybatis.core.mapper.BaseMapperX;
import cn.com.wucheer.yicheng.module.infra.dal.dataobject.db.DataSourceConfigDO;
import org.apache.ibatis.annotations.Mapper;

/**
 * 数据源配置 Mapper
 *
 * @author kanen
 */
@Mapper
public interface DataSourceConfigMapper extends BaseMapperX<DataSourceConfigDO> {
}
