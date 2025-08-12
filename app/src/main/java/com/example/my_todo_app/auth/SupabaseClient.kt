package com.example.my_todo_app.auth

//import android.net.http.HttpResponseCache.install
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest

//import io.ktor.websocket.WebSocketDeflateExtension.Companion.install

object SupabaseClient {
    private const val SUPABASE_URL = "https://eqkoomonmvcnjskgdifc.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVxa29vbW9ubXZjbmpza2dkaWZjIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTE2NDM0ODgsImV4cCI6MjA2NzIxOTQ4OH0.dFrQE9KIiZyu1UY8wW1rNSDgmS0vV7vpitNGvMIDY1o"

    val client by lazy {
        createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_KEY
        ) {
            install(Auth)
            install(Postgrest)
        }
    }
}