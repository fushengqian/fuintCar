package com.fuint.repository.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 车辆车型
 */
@Data
@TableName("mt_car_model")
@Schema(name="MtCarModel对象", description="车辆车型")
public class MtCarModel implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description="自增ID")
    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    @Schema(description="车系ID")
    private Integer seriesId;

    @Schema(description="年款ID")
    private Integer yearId;

    @Schema(description="车型名称(不含品牌车系年款前缀)")
    private String name;

    @Schema(description="厂商指导价(万元)")
    private BigDecimal price;

    @Schema(description="座位数")
    private Integer seatCount;

    @Schema(description="车辆级别(小型轿车/SUV/跑车/MPV等)")
    private String vehicleLevel;

    @Schema(description="驱动方式")
    private String driveMode;

    @Schema(description="排放标准(国V/国VI等)")
    private String emission;

    @Schema(description="燃油种类(汽油/柴油/纯电动/混动等)")
    private String fuelType;

    @Schema(description="排序")
    private Integer sort;

    @Schema(description="状态(A:启用 D:删除)")
    private String status;

    @Schema(description="最后操作人")
    private String operator;

    @Schema(description="创建时间")
    private Date createTime;

    @Schema(description="更新时间")
    private Date updateTime;
}
