import request from '@/utils/request'

// api地址
const api = {
  brandList: 'clientApi/carLibrary/brandList',
  factoryList: 'clientApi/carLibrary/factoryList',
  seriesList: 'clientApi/carLibrary/seriesList',
  yearList: 'clientApi/carLibrary/yearList',
  modelList: 'clientApi/carLibrary/modelList',
  modelDetail: 'clientApi/carLibrary/modelDetail'
}

// 品牌列表（按首字母分组）
export const brandList = () => {
  return request.get(api.brandList)
}

// 厂商列表
export const factoryList = (brandId) => {
  return request.get(api.factoryList, { brandId })
}

// 车系列表
export const seriesList = (brandId, factoryId) => {
  return request.get(api.seriesList, { brandId, factoryId })
}

// 年款列表
export const yearList = (seriesId) => {
  return request.get(api.yearList, { seriesId })
}

// 车型列表
export const modelList = (seriesId, yearId) => {
  return request.get(api.modelList, { seriesId, yearId })
}

// 车型详情
export const modelDetail = (modelId) => {
  return request.get(api.modelDetail, { modelId })
}
