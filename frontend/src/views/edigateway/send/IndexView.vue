<template>
  <DetailHeader title="Send EDI File" :back="false">
    <template #right>
      <el-button type="primary" size="large" :loading="sending" :disabled="!canSend" @click="sendFile">
        {{ sending ? 'Sending...' : 'Send File' }}
      </el-button>
    </template>
  </DetailHeader>
  <el-main>
    <!-- Partnership Selection Section -->
    <div class="white-box partnership-section">
      <div class="box-title">
        <el-icon><Connection /></el-icon>
        Select Partnership
      </div>
      <div class="partnership-container">
        <div class="partnership-selector">
          <CurdForm ref="partnershipFormRef" v-model="form" :form-schema="partnershipSchema" gutter="15" />
        </div>
        <div v-if="selectedPartnership" class="partnership-info-horizontal">
          <div class="info-header">
            <el-icon class="header-icon"><InfoFilled /></el-icon>
            <span class="header-title">Partnership Configuration</span>
          </div>
          <div class="info-row-container">
            <div class="info-item">
              <el-icon class="item-icon"><User /></el-icon>
              <div class="item-content">
                <span class="item-label">From</span>
                <span class="item-value">{{ selectedPartnership.myAs2Id }} <span class="alias">({{ selectedPartnership.myAs2Alias }})</span></span>
              </div>
            </div>
            
            <div class="info-divider"></div>
            
            <div class="info-item">
              <el-icon class="item-icon"><UserFilled /></el-icon>
              <div class="item-content">
                <span class="item-label">To</span>
                <span class="item-value">{{ selectedPartnership.partnerAs2Id }} <span class="alias">({{ selectedPartnership.partnerAs2Alias }})</span></span>
              </div>
            </div>
            
            <div class="info-divider"></div>
            
            <div class="info-item">
              <el-icon class="item-icon"><Link /></el-icon>
              <div class="item-content">
                <span class="item-label">Endpoint</span>
                <el-tag class="url-tag" type="info" size="small">{{ selectedPartnership.as2Url }}</el-tag>
              </div>
            </div>
            
            <div class="info-divider"></div>
            
            <div class="info-item">
              <el-icon class="item-icon"><Lock /></el-icon>
              <div class="item-content">
                <span class="item-label">Encryption</span>
                <el-tag :type="selectedPartnership.encrypt ? 'success' : 'info'" size="small">
                  {{ selectedPartnership.encrypt || 'None' }}
                </el-tag>
              </div>
            </div>
            
            <div class="info-divider"></div>
            
            <div class="info-item">
              <el-icon class="item-icon"><Key /></el-icon>
              <div class="item-content">
                <span class="item-label">Signature</span>
                <el-tag :type="selectedPartnership.sign ? 'success' : 'info'" size="small">
                  {{ selectedPartnership.sign || 'None' }}
                </el-tag>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- File Upload Section -->
    <div class="white-box">
      <div class="box-title">
        <el-icon><Upload /></el-icon>
        Upload EDI File
      </div>
      <div class="upload-area">
        <el-upload
          ref="uploadRef"
          class="upload-dragger"
          drag
          :auto-upload="false"
          :limit="1"
          :on-change="handleFileChange"
          :on-remove="handleFileRemove"
          accept=".edi,.txt,.x12"
        >
          <el-icon class="el-icon--upload"><upload-filled /></el-icon>
          <div class="el-upload__text">
            Drop EDI file here or <em>click to upload</em>
          </div>
          <template #tip>
            <div class="el-upload__tip">
              Supports .edi, .txt, .x12 formats. Maximum file size: 10MB
            </div>
          </template>
        </el-upload>
        
        <!-- File Info Display -->
        <div v-if="uploadedFile" class="file-info">
          <div class="file-item">
            <el-icon class="file-icon"><Document /></el-icon>
            <div class="file-details">
              <span class="file-name">{{ uploadedFile.name }}</span>
              <span class="file-size">{{ formatFileSize(uploadedFile.size) }}</span>
            </div>
            <el-button type="danger" text @click="removeFile">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- Send History Section -->
    <div class="white-box">
      <div class="box-title">
        <el-icon><Clock /></el-icon>
        Recent Send History
        <el-button type="primary" link @click="refreshHistory">
          <el-icon><Refresh /></el-icon>
          Refresh
        </el-button>
      </div>
      <CurdTable v-bind="historyTable" ref="historyTableRef" class="full-width-table" :scrollbar-always-on="false">
        <template #status="{ row }">
          <el-tag :type="getStatusType(row.status)">
            {{ getStatusText(row.status) }}
          </el-tag>
        </template>
        <template #operation="{ row }">
          <el-button type="primary" link @click="viewDetails(row)">View Details</el-button>
        </template>
      </CurdTable>
    </div>
  </el-main>
</template>

<script setup lang="ts">
import { DetailHeader } from "windingflow-ui/components/layout"
import { 
  UploadFilled, 
  Document, 
  Delete, 
  Refresh, 
  Connection, 
  InfoFilled, 
  User, 
  UserFilled, 
  Link, 
  Lock, 
  Key, 
  Upload, 
  Clock 
} from "@element-plus/icons-vue"
import { ElMessage } from "element-plus"
import { useSendHook } from "./useSendHook"

const {
  form,
  partnershipSchema,
  selectedPartnership,
  uploadedFile,
  sending,
  canSend,
  historyTable,
  partnershipFormRef,
  uploadRef,
  historyTableRef,
  handleFileChange,
  handleFileRemove,
  removeFile,
  sendFile,
  refreshHistory,
  viewDetails,
  formatFileSize,
  getStatusType,
  getStatusText
} = useSendHook()
</script>

<style lang="scss" scoped>
.white-box {
  background: var(--el-bg-color);
  border-radius: 24px;
  padding: 24px 32px;
  margin-bottom: 24px;

  .box-title {
    font-size: 18px;
    font-weight: 600;
    margin-bottom: 20px;
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 8px;

    .el-icon {
      font-size: 20px;
      color: var(--el-color-primary);
    }
  }
}

.partnership-section {
  // 固定容器高度，防止动态变化
  min-height: 180px;
}

.partnership-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.partnership-selector {
  // 选择器固定在上方
  flex-shrink: 0;
}

.partnership-info-horizontal {
  background: linear-gradient(135deg, var(--el-color-primary-light-9) 0%, var(--el-color-primary-light-8) 100%);
  border: 1px solid var(--el-border-color-light);
  border-radius: 12px;
  padding: 16px 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: all 0.3s ease;

  &:hover {
    box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  }

  .info-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid var(--el-border-color-lighter);

    .header-icon {
      color: var(--el-color-primary);
      font-size: 16px;
    }

    .header-title {
      font-weight: 600;
      color: var(--el-text-color-primary);
      font-size: 14px;
    }
  }

  .info-row-container {
    display: flex;
    align-items: center;
    gap: 20px;
    flex-wrap: wrap;

    .info-item {
      display: flex;
      align-items: center;
      gap: 8px;
      flex: 1;
      min-width: 200px;

      .item-icon {
        color: var(--el-color-primary);
        font-size: 16px;
        flex-shrink: 0;
      }

      .item-content {
        display: flex;
        flex-direction: column;
        gap: 2px;
        min-width: 0;
        flex: 1;

        .item-label {
          font-size: 12px;
          color: var(--el-text-color-regular);
          font-weight: 500;
          line-height: 1;
        }

        .item-value {
          font-size: 14px;
          color: var(--el-text-color-primary);
          font-weight: 600;
          line-height: 1.2;
          
          .alias {
            font-weight: 400;
            color: var(--el-text-color-regular);
            font-size: 12px;
          }
        }

        .url-tag {
          align-self: flex-start;
          max-width: 100%;
          font-size: 11px;
          height: 20px;
          line-height: 18px;
          word-break: break-all;
        }

        .el-tag {
          align-self: flex-start;
          font-weight: 500;
          font-size: 11px;
          height: 20px;
          line-height: 18px;
        }
      }
    }

    .info-divider {
      width: 1px;
      height: 40px;
      background: var(--el-border-color-lighter);
      flex-shrink: 0;
    }
  }
}

.upload-area {
  .upload-dragger {
    width: 100%;
  }
  
  .file-info {
    margin-top: 16px;
    
    .file-item {
      display: flex;
      align-items: center;
      padding: 16px 20px;
      background: var(--el-fill-color-extra-light);
      border: 1px solid var(--el-border-color-lighter);
      border-radius: 12px;
      gap: 12px;
      transition: all 0.2s ease;

      &:hover {
        background: var(--el-fill-color-light);
        border-color: var(--el-color-primary-light-5);
      }

      .file-icon {
        font-size: 24px;
        color: var(--el-color-primary);
      }
      
      .file-details {
        flex: 1;
        display: flex;
        flex-direction: column;
        gap: 4px;

        .file-name {
          font-weight: 500;
          color: var(--el-text-color-primary);
          font-size: 15px;
        }
        
        .file-size {
          color: var(--el-text-color-regular);
          font-size: 13px;
        }
      }
    }
  }
}

// 响应式设计
@media (max-width: 768px) {
  .white-box {
    padding: 16px 20px;
    margin-bottom: 16px;
  }

  .partnership-section {
    min-height: auto; // 移动端允许自适应高度
  }

  .partnership-info-horizontal {
    .info-row-container {
      flex-direction: column;
      gap: 12px;

      .info-item {
        min-width: auto;
        width: 100%;
        flex: none;
      }

      .info-divider {
        width: 100%;
        height: 1px;
        margin: 8px 0;
      }
    }
  }
}

@media (max-width: 1200px) {
  .partnership-info-horizontal {
    .info-row-container {
      .info-item {
        min-width: 180px; // 中等屏幕适配
      }
    }
  }
}

// 历史记录表格占96%宽度并居中
.full-width-table {
  width: 96%;
  margin: 0 auto; // 居中显示
  
  :deep(.table-container) {
    width: 100%;
    overflow: hidden; // 隐藏多余的滚动条
    
    .el-table {
      width: 100% !important;
      margin-left: 0 !important;
      margin-right: 0 !important;
      max-width: 100% !important;
      table-layout: auto; // 允许表格自动调整列宽
      
      // 移除不必要的滚动条
      .el-table__body-wrapper {
        overflow-x: hidden; // 隐藏横向滚动条
        overflow-y: hidden; // 也隐藏纵向滚动条，因为数据量不大
      }
      
      .el-table__header-wrapper {
        overflow: hidden; // 表头不需要滚动
      }
      
      // 隐藏Element Plus表格的内置滚动条
      .el-scrollbar {
        display: none !important;
      }
      
      .el-scrollbar__wrap {
        overflow: hidden !important;
      }
      
      // 确保表格头部和主体都占满宽度
      .el-table__header-wrapper,
      .el-table__body-wrapper {
        width: 100%;
      }
      
      // 让表格列能够自适应宽度
      .el-table__cell {
        white-space: nowrap;
        overflow: hidden;
        text-overflow: ellipsis;
      }
    }
  }
}
</style>

