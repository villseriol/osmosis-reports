export const RepositoryVariable = {
    CloudflareAccessKeyId: 'CLOUDFLARE_ACCESS_KEY_ID',
    CloudflareAccountId: 'CLOUDFLARE_ACCOUNT_ID',
    CloudflareBucketName: 'CLOUDFLARE_BUCKET_NAME',
} as const

export type RepositoryVariable =
    (typeof RepositoryVariable)[keyof typeof RepositoryVariable]
