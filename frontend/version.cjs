/* eslint-disable */
module.exports = function ({ name = "", buildPath = "", appPath = "" }) {
  if (!buildPath) return
  const fs = require("fs")
  const path = require("path")
  const versionPath = "version.json" //version路径
  const vertionHtmlPath = path.resolve(__dirname, "version.html")
  const pkgPath = path.resolve(__dirname, "package.json")
  const envPath = path.resolve(appPath, ".env.production")
  const envPathProdea = path.resolve(appPath, ".env.prodea")
  let versionHtmlStr = ""
  let pkgStr = ""
  let env = ""

  if (fs.existsSync(vertionHtmlPath)) {
    versionHtmlStr = fs.readFileSync(vertionHtmlPath)
  }
  if (fs.existsSync(pkgPath)) {
    pkgStr = fs.readFileSync(pkgPath)
    try {
      pkgStr = JSON.parse(pkgStr)
    } catch (e) {}
  }
  if (fs.existsSync(envPathProdea) && process.argv.includes("prodea")) {
    envStr = fs.readFileSync(envPathProdea)
    const ens = envStr.toString().replace(/\r/g, "").split("\n")
    const o = {}
    ens.map((a) => {
      o[a.split("=").shift()] = a.split("=").pop()
    })
    env = o
  } else if (fs.existsSync(envPath)) {
    envStr = fs.readFileSync(envPath)
    const ens = envStr.toString().replace(/\r/g, "").split("\n")
    const o = {}
    ens.map((a) => {
      o[a.split("=").shift()] = a.split("=").pop()
    })
    env = o
  }
  // console.log('argv', process.argv)

  const versionObj = {
    name,
    timestemp: Date.now(),
    commitId: process.env.CODEBUILD_RESOLVED_SOURCE_VERSION,
    package: pkgStr,
    env: env,
  }
  const envArray = ["CODEBUILD_START_TIME", "CODEBUILD_SOURCE_VERSION", "NODE_16_VERSION", "CODEBUILD_RESOLVED_SOURCE_VERSION", "CODEBUILD_BUILD_NUMBER", "CODEBUILD_BUILD_SUCCEEDING", "AWS_DEFAULT_REGION", "CODEBUILD_BUILD_URL", "AWS_REGION"]
  envArray.forEach((a) => {
    versionObj[a] = process.env[a]
  })
  // 本地部署时，没有commitId
  if (!versionObj.commitId) {
    const execSync = require("child_process").execSync
    let gitname = execSync("git show -s --format=%cn").toString().trim() //姓名
    let email = execSync("git show -s --format=%ce").toString().trim() //邮箱
    let commitId = execSync("git show -s --format=%H").toString().trim()
    let ref = execSync("git show -s --format=%d").toString().trim() //分支
    let message = execSync("git show -s --format=%s").toString().trim() //说明
    versionObj.commitId = commitId
    versionObj.ref = ref
    versionObj.gitname = gitname
  }
  const versionStr = JSON.stringify(versionObj)

  if (fs.existsSync(buildPath)) {
    fs.writeFileSync(`${buildPath}/${versionPath}`, versionStr)
    fs.writeFileSync(`${buildPath}/version.html`, versionHtmlStr)
  }

  // 程序执行结束
  console.info("\x1B[32m%s\x1b[0m", [`Build success!`].join("\n"))
}
