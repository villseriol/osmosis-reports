import * as core from '@actions/core'
import { GetObjectCommand } from '@aws-sdk/client-s3'
import { getSignedUrl } from '@aws-sdk/s3-request-presigner'
import 'dotenv/config'
import { parseArgs } from 'node:util'

import { useDotenv } from '@/utils/use-dotenv'
import { useS3 } from '@/utils/use-s3'
import { RepositoryVariable } from '@/utils/variables'

// Six hours is generous enough for a slow consumer to finish a multi-GB read.
const DefaultExpiresIn = 6 * 60 * 60

const { values } = parseArgs({
    options: {
        key: { type: 'string', short: 'k' },
        expires: { type: 'string', short: 'e' },
    },
})

if (!values.key) {
    throw new Error('--key is required')
}

const expiresIn =
    values.expires === undefined ? DefaultExpiresIn : Number(values.expires)

if (!Number.isInteger(expiresIn) || expiresIn <= 0) {
    throw new Error(
        `--expires must be a positive number of seconds: ${values.expires}`
    )
}

const bucket = useDotenv(RepositoryVariable.CloudflareBucketName)
const key = values.key

const s3 = useS3()

// The bucket is not public, so the object is handed on as a presigned URL.
const url = await getSignedUrl(
    s3,
    new GetObjectCommand({ Bucket: bucket, Key: key }),
    { expiresIn }
)

core.info(`Presigned ${key} for ${expiresIn} seconds.`)

// Deliberately not registered with core.setSecret: the URL is reported in the
// run summary, and masking applies there as well as in the logs. Anyone who
// can read the run can therefore read the object until the signature expires.
core.setOutput('key', key)
core.setOutput('url', url)
