<template>
  <view :style="themeVars" class="container">
    <view class="head-section">
      <view class="brand-logo">
        <image v-if="brandLogo" :src="brandLogo" mode="aspectFit" />
      </view>
      <view class="plate-no">{{ vehicle.vehiclePlateNo || '未设置车牌' }}</view>
    </view>

    <view class="info-section">
      <view class="info-grid">
        <view class="info-item">
          <view class="info-label">车辆品牌</view>
          <view class="info-value">{{ brandName || '--' }}</view>
        </view>
        <view class="info-item">
          <view class="info-label">车系名称</view>
          <view class="info-value">{{ seriesName || '--' }}</view>
        </view>
        <view class="info-item full">
          <view class="info-label">车型车款</view>
          <view class="info-value">{{ vehicle.modelName || '--' }}</view>
        </view>
        <view class="info-item">
          <view class="info-label">出厂日期</view>
          <view class="info-value">{{ formatDate(vehicle.productionDate) }}</view>
        </view>
        <view class="info-item">
          <view class="info-label">车龄</view>
          <view class="info-value">{{ carAge }}</view>
        </view>
        <view class="info-item">
          <view class="info-label">厂商指导价</view>
          <view class="info-value">{{ vehicle.guidePrice || '--' }}</view>
        </view>
        <view class="info-item">
          <view class="info-label">车身颜色</view>
          <view class="info-value">{{ vehicle.vehicleColor || '--' }}</view>
        </view>
      </view>
    </view>

    <view class="info-section">
      <view class="info-line">
        <text class="info-label">车架号</text>
        <text class="info-value">{{ vehicle.vin || '--' }}</text>
      </view>
      <view class="info-line">
        <text class="info-label">发动机号</text>
        <text class="info-value">{{ vehicle.engineNo || '--' }}</text>
      </view>
      <view class="info-line">
        <text class="info-label">年款</text>
        <text class="info-value">{{ yearName || '--' }}</text>
      </view>
      <view class="info-line">
        <text class="info-label">车辆级别</text>
        <text class="info-value">{{ model.vehicleLevel || '--' }}</text>
      </view>
      <view class="info-line">
        <text class="info-label">驱动方式</text>
        <text class="info-value">{{ model.driveMode || '--' }}</text>
      </view>
      <view class="info-line">
        <text class="info-label">排放标准</text>
        <text class="info-value">{{ model.emission || '--' }}</text>
      </view>
      <view class="info-line">
        <text class="info-label">燃油种类</text>
        <text class="info-value">{{ model.fuelType || '--' }}</text>
      </view>
    </view>
  </view>
</template>

<script>
  import * as VehicleApi from '@/api/vehicle'

  export default {
    data() {
      return {
        vehicleId: 0,
        vehicle: {},
        model: {},
        modelInfo: null
      }
    },
    computed: {
      brandName() {
        return this.modelInfo ? this.modelInfo.brandName || '' : ''
      },
      seriesName() {
        return this.modelInfo ? this.modelInfo.seriesName || '' : ''
      },
      yearName() {
        return this.modelInfo ? this.modelInfo.yearName || '' : ''
      },
      brandLogo() {
        return this.modelInfo ? this.modelInfo.brandLogo || '' : ''
      },
      carAge() {
        const date = this.vehicle.productionDate
        const now = new Date()
        if (date) {
          const start = new Date(String(date).replace(/-/g, '/'))
          if (!isNaN(start.getTime())) {
            let months = (now.getFullYear() - start.getFullYear()) * 12 + (now.getMonth() - start.getMonth())
            if (now.getDate() < start.getDate()) {
              months -= 1
            }
            if (months < 0) months = 0
            const year = Math.floor(months / 12)
            const month = months % 12
            if (year <= 0 && month <= 0) return '不足1个月'
            if (year <= 0) return month + '个月'
            return month > 0 ? year + '年' + month + '个月' : year + '年'
          }
        }
        // 无出厂日期时按年款推算：如"2025款" → 2025年
        const match = String(this.yearName || '').match(/(\d{4})/)
        if (!match) return '--'
        const age = now.getFullYear() - parseInt(match[1])
        if (isNaN(age) || age < 0) return '--'
        return age <= 0 ? '不足1年' : age + '年'
      }
    },
    onLoad(options) {
      this.vehicleId = options.vehicleId ? parseInt(options.vehicleId) : 0
    },
    onShow() {
      this.getDetail()
    },
    methods: {
      getDetail() {
        const app = this
        VehicleApi.detail(app.vehicleId)
          .then(result => {
            const data = result.data || {}
            app.vehicle = data.vehicleInfo || {}
            const modelInfo = data.modelInfo || null
            app.modelInfo = modelInfo
            app.model = modelInfo && modelInfo.model ? modelInfo.model : {}
          })
      },
      formatDate(date) {
        if (!date) return '--'
        return String(date).substring(0, 10)
      }
    }
  }
</script>

<style lang="scss" scoped>
  .container {
    min-height: 100vh;
    background: #f7f8fa;
    padding-bottom: 40rpx;
  }

  .head-section {
    padding: 40rpx;
    background: #fff;
    text-align: center;

    .brand-logo {
      height: 80rpx;
      display: flex;
      align-items: center;
      justify-content: center;

      image {
        width: 80rpx;
        height: 80rpx;
      }
    }

    .plate-no {
      margin-top: 16rpx;
      font-size: 40rpx;
      font-weight: bold;
      color: #333333;
    }
  }

  .info-section {
    margin-top: 24rpx;
    background: #fff;
    padding: 30rpx;
  }

  .info-grid {
    display: flex;
    flex-wrap: wrap;

    .info-item {
      width: 50%;
      margin-bottom: 30rpx;

      &.full {
        width: 100%;
      }
    }
  }

  .info-line {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 26rpx 0;
    border-bottom: 1rpx solid #f2f3f5;

    &:last-child {
      border-bottom: none;
    }
  }

  .info-label {
    font-size: 26rpx;
    color: #999999;
    margin-bottom: 8rpx;
  }

  .info-line .info-label {
    margin-bottom: 0;
  }

  .info-value {
    font-size: 30rpx;
    color: #333333;
  }
</style>
