export function personName(user) {
  return user ? [user.name, user.lastName].filter(Boolean).join(' ') : '—';
}
