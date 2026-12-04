package com.billabadmas.aistudio

/**
 * Public client configuration only. Never place Supabase secret/service-role keys here.
 * User data remains protected by database RLS policies.
 */
object BackendConfig {
    const val SUPABASE_URL = BuildConfig.SUPABASE_URL
    const val SUPABASE_PUBLISHABLE_KEY = BuildConfig.SUPABASE_PUBLISHABLE_KEY
    const val MEDIA_BUCKET = "user-media"
}
