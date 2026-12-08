export const ROLE_HOME = {
    STUDENT: '/mein-bereich',
    TEACHER: '/lehrer',
    ADMIN: '/admin',
}

export const ROLE_LABEL = {
    STUDENT: 'Schüler:in',
    TEACHER: 'Lehrer:in',
    ADMIN: 'Admin',
}

export function homePathFor(user) {
    return ROLE_HOME[user?.role] ?? '/'
}