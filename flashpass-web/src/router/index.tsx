import { createBrowserRouter, Navigate } from 'react-router-dom'
import AppLayout from '../layouts/AppLayout'
import AdminLayout from '../layouts/AdminLayout'
import HomePage from '../pages/app/HomePage'
import SeckillPage from '../pages/app/SeckillPage'
import OrdersPage from '../pages/app/OrdersPage'
import ProfilePage from '../pages/app/ProfilePage'
import DashboardPage from '../pages/admin/DashboardPage'
import CampaignsPage from '../pages/admin/CampaignsPage'
import AdminOrdersPage from '../pages/admin/AdminOrdersPage'
import OpsPage from '../pages/admin/OpsPage'
import LabPage from '../pages/admin/LabPage'

export const router = createBrowserRouter([
    {
        path: '/',
        element: <Navigate to="/app/home" replace />,
    },
    {
        path: '/app',
        element: <AppLayout />,
        children: [
            { index: true, element: <Navigate to="home" replace /> },
            { path: 'home', element: <HomePage /> },
            { path: 'seckill', element: <SeckillPage /> },
            { path: 'orders', element: <OrdersPage /> },
            { path: 'profile', element: <ProfilePage /> },
        ],
    },
    {
        path: '/admin',
        element: <AdminLayout />,
        children: [
            { index: true, element: <Navigate to="dashboard" replace /> },
            { path: 'dashboard', element: <DashboardPage /> },
            { path: 'campaigns', element: <CampaignsPage /> },
            { path: 'orders', element: <AdminOrdersPage /> },
            { path: 'ops', element: <OpsPage /> },
            { path: 'lab', element: <LabPage /> },
        ],
    },
    {
        path: '*',
        element: <Navigate to="/app/home" replace />,
    },
])