/*export default function AppLayout() {
  return (
    <div>
      {/!* TODO(第 4 步): 实现用户端移动端外壳（顶部标题栏 + Outlet 内容区 + 底部 TabBar） *!/}
      AppLayout 占位
    </div>
  )*/


import { Outlet, useLocation, useNavigate } from 'react-router-dom'
import {
ThunderboltOutlined,
    HomeOutlined,
    FileTextOutlined,
    UserOutlined,
} from '@ant-design/icons'

const TABS = [
    { key: '/app/home', label: '首页', icon: <HomeOutlined /> },
    { key: '/app/seckill', label: '秒杀', icon: <ThunderboltOutlined /> },
    { key: '/app/orders', label: '订单', icon: <FileTextOutlined /> },
    { key: '/app/profile', label: '我的', icon: <UserOutlined /> },
]

export default function AppLayout() {
    const { pathname } = useLocation()
    const navigate = useNavigate()

    return (
        <div className="min-h-screen bg-slate-100 flex justify-center">
            {/* 移动端窄屏居中外壳 */}
            <div className="w-full max-w-[430px] h-screen bg-white shadow-sm flex flex-col">
                {/* 顶栏 */}
                <header className="h-12 px-4 border-b border-slate-200 flex items-center justify-between shrink-0">
                    <span className="font-semibold text-slate-800">FlashPass</span>
                    <button
                        type="button"
                        onClick={() => navigate('/admin/dashboard')}
                        className="text-xs px-2.5 py-1 rounded border border-slate-300 text-slate-600 hover:bg-slate-50 cursor-pointer"
                    >
                        切到管理端
                    </button>
                </header>

                {/* 子页面渲染区（独立滚动） */}
                <main className="flex-1 overflow-y-auto p-4">
                    <Outlet />
                </main>

                {/* 底部 TabBar */}
                <nav className="h-14 border-t border-slate-200 bg-white grid grid-cols-4 shrink-0">
                    {TABS.map((tab) => {
                        const active = pathname.startsWith(tab.key)
                        return (
                            <button
                                key={tab.key}
                                type="button"
                                onClick={() => navigate(tab.key)}
                                className={`flex flex-col items-center justify-center gap-0.5 text-xs cursor-pointer ${
                                    active ? 'text-orange-500 font-semibold' : 'text-slate-500'
                                }`}
                            >
                                <span className="text-base">{tab.icon}</span>
                                <span>{tab.label}</span>
                            </button>
                        )
                    })}
                </nav>
            </div>
        </div>
    )
}
