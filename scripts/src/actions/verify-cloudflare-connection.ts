import * as core from '@actions/core'
import Cloudflare from 'cloudflare'
import 'dotenv/config'

import { RepositorySecret } from '@/utils/secrets'
import { useDotenv } from '@/utils/use-dotenv'

const cloudflare = new Cloudflare({
    apiToken: useDotenv(RepositorySecret.CloudflareApiToken),
})

const token = await cloudflare.user.tokens.verify()

if (token.status !== 'active') {
    throw new Error(`Cloudflare API token is not active: ${token.status}`)
}

core.info('Cloudflare API token is active.')
