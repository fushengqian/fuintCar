package com.fuint.repository.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 车辆厂商
 */
@Data
@TableName("mt_car_factory")
@Schema(name="MtCarFactory对象", description="车辆厂商")
public class MtCarFactory implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description="自增ID")
    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    @Schema(description="品牌ID")
    private Integer brandId;

    @Schema(description="厂商名称")
    private String name;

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
