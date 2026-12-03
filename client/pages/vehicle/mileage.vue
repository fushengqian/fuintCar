<template>
  <view :style="themeVars" class="container">
    <view class="form-section">
      <view class="form-item">
        <view class="form-label">行驶里程</view>
        <input class="form-input" type="number" v-model="mileage" placeholder="请输入当前里程(km)" :maxlength="9" />
        <view class="form-unit">km</view>
      </view>
      <view class="form-item">
        <view class="form-label">上次记录</view>
        <view class="form-value">{{ formatTime(lastTime) }}</view>
      </view>
      <view class="form-tip">
        <text>记录里程后可据此估算下次保养时间</text>
      </view>
    </view>

    <!-- 底部保存按钮 -->
    <view class="footer-fixed">
      <view class="btn-wrapper">
        <view class="btn-item btn-item-main" @click="handleSave()">保存</view>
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
        mileage: '',
        lastTime: ''
      }
    },
    onLoad(options) {
      this.vehicleId = options.vehicleId ? parseInt(options.vehicleId) : 0
    },
    onShow() {
      this.getDetail()
    },
    methods: {
      // 时间戳/字符串格式化为 yyyy-MM-dd
      formatTime(time) {
        if (!time) return '--'
        const d = new Date(typeof time === 'number' || /^\d+$/.test(time) ? parseInt(time) : String(time).replace(/-/g, '/'))
        if (isNaN(d.getTime())) return '--'
        const p = n => (n < 10 ? '0' + n : '' + n)
        return d.getFullYear() + '-' + p(d.getMonth() + 1) + '-' + p(d.getDate())
      },
      getDetail() {
        const app = this
        VehicleApi.detail(app.vehicleId)
          .then(result => {
            const data = result.data || {}
            const vehicle = data.vehicleInfo || {}
            app.mileage = vehicle.vehicleMileage || ''
            app.lastTime = vehicle.mileageRecordTime || ''
          })
      },
      handleSave() {
        const app = this
        const mileage = parseInt(app.mileage)
        if (isNaN(mileage) || mileage < 0) {
          app.$error('请输入正确的里程数')
          return
        }
        VehicleApi.updateMileage(app.vehicleId, mileage).then(() => {
          app.$toast('保存成功')
          setTimeout(() => uni.navigateBack(), 600)
        })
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

  .form-section {
    background: #fff;
    padding-bottom: 20rpx;
  }

  .form-item {
    display: flex;
    align-items: center;
    padding: 30rpx;
    border-bottom: 1rpx solid #f2f3f5;

    .form-label {
      width: 180rpx;
      font-size: 28rpx;
      color: #333333;
    }

    .form-value {
      flex: 1;
      font-size: 28rpx;
      color: #333333;
    }

    .form-input {
      flex: 1;
      font-size: 28rpx;
      color: #333333;
    }

    .form-unit {
      margin-left: 10rpx;
      font-size: 26rpx;
      color: #999999;
    }
  }

  .form-tip {
    padding: 20rpx 30rpx;
    font-size: 24rpx;
    color: #999999;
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
