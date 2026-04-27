import { ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Api from '@/api'
import type { CertDownloadQuery } from '@/api/modules/cert/types'

export function useCertDownload() {
  const downloading = ref(false)

  /**
   * 将Base64字符串转换为Blob对象
   */
  const base64ToBlob = (base64: string, mimeType: string = 'application/octet-stream'): Blob => {
    const byteCharacters = atob(base64)
    const byteNumbers = new Array(byteCharacters.length)
    
    for (let i = 0; i < byteCharacters.length; i++) {
      byteNumbers[i] = byteCharacters.charCodeAt(i)
    }
    
    const byteArray = new Uint8Array(byteNumbers)
    return new Blob([byteArray], { type: mimeType })
  }

  /**
   * 下载文件
   */
  const downloadFile = (blob: Blob, filename: string) => {
    const url = window.URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = filename
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    window.URL.revokeObjectURL(url)
  }

  /**
   * 生成文件名
   */
  const generateFilename = (
    myAs2Id: string, 
    partnerAs2Id: string, 
    certType: string, 
    alias?: string,
    timestamp?: string
  ): string => {
    const date = timestamp ? new Date(timestamp).toISOString().split('T')[0] : new Date().toISOString().split('T')[0]
    const aliasStr = alias ? `_${alias}` : ''
    const typeStr = certType === 'ca' ? '_CA' : ''
    return `${myAs2Id}_${partnerAs2Id}${aliasStr}${typeStr}_${date}.crt`
  }

  /**
   * 下载P12格式证书
   */
  const downloadP12Certificate = async (params: CertDownloadQuery) => {
    if (downloading.value) return

    try {
      downloading.value = true
      
      console.log('Starting P12 download with params:', params)
      
      const response = await Api.cert.downloadP12(params)
      
      console.log('P12 download response:', response)
      
      if (response.code === "0000" && response.data) {
        const { p12Cert, filename, contentType, size } = response.data

        const data = p12Cert;
        
        console.log('P12 certificate details:', { filename, contentType, size, dataLength: data?.length })
        
        if (!data) {
          throw new Error('No certificate data received')
        }
        
        // 转换Base64为Blob
        const blob = base64ToBlob(data, contentType)
        
        // 使用服务器返回的文件名
        const downloadFilename = filename || 'certificate.p12'
        
        // 下载文件
        downloadFile(blob, downloadFilename)
        
        // 显示文件大小信息
        const sizeKB = (size / 1024).toFixed(2)
        ElMessage.success(`Certificate downloaded successfully (${sizeKB} KB)`)
        
        return response.data
      } else {
        console.error('P12 download failed:', { code: response.code, message: response.message })
        ElMessage.error(response.message || `Download failed (Code: ${response.code})`)
      }
    } catch (error: any) {
      console.error('Download P12 certificate failed:', error)
      console.error('Error details:', {
        message: error.message,
        status: error.status,
        response: error.response?.data
      })
      ElMessage.error(error.message || error.response?.data?.message || 'Download failed')
    } finally {
      downloading.value = false
    }
  }

  /**
   * 下载CA证书（PEM格式）
   */
  const downloadCACertificate = async (params: CertDownloadQuery) => {
    if (downloading.value) return

    try {
      downloading.value = true
      
      const response = await Api.cert.downloadCA(params)
      
      if (response.code === "0000" && response.data) {
        const { caCertificate, myAs2Id, partnerAs2Id, generatedAt } = response.data
        
        // 创建PEM格式的Blob
        const blob = new Blob([caCertificate], { type: 'application/x-pem-file' })
        
        // 生成文件名
        const date = generatedAt ? new Date(generatedAt).toISOString().split('T')[0] : new Date().toISOString().split('T')[0]
        const filename = `${myAs2Id}_${partnerAs2Id}_CA_${date}.pem`
        
        // 下载文件
        downloadFile(blob, filename)
        
        ElMessage.success('CA Certificate (PEM) downloaded successfully')
        
        return response.data
      } else {
        ElMessage.error(response.message || 'Download failed')
      }
    } catch (error: any) {
      console.error('Download CA certificate failed:', error)
      ElMessage.error(error.message || 'Download failed')
    } finally {
      downloading.value = false
    }
  }

  /**
   * 批量下载所有证书
   */
  const downloadAllCertificates = async (params: CertDownloadQuery) => {
    if (downloading.value) return

    try {
      downloading.value = true
      
      // 确保包含所有证书
      const queryParams = { ...params, includeAllCertificates: true }
      
      const response = await Api.cert.downloadCRT(queryParams)
      
      if (response.code === "0000" && response.data) {
        const { allCertificatesCRT, myAs2Id, partnerAs2Id, generatedAt } = response.data
        
        if (allCertificatesCRT && Object.keys(allCertificatesCRT).length > 0) {
          const date = generatedAt ? new Date(generatedAt).toISOString().split('T')[0] : new Date().toISOString().split('T')[0]
          
          // 逐个下载所有证书
          for (const [alias, base64Data] of Object.entries(allCertificatesCRT)) {
            const blob = base64ToBlob(base64Data, 'application/x-x509-ca-cert')
            const filename = `${myAs2Id}_${partnerAs2Id}_${alias}_${date}.crt`
            downloadFile(blob, filename)
          }
          
          ElMessage.success(`Downloaded ${Object.keys(allCertificatesCRT).length} certificates successfully`)
          
          return response.data
        } else {
          ElMessage.warning('No certificates found to download')
        }
      } else {
        ElMessage.error(response.message || 'Download failed')
      }
    } catch (error: any) {
      console.error('Download all certificates failed:', error)
      ElMessage.error(error.message || 'Download failed')
    } finally {
      downloading.value = false
    }
  }

  /**
   * 显示下载选项对话框
   */
  const showDownloadDialog = async (myAs2Id: string, partnerAs2Id: string) => {
    try {
      const action = await ElMessageBox({
        title: 'Download Certificate',
        message: 'Please select the certificate format to download:',
        showCancelButton: true,
        distinguishCancelAndClose: true,
        confirmButtonText: 'CRT Format',
        cancelButtonText: 'PEM Format (CA)',
        customClass: 'cert-download-dialog'
      })
      
      const baseParams = { myAs2Id, partnerAs2Id }
      
      if (action === 'confirm') {
        // 下载CRT格式
        await downloadCRTCertificate(baseParams)
      } else if (action === 'cancel') {
        // 下载CA证书PEM格式
        await downloadCACertificate(baseParams)
      }
    } catch (error) {
      // 用户取消操作
      console.log('User cancelled download')
    }
  }

  return {
    downloading,
    downloadP12Certificate,
    downloadCACertificate,
    downloadAllCertificates,
    showDownloadDialog
  }
}