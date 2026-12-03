<template>
  <view :style="themeVars" class="container">
    <empty :isLoading="false" tips="保养手册整理中，敬请期待" />
  </view>
</template>

<script>
  import Empty from '@/components/empty'

  export default {
    components: { Empty }
  }
</script>

<style lang="scss" scoped>
  .container {
    min-height: 100vh;
    background: #f7f8fa;
  }
</style>
