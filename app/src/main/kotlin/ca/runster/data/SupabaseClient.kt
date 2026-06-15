package ca.runster.data

import ca.runster.BuildConfig 
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.github.jan.supabase.storage.Storage

//singleton supabase client, uses test or prod db based on build type
object SupabaseClient {
    val client: SupabaseClient by lazy {
        android.util.Log.d("SupabaseClient", "Using ${if (BuildConfig.DEBUG) "TEST" else "PRODUCTION"} database: ${BuildConfig.SUPABASE_URL}")         
        createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY 
        ) {
            install(Postgrest)
            install(Realtime)
            install(Storage)
        }
    }
}

