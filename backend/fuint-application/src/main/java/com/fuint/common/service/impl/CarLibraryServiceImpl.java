package com.fuint.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.fuint.common.service.CarLibraryService;
import com.fuint.common.service.SettingService;
import com.fuint.framework.pagination.PaginationResponse;
import com.fuint.repository.mapper.*;
import com.fuint.repository.model.*;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.fuint.utils.StringUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.*;

/**
 * 车型库业务实现类
 *
 * Created by FSQ
 * CopyRight https://www.fuint.cn
 */
@Service
@RequiredArgsConstructor
public class CarLibraryServiceImpl implements CarLibraryService {

    private final CarBrandMapper carBrandMapper;

    private final CarFactoryMapper carFactoryMapper;

    private final CarSeriesMapper carSeriesMapper;

    private final CarYearMapper carYearMapper;

    private final CarModelMapper carModelMapper;

    /**
     * 系统设置服务（图片访问根路径）
     * */
    private final SettingService settingService;

    /**
     * 品牌列表（按首字母分组）
     * */
    @Override
    public List<Map<String, Object>> getBrandGroups(String status) {
        LambdaQueryWrapper<MtCarBrand> wrapper = Wrappers.lambdaQuery();
        if (StringUtil.isNotEmpty(status)) {
            wrapper.eq(MtCarBrand::getStatus, status);
        }
        wrapper.orderByAsc(MtCarBrand::getLetter).orderByAsc(MtCarBrand::getSort).orderByAsc(MtCarBrand::getId);
        List<MtCarBrand> brandList = carBrandMapper.selectList(wrapper);

        // 按字母分组并保持 A-Z 顺序
        Map<String, List<Map<String, Object>>> groupMap = new LinkedHashMap<>();
        for (MtCarBrand brand : brandList) {
            String letter = StringUtil.isNotEmpty(brand.getLetter()) ? brand.getLetter().toUpperCase() : "#";
            if (!letter.matches("[A-Z]")) {
                letter = "#";
            }
            groupMap.computeIfAbsent(letter, k -> new ArrayList<>()).add(brandMap(brand));
        }
        List<Map<String, Object>> groups = new ArrayList<>();
        for (Map.Entry<String, List<Map<String, Object>>> entry : groupMap.entrySet()) {
            Map<String, Object> group = new HashMap<>();
            group.put("letter", entry.getKey());
            group.put("brands", entry.getValue());
            groups.add(group);
        }
        return groups;
    }

    @Override
    public List<MtCarBrand> getBrandList(String status) {
        LambdaQueryWrapper<MtCarBrand> wrapper = Wrappers.lambdaQuery();
        if (StringUtil.isNotEmpty(status)) {
            wrapper.eq(MtCarBrand::getStatus, status);
        } else {
            wrapper.ne(MtCarBrand::getStatus, "D");
        }
        wrapper.orderByAsc(MtCarBrand::getLetter).orderByAsc(MtCarBrand::getId);
        return carBrandMapper.selectList(wrapper);
    }

    /**
     * 相对路径转完整图片地址（会员端展示用）
     * */
    private String fullImageUrl(String path) {
        if (StringUtil.isEmpty(path)) {
            return path;
        }
        if (path.startsWith("http://") || path.startsWith("https://")) {
            return path;
        }
        return settingService.getUploadBasePath() + path;
    }

    private Map<String, Object> brandMap(MtCarBrand brand) {
        Map<String, Object> map = new HashMap<>();
        map.put("id", brand.getId());
        map.put("name", brand.getName());
        map.put("letter", brand.getLetter());
        map.put("logo", fullImageUrl(brand.getLogo()));
        return map;
    }

    @Override
    public List<MtCarFactory> getFactoryList(Integer brandId, String status) {
        LambdaQueryWrapper<MtCarFactory> wrapper = Wrappers.lambdaQuery();
        if (brandId != null && brandId > 0) {
            wrapper.eq(MtCarFactory::getBrandId, brandId);
        }
        if (StringUtil.isNotEmpty(status)) {
            wrapper.eq(MtCarFactory::getStatus, status);
        }
        wrapper.orderByAsc(MtCarFactory::getSort).orderByAsc(MtCarFactory::getId);
        return carFactoryMapper.selectList(wrapper);
    }

    @Override
    public List<MtCarSeries> getSeriesList(Integer brandId, Integer factoryId, String status) {
        LambdaQueryWrapper<MtCarSeries> wrapper = Wrappers.lambdaQuery();
        if (brandId != null && brandId > 0) {
            wrapper.eq(MtCarSeries::getBrandId, brandId);
        }
        if (factoryId != null && factoryId > 0) {
            wrapper.eq(MtCarSeries::getFactoryId, factoryId);
        }
        if (StringUtil.isNotEmpty(status)) {
            wrapper.eq(MtCarSeries::getStatus, status);
        }
        wrapper.orderByAsc(MtCarSeries::getSort).orderByAsc(MtCarSeries::getId);
        List<MtCarSeries> seriesList = carSeriesMapper.selectList(wrapper);
        // 图片相对路径转完整地址（会员端展示用）
        for (MtCarSeries series : seriesList) {
            series.setLogo(fullImageUrl(series.getLogo()));
        }
        return seriesList;
    }

    @Override
    public List<MtCarYear> getYearList(Integer seriesId, String status) {
        LambdaQueryWrapper<MtCarYear> wrapper = Wrappers.lambdaQuery();
        if (seriesId != null && seriesId > 0) {
            wrapper.eq(MtCarYear::getSeriesId, seriesId);
        }
        if (StringUtil.isNotEmpty(status)) {
            wrapper.eq(MtCarYear::getStatus, status);
        }
        // 年款倒序展示（最新年份在前）
        wrapper.orderByDesc(MtCarYear::getName);
        List<MtCarYear> yearList = carYearMapper.selectList(wrapper);
        MtCarSeries series = (seriesId != null && seriesId > 0) ? carSeriesMapper.selectById(seriesId) : null;
        for (MtCarYear year : yearList) {
            // 数据源无年款级图片，image为空时回退显示所属车系图片
            String image = StringUtil.isNotEmpty(year.getImage()) ? year.getImage() : (series != null ? series.getLogo() : "");
            // 相对路径转完整地址，前端才能直接展示
            year.setImage(fullImageUrl(image));
        }
        return yearList;
    }

    @Override
    public List<MtCarModel> getModelList(Integer seriesId, Integer yearId, String status) {
        LambdaQueryWrapper<MtCarModel> wrapper = Wrappers.lambdaQuery();
        if (seriesId != null && seriesId > 0) {
            wrapper.eq(MtCarModel::getSeriesId, seriesId);
        }
        if (yearId != null && yearId > 0) {
            wrapper.eq(MtCarModel::getYearId, yearId);
        }
        if (StringUtil.isNotEmpty(status)) {
            wrapper.eq(MtCarModel::getStatus, status);
        }
        wrapper.orderByAsc(MtCarModel::getSort).orderByAsc(MtCarModel::getId);
        return carModelMapper.selectList(wrapper);
    }

    @Override
    public Map<Integer, String> getSeriesNames(List<Integer> seriesIds) {
        Map<Integer, String> result = new HashMap<>();
        if (seriesIds == null || seriesIds.isEmpty()) {
            return result;
        }
        for (MtCarSeries series : carSeriesMapper.selectBatchIds(seriesIds)) {
            result.put(series.getId(), series.getName());
        }
        return result;
    }

    @Override
    public Map<String, Object> getModelFullInfo(Integer modelId) {
        Map<String, Object> result = new HashMap<>();
        if (modelId == null || modelId <= 0) {
            return result;
        }
        MtCarModel model = carModelMapper.selectById(modelId);
        if (model == null) {
            return result;
        }
        result.put("model", model);

        String seriesName = "";
        String yearName = "";
        String brandName = "";
        String factoryName = "";
        if (model.getSeriesId() != null) {
            MtCarSeries series = carSeriesMapper.selectById(model.getSeriesId());
            if (series != null) {
                seriesName = series.getName();
                result.put("seriesId", series.getId());
                result.put("seriesName", seriesName);
                result.put("seriesLogo", fullImageUrl(series.getLogo()));
                if (series.getFactoryId() != null) {
                    MtCarFactory factory = carFactoryMapper.selectById(series.getFactoryId());
                    if (factory != null) {
                        factoryName = factory.getName();
                        result.put("factoryId", factory.getId());
                        result.put("factoryName", factoryName);
                    }
                }
                if (series.getBrandId() != null) {
                    MtCarBrand brand = carBrandMapper.selectById(series.getBrandId());
                    if (brand != null) {
                        brandName = brand.getName();
                        result.put("brandId", brand.getId());
                        result.put("brandName", brandName);
                        result.put("brandLogo", fullImageUrl(brand.getLogo()));
                    }
                }
            }
        }
        if (model.getYearId() != null) {
            MtCarYear year = carYearMapper.selectById(model.getYearId());
            if (year != null) {
                yearName = year.getName();
                result.put("yearId", year.getId());
                result.put("yearName", yearName);
            }
        }

        // 车型全称：车系 + 年款 + 车型（年款名已含"款"字时不再重复追加）
        StringBuilder fullName = new StringBuilder();
        if (StringUtil.isNotEmpty(seriesName)) {
            fullName.append(seriesName).append(" ");
        }
        if (StringUtil.isNotEmpty(yearName)) {
            fullName.append(yearName.endsWith("款") ? yearName : yearName + "款").append(" ");
        }
        fullName.append(model.getName() == null ? "" : model.getName());
        result.put("fullName", fullName.toString().trim());
        return result;
    }

    /**
     * 品牌分页查询
     * */
    @Override
    public PaginationResponse<MtCarBrand> queryBrandPage(Integer page, Integer pageSize, String name, String status) {
        Page<MtCarBrand> pageHelper = PageHelper.startPage(page, pageSize);
        LambdaQueryWrapper<MtCarBrand> wrapper = Wrappers.lambdaQuery();
        if (StringUtil.isNotEmpty(name)) {
            wrapper.like(MtCarBrand::getName, name);
        }
        if (StringUtil.isNotEmpty(status)) {
            wrapper.eq(MtCarBrand::getStatus, status);
        } else {
            wrapper.ne(MtCarBrand::getStatus, "D");
        }
        wrapper.orderByAsc(MtCarBrand::getLetter).orderByAsc(MtCarBrand::getId);
        List<MtCarBrand> dataList = carBrandMapper.selectList(wrapper);
        return buildPage(pageHelper, dataList, MtCarBrand.class);
    }

    @Override
    public PaginationResponse<MtCarFactory> queryFactoryPage(Integer page, Integer pageSize, Integer brandId, String name, String status) {
        Page<MtCarFactory> pageHelper = PageHelper.startPage(page, pageSize);
        LambdaQueryWrapper<MtCarFactory> wrapper = Wrappers.lambdaQuery();
        if (brandId != null && brandId > 0) {
            wrapper.eq(MtCarFactory::getBrandId, brandId);
        }
        if (StringUtil.isNotEmpty(name)) {
            wrapper.like(MtCarFactory::getName, name);
        }
        if (StringUtil.isNotEmpty(status)) {
            wrapper.eq(MtCarFactory::getStatus, status);
        } else {
            wrapper.ne(MtCarFactory::getStatus, "D");
        }
        wrapper.orderByAsc(MtCarFactory::getId);
        List<MtCarFactory> dataList = carFactoryMapper.selectList(wrapper);
        return buildPage(pageHelper, dataList, MtCarFactory.class);
    }

    @Override
    public PaginationResponse<MtCarSeries> querySeriesPage(Integer page, Integer pageSize, Integer brandId, Integer factoryId, String name, String status) {
        Page<MtCarSeries> pageHelper = PageHelper.startPage(page, pageSize);
        LambdaQueryWrapper<MtCarSeries> wrapper = Wrappers.lambdaQuery();
        if (brandId != null && brandId > 0) {
            wrapper.eq(MtCarSeries::getBrandId, brandId);
        }
        if (factoryId != null && factoryId > 0) {
            wrapper.eq(MtCarSeries::getFactoryId, factoryId);
        }
        if (StringUtil.isNotEmpty(name)) {
            wrapper.like(MtCarSeries::getName, name);
        }
        if (StringUtil.isNotEmpty(status)) {
            wrapper.eq(MtCarSeries::getStatus, status);
        } else {
            wrapper.ne(MtCarSeries::getStatus, "D");
        }
        wrapper.orderByAsc(MtCarSeries::getId);
        List<MtCarSeries> dataList = carSeriesMapper.selectList(wrapper);
        return buildPage(pageHelper, dataList, MtCarSeries.class);
    }

    @Override
    public PaginationResponse<MtCarYear> queryYearPage(Integer page, Integer pageSize, Integer seriesId, String name, String status) {
        Page<MtCarYear> pageHelper = PageHelper.startPage(page, pageSize);
        LambdaQueryWrapper<MtCarYear> wrapper = Wrappers.lambdaQuery();
        if (seriesId != null && seriesId > 0) {
            wrapper.eq(MtCarYear::getSeriesId, seriesId);
        }
        if (StringUtil.isNotEmpty(name)) {
            wrapper.like(MtCarYear::getName, name);
        }
        if (StringUtil.isNotEmpty(status)) {
            wrapper.eq(MtCarYear::getStatus, status);
        } else {
            wrapper.ne(MtCarYear::getStatus, "D");
        }
        wrapper.orderByAsc(MtCarYear::getId);
        List<MtCarYear> dataList = carYearMapper.selectList(wrapper);
        return buildPage(pageHelper, dataList, MtCarYear.class);
    }

    @Override
    public PaginationResponse<MtCarModel> queryModelPage(Integer page, Integer pageSize, Integer seriesId, Integer yearId, String name, String status) {
        Page<MtCarModel> pageHelper = PageHelper.startPage(page, pageSize);
        LambdaQueryWrapper<MtCarModel> wrapper = Wrappers.lambdaQuery();
        if (seriesId != null && seriesId > 0) {
            wrapper.eq(MtCarModel::getSeriesId, seriesId);
        }
        if (yearId != null && yearId > 0) {
            wrapper.eq(MtCarModel::getYearId, yearId);
        }
        if (StringUtil.isNotEmpty(name)) {
            wrapper.like(MtCarModel::getName, name);
        }
        if (StringUtil.isNotEmpty(status)) {
            wrapper.eq(MtCarModel::getStatus, status);
        } else {
            wrapper.ne(MtCarModel::getStatus, "D");
        }
        wrapper.orderByAsc(MtCarModel::getId);
        List<MtCarModel> dataList = carModelMapper.selectList(wrapper);
        return buildPage(pageHelper, dataList, MtCarModel.class);
    }

    private <T> PaginationResponse<T> buildPage(Page<?> pageHelper, List<T> dataList, Class<T> clazz) {
        PageRequest pageRequest = PageRequest.of(pageHelper.getPageNum() - 1, pageHelper.getPageSize());
        PageImpl<T> pageImpl = new PageImpl<>(dataList, pageRequest, pageHelper.getTotal());
        PaginationResponse<T> paginationResponse = new PaginationResponse<>(pageImpl, clazz);
        paginationResponse.setTotalPages(pageHelper.getPages());
        paginationResponse.setTotalElements(pageHelper.getTotal());
        paginationResponse.setContent(dataList);
        return paginationResponse;
    }

    /**
     * 取品牌名首字母（中文转拼音首字母，非字母字符归入#）
     * */
    private String getFirstLetter(String name) {
        if (StringUtil.isEmpty(name)) {
            return "#";
        }
        char first = Character.toUpperCase(name.charAt(0));
        return (first >= 'A' && first <= 'Z') ? String.valueOf(first) : "#";
    }

    @Override
    public MtCarBrand saveBrand(MtCarBrand mtCarBrand, String operator) {
        Date now = new Date();
        mtCarBrand.setOperator(operator);
        mtCarBrand.setUpdateTime(now);
        if (mtCarBrand.getId() != null && mtCarBrand.getId() > 0) {
            carBrandMapper.updateById(mtCarBrand);
        } else {
            if (StringUtil.isEmpty(mtCarBrand.getStatus())) {
                mtCarBrand.setStatus("A");
            }
            if (StringUtil.isEmpty(mtCarBrand.getLetter())) {
                mtCarBrand.setLetter(getFirstLetter(mtCarBrand.getName()));
            }
            mtCarBrand.setCreateTime(now);
            carBrandMapper.insert(mtCarBrand);
        }
        return mtCarBrand;
    }

    @Override
    public MtCarFactory saveFactory(MtCarFactory mtCarFactory, String operator) {
        Date now = new Date();
        mtCarFactory.setOperator(operator);
        mtCarFactory.setUpdateTime(now);
        if (mtCarFactory.getId() != null && mtCarFactory.getId() > 0) {
            carFactoryMapper.updateById(mtCarFactory);
        } else {
            if (StringUtil.isEmpty(mtCarFactory.getStatus())) {
                mtCarFactory.setStatus("A");
            }
            mtCarFactory.setCreateTime(now);
            carFactoryMapper.insert(mtCarFactory);
        }
        return mtCarFactory;
    }

    @Override
    public MtCarSeries saveSeries(MtCarSeries mtCarSeries, String operator) {
        Date now = new Date();
        mtCarSeries.setOperator(operator);
        mtCarSeries.setUpdateTime(now);
        if (mtCarSeries.getId() != null && mtCarSeries.getId() > 0) {
            carSeriesMapper.updateById(mtCarSeries);
        } else {
            if (StringUtil.isEmpty(mtCarSeries.getStatus())) {
                mtCarSeries.setStatus("A");
            }
            mtCarSeries.setCreateTime(now);
            carSeriesMapper.insert(mtCarSeries);
        }
        return mtCarSeries;
    }

    @Override
    public MtCarYear saveYear(MtCarYear mtCarYear, String operator) {
        Date now = new Date();
        mtCarYear.setOperator(operator);
        mtCarYear.setUpdateTime(now);
        if (mtCarYear.getId() != null && mtCarYear.getId() > 0) {
            carYearMapper.updateById(mtCarYear);
        } else {
            if (StringUtil.isEmpty(mtCarYear.getStatus())) {
                mtCarYear.setStatus("A");
            }
            mtCarYear.setCreateTime(now);
            carYearMapper.insert(mtCarYear);
        }
        return mtCarYear;
    }

    @Override
    public MtCarModel saveModel(MtCarModel mtCarModel, String operator) {
        Date now = new Date();
        mtCarModel.setOperator(operator);
        mtCarModel.setUpdateTime(now);
        if (mtCarModel.getId() != null && mtCarModel.getId() > 0) {
            carModelMapper.updateById(mtCarModel);
        } else {
            if (StringUtil.isEmpty(mtCarModel.getStatus())) {
                mtCarModel.setStatus("A");
            }
            mtCarModel.setCreateTime(now);
            carModelMapper.insert(mtCarModel);
        }
        return mtCarModel;
    }

    @Override
    public void deleteBrand(Integer id) {
        carBrandMapper.update(null, new LambdaUpdateWrapper<MtCarBrand>().eq(MtCarBrand::getId, id).set(MtCarBrand::getStatus, "D"));
    }

    @Override
    public void deleteFactory(Integer id) {
        carFactoryMapper.update(null, new LambdaUpdateWrapper<MtCarFactory>().eq(MtCarFactory::getId, id).set(MtCarFactory::getStatus, "D"));
    }

    @Override
    public void deleteSeries(Integer id) {
        carSeriesMapper.update(null, new LambdaUpdateWrapper<MtCarSeries>().eq(MtCarSeries::getId, id).set(MtCarSeries::getStatus, "D"));
    }

    @Override
    public void deleteYear(Integer id) {
        carYearMapper.update(null, new LambdaUpdateWrapper<MtCarYear>().eq(MtCarYear::getId, id).set(MtCarYear::getStatus, "D"));
    }

    @Override
    public void deleteModel(Integer id) {
        carModelMapper.update(null, new LambdaUpdateWrapper<MtCarModel>().eq(MtCarModel::getId, id).set(MtCarModel::getStatus, "D"));
    }
}

