package com.fuint.module.clientApi.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 请求车辆请求参数
 *
 * Created by FSQ
 * CopyRight https://www.fuint.cn
 */
@Data
public class VehicleRequest implements Serializable {

    @Schema(description="车辆ID")
    private Integer vehicleId;

    @Schema(description="车牌号")
    private String vehiclePlateNo;

    @Schema(description="车辆品牌")
    private String vehicleBrand;

    @Schema(description="车辆型号")
    private String vehicleModel;

    @Schema(description="车辆类型")
    private String vehicleType;

    @Schema(description="车辆颜色")
    private String vehicleColor;

    @Schema(description="车架号")
    private String vin;

    @Schema(description="车型库品牌ID")
    private Integer brandId;

    @Schema(description="车型库厂商ID")
    private Integer factoryId;

    @Schema(description="车型库车系ID")
    private Integer seriesId;

    @Schema(description="车型库年款ID")
    private Integer yearId;

    @Schema(description="车型库车型ID")
    private Integer modelId;

    @Schema(description="车型全称")
    private String modelName;

    @Schema(description="座位数")
    private Integer seatCount;

    @Schema(description="厂商指导价(万元)")
    private BigDecimal guidePrice;

    @Schema(description="出厂日期(yyyy-MM-dd)")
    private String productionDate;

    @Schema(description="发动机号")
    private String engineNo;

    @Schema(description="车辆所有人")
    private String ownerName;

    @Schema(description="身份证号")
    private String idCard;

    @Schema(description="车主类型(P:个人车 U:单位车)")
    private String ownerType;

    @Schema(description="行驶里程(公里)")
    private Integer vehicleMileage;

    @Schema(description="状态")
    private String status;

    @Schema(description="是否默认")
    private String isDefault;

}
