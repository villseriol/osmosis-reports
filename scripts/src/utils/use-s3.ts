import { S3Client } from '@aws-sdk/client-s3'

import { RepositorySecret } from '@/utils/secrets'
import { useDotenv } from '@/utils/use-dotenv'
import { RepositoryVariable } from '@/utils/variables'

export function useS3(): S3Client {
    return new S3Client({
        endpoint: useDotenv(RepositorySecret.CloudflareEndpointUrl),
        // R2 has no regions, but the SDK insists on one being set.
        region: 'auto',
        credentials: {
            accessKeyId: useDotenv(RepositoryVariable.CloudflareAccessKeyId),
            secretAccessKey: useDotenv(
                RepositorySecret.CloudflareSecretAccessKey
            ),
        },
        // R2 rejects the CRC integrity headers the SDK otherwise attaches to
        // every request, so limit them to the operations that actually require
        // them.
        requestChecksumCalculation: 'WHEN_REQUIRED',
        responseChecksumValidation: 'WHEN_REQUIRED',
    })
}
