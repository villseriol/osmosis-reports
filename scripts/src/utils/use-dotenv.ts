import { ActionInput } from '@/utils/inputs'
import { RepositorySecret } from '@/utils/secrets'
import { RepositoryVariable } from '@/utils/variables'

type EnvironmentName = ActionInput | RepositorySecret | RepositoryVariable

export function useDotenv(name: EnvironmentName): string {
    const value = useDotenvOptional(name)

    if (value === undefined) {
        throw new Error(`Missing required environment variable: ${name}`)
    }

    return value
}

export function useDotenvOptional(name: EnvironmentName): string | undefined {
    const value = process.env[name]

    return value === undefined || value.trim() === '' ? undefined : value.trim()
}
