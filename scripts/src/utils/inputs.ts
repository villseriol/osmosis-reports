export const ActionInput = {} as const

export type ActionInput = (typeof ActionInput)[keyof typeof ActionInput]
