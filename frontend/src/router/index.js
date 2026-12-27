import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true },
  },
  {
    path: '/register',
    component: () => import('@/views/Register.vue'),
    meta: { public: true },
  },
  {
    path: '/',
    component: () => import('@/layout/Layout.vue'),
    redirect: '/home',
    children: [
      { path: 'home', component: () => import('@/views/Home.vue') },
      { path: 'doctors', component: () => import('@/views/DoctorList.vue'), meta: { roles: ['PATIENT'] } },
      { path: 'booking/:doctorId', component: () => import('@/views/Booking.vue'), meta: { roles: ['PATIENT'] } },
      { path: 'my', component: () => import('@/views/MyAppointments.vue'), meta: { roles: ['PATIENT'] } },
      { path: 'profile', component: () => import('@/views/Profile.vue') },
      { path: 'doctor/schedule', component: () => import('@/views/doctor/MySchedule.vue'), meta: { roles: ['DOCTOR'] } },
      { path: 'doctor/patients', component: () => import('@/views/doctor/Patients.vue'), meta: { roles: ['DOCTOR'] } },
      { path: 'admin/departments', component: () => import('@/views/admin/DepartmentManage.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'admin/doctors', component: () => import('@/views/admin/DoctorManage.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'admin/schedules', component: () => import('@/views/admin/ScheduleManage.vue'), meta: { roles: ['ADMIN'] } },
      { path: 'admin/notices', component: () => import('@/views/admin/NoticeManage.vue'), meta: { roles: ['ADMIN'] } },
    ],
  },
  { path: '/:pathMatch(.*)*', redirect: '/home' },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

// 全局前置守卫：登录校验 + 角色权限
router.beforeEach((to) => {
  const userStore = useUserStore()
  if (to.meta.public) return true
  if (!userStore.token) return '/login'
  if (to.meta.roles && !to.meta.roles.includes(userStore.role)) return '/home'
  return true
})

export default router
