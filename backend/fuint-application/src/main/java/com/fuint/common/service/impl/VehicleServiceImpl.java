package com.fuint.common.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fuint.common.Constants;
import com.fuint.common.dto.system.AccountInfo;
import com.fuint.common.dto.order.VehicleDto;
import com.fuint.common.enums.StatusEnum;
import com.fuint.common.enums.YesOrNoEnum;
import com.fuint.common.service.MemberService;
import com.fuint.common.service.VehicleService;
import com.fuint.common.util.TokenUtil;
import com.fuint.framework.annoation.OperationServiceLog;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.framework.pagination.PaginationResponse;
import com.fuint.repository.mapper.MtVehicleMapper;
import com.fuint.repository.model.MtUser;
import com.fuint.repository.model.MtVehicle;
import com.fuint.utils.StringUtil;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import lombok.AllArgsConstructor;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.servlet.http.HttpServletRequest;
import java.util.*;

@Service
@AllArgsConstructor(onConstructor_= {@Lazy})
public class VehicleServiceImpl extends ServiceImpl<MtVehicleMapper, MtVehicle> implements VehicleService {

    private static final Logger logger = LoggerFactory.getLogger(VehicleServiceImpl.class);

    private MtVehicleMapper mtVehicleMapper;

    private MemberService memberService;

    @Override
    public PaginationResponse<VehicleDto> getUserVehicleListByPagination(HttpServletRequest request) {
        AccountInfo accountInfo = TokenUtil.getAccountInfo();

        String userNo = request.getParameter("userNo");
        String mobile = request.getParameter("mobile");
        String plateNo = request.getParameter("plate");
        String status = request.getParameter("status");
        String type = request.getParameter("vtype");
        String vin = request.getParameter("vin");
        String name = request.getParameter("name");
        Integer merchantId = accountInfo.getMerchantId();

        Integer page =  request.getParameter("page") == null ? Constants.PAGE_NUMBER : Integer.parseInt(request.getParameter("page"));
        Integer pageSize = request.getParameter("pageSize") == null ? Constants.PAGE_SIZE : Integer.parseInt(request.getParameter("pageSize"));

        String userId = null;
        if (StringUtils.isNotEmpty(userNo)) {
            MtUser userInfo = memberService.queryMemberByUserNo(merchantId, userNo);
            if (userInfo != null) {
                userId = userInfo.getId() + "";
            } else {
                userId = "0";
            }
        } else if (StringUtils.isNotEmpty(mobile)) {
            MtUser userInfo = memberService.queryMemberByMobile(merchantId, mobile);
            if (userInfo != null) {
                userId = userInfo.getId() + "";
            } else {
                userId = "0";
            }
        }  else if (StringUtils.isNotEmpty(name)) {
            MtUser userInfo = memberService.queryMemberByName(merchantId, name);
            if (userInfo != null) {
                userId = userInfo.getId() + "";
            } else {
                userId = "0";
            }
        }

        Page<MtVehicle> pageHelper = PageHelper.startPage(page, pageSize);
        LambdaQueryWrapper<MtVehicle> lambdaQueryWrapper = Wrappers.lambdaQuery();

        if (StringUtils.isEmpty(status)) {
            lambdaQueryWrapper.eq(MtVehicle::getStatus, StatusEnum.ENABLED.getKey());
        } else {
            lambdaQueryWrapper.eq(MtVehicle::getStatus, status);
        }
        if (StringUtils.isNotEmpty(type)) {
            lambdaQueryWrapper.eq(MtVehicle::getVehicleType, type);
        }
        if (StringUtils.isNotEmpty(userId)) {
            lambdaQueryWrapper.eq(MtVehicle::getUserId, userId);
        }
        if (StringUtils.isNotEmpty(plateNo)) {
            lambdaQueryWrapper.eq(MtVehicle::getVehiclePlateNo, plateNo);
        }
        if (merchantId != null && merchantId > 0) {
            lambdaQueryWrapper.eq(MtVehicle::getMerchantId, merchantId);
        }
        if (StringUtil.isNotEmpty(vin)) {
            lambdaQueryWrapper.eq(MtVehicle::getVin, vin);
        }
        lambdaQueryWrapper.orderByDesc(MtVehicle::getId);
        List<MtVehicle> dataList = mtVehicleMapper.selectList(lambdaQueryWrapper);
        List<VehicleDto> vehicleDtoList = new ArrayList<>();
        for (MtVehicle mtVehicle : dataList) {
             VehicleDto vehicleDto = new VehicleDto();
             BeanUtils.copyProperties(mtVehicle, vehicleDto);
             MtUser mtUser = memberService.queryMemberById(mtVehicle.getUserId());
             if (mtUser != null) {
                vehicleDto.setUserNo(mtUser.getUserNo());
                vehicleDto.setMobile(mtUser.getMobile());
                vehicleDto.setName(mtUser.getName());
                if (!mtUser.getStatus().equals(StatusEnum.ENABLED.getKey())) {
                    continue;
                }
             }
             vehicleDtoList.add(vehicleDto);
        }

        PageRequest pageRequest = PageRequest.of(page, pageSize);
        PageImpl<VehicleDto> pageImpl = new PageImpl(vehicleDtoList, pageRequest, pageHelper.getTotal());
        PaginationResponse<VehicleDto> paginationResponse = new PaginationResponse(pageImpl, MtVehicle.class);
        paginationResponse.setTotalPages(pageHelper.getPages());
        paginationResponse.setTotalElements(pageHelper.getTotal());

        paginationResponse.setContent(vehicleDtoList);
        return paginationResponse;
    }

    @Override
    public VehicleDto getVehicleById(Integer id) {
        MtVehicle mtVehicle = mtVehicleMapper.selectById(id);
        VehicleDto vehicleDto = new VehicleDto();
        BeanUtils.copyProperties(mtVehicle, vehicleDto);

        MtUser mtUser = memberService.queryMemberById(mtVehicle.getUserId());
        if (mtUser != null) {
            vehicleDto.setUserNo(mtUser.getUserNo());
            vehicleDto.setMobile(mtUser.getMobile());
            vehicleDto.setName(mtUser.getName());
        }

        return vehicleDto;
    }

    @Override
    @OperationServiceLog(description = "更新车辆信息")
    @Transactional(rollbackFor = Exception.class)
    public MtVehicle updateVehicle(MtVehicle mtVehicle, AccountInfo accountInfo) throws BusinessCheckException {
        mtVehicle.setUpdateTime(new Date());
        if (accountInfo.getMerchantId() > 0 && !mtVehicle.getMerchantId().equals(accountInfo.getMerchantId())) {
            throw new BusinessCheckException("不同商户，无操作权限");
        }
        Boolean result = updateById(mtVehicle);
        logger.info("更新车辆信息结果：{}", result);

        return mtVehicle;
    }

    @Override
    @OperationServiceLog(description = "增加车辆")
    @Transactional(rollbackFor = Exception.class)
    public MtVehicle saveVehicle(MtVehicle mtVehicle) throws BusinessCheckException {
        // 只能有一个默认车牌
        if (mtVehicle.getIsDefault() != null && mtVehicle.getIsDefault().equals(YesOrNoEnum.YES.getKey())) {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", mtVehicle.getUserId());
            params.put("isDefault", YesOrNoEnum.YES.getKey());
            List<MtVehicle> dataList = queryVehicleList(params);
            if (dataList != null && dataList.size() > 0) {
                for (MtVehicle item : dataList) {
                     if (!mtVehicle.getId().equals(item.getId())) {
                         item.setIsDefault(YesOrNoEnum.NO.getKey());
                         mtVehicleMapper.updateById(item);
                     }
                }
            }
        }

        if (mtVehicle.getId() != null && mtVehicle.getId() > 0) {
            MtVehicle vehicle = mtVehicleMapper.selectById(mtVehicle.getId());
            if(StringUtils.isNotEmpty(mtVehicle.getVehiclePlateNo())) {
                vehicle.setVehiclePlateNo(mtVehicle.getVehiclePlateNo());
            }
            if(StringUtils.isNotEmpty(mtVehicle.getVehicleColor())) {
                vehicle.setVehicleColor(mtVehicle.getVehicleColor());
            }
            if (StringUtils.isNotEmpty(mtVehicle.getVehicleBrand())) {
                vehicle.setVehicleBrand(mtVehicle.getVehicleBrand());
            }
            if (StringUtils.isNotEmpty(mtVehicle.getVehicleModel())) {
                vehicle.setVehicleModel(mtVehicle.getVehicleModel());
            }
            if (StringUtils.isNotEmpty(mtVehicle.getVehicleType())) {
                vehicle.setVehicleType(mtVehicle.getVehicleType());
            }
            if (StringUtils.isNotEmpty(mtVehicle.getVin())) {
                vehicle.setVin(mtVehicle.getVin());
            }
            // 车型库关联字段与车主信息
            if (mtVehicle.getBrandId() != null) {
                vehicle.setBrandId(mtVehicle.getBrandId());
            }
            if (mtVehicle.getFactoryId() != null) {
                vehicle.setFactoryId(mtVehicle.getFactoryId());
            }
            if (mtVehicle.getSeriesId() != null) {
                vehicle.setSeriesId(mtVehicle.getSeriesId());
            }
            if (mtVehicle.getYearId() != null) {
                vehicle.setYearId(mtVehicle.getYearId());
            }
            if (mtVehicle.getModelId() != null) {
                vehicle.setModelId(mtVehicle.getModelId());
            }
            if (StringUtils.isNotEmpty(mtVehicle.getModelName())) {
                vehicle.setModelName(mtVehicle.getModelName());
            }
            if (mtVehicle.getSeatCount() != null) {
                vehicle.setSeatCount(mtVehicle.getSeatCount());
            }
            if (mtVehicle.getGuidePrice() != null) {
                vehicle.setGuidePrice(mtVehicle.getGuidePrice());
            }
            if (mtVehicle.getProductionDate() != null) {
                vehicle.setProductionDate(mtVehicle.getProductionDate());
            }
            if (StringUtils.isNotEmpty(mtVehicle.getEngineNo())) {
                vehicle.setEngineNo(mtVehicle.getEngineNo());
            }
            if (StringUtils.isNotEmpty(mtVehicle.getOwnerName())) {
                vehicle.setOwnerName(mtVehicle.getOwnerName());
            }
            if (StringUtils.isNotEmpty(mtVehicle.getIdCard())) {
                vehicle.setIdCard(mtVehicle.getIdCard());
            }
            if (StringUtils.isNotEmpty(mtVehicle.getOwnerType())) {
                vehicle.setOwnerType(mtVehicle.getOwnerType());
            }
            if (mtVehicle.getVehicleMileage() != null) {
                vehicle.setVehicleMileage(mtVehicle.getVehicleMileage());
                vehicle.setMileageRecordTime(new Date());
            }
            if (StringUtils.isNotEmpty(mtVehicle.getIsDefault())) {
                vehicle.setIsDefault(mtVehicle.getIsDefault());
            }
            if (StringUtils.isNotEmpty(mtVehicle.getStatus())) {
                vehicle.setStatus(mtVehicle.getStatus());
            }
            if (mtVehicle.getUserId() != null && mtVehicle.getUserId() > 0) {
                vehicle.setUserId(mtVehicle.getUserId());
            }
            vehicle.setUpdateTime(new Date());
            mtVehicleMapper.updateById(vehicle);
        } else {
            List<VehicleDto> myVehicles = getVehicleByUserId(mtVehicle.getUserId(), false);
            if (myVehicles == null || myVehicles.size() < 1) {
                mtVehicle.setIsDefault(YesOrNoEnum.YES.getKey());
            }

            Map<String, Object> params = new HashMap<>();
            params.put("userId", mtVehicle.getUserId());
            params.put("vehiclePlateNo", mtVehicle.getVehiclePlateNo());
            params.put("status", StatusEnum.ENABLED.getKey());
            List<MtVehicle> dataList = queryVehicleList(params);
            if (dataList != null && dataList.size() > 0) {
                throw new BusinessCheckException("该车牌号已存在");
            }

            mtVehicle.setCreateTime(new Date());
            mtVehicle.setUpdateTime(new Date());
            this.save(mtVehicle);
        }
        return mtVehicle;
    }

    @Override
    public MtVehicle queryVehicleById(Integer id) {
        return mtVehicleMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteVehicle(Integer id, AccountInfo  accountInfo) throws BusinessCheckException {
        MtVehicle mtVehicle = mtVehicleMapper.selectById(id);
        if (mtVehicle == null) {
            throw new BusinessCheckException("车辆不存在");
        }
        if (accountInfo.getMerchantId() > 0 && !mtVehicle.getMerchantId().equals(accountInfo.getMerchantId())) {
            throw new BusinessCheckException("不同商户，无操作权限");
        }
        mtVehicle.setStatus(StatusEnum.DISABLE.getKey());
        mtVehicle.setUpdateTime(new Date());
        logger.info("删除会员车辆，ID {},operator {}", id, accountInfo.getAccountName());

        updateById(mtVehicle);
    }

    @Override
    public List<VehicleDto> getVehicleByUserId(Integer userId, boolean isDefault) {
        List<MtVehicle> vehicleList = mtVehicleMapper.getVehicleByUserId(userId, isDefault);
        List<VehicleDto> vehicleDtos = new ArrayList<>();
        if (vehicleList != null && vehicleList.size() > 0) {
            for (MtVehicle mtVehicle : vehicleList) {
                 VehicleDto vehicleDto = new VehicleDto();
                 BeanUtils.copyProperties(mtVehicle, vehicleDto);
                 vehicleDtos.add(vehicleDto);
            }
        }
        return vehicleDtos;
    }

    @Override
    public List<MtVehicle> queryVehicleList(Map<String, Object> paramMap) {
        String userId = paramMap.get("userId") == null ? "" : paramMap.get("userId").toString();
        String isDefault = paramMap.get("isDefault") == null ? "" : paramMap.get("isDefault").toString();
        String vehiclePlateNo = paramMap.get("vehiclePlateNo") == null ? "" : paramMap.get("vehiclePlateNo").toString();
        LambdaQueryWrapper<MtVehicle> lambdaQueryWrapper = Wrappers.lambdaQuery();
        lambdaQueryWrapper.ne(MtVehicle::getStatus, StatusEnum.DISABLE.getKey());
        if (StringUtil.isNotEmpty(userId)) {
            lambdaQueryWrapper.eq(MtVehicle::getUserId, userId);
        }
        if (StringUtil.isNotEmpty(isDefault)) {
            lambdaQueryWrapper.eq(MtVehicle::getIsDefault, isDefault);
        }
        if (StringUtil.isNotEmpty(vehiclePlateNo)) {
            lambdaQueryWrapper.eq(MtVehicle::getVehiclePlateNo, vehiclePlateNo);
        }
        return mtVehicleMapper.selectList(lambdaQueryWrapper);
    }

    @Override
    @OperationServiceLog(description = "更新车辆行驶公里数")
    @Transactional(rollbackFor = Exception.class)
    public void updateVehicleMileage(Integer vehicleId, Integer mileage, AccountInfo accountInfo) throws BusinessCheckException {
        MtVehicle mtVehicle = mtVehicleMapper.selectById(vehicleId);
        if (mtVehicle == null) {
            throw new BusinessCheckException("车辆不存在");
        }
        if (accountInfo.getMerchantId() > 0 && !mtVehicle.getMerchantId().equals(accountInfo.getMerchantId())) {
            throw new BusinessCheckException("不同商户，无操作权限");
        }
        mtVehicle.setVehicleMileage(mileage);
        mtVehicle.setMileageRecordTime(new Date());
        mtVehicle.setUpdateTime(new Date());
        mtVehicle.setOperator(accountInfo.getAccountName());
        updateById(mtVehicle);
        logger.info("更新车辆行驶公里数，车辆ID：{}，公里数：{}，操作人：{}", vehicleId, mileage, accountInfo.getAccountName());
    }

    @Override
    public List<MtVehicle> searchVehiclesByKeyword(Integer merchantId, String keyword) {
        if (StringUtil.isEmpty(keyword)) {
            return new ArrayList<>();
        }
        List<MtVehicle> result = new ArrayList<>();
        // 超管账号 merchantId<=0 时不限制商户
        boolean filterMerchant = merchantId != null && merchantId > 0;
        // 按车牌号模糊搜索
        LambdaQueryWrapper<MtVehicle> wrapper = Wrappers.lambdaQuery();
        wrapper.ne(MtVehicle::getStatus, StatusEnum.DISABLE.getKey());
        if (filterMerchant) {
            wrapper.eq(MtVehicle::getMerchantId, merchantId);
        }
        wrapper.like(MtVehicle::getVehiclePlateNo, keyword);
        List<MtVehicle> plateList = mtVehicleMapper.selectList(wrapper);
        if (plateList != null) {
            result.addAll(plateList);
        }
        // 按会员手机号搜索
        MtUser mtUser = memberService.queryMemberByMobile(filterMerchant ? merchantId : null, keyword);
        if (mtUser != null) {
            LambdaQueryWrapper<MtVehicle> userWrapper = Wrappers.lambdaQuery();
            userWrapper.ne(MtVehicle::getStatus, StatusEnum.DISABLE.getKey());
            if (filterMerchant) {
                userWrapper.eq(MtVehicle::getMerchantId, merchantId);
            }
            userWrapper.eq(MtVehicle::getUserId, mtUser.getId());
            List<MtVehicle> userVehicles = mtVehicleMapper.selectList(userWrapper);
            if (userVehicles != null) {
                for (MtVehicle v : userVehicles) {
                    boolean exists = false;
                    for (MtVehicle r : result) {
                        if (r.getId().equals(v.getId())) {
                            exists = true;
                            break;
                        }
                    }
                    if (!exists) {
                        result.add(v);
                    }
                }
            }
        }
        return result;
    }
}
