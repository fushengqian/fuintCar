package com.fuint.common.service;

import com.fuint.framework.pagination.PaginationResponse;
import com.fuint.repository.model.*;

import java.util.List;
import java.util.Map;

/**
 * 车型库业务接口（品牌/厂商/车系/年款/车型）
 *
 * Created by FSQ
 * CopyRight https://www.fuint.cn
 */
public interface CarLibraryService {

    /**
     * 品牌列表（按首字母分组，会员端选择品牌用）
     *
     * @param status 状态，空代表全部
     * @return [{letter:'A', brands:[{id,name,logo}]}]
     * */
    List<Map<String, Object>> getBrandGroups(String status);

    /**
     * 品牌列表（平铺，定时任务同步用）
     *
     * @param status 状态，空代表全部
     * */
    List<MtCarBrand> getBrandList(String status);

    /**
     * 厂商列表
     * */
    List<MtCarFactory> getFactoryList(Integer brandId, String status);

    /**
     * 车系列表
     * */
    List<MtCarSeries> getSeriesList(Integer brandId, Integer factoryId, String status);

    /**
     * 批量获取车系名（key=车系ID）
     * */
    Map<Integer, String> getSeriesNames(List<Integer> seriesIds);

    /**
     * 年款列表
     * */
    List<MtCarYear> getYearList(Integer seriesId, String status);

    /**
     * 车型列表
     * */
    List<MtCarModel> getModelList(Integer seriesId, Integer yearId, String status);

    /**
     * 车型详情（含品牌/厂商/车系/年款信息与车型全称）
     * @return {model, brandId, brandName, factoryId, factoryName, seriesId, seriesName, yearId, yearName, fullName}
     * */
    Map<String, Object> getModelFullInfo(Integer modelId);

    /**
     * 品牌分页查询
     * */
    PaginationResponse<MtCarBrand> queryBrandPage(Integer page, Integer pageSize, String name, String status);

    /**
     * 厂商分页查询
     * */
    PaginationResponse<MtCarFactory> queryFactoryPage(Integer page, Integer pageSize, Integer brandId, String name, String status);

    /**
     * 车系分页查询
     * */
    PaginationResponse<MtCarSeries> querySeriesPage(Integer page, Integer pageSize, Integer brandId, Integer factoryId, String name, String status);

    /**
     * 年款分页查询
     * */
    PaginationResponse<MtCarYear> queryYearPage(Integer page, Integer pageSize, Integer seriesId, String name, String status);

    /**
     * 车型分页查询
     * */
    PaginationResponse<MtCarModel> queryModelPage(Integer page, Integer pageSize, Integer seriesId, Integer yearId, String name, String status);

    /**
     * 保存品牌（新增或更新）
     * */
    MtCarBrand saveBrand(MtCarBrand mtCarBrand, String operator);

    /**
     * 保存厂商
     * */
    MtCarFactory saveFactory(MtCarFactory mtCarFactory, String operator);

    /**
     * 保存车系
     * */
    MtCarSeries saveSeries(MtCarSeries mtCarSeries, String operator);

    /**
     * 保存年款
     * */
    MtCarYear saveYear(MtCarYear mtCarYear, String operator);

    /**
     * 保存车型
     * */
    MtCarModel saveModel(MtCarModel mtCarModel, String operator);

    /**
     * 删除品牌（软删除）
     * */
    void deleteBrand(Integer id);

    /**
     * 删除厂商
     * */
    void deleteFactory(Integer id);

    /**
     * 删除车系
     * */
    void deleteSeries(Integer id);

    /**
     * 删除年款
     * */
    void deleteYear(Integer id);

    /**
     * 删除车型
     * */
    void deleteModel(Integer id);
}
