package com.fuint.module.clientApi.controller;

import com.fuint.common.dto.member.UserInfo;
import com.fuint.common.dto.order.VehicleDto;
import com.fuint.common.enums.StatusEnum;
import com.fuint.common.enums.YesOrNoEnum;
import com.fuint.common.service.CarLibraryService;
import com.fuint.common.service.MerchantService;
import com.fuint.common.service.VehicleOrderService;
import com.fuint.common.service.VehicleService;
import com.fuint.common.util.TokenUtil;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.framework.web.BaseController;
import com.fuint.framework.web.ResponseObject;
import com.fuint.module.clientApi.request.VehicleOrderRequest;
import com.fuint.module.clientApi.request.VehicleRequest;
import com.fuint.repository.model.MtVehicle;
import com.fuint.repository.model.MtVehicleOrder;
import com.fuint.utils.StringUtil;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 会员车辆controller
 *
 * Created by FSQ
 * CopyRight https://www.fuint.cn
 */
@Tag(name="会员端-会员车辆相关接口")
@RestController
@AllArgsConstructor
@RequestMapping(value = "/clientApi/vehicle")
public class ClientVehicleController extends BaseController {

    /**
     * 车辆服务接口
     * */
    private VehicleService vehicleService;

    /**
     * 车辆服务单接口
     * */
    private VehicleOrderService vehicleOrderService;

    /**
     * 商户服务接口
     */
    private MerchantService merchantService;

    /**
     * 车型库服务接口
     */
    private CarLibraryService carLibraryService;

    /**
     * 保存会员车辆信息
     */
    @Operation(summary="保存会员车辆信息")
    @RequestMapping(value = "/save", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject save(HttpServletRequest request, @RequestBody VehicleRequest requestParam) throws BusinessCheckException {
        String merchantNo = request.getHeader("merchantNo") == null ? "" : request.getHeader("merchantNo");
        Integer merchantId = merchantService.getMerchantId(merchantNo);

        UserInfo mtUser = TokenUtil.getUserInfo();

        String vehiclePlateNo = requestParam.getVehiclePlateNo() == null ? "" : requestParam.getVehiclePlateNo();
        String vehicleBrand = requestParam.getVehicleBrand() == null ? "" : requestParam.getVehicleBrand();
        String vehicleModel = requestParam.getVehicleModel() == null ? "" : requestParam.getVehicleModel();
        String vehicleType = requestParam.getVehicleType() == null ? "" : requestParam.getVehicleType();
        String status = requestParam.getStatus() == null ? StatusEnum.ENABLED.getKey() : requestParam.getStatus();
        String isDefault = requestParam.getIsDefault() == null ? "" : requestParam.getIsDefault();
        Integer vehicleId = requestParam.getVehicleId() == null ? 0 : requestParam.getVehicleId();

        MtVehicle mtVehicle = new MtVehicle();
        mtVehicle.setId(vehicleId);
        mtVehicle.setVehiclePlateNo(vehiclePlateNo);
        mtVehicle.setStatus(status);
        mtVehicle.setUserId(mtUser.getId());
        if (StringUtil.isNotEmpty(isDefault)) {
            mtVehicle.setIsDefault(isDefault);
        }
        mtVehicle.setMerchantId(merchantId);
        mtVehicle.setVehicleBrand(vehicleBrand);
        mtVehicle.setVehicleModel(vehicleModel);
        mtVehicle.setVehicleType(vehicleType);

        // 车型库关联信息：从车型库回填品牌/车系/年款/车型
        Integer modelId = requestParam.getModelId() == null ? 0 : requestParam.getModelId();
        if (modelId > 0) {
            Map<String, Object> modelInfo = carLibraryService.getModelFullInfo(modelId);
            if (modelInfo != null && modelInfo.get("model") != null) {
                mtVehicle.setModelId(modelId);
                mtVehicle.setBrandId(requestParam.getBrandId() != null ? requestParam.getBrandId() : (Integer) modelInfo.get("brandId"));
                mtVehicle.setFactoryId(requestParam.getFactoryId() != null ? requestParam.getFactoryId() : (Integer) modelInfo.get("factoryId"));
                mtVehicle.setSeriesId(requestParam.getSeriesId() != null ? requestParam.getSeriesId() : (Integer) modelInfo.get("seriesId"));
                mtVehicle.setYearId(requestParam.getYearId() != null ? requestParam.getYearId() : (Integer) modelInfo.get("yearId"));
                mtVehicle.setModelName(requestParam.getModelName() != null && StringUtil.isNotEmpty(requestParam.getModelName())
                        ? requestParam.getModelName() : (String) modelInfo.get("fullName"));
                mtVehicle.setVehicleBrand(StringUtil.isNotEmpty(vehicleBrand) ? vehicleBrand : (String) modelInfo.get("brandName"));
                mtVehicle.setVehicleModel(StringUtil.isNotEmpty(vehicleModel) ? vehicleModel : (String) modelInfo.get("fullName"));
            }
        } else if (StringUtil.isNotEmpty(requestParam.getModelName())) {
            mtVehicle.setModelName(requestParam.getModelName());
        }
        if (mtVehicle.getBrandId() == null && requestParam.getBrandId() != null) {
            mtVehicle.setBrandId(requestParam.getBrandId());
        }
        if (mtVehicle.getSeriesId() == null && requestParam.getSeriesId() != null) {
            mtVehicle.setSeriesId(requestParam.getSeriesId());
        }
        if (requestParam.getSeatCount() != null) {
            mtVehicle.setSeatCount(requestParam.getSeatCount());
        }
        if (requestParam.getGuidePrice() != null) {
            mtVehicle.setGuidePrice(requestParam.getGuidePrice());
        }
        if (StringUtil.isNotEmpty(requestParam.getProductionDate())) {
            try {
                mtVehicle.setProductionDate(new java.text.SimpleDateFormat("yyyy-MM-dd").parse(requestParam.getProductionDate()));
            } catch (Exception e) {
                return getFailureResult(201, "出厂日期格式不正确");
            }
        }
        if (StringUtil.isNotEmpty(requestParam.getEngineNo())) {
            mtVehicle.setEngineNo(requestParam.getEngineNo());
        }
        if (StringUtil.isNotEmpty(requestParam.getVehicleColor())) {
            mtVehicle.setVehicleColor(requestParam.getVehicleColor());
        }
        if (StringUtil.isNotEmpty(requestParam.getVin())) {
            mtVehicle.setVin(requestParam.getVin());
        }
        if (StringUtil.isNotEmpty(requestParam.getOwnerName())) {
            mtVehicle.setOwnerName(requestParam.getOwnerName());
        }
        if (StringUtil.isNotEmpty(requestParam.getIdCard())) {
            mtVehicle.setIdCard(requestParam.getIdCard());
        }
        if (StringUtil.isNotEmpty(requestParam.getOwnerType())) {
            mtVehicle.setOwnerType(requestParam.getOwnerType());
        }
        if (requestParam.getVehicleMileage() != null) {
            mtVehicle.setVehicleMileage(requestParam.getVehicleMileage());
        }

        vehicleService.saveVehicle(mtVehicle);
        return getSuccessResult(true);
    }

    /**
     * 更新车辆里程
     */
    @Operation(summary="更新车辆里程")
    @RequestMapping(value = "/updateMileage", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject updateMileage(HttpServletRequest request, @RequestBody VehicleRequest requestParam) throws BusinessCheckException {
        Integer vehicleId = requestParam.getVehicleId() == null ? 0 : requestParam.getVehicleId();
        Integer mileage = requestParam.getVehicleMileage() == null ? 0 : requestParam.getVehicleMileage();
        UserInfo mtUser = TokenUtil.getUserInfo();

        MtVehicle mtVehicle = vehicleService.queryVehicleById(vehicleId);
        if (mtVehicle == null || StatusEnum.DISABLE.getKey().equals(mtVehicle.getStatus())) {
            return getFailureResult(201, "该车辆不存在");
        }
        if (!mtVehicle.getUserId().equals(mtUser.getId())) {
            return getFailureResult(201, "无操作权限");
        }
        mtVehicle.setVehicleMileage(Math.max(mileage, 0));
        mtVehicle.setMileageRecordTime(new Date());
        vehicleService.saveVehicle(mtVehicle);
        return getSuccessResult(true);
    }

    /**
     * 获取会员车辆列表
     */
    @Operation(summary="获取会员车辆列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject list(HttpServletRequest request) throws BusinessCheckException {
        String isDefault = request.getParameter("isDefault") == null ? "" : request.getParameter("isDefault");
        UserInfo mtUser = TokenUtil.getUserInfo();
        List<VehicleDto> dataList = vehicleService.getVehicleByUserId(mtUser.getId(), StringUtil.isNotEmpty(isDefault) ? true : false);
        // 附加车型库品牌/车系/年款名称
        if (dataList != null) {
            for (VehicleDto vehicle : dataList) {
                if (vehicle.getModelId() != null && vehicle.getModelId() > 0) {
                    Map<String, Object> modelInfo = carLibraryService.getModelFullInfo(vehicle.getModelId());
                    vehicle.setBrandName(modelInfo.get("brandName") == null ? "" : modelInfo.get("brandName").toString());
                    vehicle.setSeriesName(modelInfo.get("seriesName") == null ? "" : modelInfo.get("seriesName").toString());
                    vehicle.setYearName(modelInfo.get("yearName") == null ? "" : modelInfo.get("yearName").toString());
                    if (StringUtil.isEmpty(vehicle.getModelName())) {
                        vehicle.setModelName(modelInfo.get("fullName") == null ? "" : modelInfo.get("fullName").toString());
                    }
                }
            }
        }
        return getSuccessResult(dataList);
    }

    /**
     * 获取会员车辆详情（含车型库信息）
     */
    @Operation(summary="获取会员车辆详情")
    @RequestMapping(value = "/detail", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject detail(HttpServletRequest request, @RequestBody VehicleRequest requestParam) throws BusinessCheckException {
        Integer vehicleId = requestParam.getVehicleId() == null ? 0 : requestParam.getVehicleId();
        UserInfo mtUser = TokenUtil.getUserInfo();

        MtVehicle mtVehicle = null;
        if (vehicleId > 0) {
            mtVehicle = vehicleService.queryVehicleById(vehicleId);
        } else {
            Map<String, Object> params = new HashMap<>();
            params.put("userId", mtUser.getId());
            params.put("isDefault", YesOrNoEnum.YES.getKey());
            List<MtVehicle> vehicleList = vehicleService.queryVehicleList(params);
            if (vehicleList.size() > 0) {
                mtVehicle = vehicleList.get(0);
            }
        }

        if (mtVehicle != null && StatusEnum.DISABLE.getKey().equals(mtVehicle.getStatus())) {
            mtVehicle = null;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("vehicleInfo", mtVehicle);
        // 关联车型库信息（车型全称/品牌LOGO/车系图片/级别/排放等）
        if (mtVehicle != null && mtVehicle.getModelId() != null && mtVehicle.getModelId() > 0) {
            result.put("modelInfo", carLibraryService.getModelFullInfo(mtVehicle.getModelId()));
        }
        return getSuccessResult(result);
    }

    /**
     * 提交服务单
     */
    @Operation(summary="提交服务单")
    @RequestMapping(value = "/submitOrder", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject submitOrder(HttpServletRequest request, @RequestBody VehicleOrderRequest requestParam) throws BusinessCheckException {
        String merchantNo = request.getHeader("merchantNo") == null ? "" : request.getHeader("merchantNo");
        Integer storeId = StringUtil.isEmpty(request.getHeader("storeId")) ? 0 : Integer.parseInt(request.getHeader("storeId"));
        Integer merchantId = merchantService.getMerchantId(merchantNo);

        UserInfo mtUser = TokenUtil.getUserInfo();

        Integer vehicleId = requestParam.getVehicleId() == null ? 0 : requestParam.getVehicleId();
        Integer couponId = requestParam.getCouponId() == null ? 0 : requestParam.getCouponId();
        String remark = requestParam.getRemark() == null ? "" : requestParam.getRemark();
        String scanCode = requestParam.getScanCode();

        MtVehicle mtVehicle = vehicleService.queryVehicleById(vehicleId);
        if (mtVehicle == null) {
            return getFailureResult(201, "该车辆不存在");
        }

        MtVehicleOrder mtVehicleOrder = new MtVehicleOrder();
        mtVehicleOrder.setCouponId(couponId);
        mtVehicleOrder.setMerchantId(merchantId);
        mtVehicleOrder.setStoreId(storeId);
        mtVehicleOrder.setRemark(remark);
        mtVehicleOrder.setVehiclePlateNo(mtVehicle.getVehiclePlateNo());
        mtVehicleOrder.setUserId(mtUser.getId());
        mtVehicleOrder.setScanCode(scanCode);

        vehicleOrderService.submitVehicleOrder(mtVehicleOrder);

        return getSuccessResult(true);
    }
}
