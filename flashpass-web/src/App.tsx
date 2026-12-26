/*
export default function App() {
  return (
    <div>
      {/!* TODO(第 4 步): 在此接入 ConfigProvider(zhCN) + RouterProvider *!/}
      FlashPass 前端底座已就绪，请先完成第 2 步安装依赖，再进行第 4 步路由与双布局实现。
    </div>
  )
}
*/

import { ConfigProvider } from 'antd'
import zhCN from 'antd/locale/zh_CN'
import { RouterProvider } from 'react-router-dom'
import { router } from './router'

export default function App() {
    return (
        <ConfigProvider locale={zhCN}>
            <RouterProvider router={router} />
        </ConfigProvider>
    )
}
