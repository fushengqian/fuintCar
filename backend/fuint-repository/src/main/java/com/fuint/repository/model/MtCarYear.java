package com.fuint.repository.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serializable;
import java.util.Date;

/**
 * 车辆年款
 */
@Data
@TableName("mt_car_year")
@Schema(name="MtCarYear对象", description="车辆年款")
public class MtCarYear implements Serializable {
    private static final long serialVersionUID = 1L;

    @Schema(description="自增ID")
    @TableId(value = "ID", type = IdType.AUTO)
    private Integer id;

    @Schema(description="车系ID")
    private Integer seriesId;

    @Schema(description="年款名称(如2022)")
    private String name;

    @Schema(description="年款图片地址")
    private String image;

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
