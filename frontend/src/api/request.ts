import { AxiosRequestConfig } from "axios"
import service from "./axios"

export interface BaseResponse<T> {
  code: number
  data: T
  message?: string
}

export interface ListPageRes<T> {
  records: Array<T>
  exclusiveStartKey?: any
  nextToken?: string
}
export interface ListPageQuery {
  page?: number
  size?: number
}

interface CustomAxiosRequestConfig extends AxiosRequestConfig {
  message?: boolean
}

export type ResponseType<T> = Promise<BaseResponse<T>>
export const request = <T>(config: CustomAxiosRequestConfig): Promise<BaseResponse<T>> => {
  return new Promise((resolve, reject) => {
    service.request<BaseResponse<T>>(config).then(
      (res) => {
        resolve(res.data)
      },
      (err) => {
        reject(err)
      }
    )
  })
}
