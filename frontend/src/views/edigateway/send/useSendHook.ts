import { ref, computed, onMounted, Ref } from "vue"
import { FormSchema, CurdTableProps, ColumnItem } from "windingflow-ui"
import { ElMessage } from "element-plus"
import Api from "@/api"
import { useRouter } from "vue-router"

interface Partnership {
  myAs2Id: string
  partnerAs2Id: string
  myAs2Alias: string
  partnerAs2Alias: string
  as2Url: string
  encrypt: string
  sign: string
}

interface SendFileForm {
  partnershipId: string
  fileName: string
}

export function useSendHook() {
  const router = useRouter()
  
  // Form refs
  const partnershipFormRef = ref()
  const uploadRef = ref()
  const historyTableRef = ref()
  
  // Form data
  const form = ref<SendFileForm>({
    partnershipId: '',
    fileName: ''
  })
  
  // File data
  const uploadedFile = ref<File | null>(null)
  const sending = ref(false)
  
  // Partnership data
  const partnershipList = ref<Partnership[]>([])
  const selectedPartnership = computed(() => {
    return partnershipList.value.find(p => 
      `${p.myAs2Id}-${p.partnerAs2Id}` === form.value.partnershipId
    )
  })
  
  // Can send validation
  const canSend = computed(() => {
    return !!(form.value.partnershipId && uploadedFile.value && !sending.value)
  })
  
  // Partnership selection schema
  const partnershipSchema: Ref<FormSchema> = ref({
    formItem: [
      {
        label: "Select Partnership",
        prop: "partnershipId",
        type: "select",
        span: 12,
        props: {
          placeholder: "Please select a partnership",
          clearable: true,
          filterable: true
        },
        asyncOptions: async () => {
          try {
            const opt = encodeURIComponent(btoa(JSON.stringify({ limit: 100 })))
            const res = await Api.partnership.page({ req: opt })
            partnershipList.value = res.data.records || []
            return partnershipList.value.map((p: Partnership) => ({
              label: `${p.myAs2Id} → ${p.partnerAs2Id}`,
              value: `${p.myAs2Id}-${p.partnerAs2Id}`
            }))
          } catch (error) {
            ElMessage.error('Failed to load partnership list')
            return []
          }
        }
      }
    ],
    rules: {
      partnershipId: [
        { required: true, message: "Please select a partnership" }
      ]
    }
  })
  
  // Send history table
  const historyTable = ref<CurdTableProps<any>>({
    columns: getHistoryColumns(),
    data: [],
    option: { 
      hideOperation: false, 
      hideMenuAdd: true,
      hidePage: false
    },
    fetchData: async () => {
      try {
        // 这里调用TrackLog API获取最近的发送记录
        const opt = encodeURIComponent(btoa(JSON.stringify({ 
          limit: 10,
          type: 'SEND' // 只显示发送记录
        })))
        const res = await Api.tracklog.page({ req: opt })
        return {
          list: res.data.records || []
        }
      } catch (error) {
        ElMessage.error('Failed to load send history')
        return { list: [] }
      }
    }
  })
  
  // File handling
  const handleFileChange = (file: any) => {
    const rawFile = file.raw
    
    // File size validation (10MB)
    if (rawFile.size > 10 * 1024 * 1024) {
      ElMessage.error('File size cannot exceed 10MB')
      return false
    }
    
    // File type validation
    const allowedTypes = ['.edi', '.txt', '.x12']
    const fileExt = '.' + rawFile.name.split('.').pop()?.toLowerCase()
    if (!allowedTypes.includes(fileExt)) {
      ElMessage.error('Please upload EDI format files (.edi, .txt, .x12)')
      return false
    }
    
    uploadedFile.value = rawFile
    form.value.fileName = rawFile.name
    ElMessage.success('File uploaded successfully')
  }
  
  const handleFileRemove = () => {
    uploadedFile.value = null
    form.value.fileName = ''
  }
  
  const removeFile = () => {
    uploadRef.value?.clearFiles()
    handleFileRemove()
  }
  
  // File operations
  const sendFile = async () => {
    if (!canSend.value) {
      ElMessage.warning('Please select a partnership and upload a file')
      return
    }
    
    try {
      sending.value = true
      
      console.log('Preparing binary file upload:', {
        fileName: form.value.fileName,
        fileSize: uploadedFile.value!.size,
        fileType: uploadedFile.value!.type,
        partnership: `${selectedPartnership.value!.myAs2Id} → ${selectedPartnership.value!.partnerAs2Id}`
      })
      
      // 构建发送数据，使用binary上传方式
      const sendData = {
        file: uploadedFile.value!, // 直接传递File对象进行binary上传
        headers: {
          'AS2-From': selectedPartnership.value!.myAs2Id,
          'AS2-To': selectedPartnership.value!.partnerAs2Id,
          'File-Name': form.value.fileName,
          // 根据文件类型设置Content-Type，默认使用pkcs7-mime（加密格式）
          'Content-Type': getContentTypeByFile(form.value.fileName),
          // 可选：自定义MDN接收地址
          'Disposition-Notification-To': 'partner@company.com',
          // 可选：自定义签名选项
          'Disposition-Notification-Options': 'signed-receipt-protocol=required,pkcs7-signature; micalg=required,sha1'
        }
      }
      
      ElMessage.info('Starting binary file upload...')
      
      // Call send API with binary upload implementation
      const result = await Api.send.sendFile(sendData)
      
      // Check send result - 适配新的响应格式
      // 新的API返回axios响应格式: {data: any, status: number, message: string}
      if (result.status >= 200 && result.status < 300) {
        ElMessage.success('File sent successfully!')
        
        // Clear form
        removeFile()
        form.value.partnershipId = ''
        
        // Refresh history
        refreshHistory()
      } else {
        throw new Error(result.message || `HTTP ${result.status}: Send failed`)
      }
      
    } catch (error: any) {
      console.error('Send file error:', error)
      let errorMessage = 'File send failed: '
      
      if (error.response) {
        // HTTP错误响应
        errorMessage += `HTTP ${error.response.status}: ${error.response.data?.message || error.response.statusText}`
      } else if (error.message) {
        // 其他错误
        errorMessage += error.message
      } else {
        errorMessage += 'Unknown error'
      }
      
      ElMessage.error(errorMessage)
    } finally {
      sending.value = false
    }
  }
  
  const refreshHistory = () => {
    historyTableRef.value?.fetchData()
  }
  
  const viewDetails = (row: any) => {
    // Navigate to TrackLog page for details
    router.push(`/edigateway/trackLog?id=${row.id}`)
  }
  
  // Utility functions
  const formatFileSize = (bytes: number): string => {
    if (bytes === 0) return '0 B'
    const k = 1024
    const sizes = ['B', 'KB', 'MB', 'GB']
    const i = Math.floor(Math.log(bytes) / Math.log(k))
    return parseFloat((bytes / Math.pow(k, i)).toFixed(2)) + ' ' + sizes[i]
  }
  
  // 根据文件名获取适当的Content-Type
  const getContentTypeByFile = (fileName: string): string => {
    const ext = fileName.split('.').pop()?.toLowerCase()
    
    // 生成加密后的文件名用于Content-Type
    const encryptedFileName = `encrypted-${Date.now()}-${Math.random().toString(36).substr(2, 9)}.edi`
    
    switch (ext) {
      case 'edi':
        return `application/pkcs7-mime; smime-type=enveloped-data; name=${encryptedFileName}`
      case 'x12':
        return `application/pkcs7-mime; smime-type=enveloped-data; name=${encryptedFileName}`
      case 'txt':
        return `application/pkcs7-mime; smime-type=enveloped-data; name=${encryptedFileName}`
      default:
        return `application/pkcs7-mime; smime-type=enveloped-data; name=${encryptedFileName}`
    }
  }
  

  
  const getStatusType = (status: number) => {
    if (status >= 20 && status < 30) return 'success'
    if (status >= 30 && status < 90) return 'danger'
    if (status >= 90) return 'danger'
    return 'info'
  }
  
  const getStatusText = (status: number) => {
    const statusMap: { [key: number]: string } = {
      21: 'Waiting to Encrypt',
      22: 'Original File Saved',
      23: 'Encryption Success',
      24: 'Send Success',
      25: 'MDN Received',
      26: 'MDN Saved',
      31: 'Decryption Failed',
      41: 'Encryption Failed',
      91: 'AS2 Exception',
      99: 'Send Failed'
    }
    return statusMap[status] || 'Unknown Status'
  }
  
  // Table columns
  function getHistoryColumns(): ColumnItem<any>[] {
    return [
      { label: "ID", prop: "id", minWidth: 200, showOverflowTooltip: true },
      { label: "From", prop: "myAs2Id", minWidth: 120 },
      { label: "To", prop: "partnerAs2Id", minWidth: 120 },
      { label: "Status", prop: "status", minWidth: 140 },
      { label: "Created Time", prop: "gmtCreate", minWidth: 180 }
      // 移除手动定义的 Operation 列，使用 CurdTable 自动生成的操作列
    ]
  }
  
  // Initialize
  onMounted(() => {
    refreshHistory()
  })
  
  return {
    // Form refs
    partnershipFormRef,
    uploadRef,
    historyTableRef,
    
    // Form data
    form,
    partnershipSchema,
    selectedPartnership,
    
    // File data
    uploadedFile,
    sending,
    canSend,
    
    // Table data
    historyTable,
    
    // File operations
    handleFileChange,
    handleFileRemove,
    removeFile,
    sendFile,
    
    // History operations
    refreshHistory,
    viewDetails,
    
    // Utility functions
    formatFileSize,
    getStatusType,
    getStatusText
  }
}
