export const isPhone = (phone: string): boolean => {
  return /^1[3-9]\d{9}$/.test(phone)
}

export const isEmail = (email: string): boolean => {
  return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)
}

export const isIdCard = (idCard: string): boolean => {
  return /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/.test(idCard)
}

export const isPassword = (password: string): boolean => {
  return password.length >= 6
}

export const isAmount = (amount: string): boolean => {
  return /^[1-9]\d*(\.\d{1,2})?$|^0\.\d{1,2}$/.test(amount)
}