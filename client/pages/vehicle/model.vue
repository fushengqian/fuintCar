<template>
  <view :style="themeVars" class="container">
    <view class="page-head">
      <text class="head-tip" :class="{ selected: currentModel }">{{ headText }}</text>
      <text v-if="currentModel" class="head-check">✓</text>
    </view>
    <scroll-view class="page-body" scroll-y>
      <view class="model-item" v-for="(item, index) in models" :key="index" @click="handleSelect(item)">
        <view class="model-name">{{ headPrefix(item) }}</view>
      </view>
      <empty v-if="!models.length" :isLoading="isLoading" tips="暂无车型数据" />
    </scroll-view>
    <!-- 底部确定按钮 -->
    <view class="footer-fixed" v-if="currentModel">
      <view class="btn-wrapper">
        <view class="btn-item btn-item-main" @click="handleConfirm()">确定</view>
      </view>
    </view>
  </view>
</template>

<script>
  import Empty from '@/components/empty'
  import * as CarLibraryApi from '@/api/carLibrary'

  export default {
    components: { Empty },
    data() {
      return {
        isLoading: true,
        seriesId: 0,
        seriesName: '',
        yearId: 0,
        yearName: '',
        brandId: 0,
        vehicleId: 0,
        origin: '',
        models: [],
        currentModel: null
      }
    },
    computed: {
      headText() {
        if (this.currentModel) {
          return this.headPrefix(this.currentModel)
        }
        return this.seriesName ? this.seriesName + ' ' + this.yearName : '选择车型'
      }
    },
    onLoad(options) {
      this.seriesId = options.seriesId ? parseInt(options.seriesId) : 0
      this.seriesName = options.seriesName || ''
      this.yearId = options.yearId ? parseInt(options.yearId) : 0
      this.yearName = options.yearName || ''
      this.brandId = options.brandId ? parseInt(options.brandId) : 0
      this.vehicleId = options.vehicleId ? parseInt(options.vehicleId) : 0
      this.origin = options.origin || 'pages/vehicle/create'
      uni.setNavigationBarTitle({ title: '选择车型' })
      this.getModelList()
    },
    methods: {
      getModelList() {
        const app = this
        app.isLoading = true
        CarLibraryApi.modelList(app.seriesId, app.yearId)
          .then(result => {
            app.models = result.data || []
          })
          .finally(() => app.isLoading = false)
      },
      // 车型展示名：车系 年款款 车型
      headPrefix(item) {
        return this.seriesName + ' ' + this.yearName + '款 ' + (item.name || '')
      },
      // 选择车型（可切换）
      handleSelect(item) {
        this.currentModel = item
      },
      // 确定选择，回填到来源页面
      handleConfirm() {
        if (!this.currentModel) {
          return
        }
        const payload = {
          modelId: this.currentModel.id,
          seriesId: this.seriesId,
          yearId: this.yearId,
          brandId: this.brandId,
          seatCount: this.currentModel.seatCount || 0,
          guidePrice: this.currentModel.price || 0,
          fullName: this.headPrefix(this.currentModel)
        }
        // 通知来源页面（新增车辆页/车辆主页）
        uni.$emit('carModelSelected', payload)
        // 返回来源页面
        const pages = getCurrentPages()
        let delta = 1
        for (let i = pages.length - 2; i >= 0; i--) {
          if (('/' + pages[i].route) === ('/' + this.origin.replace(/^\/+/, '')) || pages[i].route === this.origin) {
            delta = pages.length - 1 - i
            break
          }
        }
        uni.navigateBack({ delta: delta })
      }
    }
  }
</script>

<style lang="scss" scoped>
  .container {
    height: 100vh;
    background: #f7f8fa;
    display: flex;
    flex-direction: column;
  }

  .page-head {
    padding: 20rpx 30rpx;
    background: #f2f3f5;
    display: flex;
    align-items: center;

    .head-tip {
      flex: 1;
      font-size: 26rpx;
      color: #999999;

      &.selected {
        color: var(--theme-primary);
      }
    }

    .head-check {
      color: var(--theme-primary);
      font-size: 32rpx;
    }
  }

  .page-body {
    flex: 1;
    height: 0;
  }

  .model-item {
    padding: 30rpx;
    background: #fff;
    border-bottom: 1rpx solid #f2f3f5;

    .model-name {
      font-size: 30rpx;
      color: #333333;
    }
  }

  // 底部操作栏
  .footer-fixed {
    height: 140rpx;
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
