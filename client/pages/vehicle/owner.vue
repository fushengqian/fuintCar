<template>
  <view :style="themeVars" class="container">
    <view class="form-section">
      <!-- 车主类型 -->
      <view class="type-tabs">
        <view class="type-item" :class="{ active: form.ownerType === 'P' }" @click="handleTypeChange('P')">个人车</view>
        <view class="type-item" :class="{ active: form.ownerType === 'U' }" @click="handleTypeChange('U')">单位车</view>
      </view>

      <view class="form-item">
        <view class="form-label">车牌</view>
        <view class="form-value">{{ form.vehiclePlateNo || '--' }}</view>
      </view>
      <view class="form-item">
        <view class="form-label">{{ form.ownerType === 'U' ? '单位名称' : '所有人' }}</view>
        <input class="form-input" v-model="form.ownerName" :placeholder="form.ownerType === 'U' ? '请输入单位名称' : '请输入姓名'" :maxlength="30" />
      </view>
      <view class="form-item">
        <view class="form-label">{{ form.ownerType === 'U' ? '企业税号' : '身份证' }}</view>
        <input class="form-input" v-model="form.idCard" placeholder="请输入" :maxlength="form.ownerType === 'U' ? 30 : 20" />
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
        form: {
          vehiclePlateNo: '',
          ownerType: 'P',
          ownerName: '',
          idCard: ''
        }
      }
    },
    onLoad(options) {
      this.vehicleId = options.vehicleId ? parseInt(options.vehicleId) : 0
    },
    onShow() {
      this.getDetail()
    },
    methods: {
      // 切换车主类型：个人/单位信息互斥，切换时清空原填写内容
      handleTypeChange(type) {
        if (this.form.ownerType === type) return
        this.form.ownerType = type
        this.form.ownerName = ''
        this.form.idCard = ''
      },
      getDetail() {
        const app = this
        VehicleApi.detail(app.vehicleId)
          .then(result => {
            const data = result.data || {}
            const vehicle = data.vehicleInfo || {}
            app.form = {
              vehiclePlateNo: vehicle.vehiclePlateNo || '',
              ownerType: vehicle.ownerType || 'P',
              ownerName: vehicle.ownerName || '',
              idCard: vehicle.idCard || ''
            }
          })
      },
      handleSave() {
        const app = this
        const isUnit = app.form.ownerType === 'U'
        if (!app.form.ownerName) {
          app.$error(isUnit ? '请输入单位名称' : '请输入所有人姓名')
          return
        }
        if (!app.form.idCard) {
          app.$error(isUnit ? '请输入企业税号' : '请输入身份证号')
          return
        }
        VehicleApi.saveData({
          vehicleId: app.vehicleId,
          vehiclePlateNo: app.form.vehiclePlateNo,
          ownerName: app.form.ownerName || '',
          idCard: app.form.idCard || '',
          ownerType: app.form.ownerType
        }).then(() => {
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

  .type-tabs {
    display: flex;
    padding: 30rpx;

    .type-item {
      flex: 1;
      height: 76rpx;
      line-height: 76rpx;
      text-align: center;
      font-size: 28rpx;
      color: #666666;
      background: #eef1f6;
      border-radius: 40rpx 0 0 40rpx;

      &:last-child {
        border-radius: 0 40rpx 40rpx 0;
      }

      &.active {
        background: var(--theme-primary);
        color: #fff;
      }
    }
  }

  .form-item {
    display: flex;
    align-items: center;
    padding: 30rpx;
    border-bottom: 1rpx solid #f2f3f5;

    .form-label {
      width: 160rpx;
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
