package cn.com.wucheer.yicheng.module.system.controller.admin.doc;

import org.springframework.web.bind.annotation.*;
import jakarta.annotation.Resource;
import org.springframework.validation.annotation.Validated;
import org.springframework.security.access.prepost.PreAuthorize;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.Operation;

import jakarta.validation.constraints.*;
import jakarta.validation.*;
import jakarta.servlet.http.*;
import java.util.*;
import java.io.IOException;

import cn.com.wucheer.yicheng.framework.common.pojo.PageParam;
import cn.com.wucheer.yicheng.framework.common.pojo.PageResult;
import cn.com.wucheer.yicheng.framework.common.pojo.CommonResult;
import cn.com.wucheer.yicheng.framework.common.util.object.BeanUtils;
import static cn.com.wucheer.yicheng.framework.common.pojo.CommonResult.success;

import cn.com.wucheer.yicheng.framework.excel.core.util.ExcelUtils;

import cn.com.wucheer.yicheng.framework.apilog.core.annotation.ApiAccessLog;
import static cn.com.wucheer.yicheng.framework.apilog.core.enums.OperateTypeEnum.*;

import cn.com.wucheer.yicheng.module.system.controller.admin.doc.vo.*;
import cn.com.wucheer.yicheng.module.system.dal.dataobject.doc.DocDO;
import cn.com.wucheer.yicheng.module.system.service.doc.DocService;

@Tag(name = "管理后台 - 在线文档")
@RestController
@RequestMapping("/system/doc")
@Validated
public class DocController {

    @Resource
    private DocService docService;

    @PostMapping("/create")
    @Operation(summary = "创建在线文档")
//    @PreAuthorize("@ss.hasPermission('system:doc:create')")
    public CommonResult<Long> createDoc(@Valid @RequestBody DocSaveReqVO createReqVO) {
        return success(docService.createDoc(createReqVO));
    }
    
    @PostMapping("/submmit")
    @Operation(summary = "保存并提交在线文档")
//    @PreAuthorize("@ss.hasPermission('system:doc:create')")
    public CommonResult<Long> submmitDoc(@Valid @RequestBody DocSaveReqVO createReqVO) {
    	return success(docService.submmitDoc(createReqVO));
    }

    @PutMapping("/update")
    @Operation(summary = "更新在线文档")
//    @PreAuthorize("@ss.hasPermission('system:doc:update')")
    public CommonResult<Boolean> updateDoc(@Valid @RequestBody DocSaveReqVO updateReqVO) {
        docService.updateDoc(updateReqVO);
        return success(true);
    }

    @DeleteMapping("/delete")
    @Operation(summary = "删除在线文档")
    @Parameter(name = "id", description = "编号", required = true)
//    @PreAuthorize("@ss.hasPermission('system:doc:delete')")
    public CommonResult<Boolean> deleteDoc(@RequestParam("id") Long id) {
        docService.deleteDoc(id);
        return success(true);
    }

    @GetMapping("/get")
    @Operation(summary = "获得在线文档")
    @Parameter(name = "id", description = "编号", required = true, example = "1024")
//    @PreAuthorize("@ss.hasPermission('system:doc:query')")
    public CommonResult<DocRespVO> getDoc(@RequestParam("id") String id) {
//        DocDO doc = docService.getDoc(id);
        DocDO doc = docService.getDocByIntancesId(id);
        return success(BeanUtils.toBean(doc, DocRespVO.class));
    }

    @GetMapping("/page")
    @Operation(summary = "获得在线文档分页")
//    @PreAuthorize("@ss.hasPermission('system:doc:query')")
    public CommonResult<PageResult<DocRespVO>> getDocPage(@Valid DocPageReqVO pageReqVO) {
        PageResult<DocDO> pageResult = docService.getDocPage(pageReqVO);
        return success(BeanUtils.toBean(pageResult, DocRespVO.class));
    }

    @GetMapping("/export-excel")
    @Operation(summary = "导出在线文档 Excel")
//    @PreAuthorize("@ss.hasPermission('system:doc:export')")
    @ApiAccessLog(operateType = EXPORT)
    public void exportDocExcel(@Valid DocPageReqVO pageReqVO,
              HttpServletResponse response) throws IOException {
        pageReqVO.setPageSize(PageParam.PAGE_SIZE_NONE);
        List<DocDO> list = docService.getDocPage(pageReqVO).getList();
        // 导出 Excel
        ExcelUtils.write(response, "在线文档.xls", "数据", DocRespVO.class,
                        BeanUtils.toBean(list, DocRespVO.class));
    }

}