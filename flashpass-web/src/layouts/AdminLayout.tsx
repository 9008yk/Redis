/*
export default function AdminLayout() {
  return (
    <div>
      {/!* TODO(第 4 步): 实现管理端后台外壳（侧边栏 Menu + 顶栏 Header + Outlet 内容区） *!/}
      AdminLayout 占位
    </div>
  )
}
*/

import { Outlet, useLocation, useNavigate } from 'react-router-dom'
import { Button, Layout, Menu, type MenuProps } from 'antd'
import {
    DashboardOutlined,
    ExperimentOutlined,
    FileTextOutlined,
    TagsOutlined,
    ToolOutlined,
} from '@ant-design/icons'

const { Sider, Header, Content } = Layout

const MENU_ITEMS: MenuProps['items'] = [
    {
        type: 'group',
        label: '业务运营',
        children: [
            { key: '/admin/dashboard', icon: <DashboardOutlined />, label: '监控大盘' },
            { key: '/admin/campaigns', icon: <TagsOutlined />, label: '活动与券管理' },
            { key: '/admin/orders', icon: <FileTextOutlined />, label: '订单与异常消息' },
        ],
    },
    {
        type: 'group',
        label: 'Redis 运维与治理',
        children: [
            { key: '/admin/ops', icon: <ToolOutlined />, label: '节点与诊断' },
            { key: '/admin/lab', icon: <ExperimentOutlined />, label: '故障演练台' },
        ],
    },
]

const MENU_KEYS = [
    '/admin/dashboard',
    '/admin/campaigns',
    '/admin/orders',
    '/admin/ops',
    '/admin/lab',
]

export default function AdminLayout() {
    const { pathname } = useLocation()
    const navigate = useNavigate()

    const activeKey = MENU_KEYS.find((key) => pathname.startsWith(key)) ?? '/admin/dashboard'

    return (
        <Layout style={{ minHeight: '100vh' }}>
            <Sider width={220} theme="dark">
                <div className="h-14 px-5 flex items-center text-white font-semibold text-base tracking-wide border-b border-slate-800">
                    FlashPass 后台
                </div>
                <Menu
                    theme="dark"
                    mode="inline"
                    selectedKeys={[activeKey]}
                    items={MENU_ITEMS}
                    onClick={({ key }) => navigate(key)}
                />
            </Sider>

            <Layout>
                <Header
                    style={{ background: '#fff', padding: '0 24px' }}
                    className="border-b border-slate-200 flex items-center justify-between"
                >
                    <span className="font-medium text-slate-700">营销发券与秒杀交易平台</span>
                    <Button size="small" onClick={() => navigate('/app/home')}>
                        切到用户端
                    </Button>
                </Header>

                <Content className="p-6 bg-slate-50">
                    <div className="bg-white rounded-lg p-6 shadow-xs min-h-[calc(100vh-112px)]">
                        <Outlet />
                    </div>
                </Content>
            </Layout>
        </Layout>
    )
}
