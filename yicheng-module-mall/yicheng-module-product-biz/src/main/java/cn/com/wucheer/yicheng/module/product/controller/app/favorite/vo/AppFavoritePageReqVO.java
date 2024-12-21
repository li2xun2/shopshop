package cn.com.wucheer.yicheng.module.product.controller.app.favorite.vo;

import cn.com.wucheer.yicheng.framework.common.pojo.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Schema(description = "用户 App - 商品收藏分页查询 Request VO")
@Data
public class AppFavoritePageReqVO extends PageParam {
}
