import Instance from "./src"
import { ConstantStatusStep as InstanceStep } from "./src"
import { withInstall } from "windingflow-ui/utils"
export const ConstantStatus = withInstall(Instance)
export const ConstantStatusStep = withInstall(InstanceStep)
export default ConstantStatus
export * from "./src/types"
