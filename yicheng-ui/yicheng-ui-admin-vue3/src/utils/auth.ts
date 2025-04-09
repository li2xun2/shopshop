import { useCache, CACHE_KEY } from '@/hooks/web/useCache'
import { TokenType } from '@/api/login/types'
import { decrypt, encrypt } from '@/utils/jsencrypt'

const { wsCache } = useCache()

const AccessTokenKey = 'ACCESS_TOKEN'
const RefreshTokenKey = 'REFRESH_TOKEN'

// 从URL中获取token参数
export const getTokenFromUrl = (): string | null => {
  const urlParams = new URLSearchParams(window.location.search)
  return urlParams.get('token')
}

// 获取token
export const getAccessToken = () => {

  // 优先从cookie中获取token
  let accessToken = wsCache.get(AccessTokenKey)
  const token = getTokenFromUrl();

  if(token){
    console.log("通过token登录")
    console.log(token)
    wsCache.set("loginType", "token");//通过token登录
    wsCache.set("ACCESS_TOKEN", token)
    accessToken = wsCache.get(AccessTokenKey)
     // 清除URL中的token参数
    removeTokenAndReload();
  }else{
    if(!accessToken){
      accessToken = token;
      wsCache.set("ACCESS_TOKEN", token)
    }
  }
 
  return accessToken ? accessToken : wsCache.get('ACCESS_TOKEN')
}

// 刷新token
export const getRefreshToken = () => {  
  const refreshToken = wsCache.get(RefreshTokenKey)
  return refreshToken
}

// 设置token
export const setToken = (token: TokenType) => {
  wsCache.set(RefreshTokenKey, token.refreshToken)
  wsCache.set(AccessTokenKey, token.accessToken)
}

// 删除token
export const removeToken = () => {
  wsCache.delete(AccessTokenKey)
  wsCache.delete(RefreshTokenKey)
}

/** 格式化token（jwt格式） */
export const formatToken = (token: string): string => {
  return 'Bearer ' + token
}
// ========== 账号相关 ==========

export type LoginFormType = {
  tenantName: string
  username: string
  password: string
  rememberMe: boolean
}

export const getLoginForm = () => {
  const loginForm: LoginFormType = wsCache.get(CACHE_KEY.LoginForm)
  if (loginForm) {
    loginForm.password = decrypt(loginForm.password) as string
  }
  return loginForm
}

export const setLoginForm = (loginForm: LoginFormType) => {
  loginForm.password = encrypt(loginForm.password) as string
  wsCache.set(CACHE_KEY.LoginForm, loginForm, { exp: 30 * 24 * 60 * 60 })
}

export const removeLoginForm = () => {
  wsCache.delete(CACHE_KEY.LoginForm)
}

// ========== 租户相关 ==========

export const getTenantId = () => {
  // return wsCache.get(CACHE_KEY.TenantId)
  return '1' // 测试，单点登录处理
}

export const setTenantId = (username: string) => {
  wsCache.set(CACHE_KEY.TenantId, username)
}

function removeTokenAndReload() {
    // 获取当前 URL
    const currentUrl = window.location.href;

    if(currentUrl.indexOf('token')>-1){
      // 创建 URL 对象
      const url = new URL(currentUrl);
          
      // 删除 token 参数
      url.searchParams.delete('token');
      // 更新浏览器历史记录并刷新页面
      window.location.href = url.toString();
    }
    
}
