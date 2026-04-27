import { request } from "../../request"
import { ListPageQuery } from "./types"

export default {
  page: (params: ListPageQuery) => request({ url: "/trackLog/page", method: "get", params }),
  preSignedUrl: (params: ListPageQuery) => request({ url: "/s3/preSignedUrl", method: "get", params }),
}
