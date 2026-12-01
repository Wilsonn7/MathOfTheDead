package com.example.mobiletechnologysolution.db

/**
 * Konfigurasi Koneksi Database Cloud Supabase.
 * Menyimpan Project URL dan Legacy Anon JWT API Key untuk integrasi sinkronisasi PostgREST API.
 */
object SupabaseConfig {
    const val SUPABASE_URL = "https://veknkhpfuuctpnibnsdo.supabase.co"
    const val SUPABASE_REST_URL = "https://veknkhpfuuctpnibnsdo.supabase.co/rest/v1"
    const val SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZla25raHBmdXVjdHBuaWJuc2RvIiwicm9sZSI6ImFub24iLCJpYXQiOjE3OTQ5MjgxMDgsImV4cCI6MjExMDUwNDEwOH0.WmunNCJyw5-PR75RhOs3NRxOLLN06PXdPnN-YuU-KFk"
}
