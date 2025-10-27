package com.zaidan222.post4

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch

class FormActivity : AppCompatActivity() {

    private lateinit var etNama: EditText
    private lateinit var etNIK: EditText
    private lateinit var etKabupaten: EditText
    private lateinit var etKecamatan: EditText
    private lateinit var etDesa: EditText
    private lateinit var etRT: EditText
    private lateinit var etRW: EditText
    private lateinit var rgGender: RadioGroup
    private lateinit var spStatus: Spinner
    private lateinit var btnSimpan: Button
    private lateinit var btnReset: Button
    private lateinit var tvDaftarWarga: TextView

    private lateinit var db: AppDatabase

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_form)

        etNama = findViewById(R.id.etNama)
        etNIK = findViewById(R.id.etNIK)
        etKabupaten = findViewById(R.id.etKabupaten)
        etKecamatan = findViewById(R.id.etKecamatan)
        etDesa = findViewById(R.id.etDesa)
        etRT = findViewById(R.id.etRT)
        etRW = findViewById(R.id.etRW)
        rgGender = findViewById(R.id.rgGender)
        spStatus = findViewById(R.id.spStatus)
        btnSimpan = findViewById(R.id.btnSimpan)
        btnReset = findViewById(R.id.btnReset)
        tvDaftarWarga = findViewById(R.id.tvDaftarWarga)

        val statusOptions = arrayOf("Belum Menikah", "Menikah", "Cerai")
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, statusOptions)
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spStatus.adapter = adapter

        db = AppDatabase.getDatabase(this)

        btnSimpan.setOnClickListener {
            val nama = etNama.text.toString()
            val nik = etNIK.text.toString()
            val kabupaten = etKabupaten.text.toString()
            val kecamatan = etKecamatan.text.toString()
            val desa = etDesa.text.toString()
            val rt = etRT.text.toString()
            val rw = etRW.text.toString()

            val selectedGenderId = rgGender.checkedRadioButtonId
            val jenisKelamin = if (selectedGenderId != -1)
                findViewById<RadioButton>(selectedGenderId).text.toString()
            else
                "Belum dipilih"

            val status = spStatus.selectedItem.toString()

            if (nama.isEmpty() || nik.isEmpty()) {
                Toast.makeText(this, "Semua data harus diisi!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val warga = Warga(
                nama = nama,
                nik = nik,
                kabupaten = kabupaten,
                kecamatan = kecamatan,
                desa = desa,
                rt = rt,
                rw = rw,
                jenisKelamin = jenisKelamin,
                statusPernikahan = status
            )

            lifecycleScope.launch {
                db.wargaDao().insert(warga)
                tampilkanData()
            }

            Toast.makeText(this, "Data tersimpan!", Toast.LENGTH_SHORT).show()
            kosongkanForm()
        }

        btnReset.setOnClickListener {
            lifecycleScope.launch {
                db.wargaDao().deleteAll()
                tampilkanData()
            }
            Toast.makeText(this, "Semua data berhasil dihapus!", Toast.LENGTH_SHORT).show()
        }

        tampilkanData()
    }

    private fun kosongkanForm() {
        etNama.text.clear()
        etNIK.text.clear()
        etKabupaten.text.clear()
        etKecamatan.text.clear()
        etDesa.text.clear()
        etRT.text.clear()
        etRW.text.clear()
        rgGender.clearCheck()
        spStatus.setSelection(0)
    }

    private fun tampilkanData() {
        lifecycleScope.launch {
            val daftar = db.wargaDao().getAllWarga()
            runOnUiThread {
                val teksHTML = if (daftar.isEmpty()) {
                    "<b>Daftar Warga Negara:</b><br><br>Belum ada data warga yang tersimpan."
                } else {
                    val daftarHTML = daftar.mapIndexed { index, warga ->
                        """
                    ${index + 1}. ${warga.nama} (${warga.jenisKelamin}) - ${warga.statusPernikahan}<br>
                    NIK: ${warga.nik}<br>
                    Alamat: RT ${warga.rt}/RW ${warga.rw}, ${warga.desa}, ${warga.kecamatan}, ${warga.kabupaten}
                    """.trimIndent()
                    }.joinToString("<br><br>")

                    "<b>Daftar Warga Negara:</b><br><br>$daftarHTML"
                }

                tvDaftarWarga.text = android.text.Html.fromHtml(
                    teksHTML,
                    android.text.Html.FROM_HTML_MODE_LEGACY
                )
            }
        }
    }

}
