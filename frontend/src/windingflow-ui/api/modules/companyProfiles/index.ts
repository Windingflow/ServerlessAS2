import { request } from "../../request"
import { CreateCmd } from "./types"
import { CompanyProfile } from "../../../utils/types"
export default {
  save: (data: CreateCmd) => request<void>({ url: "/company-profiles", method: "post", data }),
  detail: () => request<CompanyProfile>({ url: "/company-profiles", method: "get" }),
}
