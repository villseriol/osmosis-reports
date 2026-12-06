import * as core from '@actions/core'
import { HeadBucketCommand } from '@aws-sdk/client-s3'
import 'dotenv/config'

import { useDotenv } from '@/utils/use-dotenv'
import { useS3 } from '@/utils/use-s3'
import { RepositoryVariable } from '@/utils/variables'

const bucket = useDotenv(RepositoryVariable.CloudflareBucketName)

const s3 = useS3()

const { $metadata } = await s3.send(new HeadBucketCommand({ Bucket: bucket }))

if ($metadata.httpStatusCode !== 200) {
    throw new Error(
        `S3 bucket "${bucket}" is not reachable: ${$metadata.httpStatusCode}`
    )
}

core.info(`S3 bucket "${bucket}" is reachable.`)
