<template>
  <view :style="themeVars" class="container">
    <view class="page-title">请输入您的车牌号</view>
    <!-- 表单组件 -->
    <view class="form-wrapper">
        <Plate :plateNumber="plateNumber" @myPlateChange="plateChange" />
    </view>
    
    <!-- 车型车款：从车型库选择 品牌→厂商→车系→年款→车型，品牌与型号自动带出 -->
    <view class="form-wrapper model-select" @click="handleSelectModel()">
      <view class="item">
        <text class="name">车型车款：</text>
        <view class="model-value" :class="{ placeholder: !modelInfo.modelName }">{{ modelInfo.modelName || '请选择品牌→车系→年款→车型' }}</view>
        <text class="model-arrow">›</text>
      </view>
    </view>

    <!-- 操作按钮 -->
    <view class="footer">
      <view class="btn-wrapper">
        <view class="btn-item btn-item-main" :class="{ disabled }" @click="handleSubmit()">保存</view>
      </view>
    </view>
  </view>
</template>

<script>
  import Plate from '@/components/page/plate'
  import * as VehicleApi from '@/api/vehicle'
  export default {
    components: { Plate },
    data() {
      return {
        plateNumber: ['', '', '', '', '', '', '', ''],
        // 按钮禁用
        disabled: false,
        // 车辆类型固定默认值（页面不再提供选择）
        vehicleType: 'C',
        // 车型库选择结果
        modelInfo: {
          modelId: 0,
          brandId: 0,
          factoryId: 0,
          seriesId: 0,
          yearId: 0,
          seatCount: 0,
          guidePrice: 0,
          modelName: ''
        }
      }
    },

    /**
     * 生命周期函数--监听页面加载
     */
    onLoad(options) {
      // 车型库选择完成后回填
      uni.$on('carModelSelected', this.onModelSelected)
    },

    onUnload() {
      uni.$off('carModelSelected', this.onModelSelected)
    },

    // 必须要在onReady生命周期，因为onLoad生命周期组件可能尚未创建完毕
    onReady() {
      this.plateNumber = ['', '', '', '', '', '', '', ''];
    },

    methods: {
      // 车牌
      plateChange(val) {
         this.plateNumber = val;
      },
      // 去车型库选择品牌→车系→年款→车型
      handleSelectModel() {
        this.$navTo('pages/vehicle/brand', { origin: 'pages/vehicle/create' })
      },
      // 车型库选择完成，记录所选车型（品牌与型号从全称自动带出）
      onModelSelected(payload) {
        if (!payload) return
        this.modelInfo = {
          modelId: payload.modelId,
          brandId: payload.brandId,
          factoryId: payload.factoryId || 0,
          seriesId: payload.seriesId,
          yearId: payload.yearId,
          seatCount: payload.seatCount,
          guidePrice: payload.guidePrice,
          modelName: payload.fullName
        }
      },
      // 表单提交
      handleSubmit() {
        const app = this
        if (app.disabled) {
            return false
        }
        let plate = "";
        app.plateNumber.forEach((item, index) => {
            if (index === 1) {
                plate = plate + item;
            } else {
                plate += item;
            }
        })
        if (plate.length < 7) {
            app.$toast("请输入完整的车牌号码");
            return false;
        }
        const modelInfo = app.modelInfo
        // 选了车型库车型时，品牌/型号由后端按车型ID回填，避免前端拆分出错
        const hasModel = !!modelInfo.modelId
        const fullName = modelInfo.modelName || ''
        const parts = fullName.split(' ')
        VehicleApi.saveData({
          vehiclePlateNo: plate,
          vehicleBrand: hasModel ? '' : (parts[0] || ''),
          vehicleModel: hasModel ? '' : fullName,
          vehicleType: app.vehicleType,
          status: 'A',
          vehicleId: 0,
          modelId: modelInfo.modelId || undefined,
          brandId: modelInfo.brandId || undefined,
          factoryId: modelInfo.factoryId || undefined,
          seriesId: modelInfo.seriesId || undefined,
          yearId: modelInfo.yearId || undefined,
          modelName: modelInfo.modelName || undefined,
          seatCount: modelInfo.seatCount || undefined,
          guidePrice: modelInfo.guidePrice || undefined
        })
          .then(result => {
              app.$toast(result.message);
              uni.navigateBack();
              uni.setStorageSync("reflashHomeData", true);
          })
          .finally(() => app.disabled = false)
      }
    }
  }
</script>

<style>
  page {
    background: #f7f8fa;
  }
</style>
<style lang="scss" scoped>
  .page-title {
    width: 94%;
    margin: 0 auto;
    height: 30rpx;
    line-height: 30rpx;
    font-size: 32rpx;
    margin: 20rpx 0rpx 0rpx 30rpx;
    color: rgba(69, 90, 100, 0.6);
  }

  .form-wrapper {
    margin: 20rpx auto 10rpx auto;
    padding: 40rpx;
    width: 94%;
    border-radius: 16rpx;
    background: #fff;
    .value {
        border: solid 1rpx #00acab;
        padding: 15rpx;
        border-radius: 10rpx;
        margin-top: 5rpx;
    }
    .radio-item {
        margin-right: 50rpx;
        .radio {
            margin-right: -5rpx;
            vertical-align: middle;
            transform: scale(0.76);
        }
    }
    // 车型车款选择行
    .item {
        display: flex;
        align-items: center;
    }
    .name {
        flex-shrink: 0;
    }
    .model-value {
        flex: 1;
        min-width: 0;
        border: solid 1rpx #00acab;
        padding: 15rpx;
        border-radius: 10rpx;
        margin-top: 5rpx;
        margin-right: 12rpx;
        font-size: 28rpx;
        color: #333333;
        overflow: hidden;
        white-space: nowrap;
        text-overflow: ellipsis;

        &.placeholder {
            color: #b8b8b8;
        }
    }
    .model-arrow {
        flex-shrink: 0;
        font-size: 40rpx;
        color: #c0c4cc;
        margin-top: 5rpx;
    }
  }

  /* 底部操作栏 */
  .footer {
    margin-top: 60rpx;
    .btn-wrapper {
      height: 100%;
      display: flex;
      align-items: center;
      padding: 0 20rpx;
    }
    .btn-item {
      flex: 1;
      font-size: 28rpx;
      height: 80rpx;
      line-height: 80rpx;
      text-align: center;
      color: #fff;
      border-radius: 40rpx;
    }

    .btn-item-main {
      background: $fuint-theme;
      // 禁用按钮
      &.disabled {
        background: #cccccc;
      }
    }
  }
</style>
