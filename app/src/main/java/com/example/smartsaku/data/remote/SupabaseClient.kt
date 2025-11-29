package com.example.smartsaku.data.remote

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = "https://fjrvvliutbplhrqisfyk.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImZqcnZ2bGl1dGJwbGhycWlzZnlrIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjM3OTgzMDAsImV4cCI6MjA3OTM3NDMwMH0.VGRNdV-FgOzkQ4orpSFMBtzbmmSx81HH6Zl8yOtEoh4"
    ) {
        install(Auth)
        install(Postgrest)
        install(Realtime)
    }
}
