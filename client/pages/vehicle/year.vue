<template>
  <view :style="themeVars" class="container">
    <view class="page-head">
      <text class="head-tip">{{ seriesName }}</text>
    </view>
    <scroll-view class="page-body" scroll-y>
      <view class="year-grid">
        <view class="year-item" v-for="(item, index) in years" :key="index" @click="handleSelect(item)">
          <view class="year-img">
            <image v-if="item.image" :src="item.image" mode="aspectFit" />
          </view>
          <view class="year-name">{{ item.name }}</view>
        </view>
      </view>
      <empty v-if="!years.length" :isLoading="isLoading" tips="暂无年款数据" />
    </scroll-view>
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
        brandId: 0,
        vehicleId: 0,
        origin: '',
        years: []
      }
    },
    onLoad(options) {
      this.seriesId = options.seriesId ? parseInt(options.seriesId) : 0
      this.seriesName = options.seriesName || ''
      this.brandId = options.brandId ? parseInt(options.brandId) : 0
      this.vehicleId = options.vehicleId ? parseInt(options.vehicleId) : 0
      this.origin = options.origin || 'pages/vehicle/create'
      uni.setNavigationBarTitle({ title: '选择年款' })
      this.getYearList()
    },
    methods: {
      getYearList() {
        const app = this
        app.isLoading = true
        CarLibraryApi.yearList(app.seriesId)
          .then(result => {
            app.years = result.data || []
          })
          .finally(() => app.isLoading = false)
      },
      // 选择年款 → 去选车型
      handleSelect(item) {
        this.$navTo('pages/vehicle/model', {
          seriesId: this.seriesId,
          seriesName: this.seriesName,
          yearId: item.id,
          yearName: item.name,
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
    background: #f7f8fa;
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
    height: 0;
  }

  .year-grid {
    display: flex;
    flex-wrap: wrap;
    padding: 20rpx;

    .year-item {
      width: calc(50% - 20rpx);
      margin: 10rpx;
      padding: 30rpx 20rpx;
      background: #fff;
      border-radius: 16rpx;
      box-sizing: border-box;

      .year-img {
        height: 200rpx;
        display: flex;
        align-items: center;
        justify-content: center;

        image {
          width: 100%;
          height: 200rpx;
        }
      }

      .year-name {
        margin-top: 20rpx;
        text-align: center;
        font-size: 32rpx;
        color: #333333;
      }
    }
  }
</style>
