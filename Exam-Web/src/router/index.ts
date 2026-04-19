import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/auth'
import type { Role } from '@/types/api'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'login',
      component: () => import('@/views/login/LoginView.vue'),
      meta: { public: true },
    },
    {
      path: '/register',
      name: 'register',
      component: () => import('@/views/register/RegisterView.vue'),
      meta: { public: true },
    },
    {
      path: '/manager',
      component: () => import('@/layouts/ManagerLayout.vue'),
      meta: { roles: ['MANAGER'] as Role[] },
      children: [
        { path: '', redirect: { name: 'manager-users' } },
        {
          path: 'users',
          name: 'manager-users',
          component: () => import('@/views/manager/ManagerUsersView.vue'),
        },
        {
          path: 'courses',
          name: 'manager-courses',
          component: () => import('@/views/manager/ManagerCoursesView.vue'),
        },
        {
          path: 'courses/:courseId/videos',
          name: 'manager-course-videos',
          component: () => import('@/views/manager/ManagerCourseVideosView.vue'),
        },
        {
          path: 'exams',
          name: 'manager-exams',
          component: () => import('@/views/manager/ManagerExamsView.vue'),
        },
        {
          path: 'exams/:examId/edit',
          name: 'manager-exam-edit',
          component: () => import('@/views/manager/ManagerExamEditView.vue'),
        },
      ],
    },
    {
      path: '/employee',
      component: () => import('@/layouts/EmployeeLayout.vue'),
      meta: { roles: ['EMPLOYEE', 'MANAGER'] as Role[] },
      children: [
        { path: '', redirect: { name: 'employee-courses' } },
        {
          path: 'courses',
          name: 'employee-courses',
          component: () => import('@/views/employee/EmployeeCoursesView.vue'),
        },
        {
          path: 'courses/:id',
          name: 'employee-course-detail',
          component: () => import('@/views/employee/EmployeeCourseDetailView.vue'),
        },
        {
          path: 'exams',
          name: 'employee-exams',
          component: () => import('@/views/employee/EmployeeExamsView.vue'),
        },
        {
          path: 'exams/:examId/take',
          name: 'employee-exam-take',
          component: () => import('@/views/employee/EmployeeExamTakeView.vue'),
        },
        {
          path: 'exam-records',
          name: 'employee-exam-records',
          component: () => import('@/views/employee/EmployeeExamRecordsView.vue'),
        },
        {
          path: 'exam-records/:recordId',
          name: 'employee-exam-record-detail',
          component: () => import('@/views/employee/EmployeeExamRecordDetailView.vue'),
        },
      ],
    },
    {
      path: '/',
      name: 'home',
      redirect: () => {
        const auth = useAuthStore()
        if (!auth.isLoggedIn) return { name: 'login' }
        if (auth.role === 'MANAGER') return { name: 'manager-users' }
        return { name: 'employee-courses' }
      },
    },
    { path: '/:pathMatch(.*)*', redirect: '/' },
  ],
})

function homeByRole(auth: ReturnType<typeof useAuthStore>) {
  if (auth.role === 'MANAGER') return { name: 'manager-users' as const }
  return { name: 'employee-courses' as const }
}

router.beforeEach((to) => {
  const auth = useAuthStore()
  if (to.meta.public) {
    if (auth.isLoggedIn && (to.name === 'login' || to.name === 'register')) {
      return homeByRole(auth)
    }
    return true
  }
  if (!auth.isLoggedIn) {
    return { name: 'login', query: { redirect: to.fullPath } }
  }
  const allowed = to.meta.roles as Role[] | undefined
  if (allowed?.length && auth.role && !allowed.includes(auth.role)) {
    return homeByRole(auth)
  }
  return true
})

export default router
