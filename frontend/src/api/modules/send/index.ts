import { request } from "../../request"
import { SendFileCmd, SendStatusQuery } from "./types"
import axios from "axios"
import store from "../../../store"

// 生成Message-ID，格式匹配curl命令中的格式
const generateMessageId = () => {
  const now = new Date()
  const year = now.getFullYear()
  const month = (now.getMonth() + 1).toString().padStart(2, '0')
  const day = now.getDate().toString().padStart(2, '0')
  const hour = now.getHours().toString().padStart(2, '0')
  const minute = now.getMinutes().toString().padStart(2, '0')
  const second = now.getSeconds().toString().padStart(2, '0')
  
  // 格式: <YYYYMMDDHHMMSS@partner.com>
  const timestamp = `${year}${month}${day}${hour}${minute}${second}`
  return `<${timestamp}@partner.com>`
}

// 生成RFC格式的日期
const generateRFCDate = () => {
  return new Date().toUTCString()
}

export default {
  sendFile: async (data: SendFileCmd) => {
    // 使用原生axios以binary方式直接上传文件流，完全匹配curl --data-binary '@file'
    const serverUrl = import.meta.env.VITE_SERVER_URL
    if (!serverUrl) {
      throw new Error('VITE_SERVER_URL is not configured')
    }
    
    // 获取token用于Authorization
    const token = store.state.user.token
    
    // 生成唯一的文件名（模拟加密后的文件名）
    const encryptedFileName = `encrypted-${Date.now()}-${Math.random().toString(36).substr(2, 9)}.edi`
    
    // 构建headers，完全匹配curl命令格式
    const headers: Record<string, string> = {
      'AS2-Version': '1.1',
      'Content-Disposition': `attachment; filename=${encryptedFileName}`,
      'Disposition-Notification-To': data.headers['Disposition-Notification-To'] || 'partner@company.com',
      'Content-Transfer-Encoding': 'binary',
      'AS2-From': data.headers['AS2-From'],
      'AS2-To': data.headers['AS2-To'],
      'Disposition-Notification-Options': data.headers['Disposition-Notification-Options'] || 'signed-receipt-protocol=required,pkcs7-signature; micalg=required,sha1',
      'File-Name': data.headers['File-Name'],
      'Content-Type': data.headers['Content-Type'] || `application/pkcs7-mime; smime-type=enveloped-data; name=${encryptedFileName}`,
      'Message-ID': generateMessageId(),
      'Date': generateRFCDate()
    }
    
    // 如果有token，添加Authorization头
    if (token) {
      headers.Authorization = `Bearer ${token}`
    }
    
    console.log('Sending file with binary upload:', {
      fileName: data.headers['File-Name'],
      fileSize: data.file.size,
      fileType: data.file.type,
      headers: headers
    })
    
    // 直接以binary方式上传文件流，等同于curl --data-binary '@file'
    const response = await axios({
      method: 'POST',
      url: `${serverUrl}/send/file`,
      data: data.file, // 直接传输File对象作为二进制流
      headers,
      responseType: 'json',
      // 确保以二进制方式传输，不进行任何转换
      transformRequest: [],
      // 设置请求超时（大文件上传可能需要更长时间）
      timeout: 300000, // 5分钟
      // 上传进度监控
      onUploadProgress: (progressEvent) => {
        if (progressEvent.total) {
          const percentCompleted = Math.round((progressEvent.loaded * 100) / progressEvent.total)
          console.log(`Binary upload progress: ${percentCompleted}% (${progressEvent.loaded}/${progressEvent.total} bytes)`)
        }
      },
      // 确保请求体不被压缩或修改
      decompress: false,
      maxContentLength: Infinity,
      maxBodyLength: Infinity
    })
    
    console.log('Binary upload response:', {
      status: response.status,
      statusText: response.statusText,
      data: response.data
    })
    
    return {
      data: response.data,
      status: response.status,
      message: response.statusText
    }
  },
  getStatus: (params: SendStatusQuery) => request({ 
    url: "/send/status", 
    method: "get", 
    params 
  })
}

