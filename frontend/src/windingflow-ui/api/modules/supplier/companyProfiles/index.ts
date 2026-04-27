import { request } from "../../../request"
import { CompanyProfile } from "../../../../utils/types"
export default {
  detail: () => request<CompanyProfile>({ url: "/supplier/api/company-profiles", method: "get" }),
}
