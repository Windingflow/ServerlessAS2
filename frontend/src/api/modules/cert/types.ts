export interface ListPageQuery {
  limit: string
}

export interface CreateCertCmd {
  myAs2Id: string
  partnerAs2Id: string
  password: string
  privateKeyAlias: string
  certificate: string
  alias: string
  [index: string]: any
}

export interface UpdateCertCmd {
  myAs2Id: string
  partnerAs2Id: string
  certificate: string
  alias: string
}

export interface DetailQuery {
  myAs2Id: string
  partnerAs2Id: string
}

export interface CertDownloadQuery {
  myAs2Id: string
  partnerAs2Id: string
  alias?: string
  certType?: 'cert' | 'ca'
  caSubject?: string
  validityYears?: number
  includeAllCertificates?: boolean
  downloadType?: 'full' | 'single'
  exportPassword?: string
}

export interface CertDownloadResponse {
  code: string
  message: string
  data: {
    myAs2Id?: string
    partnerAs2Id?: string
    crtCertificateBase64?: string
    caCertificate?: string
    caCertificateBase64?: string
    p12CertificateBase64?: string
    filename?: string
    format?: string
    type?: string
    alias?: string
    generatedAt?: string
    allCertificatesCRT?: Record<string, string>
    allCertificates?: Record<string, string>
    certificateChain?: string
    certificateCount?: number
    certificateAliases?: string[]
  }
}

export interface P12DownloadResponse {
  code: string
  message?: string
  data: {
    data: string           // P12证书的Base64编码
    filename: string       // 建议的文件名
    contentType: string    // MIME类型
    size: number          // 文件大小（字节）
  }
}
