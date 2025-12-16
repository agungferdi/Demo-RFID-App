# Cara Mendapatkan Supabase Anon Key

## Masalah
Anda tidak bisa send data ke Supabase karena API key yang salah. Key `sb_publishable_...` bukan key yang benar untuk Supabase REST API.

## Solusi

### Langkah 1: Buka Supabase Dashboard
1. Buka browser dan pergi ke https://supabase.com/dashboard
2. Login dengan akun Anda
3. Pilih project **epnyffinnheccmhrvdzl**

### Langkah 2: Dapatkan Anon Key
1. Di dashboard project, klik **Settings** (⚙️) di menu sebelah kiri
2. Klik **API** 
3. Scroll ke bagian **Project API keys**
4. Copy key dengan label **anon** atau **public** 
   - Key ini biasanya dimulai dengan `eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...`
   - Ini adalah JWT token yang panjang

### Langkah 3: Update di Kode
1. Buka file: `app/src/main/java/com/example/uhf/supabase/SupabaseConfig.java`
2. Replace nilai `SUPABASE_ANON_KEY` dengan key yang Anda copy:

```java
public static final String SUPABASE_ANON_KEY = "eyJhbGci..."; // Paste key Anda di sini
```

### Langkah 4: Rebuild dan Test
```bash
cd /Users/ferdiansyahmuhammadagung/Projects/porta_app/porta_uhf
./gradlew assembleDebug
adb install -r app/build/outputs/apk/debug/UHF-serial_v1.4.5.apk
```

## Melihat Log untuk Debug

Untuk melihat log pengiriman data:
```bash
adb logcat | grep -E "SupabaseClient|RFIDScannerActivity"
```

Log akan menampilkan:
- ✅ Data yang dikirim (JSON)
- ✅ Response code dari server
- ❌ Error message jika gagal

## Troubleshooting

### Error: "API key not configured"
- Key masih "YOUR_ANON_KEY_HERE" atau kosong
- Solusi: Update SupabaseConfig.java dengan anon key yang benar

### Error: "Server error: 401"
- API key salah atau expired
- Solusi: Dapatkan anon key baru dari dashboard

### Error: "Server error: 400" 
- Format data salah
- Cek log untuk melihat JSON yang dikirim

### Error: "Network error"
- Tidak ada koneksi internet
- URL Supabase salah
- Firewall memblokir koneksi

## Informasi Project Anda

- **URL**: https://epnyffinnheccmhrvdzl.supabase.co
- **Project Ref**: epnyffinnheccmhrvdzl
- **Table**: rfid_tags
- **Columns**: tid (VARCHAR), epc (VARCHAR)

## Alternatif: Test Langsung dengan cURL

Untuk test koneksi ke Supabase tanpa aplikasi:

```bash
curl -X POST \
  'https://epnyffinnheccmhrvdzl.supabase.co/rest/v1/rfid_tags' \
  -H "apikey: YOUR_ANON_KEY_HERE" \
  -H "Authorization: Bearer YOUR_ANON_KEY_HERE" \
  -H "Content-Type: application/json" \
  -d '[{"tid":"TEST123","epc":"SKU-TEST"}]'
```

Jika berhasil, response akan success (201 Created).

