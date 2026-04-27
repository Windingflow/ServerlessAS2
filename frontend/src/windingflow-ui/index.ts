import type { Plugin } from "vue"
import ConstantStatus, { ConstantStatusStep } from "./components/constant-status"
import FormDialog from "./components/form-dialog"
import CurdForm from "./components/curd-form"
import CurdTable from "./components/curd-table"
import TableFilter from "./components/table-filter"
import BaseInfo from "./components/base-info"
import MessageBox from "./components/message-box"
import ElInputNumber from "./components/ElInputNumber"
import { makeInstaller } from "./utils/vue/make-installer"

const Components = [ConstantStatus, ConstantStatusStep, FormDialog, CurdForm, CurdTable, TableFilter, BaseInfo, MessageBox, ElInputNumber] as Plugin[]
export { ConstantStatus, ConstantStatusStep, FormDialog, CurdForm, CurdTable, TableFilter, BaseInfo, MessageBox, ElInputNumber }
export * from "./components/base-info/src/types"
export * from "./components/constant-status/src/types"
export * from "./components/form-dialog/src/types"
export * from "./components/curd-form/src/types"
export * from "./components/curd-table/src/types"
export * from "./components/table-filter/src/types"
export default makeInstaller([...Components])
