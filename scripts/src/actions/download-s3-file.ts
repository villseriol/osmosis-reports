import * as core from '@actions/core'
import { GetObjectCommand } from '@aws-sdk/client-s3'
import 'dotenv/config'
import { createWriteStream } from 'node:fs'
import { mkdir } from 'node:fs/promises'
import { basename, join } from 'node:path'
import { Transform } from 'node:stream'
import { pipeline } from 'node:stream/promises'
import { parseArgs } from 'node:util'

import { useDotenv } from '@/utils/use-dotenv'
import { useS3 } from '@/utils/use-s3'
import { RepositoryVariable } from '@/utils/variables'

const { values } = parseArgs({
    options: {
        key: { type: 'string', short: 'k' },
        output: { type: 'string', short: 'o' },
    },
})

if (!values.key || !values.output) {
    throw new Error('--key and --output are required')
}

const bucket = useDotenv(RepositoryVariable.CloudflareBucketName)
const directory = values.output
const key = values.key

const s3 = useS3()

// The key carries the prefix the objects are stored under; the local copy is
// named after its last segment.
const fileName = basename(key)
const filePath = join(directory, fileName)

await mkdir(directory, { recursive: true })

const { Body, ContentLength } = await s3.send(
    new GetObjectCommand({ Bucket: bucket, Key: key })
)

if (Body === undefined) {
    throw new Error(`The object has no body: ${key}`)
}

const mib = (bytes: number) => (bytes / 1024 / 1024).toFixed(1)

core.info(
    `Downloading ${key} (${ContentLength === undefined ? 'unknown size' : `${mib(ContentLength)} MiB`}) to ${filePath}`
)

// The upload side reports a line per 64 MiB part; the same interval keeps the
// two logs comparable without burying the rest of the run in progress lines.
const progressInterval = 64 * 1024 * 1024

let downloaded = 0
let reported = 0

const progress = new Transform({
    transform(chunk: Buffer, _encoding, callback) {
        downloaded += chunk.length

        if (downloaded - reported >= progressInterval) {
            reported = downloaded

            core.info(`Downloaded ${mib(downloaded)} MiB`)
        }

        callback(null, chunk)
    },
})

// The object runs to several GB, so it is streamed to disk rather than being
// buffered in memory.
await pipeline(
    Body.transformToWebStream(),
    progress,
    createWriteStream(filePath)
)

core.info(`Download of ${fileName} complete: ${mib(downloaded)} MiB.`)

core.setOutput('fileName', fileName)
core.setOutput('filePath', filePath)
