
import { Outlet } from 'react-router-dom'
import Sidebar from './Sidebar'
import Topbar from './Topbar'

function AppLayout() {
  return (
    <div className="min-h-screen bg-[var(--color-background)]">

      <Sidebar />

      <div className="min-h-screen pl-64">
        <Topbar />

        <main className="p-5 md:p-9">
          <Outlet />
        </main>
      </div>

    </div>
  )
}

export default AppLayout
