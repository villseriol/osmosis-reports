export const RepositorySecret = {
    CloudflareApiToken: 'CLOUDFLARE_API_TOKEN',
    CloudflareEndpointUrl: 'CLOUDFLARE_ENDPOINT_URL',
    CloudflareSecretAccessKey: 'CLOUDFLARE_SECRET_ACCESS_KEY',
} as const

export type RepositorySecret =
    (typeof RepositorySecret)[keyof typeof RepositorySecret]
