package com.fuint.module.backendApi.controller.order;

import com.fuint.common.dto.system.AccountInfo;
import com.fuint.common.dto.common.ParamDto;
import com.fuint.common.dto.order.VehicleOrderDto;
import com.fuint.common.enums.StatusEnum;
import com.fuint.common.enums.VehicleOrderStatusEnum;
import com.fuint.common.param.CreateServiceOrderParam;
import com.fuint.common.param.VehicleOrderPage;
import com.fuint.common.service.StaffService;
import com.fuint.common.service.StoreService;
import com.fuint.common.service.VehicleOrderService;
import com.fuint.common.util.TokenUtil;
import com.fuint.framework.exception.BusinessCheckException;
import com.fuint.framework.pagination.PaginationResponse;
import com.fuint.framework.web.BaseController;
import com.fuint.framework.web.ResponseObject;
import com.fuint.repository.model.MtStaff;
import com.fuint.repository.model.MtStore;
import com.fuint.repository.model.MtVehicleOrder;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import lombok.AllArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name="后台管理-车辆服务单相关接口")
@RestController
@AllArgsConstructor
@RequestMapping(value = "/backendApi/vehicleOrder")
public class BackendVehicleOrderController extends BaseController {

    /**
     * 服务订单接口
     * */
    private VehicleOrderService vehicleOrderService;

    /**
     * 店铺接口
     * */
    private StoreService storeService;

    /**
     * 员工接口
     * */
    private StaffService staffService;

    @Operation(summary="车辆服务单列表")
    @RequestMapping(value = "/list", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject list(@ModelAttribute VehicleOrderPage vehicleOrderPage) throws BusinessCheckException {
        AccountInfo accountInfo = TokenUtil.getAccountInfo();
        if (accountInfo.getMerchantId() != null && accountInfo.getMerchantId() > 0) {
            vehicleOrderPage.setMerchantId(accountInfo.getMerchantId());
        }
        if (accountInfo.getStoreId() != null && accountInfo.getStoreId() > 0) {
            vehicleOrderPage.setStoreId(accountInfo.getStoreId());
        }

        PaginationResponse<VehicleOrderDto> paginationResponse = vehicleOrderService.getVehicleOrderListByPagination(vehicleOrderPage);

        // 店铺列表
        List<MtStore> storeList = storeService.getMyStoreList(accountInfo.getMerchantId(), accountInfo.getStoreId(), StatusEnum.ENABLED.getKey());

        // 服务单状态列表
        List<ParamDto> statusList = VehicleOrderStatusEnum.getVehicleOrderStatusList();

        // 员工列表（开单选择服务员工、按员工搜索）
        List<MtStaff> staffList = staffService.queryStaffList(accountInfo.getMerchantId(), accountInfo.getStoreId());

        Map<String, Object> result = new HashMap<>();
        result.put("storeList", storeList);
        result.put("statusList", statusList);
        result.put("staffList", staffList);
        result.put("paginationResponse", paginationResponse);

        return getSuccessResult(result);
    }

    @Operation(summary="查询车辆服务单")
    @RequestMapping(value = "/info/{id}", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject info(@PathVariable("id") Integer id) throws BusinessCheckException {
        AccountInfo accountInfo = TokenUtil.getAccountInfo();
        MtVehicleOrder mtVehicleOrder = vehicleOrderService.getVehicleOrderById(id);
        if (mtVehicleOrder == null) {
            return getFailureResult(201, "服务单不存在");
        }
        if (!accountInfo.getMerchantId().equals(mtVehicleOrder.getMerchantId())) {
            return getFailureResult(201, "您没有操作权限");
        }
        return getSuccessResult(mtVehicleOrder);
    }

    @Operation(summary="更新服务单信息")
    @RequestMapping(value = "/update", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject update(@RequestBody Map<String, String> param) {
        AccountInfo accountInfo = TokenUtil.getAccountInfo();

        String orderId = param.get("orderId");
        String remark = param.get("remark");
        String status  = param.get("status");

        MtVehicleOrder mtVehicleOrder = vehicleOrderService.getVehicleOrderById(Integer.parseInt(orderId));
        if (mtVehicleOrder == null) {
            return getFailureResult(201, "服务单不存在");
        }

        if (!accountInfo.getMerchantId().equals(mtVehicleOrder.getMerchantId())) {
            return getFailureResult(201, "您没有操作权限");
        }

        mtVehicleOrder.setRemark(remark);
        mtVehicleOrder.setStatus(status);
        vehicleOrderService.updateVehicleOrder(mtVehicleOrder);

        return getSuccessResult(true);
    }

    @Operation(summary="服务开单")
    @RequestMapping(value = "/createServiceOrder", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject createServiceOrder(@RequestBody CreateServiceOrderParam param) throws BusinessCheckException {
        AccountInfo accountInfo = TokenUtil.getAccountInfo();
        if (accountInfo.getMerchantId() == null || accountInfo.getMerchantId() <= 0) {
            return getFailureResult(5002);
        }
        MtVehicleOrder mtVehicleOrder = vehicleOrderService.createServiceOrder(param, accountInfo);
        return getSuccessResult(mtVehicleOrder);
    }
    @Operation(summary="更新车辆服务单状态")
    @RequestMapping(value = "/updateStatus", method = RequestMethod.POST)
    @CrossOrigin
    public ResponseObject updateStatus(@RequestBody Map<String, String> param) throws BusinessCheckException {
        Integer vehicleId = param.get("vehicleId") == null ? 0 : Integer.parseInt(param.get("vehicleId"));
        String status = param.get("status") == null ? StatusEnum.ENABLED.getKey() : param.get("status");

        AccountInfo accountInfo = TokenUtil.getAccountInfo();
        MtVehicleOrder mtVehicleOrder = vehicleOrderService.getVehicleOrderById(vehicleId);
        if (mtVehicleOrder == null) {
            return getFailureResult(201, "服务单不存在");
        }

        if (!accountInfo.getMerchantId().equals(mtVehicleOrder.getMerchantId())) {
            return getFailureResult(201, "不同商户，没有操作权限");
        }
        mtVehicleOrder.setOperator(accountInfo.getAccountName());
        mtVehicleOrder.setStatus(status);
        vehicleOrderService.updateVehicleOrder(mtVehicleOrder);

        return getSuccessResult(true);
    }

    @Operation(summary="删除车辆服务单")
    @RequestMapping(value = "/delete/{id}", method = RequestMethod.GET)
    @CrossOrigin
    public ResponseObject delete(@PathVariable("id") Integer id) throws BusinessCheckException {
        AccountInfo accountInfo = TokenUtil.getAccountInfo();
        MtVehicleOrder mtVehicleOrder = vehicleOrderService.getVehicleOrderById(id);
        if (mtVehicleOrder == null) {
            return getFailureResult(201, "服务单不存在");
        }
        if (!accountInfo.getMerchantId().equals(mtVehicleOrder.getMerchantId())) {
            return getFailureResult(201, "不同商户，没有操作权限");
        }
        vehicleOrderService.deleteVehicleOrder(id, accountInfo.getAccountName());
        return getSuccessResult(true);
    }
}
