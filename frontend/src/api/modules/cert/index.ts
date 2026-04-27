import { request } from "../../request"
import { ListPageQuery, CreateCertCmd, UpdateCertCmd, DetailQuery, CertDownloadQuery, CertDownloadResponse, P12DownloadResponse } from "./types"

export default {
  page: (params: ListPageQuery) => request({ url: "/cert/page", method: "get", params }),
  create: (data: CreateCertCmd) => request({ url: "/cert/add", method: "post", data }),
  detail: (params: DetailQuery) => request({ url: "/cert/", method: "get", params }),
  update: (data: UpdateCertCmd) => request({ url: "/cert/updateAlias", method: "put", data }),
  downloadCRT: (params: CertDownloadQuery) => 
    request({ url: "/cert/crt", method: "get", params }),
  downloadCA: (params: CertDownloadQuery) => 
    request({ url: "/cert/ca", method: "get", params }),
  downloadP12: (params: CertDownloadQuery) => 
    request({ url: "/cert/p12", method: "get", params, message: false }),
}
