
import {
  LayoutDashboard,
  ArrowLeftRight,
  Tags,
  Wallet,
  ChartNoAxesCombined,
} from 'lucide-react'

import { NavLink } from 'react-router-dom'
import { motion } from 'framer-motion'

const navigation = [
  { name: 'Dashboard', path: '/', icon: LayoutDashboard },
  { name: 'Transactions', path: '/transactions', icon: ArrowLeftRight },
  { name: 'Categories', path: '/categories', icon: Tags },
  { name: 'Budgets', path: '/budgets', icon: Wallet },
  { name: 'Reports', path: '/reports', icon: ChartNoAxesCombined },
]

function Sidebar() {
  return (
    <aside className="fixed left-0 top-0 z-40 flex h-screen w-64 flex-col border-r border-[var(--color-border)] bg-[var(--color-surface)] px-5 py-7">

      {/* Brand */}
      <div className="mb-12 flex items-center justify-center px-1">
        <img
          src="/pennywise-logo.png"
          alt="PennyWise"
          className="h-auto w-full max-w-[210px] object-contain"
        />
      </div>

      {/* Navigation */}
      <div className="mb-4 px-3 text-xs font-semibold uppercase tracking-widest text-[var(--color-text-secondary)]">
        Workspace
      </div>

      <nav className="flex flex-col gap-2">
        {navigation.map((item) => {
          const Icon = item.icon

          return (
            <NavLink
              key={item.path}
              to={item.path}
              end={item.path === '/'}
              className={({ isActive }) =>
                `relative flex items-center gap-3 rounded-xl px-4 py-3 text-sm font-medium transition-colors ${
                  isActive
                    ? 'text-[var(--color-primary)]'
                    : 'text-[var(--color-text-secondary)] hover:bg-[var(--color-elevated)] hover:text-white'
                }`
              }
            >
              {({ isActive }) => (
                <>
                  {isActive && (
                    <motion.div
                      layoutId="sidebar-active-indicator"
                      className="absolute inset-0 rounded-xl bg-[var(--color-primary)]/10"
                      transition={{
                        type: 'spring',
                        stiffness: 380,
                        damping: 30,
                      }}
                    />
                  )}

                  <Icon size={19} className="relative z-10" />

                  <span className="relative z-10">
                    {item.name}
                  </span>
                </>
              )}
            </NavLink>
          )
        })}
      </nav>

      {/* Footer */}
      <div className="mt-auto rounded-2xl border border-[var(--color-border)] bg-[var(--color-elevated)] p-4">
        <p className="text-sm font-semibold text-white">
          Smart money habits.
        </p>
        <p className="mt-1 text-xs leading-relaxed text-[var(--color-text-secondary)]">
          Understand your spending. Make better financial decisions.
        </p>
      </div>

    </aside>
  )
}

export default Sidebar
