export interface SendFileCmd {
  file: File // 原始文件对象
  headers: {
    'AS2-From': string
    'AS2-To': string
    'File-Name': string
    'Content-Type'?: string // 可选，默认使用pkcs7-mime格式
    'Disposition-Notification-To'?: string // 可选，默认使用partner@company.com
    'Disposition-Notification-Options'?: string // 可选，默认使用标准AS2签名选项
  }
}

export interface SendStatusQuery {
  id?: string
}

export interface SendFileResponse {
  success: boolean
  data?: any
  message?: string
}

export interface SendStatusResponse {
  success: boolean
  data?: string
  message?: string
}

