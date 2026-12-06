import * as core from '@actions/core'
import Cloudflare from 'cloudflare'
import 'dotenv/config'

import { RepositorySecret } from '@/utils/secrets'
import { useDotenv } from '@/utils/use-dotenv'
import { RepositoryVariable } from '@/utils/variables'

const cloudflare = new Cloudflare({
    apiToken: useDotenv(RepositorySecret.CloudflareApiToken),
})

const token = await cloudflare.accounts.tokens.verify({
    account_id: useDotenv(RepositoryVariable.CloudflareAccountId),
})

if (token.status !== 'active') {
    throw new Error(`Cloudflare API token is not active: ${token.status}`)
}

core.info('Cloudflare API token is active.')
