import request from './request'

// ===== 认证 =====
export const login = (data) => request.post('/auth/login', data)
export const register = (data) => request.post('/auth/register', data)
export const logout = () => request.post('/auth/logout')

// ===== 科室 =====
export const listDepartments = () => request.get('/departments')

// ===== 医生 =====
export const listDoctors = (params) => request.get('/doctors', { params })
export const getDoctor = (id) => request.get(`/doctors/${id}`)

// ===== 排班 / 号源 =====
export const listSchedules = (params) => request.get('/schedules', { params })

// ===== 挂号 =====
export const createAppointment = (data) => request.post('/appointments', data)
export const listMyAppointments = () => request.get('/appointments/my')
export const cancelAppointment = (id) => request.post(`/appointments/${id}/cancel`)

// ===== 公告 =====
export const listNotices = () => request.get('/notices')

// ===== 医生端 =====
export const listMySchedules = () => request.get('/doctor/schedules')
export const listMyPatients = () => request.get('/doctor/patients')
export const completeAppointment = (id) => request.post(`/doctor/appointments/${id}/complete`)

// ===== 管理员端 - 科室 =====
export const adminListDepartments = () => request.get('/admin/departments')
export const createDepartment = (data) => request.post('/admin/departments', data)
export const updateDepartment = (id, data) => request.put(`/admin/departments/${id}`, data)
export const deleteDepartment = (id) => request.delete(`/admin/departments/${id}`)

// ===== 管理员端 - 医生 =====
export const adminListDoctors = () => request.get('/admin/doctors')
export const createDoctor = (data) => request.post('/admin/doctors', data)
export const updateDoctor = (id, data) => request.put(`/admin/doctors/${id}`, data)
export const deleteDoctor = (id) => request.delete(`/admin/doctors/${id}`)

// ===== 管理员端 - 排班 =====
export const adminListSchedules = () => request.get('/admin/schedules')
export const createSchedule = (data) => request.post('/admin/schedules', data)
export const deleteSchedule = (id) => request.delete(`/admin/schedules/${id}`)

// ===== 管理员端 - 公告 =====
export const adminListNotices = () => request.get('/admin/notices')
export const createNotice = (data) => request.post('/admin/notices', data)
export const deleteNotice = (id) => request.delete(`/admin/notices/${id}`)
