<template>
  <view :style="themeVars" class="container">
    <view class="head-section">
      <view class="plate-no">{{ vehicle.vehiclePlateNo || '未设置车牌' }}</view>
      <view class="model-name">{{ vehicle.modelName || '暂无车型信息' }}</view>
      <view class="car-img">
        <image v-if="carImage" :src="carImage" mode="aspectFit" />
        <image v-else src="/static/default-avatar.png" mode="aspectFit" />
      </view>
      <view class="stat-row">
        <view class="stat-item">
          <view class="stat-value">{{ carAge }}</view>
          <view class="stat-label">车龄</view>
        </view>
        <view class="stat-item">
          <view class="stat-value">{{ vehicle.seatCount || '--' }}座</view>
          <view class="stat-label">座位数</view>
        </view>
        <view class="stat-item">
          <view class="stat-value">{{ vehicle.vehicleMileage || 0 }}</view>
          <view class="stat-label">里程(km)</view>
        </view>
      </view>
    </view>

    <view class="menu-section">
      <view class="menu-item" @click="handleNav('pages/vehicle/owner')">
        <text class="menu-name">车主信息</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item" @click="handleNav('pages/vehicle/info')">
        <text class="menu-name">车辆信息</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item" @click="handleSelectModel">
        <text class="menu-name">车型车款</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item" @click="handleNav('pages/vehicle/mileage')">
        <text class="menu-name">里程及保养</text>
        <text class="menu-arrow">›</text>
      </view>
      <view class="menu-item" @click="handleNav('pages/vehicle/maintenance')">
        <text class="menu-name">保养手册</text>
        <text class="menu-arrow">›</text>
      </view>
    </view>

    <!-- 底部操作按钮 -->
    <view class="footer-fixed">
      <view class="btn-wrapper">
        <view class="btn-item btn-item-main" @click="handleCreate()">添加爱车</view>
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
        modelInfo: null
      }
    },
    computed: {
      carImage() {
        if (this.modelInfo) {
          return this.modelInfo.seriesLogo || this.modelInfo.brandLogo || ''
        }
        return ''
      },
      // 车龄：优先按出厂日期计算 X年Y个月；无出厂日期时按年款年份推算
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
        // 按年款推算：如"2025款" → 2025年
        const yearName = (this.modelInfo && this.modelInfo.yearName) || ''
        const match = String(yearName).match(/(\d{4})/)
        if (!match) return '--'
        const age = now.getFullYear() - parseInt(match[1])
        if (isNaN(age) || age < 0) return '--'
        return age <= 0 ? '不足1年' : age + '年'
      }
    },
    onLoad(options) {
      this.vehicleId = options.vehicleId ? parseInt(options.vehicleId) : 0
      // 车型车款重新选择完成
      uni.$on('carModelSelected', this.onModelSelected)
    },
    onUnload() {
      uni.$off('carModelSelected', this.onModelSelected)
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
            app.modelInfo = data.modelInfo || null
            if (app.vehicle.modelName) {
              uni.setNavigationBarTitle({ title: app.vehicle.vehiclePlateNo || '车辆主页' })
            }
          })
      },
      // 车型车款重新选择
      handleSelectModel() {
        this.$navTo('pages/vehicle/brand', {
          vehicleId: this.vehicleId || '',
          origin: 'pages/vehicle/home'
        })
      },
      onModelSelected(payload) {
        const app = this
        if (!app.vehicleId || !payload) return
        VehicleApi.saveData({
          vehicleId: app.vehicleId,
          modelId: payload.modelId,
          brandId: payload.brandId,
          seriesId: payload.seriesId,
          yearId: payload.yearId,
          modelName: payload.fullName,
          seatCount: payload.seatCount || undefined,
          guidePrice: payload.guidePrice || undefined,
          vehicleBrand: payload.fullName.split(' ')[0] || ''
        }).then(() => {
          app.$toast('车型已更新')
          app.getDetail()
        })
      },
      handleNav(path) {
        this.$navTo(path, { vehicleId: this.vehicleId || '' })
      },
      handleCreate() {
        this.$navTo('pages/vehicle/create')
      }
    }
  }
</script>

<style lang="scss" scoped>
  .container {
    min-height: 100vh;
    background: #f7f8fa;
    padding-bottom: 160rpx;
  }

  .head-section {
    padding: 50rpx 40rpx 40rpx;
    background: linear-gradient(180deg, #eef2f7, #f7f8fa);

    .plate-no {
      text-align: center;
      font-size: 44rpx;
      font-weight: bold;
      color: #333333;
    }

    .model-name {
      margin-top: 12rpx;
      text-align: center;
      font-size: 26rpx;
      color: #666666;
    }

    .car-img {
      height: 280rpx;
      margin-top: 30rpx;
      display: flex;
      align-items: center;
      justify-content: center;

      image {
        width: 100%;
        height: 280rpx;
      }
    }

    .stat-row {
      display: flex;
      margin-top: 30rpx;

      .stat-item {
        flex: 1;
        text-align: center;

        .stat-value {
          font-size: 32rpx;
          color: #333333;
          font-weight: bold;
        }

        .stat-label {
          margin-top: 8rpx;
          font-size: 24rpx;
          color: #999999;
        }
      }
    }
  }

  .menu-section {
    margin: 30rpx;
    background: #fff;
    border-radius: 16rpx;
    overflow: hidden;

    .menu-item {
      display: flex;
      align-items: center;
      padding: 34rpx 30rpx;
      border-bottom: 1rpx solid #f2f3f5;

      &:last-child {
        border-bottom: none;
      }

      .menu-name {
        flex: 1;
        font-size: 30rpx;
        color: #333333;
      }

      .menu-arrow {
        font-size: 32rpx;
        color: #c0c4cc;
      }
    }
  }

  // 底部操作栏
  .footer-fixed {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    height: 140rpx;
    z-index: 11;
    box-shadow: 0 -4rpx 40rpx 0 rgba(144, 52, 52, 0.1);
    background: #fff;
    padding-bottom: 20rpx;

    .btn-wrapper {
      height: 100%;
      display: flex;
      align-items: center;
      padding: 0 30rpx;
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
    }
  }
</style>
