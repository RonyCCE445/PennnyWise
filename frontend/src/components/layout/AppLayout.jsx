
import { Outlet, useLocation } from 'react-router-dom'
import { AnimatePresence, motion } from 'framer-motion'

import Sidebar from './Sidebar'
import Topbar from './Topbar'

function AppLayout() {
  const location = useLocation()

  return (
    <div className="min-h-screen bg-[var(--color-background)]">

      <Sidebar />

      <div className="min-h-screen pl-64">
        <Topbar />

        <main className="p-5 md:p-9">
          <AnimatePresence mode="wait">
            <motion.div
              key={location.pathname}
              initial={{ opacity: 0, y: 8 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: -5 }}
              transition={{
                duration: 0.2,
                ease: 'easeInOut',
              }}
            >
              <Outlet />
            </motion.div>
          </AnimatePresence>
        </main>
      </div>

    </div>
  )
}

export default AppLayout
