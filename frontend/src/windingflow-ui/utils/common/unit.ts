import { Weight, ProductInfo } from "windingflow-ui/utils/types"
export const getWeight = (weight: Weight, unit = "KG") => {
  if (weight.unit != unit) return +parseFloat(String(weight.val * 0.45359237)).toFixed(2)
  return weight.val
}
export const weightToLB = (weight: Weight) => {
  const sMap = {
    KG: 2.2,
  }
  if (weight.unit == "LB") return weight.val
  return (sMap[weight.unit] && sMap[weight.unit] * weight.val) || weight.val
}
export const getVolume = (product: ProductInfo, unit = "CBM") => {
  let val = product.width.val * product.length.val * product.height.val
  if (product.length.unit == unit) {
    return +parseFloat(String(val)).toFixed(3)
  }
  if (product.length.unit == "IN") {
    val = val * Math.pow(0.0254, 3)
  }
  if (product.length.unit == "MM") {
    val = val * Math.pow(0.001, 3)
  }
  if (val < 0.001) {
    return (0).toFixed(3)
  }
  return +parseFloat(String(val)).toFixed(3)
}
