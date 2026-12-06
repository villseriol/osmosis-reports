export const RepositoryVariable = {
    CloudflareAccessKeyId: 'CLOUDFLARE_ACCESS_KEY_ID',
    CloudflareBucketName: 'CLOUDFLARE_BUCKET_NAME',
} as const

export type RepositoryVariable =
    (typeof RepositoryVariable)[keyof typeof RepositoryVariable]
