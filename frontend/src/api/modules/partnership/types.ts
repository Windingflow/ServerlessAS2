export interface ListPageQuery {
  req: string
}

export interface CreatePartnerShipCmd {
  myAs2Id: string
  partnerAs2Id: string
  myName: string
  tenantId: string
  appId: string
  uid: string
  partnerName: string
  myAs2Alias: string
  partnerAs2Alias: string
  myAs2Email: string
  partnerAs2Email: string
  as2Url: string
  contentTransferEncoding: string
  compression: string
  subject: string
  as2MdnTo: string
  as2MdnOptions: string
  as2ReceiptOption: string
  encrypt: string
  sign: string
  resendMaxRetries: string
  preventCanonicalizationForMic: string
  renameDigestToOldName: string
  removeCmsAlgorithmProtectionAttrib: string
  eleDelimiter: string
  segDelimiter: string
  [index: string]: any
}

export interface UpdatePartnerShipCmd {
  myAs2Id: string
  partnerAs2Id: string
  myName: string
  tenantId: string
  appId: string
  uid: string
  partnerName: string
  myAs2Alias: string
  partnerAs2Alias: string
  myAs2Email: string
  partnerAs2Email: string
  as2Url: string
  contentTransferEncoding: string
  compression: string
  subject: string
  as2MdnTo: string
  as2MdnOptions: string
  as2ReceiptOption: string
  encrypt: string
  sign: string
  resendMaxRetries: string
  preventCanonicalizationForMic: string
  renameDigestToOldName: string
  removeCmsAlgorithmProtectionAttrib: string
  eleDelimiter: string
  segDelimiter: string
}

export interface DetailQuery {
  as2Id: string
}
