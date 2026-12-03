<template>
  <view :style="themeVars" class="container">
    <view class="page-body">
      <!-- 品牌列表（按首字母分组，右侧字母索引） -->
      <scroll-view class="brand-scroll" scroll-y :scroll-into-view="scrollIntoId" scroll-with-animation>
        <view v-for="(group, gIndex) in groups" :key="gIndex" :id="'letter-' + group.letter" class="letter-group">
          <view class="letter-anchor">{{ group.letter }}</view>
          <view class="brand-item" v-for="(item, index) in group.brands" :key="index" @click="handleSelect(item)">
            <view class="brand-logo">
              <image v-if="item.logo" :src="item.logo" mode="aspectFit" />
              <view v-else class="logo-empty">{{ item.name.substring(0, 1) }}</view>
            </view>
            <view class="brand-name">{{ item.name }}</view>
          </view>
        </view>
        <empty v-if="!groups.length" :isLoading="isLoading" tips="暂无品牌数据，请联系商家在后台导入" />
      </scroll-view>
      <!-- 右侧字母索引 -->
      <view class="letter-bar">
        <view class="letter-item" v-for="(letter, index) in letters" :key="index" @click="handleLetter(letter)">{{ letter }}</view>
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
        groups: [],
        scrollIntoId: ''
      }
    },
    computed: {
      letters() {
        return this.groups.map(item => item.letter)
      }
    },
    onLoad(options) {
      // vehicleId：从车辆主页进来重新选择车型时携带
      // origin：选完后回到的页面路由，默认新增车辆页
      this.vehicleId = options.vehicleId ? parseInt(options.vehicleId) : 0
      this.origin = options.origin || 'pages/vehicle/create'
      this.getBrandList()
    },
    methods: {
      getBrandList() {
        const app = this
        app.isLoading = true
        CarLibraryApi.brandList()
          .then(result => {
            app.groups = result.data || []
          })
          .finally(() => app.isLoading = false)
      },
      // 点击右侧字母索引定位
      handleLetter(letter) {
        this.scrollIntoId = ''
        this.$nextTick(() => {
          this.scrollIntoId = 'letter-' + letter
        })
      },
      // 选择品牌 → 去选厂商/车系
      handleSelect(item) {
        this.$navTo('pages/vehicle/series', {
          brandId: item.id,
          brandName: item.name,
          vehicleId: this.vehicleId || '',
          origin: this.origin
        })
      }
    }
  }
</script>

<style lang="scss" scoped>
  .container {
    min-height: 100vh;
    background: #f7f8fa;
  }

  .page-body {
    position: relative;
    height: 100vh;
  }

  .brand-scroll {
    height: 100%;
    box-sizing: border-box;
    padding-bottom: 40rpx;
  }

  .letter-group {
    .letter-anchor {
      padding: 16rpx 30rpx;
      font-size: 26rpx;
      color: #999999;
      background: #f2f3f5;
    }
  }

  .brand-item {
    display: flex;
    align-items: center;
    padding: 20rpx 30rpx;
    background: #fff;
    border-bottom: 1rpx solid #f2f3f5;

    .brand-logo {
      width: 72rpx;
      height: 72rpx;
      margin-right: 24rpx;
      display: flex;
      align-items: center;
      justify-content: center;

      image {
        width: 72rpx;
        height: 72rpx;
      }

      .logo-empty {
        width: 72rpx;
        height: 72rpx;
        line-height: 72rpx;
        text-align: center;
        border-radius: 50%;
        background: #f2f3f5;
        color: #666666;
        font-size: 32rpx;
      }
    }

    .brand-name {
      font-size: 30rpx;
      color: #333333;
    }
  }

  .letter-bar {
    position: fixed;
    right: 8rpx;
    top: 50%;
    transform: translateY(-50%);
    z-index: 10;
    padding: 10rpx 8rpx;

    .letter-item {
      width: 36rpx;
      height: 36rpx;
      line-height: 36rpx;
      text-align: center;
      font-size: 22rpx;
      color: #666666;
    }
  }
</style>
