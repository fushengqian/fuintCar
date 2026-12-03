import request from '@/utils/request'

// api地址
const api = {
  list: 'clientApi/vehicle/list',
  detail: 'clientApi/vehicle/detail',
  save: 'clientApi/vehicle/save',
  updateMileage: 'clientApi/vehicle/updateMileage',
  submitOrder: 'clientApi/vehicle/submitOrder'
}

// 个人车辆列表
export const list = (param) => {
  return request.get(api.list, param)
}

// 车辆详情（含车型库信息）
export const detail = (vehicleId) => {
  return request.post(api.detail, { vehicleId })
}

// 保存车辆（完整参数对象）
export const saveData = (data) => {
  return request.post(api.save, data)
}

// 保存车辆（兼容旧参数）
export const save = (vehiclePlateNo, vehicleBrand, vehicleModel, vehicleType, status, vehicleId) => {
  return request.post(api.save, { vehiclePlateNo, vehicleBrand, vehicleModel, vehicleType, status, vehicleId })
}

// 更新车辆里程
export const updateMileage = (vehicleId, vehicleMileage) => {
  return request.post(api.updateMileage, { vehicleId, vehicleMileage })
}

// 设置默认车辆
export const setDefault = (vehicleId, isDefault) => {
  return request.post(api.save, { vehicleId, isDefault })
}

// 删除车辆
export const remove = (vehicleId, status) => {
  return request.post(api.save, { vehicleId, status })
}

// 提交服务单
export const submitOrder = (data) => {
  return request.post(api.submitOrder, data)
}
