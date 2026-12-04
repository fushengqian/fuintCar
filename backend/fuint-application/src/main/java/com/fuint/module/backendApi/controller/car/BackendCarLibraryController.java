package com.fuint.module.backendApi.controller.car;

import com.fuint.common.dto.system.AccountInfo;
import com.fuint.common.service.CarLibraryService;
import com.fuint.common.service.SettingService;
import com.fuint.common.util.TokenUtil;
import com.fuint.framework.pagination.PaginationResponse;
import com.fuint.framework.web.BaseController;
import com.fuint.framework.web.ResponseObject;
import com.fuint.repository.model.MtCarBrand;
import com.fuint.repository.model.MtCarFactory;
import com.fuint.repository.model.MtCarModel;
import com.fuint.repository.model.MtCarSeries;
import com.fuint.repository.model.MtCarYear;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 车型库管理controller（品牌/厂商/车系/年款/车型维护）
 *
 * Created by FSQ
 * CopyRight https://www.fuint.cn
 */
@Tag(name="管理端-车型库相关接口")
@RestController
@AllArgsConstructor
@RequestMapping(value = "/backendApi/carLibrary")
public class BackendCarLibraryController extends BaseController {

    /**
     * 车型库服务接口
     * */
    private CarLibraryService carLibraryService;

    /**
     * 系统设置服务接口
     * */
    private SettingService settingService;

    /**
     * 组装列表返回（分页数据 + 图片根目录）
     * */
    private Map<String, Object> buildListResult(PaginationResponse<?> paginationResponse) {
        Map<String, Object> result = new HashMap<>();
        result.put("paginationResponse", paginationResponse);
        result.put("imagePath", settingService.getUploadBasePath());
        return result;
    }

    /**
     * 安全解析整型参数（空值/非数字返回默认值）
     * */
    private Integer parseParamInt(HttpServletRequest request, String name, Integer defaultVal) {
        String value = request.getParameter(name);
        if (value == null || value.trim().isEmpty() || !value.trim().matches("^-?\\d+$")) {
            return defaultVal;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException e) {
            return defaultVal;
        }
    }

    /**
     * 品牌列表
     */
    @Operation(summary="品牌列表")
    @RequestMapping(value = "/brand/list", method = RequestMethod.GET)
    @PreAuthorize("@pms.hasPermission('car:brand:index')")
    public ResponseObject brandList(HttpServletRequest request) {
        Integer page = parseParamInt(request, "page", 1);
        Integer pageSize = parseParamInt(request, "pageSize", 20);
        String name = request.getParameter("name") == null ? "" : request.getParameter("name");
        String status = request.getParameter("status") == null ? "" : request.getParameter("status");
        PaginationResponse<MtCarBrand> paginationResponse = carLibraryService.queryBrandPage(page, pageSize, name, status);
        return getSuccessResult(buildListResult(paginationResponse));
    }

    /**
     * 品牌列表（全部启用，下拉选择用）
     */
    @Operation(summary="品牌下拉列表")
    @RequestMapping(value = "/brand/all", method = RequestMethod.GET)
    public ResponseObject brandAll(HttpServletRequest request) {
        return getSuccessResult(carLibraryService.getBrandGroups(""));
    }

    /**
     * 保存品牌
     */
    @Operation(summary="保存品牌")
    @RequestMapping(value = "/brand/save", method = RequestMethod.POST)
    @PreAuthorize("@pms.hasPermission('car:brand:index')")
    public ResponseObject brandSave(@RequestBody MtCarBrand mtCarBrand) {
        AccountInfo accountInfo = TokenUtil.getAccountInfo();
        carLibraryService.saveBrand(mtCarBrand, accountInfo.getAccountName());
        return getSuccessResult(true);
    }

    /**
     * 删除品牌
     */
    @Operation(summary="删除品牌")
    @RequestMapping(value = "/brand/delete/{id}", method = RequestMethod.GET)
    @PreAuthorize("@pms.hasPermission('car:brand:index')")
    public ResponseObject brandDelete(@PathVariable("id") Integer id) {
        carLibraryService.deleteBrand(id);
        return getSuccessResult(true);
    }

    /**
     * 厂商列表
     */
    @Operation(summary="厂商列表")
    @RequestMapping(value = "/factory/list", method = RequestMethod.GET)
    @PreAuthorize("@pms.hasAnyPermissions('car:brand:index','vehicle:index','cashier:index')")
    public ResponseObject factoryList(HttpServletRequest request) {
        Integer page = parseParamInt(request, "page", 1);
        Integer pageSize = parseParamInt(request, "pageSize", 20);
        Integer brandId = parseParamInt(request, "brandId", 0);
        String name = request.getParameter("name") == null ? "" : request.getParameter("name");
        String status = request.getParameter("status") == null ? "" : request.getParameter("status");
        PaginationResponse<MtCarFactory> paginationResponse = carLibraryService.queryFactoryPage(page, pageSize, brandId, name, status);
        return getSuccessResult(buildListResult(paginationResponse));
    }

    /**
     * 保存厂商
     */
    @Operation(summary="保存厂商")
    @RequestMapping(value = "/factory/save", method = RequestMethod.POST)
    @PreAuthorize("@pms.hasPermission('car:brand:index')")
    public ResponseObject factorySave(@RequestBody MtCarFactory mtCarFactory) {
        AccountInfo accountInfo = TokenUtil.getAccountInfo();
        carLibraryService.saveFactory(mtCarFactory, accountInfo.getAccountName());
        return getSuccessResult(true);
    }

    /**
     * 删除厂商
     */
    @Operation(summary="删除厂商")
    @RequestMapping(value = "/factory/delete/{id}", method = RequestMethod.GET)
    @PreAuthorize("@pms.hasPermission('car:brand:index')")
    public ResponseObject factoryDelete(@PathVariable("id") Integer id) {
        carLibraryService.deleteFactory(id);
        return getSuccessResult(true);
    }

    /**
     * 车系列表
     */
    @Operation(summary="车系列表")
    @RequestMapping(value = "/series/list", method = RequestMethod.GET)
    @PreAuthorize("@pms.hasAnyPermissions('car:series:index','vehicle:index','cashier:index')")
    public ResponseObject seriesList(HttpServletRequest request) {
        Integer page = parseParamInt(request, "page", 1);
        Integer pageSize = parseParamInt(request, "pageSize", 20);
        Integer brandId = parseParamInt(request, "brandId", 0);
        Integer factoryId = parseParamInt(request, "factoryId", 0);
        String name = request.getParameter("name") == null ? "" : request.getParameter("name");
        String status = request.getParameter("status") == null ? "" : request.getParameter("status");
        PaginationResponse<MtCarSeries> paginationResponse = carLibraryService.querySeriesPage(page, pageSize, brandId, factoryId, name, status);
        return getSuccessResult(buildListResult(paginationResponse));
    }

    /**
     * 保存车系
     */
    @Operation(summary="保存车系")
    @RequestMapping(value = "/series/save", method = RequestMethod.POST)
    @PreAuthorize("@pms.hasPermission('car:series:index')")
    public ResponseObject seriesSave(@RequestBody MtCarSeries mtCarSeries) {
        AccountInfo accountInfo = TokenUtil.getAccountInfo();
        carLibraryService.saveSeries(mtCarSeries, accountInfo.getAccountName());
        return getSuccessResult(true);
    }

    /**
     * 删除车系
     */
    @Operation(summary="删除车系")
    @RequestMapping(value = "/series/delete/{id}", method = RequestMethod.GET)
    @PreAuthorize("@pms.hasPermission('car:series:index')")
    public ResponseObject seriesDelete(@PathVariable("id") Integer id) {
        carLibraryService.deleteSeries(id);
        return getSuccessResult(true);
    }

    /**
     * 年款列表
     */
    @Operation(summary="年款列表")
    @RequestMapping(value = "/year/list", method = RequestMethod.GET)
    @PreAuthorize("@pms.hasAnyPermissions('car:model:index','vehicle:index','cashier:index')")
    public ResponseObject yearList(HttpServletRequest request) {
        Integer page = parseParamInt(request, "page", 1);
        Integer pageSize = parseParamInt(request, "pageSize", 20);
        Integer seriesId = parseParamInt(request, "seriesId", 0);
        String name = request.getParameter("name") == null ? "" : request.getParameter("name");
        String status = request.getParameter("status") == null ? "" : request.getParameter("status");
        PaginationResponse<MtCarYear> paginationResponse = carLibraryService.queryYearPage(page, pageSize, seriesId, name, status);
        Map<String, Object> result = buildListResult(paginationResponse);
        // 附加车系名映射（key=车系ID）与每页年款下的车型名列表（key=年款ID）
        List<Integer> seriesIds = new ArrayList<>();
        Map<Integer, List<String>> modelMap = new HashMap<>();
        if (paginationResponse.getContent() != null) {
            for (MtCarYear year : paginationResponse.getContent()) {
                if (year.getSeriesId() != null && !seriesIds.contains(year.getSeriesId())) {
                    seriesIds.add(year.getSeriesId());
                }
                List<String> names = new ArrayList<>();
                for (MtCarModel model : carLibraryService.getModelList(0, year.getId(), "")) {
                    names.add(model.getName());
                }
                modelMap.put(year.getId(), names);
            }
        }
        result.put("modelMap", modelMap);
        result.put("seriesNameMap", carLibraryService.getSeriesNames(seriesIds));
        return getSuccessResult(result);
    }

    /**
     * 保存年款
     */
    @Operation(summary="保存年款")
    @RequestMapping(value = "/year/save", method = RequestMethod.POST)
    @PreAuthorize("@pms.hasPermission('car:model:index')")
    public ResponseObject yearSave(@RequestBody MtCarYear mtCarYear) {
        AccountInfo accountInfo = TokenUtil.getAccountInfo();
        carLibraryService.saveYear(mtCarYear, accountInfo.getAccountName());
        return getSuccessResult(true);
    }

    /**
     * 删除年款
     */
    @Operation(summary="删除年款")
    @RequestMapping(value = "/year/delete/{id}", method = RequestMethod.GET)
    @PreAuthorize("@pms.hasPermission('car:model:index')")
    public ResponseObject yearDelete(@PathVariable("id") Integer id) {
        carLibraryService.deleteYear(id);
        return getSuccessResult(true);
    }

    /**
     * 车型列表
     */
    @Operation(summary="车型列表")
    @RequestMapping(value = "/model/list", method = RequestMethod.GET)
    @PreAuthorize("@pms.hasAnyPermissions('car:model:index','vehicle:index','cashier:index')")
    public ResponseObject modelList(HttpServletRequest request) {
        Integer page = parseParamInt(request, "page", 1);
        Integer pageSize = parseParamInt(request, "pageSize", 20);
        Integer seriesId = parseParamInt(request, "seriesId", 0);
        Integer yearId = parseParamInt(request, "yearId", 0);
        String name = request.getParameter("name") == null ? "" : request.getParameter("name");
        String status = request.getParameter("status") == null ? "" : request.getParameter("status");
        PaginationResponse<MtCarModel> paginationResponse = carLibraryService.queryModelPage(page, pageSize, seriesId, yearId, name, status);
        Map<String, Object> result = buildListResult(paginationResponse);
        // 附加车系名映射（key=车系ID）
        List<Integer> seriesIds = new ArrayList<>();
        if (paginationResponse.getContent() != null) {
            for (MtCarModel model : paginationResponse.getContent()) {
                if (model.getSeriesId() != null && !seriesIds.contains(model.getSeriesId())) {
                    seriesIds.add(model.getSeriesId());
                }
            }
        }
        result.put("seriesNameMap", carLibraryService.getSeriesNames(seriesIds));
        return getSuccessResult(result);
    }

    /**
     * 保存车型
     */
    @Operation(summary="保存车型")
    @RequestMapping(value = "/model/save", method = RequestMethod.POST)
    @PreAuthorize("@pms.hasPermission('car:model:index')")
    public ResponseObject modelSave(@RequestBody MtCarModel mtCarModel) {
        AccountInfo accountInfo = TokenUtil.getAccountInfo();
        carLibraryService.saveModel(mtCarModel, accountInfo.getAccountName());
        return getSuccessResult(true);
    }

    /**
     * 删除车型
     */
    @Operation(summary="删除车型")
    @RequestMapping(value = "/model/delete/{id}", method = RequestMethod.GET)
    @PreAuthorize("@pms.hasPermission('car:model:index')")
    public ResponseObject modelDelete(@PathVariable("id") Integer id) {
        carLibraryService.deleteModel(id);
        return getSuccessResult(true);
    }
}
