package com.fuint.module.clientApi.controller;

import com.fuint.common.service.CarLibraryService;
import com.fuint.framework.web.BaseController;
import com.fuint.framework.web.ResponseObject;
import com.fuint.utils.StringUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 会员端车型库controller（品牌/厂商/车系/年款/车型选择）
 *
 * Created by FSQ
 * CopyRight https://www.fuint.cn
 */
@Tag(name="会员端-车型库相关接口")
@RestController
@AllArgsConstructor
@RequestMapping(value = "/clientApi/carLibrary")
public class ClientCarLibraryController extends BaseController {

    /**
     * 车型库服务接口
     * */
    private CarLibraryService carLibraryService;

    /**
     * 品牌列表（按首字母分组，用于选择品牌页）
     */
    @Operation(summary="品牌列表")
    @RequestMapping(value = "/brandList", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject brandList(HttpServletRequest request) {
        String status = request.getParameter("status") == null ? "A" : request.getParameter("status");
        return getSuccessResult(carLibraryService.getBrandGroups(status));
    }

    /**
     * 厂商列表（选择车系页左侧栏）
     */
    @Operation(summary="厂商列表")
    @RequestMapping(value = "/factoryList", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject factoryList(HttpServletRequest request) {
        Integer brandId = parseParamInt(request, "brandId", 0);
        return getSuccessResult(carLibraryService.getFactoryList(brandId, "A"));
    }

    /**
     * 车系列表
     */
    @Operation(summary="车系列表")
    @RequestMapping(value = "/seriesList", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject seriesList(HttpServletRequest request) {
        Integer brandId = parseParamInt(request, "brandId", 0);
        Integer factoryId = parseParamInt(request, "factoryId", 0);
        return getSuccessResult(carLibraryService.getSeriesList(brandId, factoryId, "A"));
    }

    /**
     * 年款列表
     */
    @Operation(summary="年款列表")
    @RequestMapping(value = "/yearList", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject yearList(HttpServletRequest request) {
        Integer seriesId = parseParamInt(request, "seriesId", 0);
        return getSuccessResult(carLibraryService.getYearList(seriesId, "A"));
    }

    /**
     * 车型列表
     */
    @Operation(summary="车型列表")
    @RequestMapping(value = "/modelList", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject modelList(HttpServletRequest request) {
        Integer seriesId = parseParamInt(request, "seriesId", 0);
        Integer yearId = parseParamInt(request, "yearId", 0);
        return getSuccessResult(carLibraryService.getModelList(seriesId, yearId, "A"));
    }

    /**
     * 车型详情（含车型全称/品牌/车系/年款信息）
     */
    @Operation(summary="车型详情")
    @RequestMapping(value = "/modelDetail", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject modelDetail(HttpServletRequest request) {
        Integer modelId = parseParamInt(request, "modelId", 0);
        Map<String, Object> modelInfo = carLibraryService.getModelFullInfo(modelId);
        if (modelInfo == null || modelInfo.isEmpty()) {
            return getFailureResult(201, "车型不存在");
        }
        return getSuccessResult(modelInfo);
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
}
