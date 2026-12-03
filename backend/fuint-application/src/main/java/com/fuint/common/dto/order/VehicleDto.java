package com.fuint.common.dto.order;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import java.io.Serializable;
import java.util.Date;

@Data
public class VehicleDto implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description="自增ID")
    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    @Schema(description="所属商户ID")
    private Integer merchantId;

    @Schema(description="用户ID")
    private Integer userId;

    @Schema(description="用户电话")
    private String mobile;

    @Schema(description="会员号")
    private String userNo;

    @Schema(description="会员名称")
    private String name;

    @Schema(description="车辆型号")
    private String vehicleModel;

    @Schema(description="车辆类型")
    private String vehicleType;

    @Schema(description="车牌号")
    private String vehiclePlateNo;

    @Schema(description="车辆颜色")
    private String vehicleColor;

    @Schema(description="车辆品牌")
    private String vehicleBrand;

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

    @Schema(description="车型库车型全称")
    private String modelName;

    @Schema(description="车型库品牌名")
    private String brandName;

    @Schema(description="车型库车系名")
    private String seriesName;

    @Schema(description="车型库年款名")
    private String yearName;

    @Schema(description="座位数")
    private Integer seatCount;

    @Schema(description="厂商指导价(万元)")
    private java.math.BigDecimal guidePrice;

    @Schema(description="车架号")
    private String vin;

    @Schema(description="车辆行驶公里数")
    private Integer vehicleMileage;

    @Schema(description="行驶公里数记录时间")
    private Date mileageRecordTime;

    @Schema(description="是否默认")
    private String isDefault;

    @Schema(description="状态：A：未使用；D：已删除")
    private String status;

    @Schema(description="创建时间")
    private Date createTime;

    @Schema(description="更新时间")
    private Date updateTime;
}

