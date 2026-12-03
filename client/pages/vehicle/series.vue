<template>
  <view :style="themeVars" class="container">
    <view class="page-head">
      <text class="head-tip">{{ brandName || '选择车系' }}</text>
    </view>
    <view class="page-body">
      <!-- 左侧厂商 -->
      <scroll-view class="factory-list" scroll-y>
        <view class="factory-item" :class="{ active: currentFactoryId == item.id }" v-for="(item, index) in factorys" :key="index" @click="handleSelectFactory(item)">
          {{ item.name }}
        </view>
        <view v-if="!factorys.length" class="factory-empty">暂无厂商</view>
      </scroll-view>
      <!-- 右侧车系 -->
      <scroll-view class="series-list" scroll-y>
        <view class="series-item" v-for="(item, index) in series" :key="index" @click="handleSelectSeries(item)">
          <view class="series-img">
            <image v-if="item.logo" :src="item.logo" mode="aspectFit" />
          </view>
          <view class="series-name">{{ item.name }}</view>
        </view>
        <empty v-if="!series.length" :isLoading="isLoading" tips="暂无车系数据" />
      </scroll-view>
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
        brandId: 0,
        brandName: '',
        vehicleId: 0,
        origin: '',
        factorys: [],
        series: [],
        currentFactoryId: 0
      }
    },
    onLoad(options) {
      this.brandId = options.brandId ? parseInt(options.brandId) : 0
      this.brandName = options.brandName || ''
      this.vehicleId = options.vehicleId ? parseInt(options.vehicleId) : 0
      this.origin = options.origin || 'pages/vehicle/create'
      uni.setNavigationBarTitle({ title: '选择车系' })
      this.getPageData()
    },
    methods: {
      getPageData() {
        const app = this
        app.isLoading = true
        Promise.all([CarLibraryApi.factoryList(app.brandId)])
          .then(result => {
            app.factorys = result[0].data || []
            if (app.factorys.length > 0) {
              app.handleSelectFactory(app.factorys[0])
            } else {
              app.isLoading = false
            }
          })
          .catch(() => app.isLoading = false)
      },
      // 选择厂商 → 加载该车系
      handleSelectFactory(item) {
        const app = this
        app.currentFactoryId = item.id
        app.isLoading = true
        CarLibraryApi.seriesList(app.brandId, item.id)
          .then(result => {
            app.series = result.data || []
          })
          .finally(() => app.isLoading = false)
      },
      // 选择车系 → 去选年款
      handleSelectSeries(item) {
        this.$navTo('pages/vehicle/year', {
          seriesId: item.id,
          seriesName: item.name,
          brandId: this.brandId,
          vehicleId: this.vehicleId || '',
          origin: this.origin
        })
      }
    }
  }
</script>

<style lang="scss" scoped>
  .container {
    height: 100vh;
    background: #fff;
    display: flex;
    flex-direction: column;
  }

  .page-head {
    padding: 20rpx 30rpx;
    background: #f2f3f5;

    .head-tip {
      font-size: 26rpx;
      color: #999999;
    }
  }

  .page-body {
    flex: 1;
    display: flex;
    overflow: hidden;
  }

  .factory-list {
    width: 220rpx;
    height: 100%;
    background: #f7f8fa;

    .factory-item {
      padding: 28rpx 24rpx;
      font-size: 28rpx;
      color: #333333;
      border-bottom: 1rpx solid #f2f3f5;

      &.active {
        background: #fff;
        color: var(--theme-primary);
        font-weight: bold;
      }
    }

    .factory-empty {
      padding: 30rpx 24rpx;
      font-size: 26rpx;
      color: #999999;
    }
  }

  .series-list {
    flex: 1;
    height: 100%;

    .series-item {
      display: flex;
      align-items: center;
      padding: 20rpx 30rpx;
      border-bottom: 1rpx solid #f2f3f5;

      .series-img {
        width: 140rpx;
        height: 90rpx;
        margin-right: 24rpx;

        image {
          width: 140rpx;
          height: 90rpx;
        }
      }

      .series-name {
        font-size: 30rpx;
        color: #333333;
      }
    }
  }
</style>
