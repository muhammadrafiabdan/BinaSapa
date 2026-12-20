package Main;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.binasapa.app.R;
import com.binasapa.app.database.DatabaseHelper;
import com.binasapa.app.model.CatatanSesi;
import com.binasapa.app.model.Klien;
import com.binasapa.app.model.LatihanKognitif;
import com.binasapa.app.model.ModulTerapi;
import com.binasapa.app.model.SimulasiPaparanSosial;
import com.binasapa.app.struktur.CustomLinkedList;
import com.binasapa.app.struktur.CustomStack;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Locale;

public class LatihanActivity extends AppCompatActivity {

    private MaterialButton btnKembaliLatihan;
    private MaterialButton btnMulaiNapas;
    private MaterialButton btnSimpanSesi;
    private MaterialButton btnUndoSesi;

    private TextView tvKlienAktifLatihan;
    private TextView tvJenisModul;
    private TextView tvDeskripsiModul;
    private TextView tvFaseNapas;
    private TextView tvDetikNapas;
    private TextView tvDetailMisiPaparan;
    private TextView tvLabelSeekBar;
    private TextView tvNilaiSeekBar;
    private TextView tvPratinjauSkor;
    private TextView tvStatusUndo;

    private Spinner spModulTerapi;
    private View layoutTimerNapas;
    private View layoutMisiPaparan;
    private LinearLayout containerCeklisLangkah;
    private SeekBar sbNilaiLatihan;

    private DatabaseHelper dbHelper;
    private CustomLinkedList listModul;
    private CustomStack stackUndo;
    private ArrayList<ModulTerapi> daftarModul;
    private ArrayList<CheckBox> daftarCeklis;
    private ArrayList<Double> riwayatSkorSebelum;
    private ArrayList<Integer> riwayatLevelSebelum;

    private Klien klienAktif;
    private ModulTerapi modulTerpilih;
    private CountDownTimer timerNapas;
    private boolean timerBerjalan = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_latihan);

        dbHelper = new DatabaseHelper(this);
        listModul = new CustomLinkedList();
        stackUndo = new CustomStack(20);
        daftarModul = new ArrayList<>();
        daftarCeklis = new ArrayList<>();
        riwayatSkorSebelum = new ArrayList<>();
        riwayatLevelSebelum = new ArrayList<>();

        inisialisasiView();
        muatKlienAktif();
        muatDaftarModul();
        pasangListener();
        perbaruiStatusUndo();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timerNapas != null) {
            timerNapas.cancel();
        }
    }

    private void inisialisasiView() {
        btnKembaliLatihan = findViewById(R.id.btnKembaliLatihan);
        btnMulaiNapas = findViewById(R.id.btnMulaiNapas);
        btnSimpanSesi = findViewById(R.id.btnSimpanSesi);
        btnUndoSesi = findViewById(R.id.btnUndoSesi);

        tvKlienAktifLatihan = findViewById(R.id.tvKlienAktifLatihan);
        tvJenisModul = findViewById(R.id.tvJenisModul);
        tvDeskripsiModul = findViewById(R.id.tvDeskripsiModul);
        tvFaseNapas = findViewById(R.id.tvFaseNapas);
        tvDetikNapas = findViewById(R.id.tvDetikNapas);
        tvDetailMisiPaparan = findViewById(R.id.tvDetailMisiPaparan);
        tvLabelSeekBar = findViewById(R.id.tvLabelSeekBar);
        tvNilaiSeekBar = findViewById(R.id.tvNilaiSeekBar);
        tvPratinjauSkor = findViewById(R.id.tvPratinjauSkor);
        tvStatusUndo = findViewById(R.id.tvStatusUndo);

        spModulTerapi = findViewById(R.id.spModulTerapi);
        layoutTimerNapas = findViewById(R.id.layoutTimerNapas);
        layoutMisiPaparan = findViewById(R.id.layoutMisiPaparan);
        containerCeklisLangkah = findViewById(R.id.containerCeklisLangkah);
        sbNilaiLatihan = findViewById(R.id.sbNilaiLatihan);
    }

    private void muatKlienAktif() {
        ArrayList<Klien> semuaKlien = dbHelper.getAllKlien();
        String kodeIntent = getIntent().getStringExtra("KODE_KLIEN");

        if (semuaKlien != null && !semuaKlien.isEmpty()) {
            if (kodeIntent != null) {
                for (Klien k : semuaKlien) {
                    if (k.getKodeKlien().equalsIgnoreCase(kodeIntent.trim())) {
                        klienAktif = k;
                        break;
                    }
                }
            }
            if (klienAktif == null) {
                klienAktif = semuaKlien.get(0);
            }
        }

        if (klienAktif == null) {
            tvKlienAktifLatihan.setText(R.string.latihan_klien_kosong);
            btnSimpanSesi.setEnabled(false);
        } else {
            perbaruiInfoKlienAktif(klienAktif.getSkorPemulihan(), klienAktif.getLevelTerapi());
        }
    }

    private void perbaruiInfoKlienAktif(double skor, int level) {
        if (klienAktif == null) {
            return;
        }
        tvKlienAktifLatihan.setText(getString(
                R.string.latihan_klien_info,
                klienAktif.getKodeKlien(),
                klienAktif.getInisial(),
                skor,
                level
        ));
    }

    private void muatDaftarModul() {
        daftarModul.add(new LatihanKognitif(
                "CBT-01",
                "Napas Penenang 4-4-7",
                1,
                "Menurunkan ketegangan fisik cepat sebelum menghadapi situasi sosial yang memicu cemas.",
                "Pernapasan 4-4-7"
        ));
        daftarModul.add(new LatihanKognitif(
                "CBT-02",
                "Uji Pikiran Negatif",
                2,
                "Mengidentifikasi anggapan buruk pasca perundungan lalu menggantinya dengan sudut pandang yang lebih seimbang.",
                "Restrukturisasi Kognitif"
        ));
        daftarModul.add(new LatihanKognitif(
                "CBT-03",
                "Grounding Lima Indra",
                3,
                "Mengalihkan perhatian dari ingatan perundungan kembali ke kondisi aman saat ini.",
                "Teknik Grounding 5-4-3-2-1"
        ));
        daftarModul.add(new SimulasiPaparanSosial(
                "PAP-01",
                "Kontak Mata Singkat",
                1,
                "Menjaga kontak mata selama 3 detik saat berpapasan dengan teman atau petugas kampus.",
                "Kontak mata singkat 3 detik di koridor kampus"
        ));
        daftarModul.add(new SimulasiPaparanSosial(
                "PAP-02",
                "Menyapa Satu Teman",
                2,
                "Memberi sapaan singkat kepada satu rekan sekelas atau penjaga perpustakaan.",
                "Menyapa satu rekan sekelas dengan kalimat singkat"
        ));
        daftarModul.add(new SimulasiPaparanSosial(
                "PAP-03",
                "Bertanya di Kelas",
                4,
                "Menyampaikan satu pertanyaan atau pendapat singkat saat diskusi kelompok maupun kelas.",
                "Mengajukan satu pertanyaan singkat saat diskusi kelas"
        ));

        ArrayList<String> labelSpinner = new ArrayList<>();
        for (ModulTerapi modul : daftarModul) {
            listModul.insertBelakang(modul);
            labelSpinner.add(modul.getKodeModul() + " - " + modul.getNamaModul() + " (Lv " + modul.getLevelKesulitan() + ")");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                labelSpinner
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spModulTerapi.setAdapter(adapter);
    }

    private void pasangListener() {
        btnKembaliLatihan.setOnClickListener(v -> finish());

        spModulTerapi.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position >= 0 && position < daftarModul.size()) {
                    tampilkanModul(daftarModul.get(position));
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnMulaiNapas.setOnClickListener(v -> jalankanAtauHentikanTimerNapas());

        sbNilaiLatihan.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                perbaruiPratinjauSkor(progress);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {
            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
            }
        });

        btnSimpanSesi.setOnClickListener(v -> simpanSesi());
        btnUndoSesi.setOnClickListener(v -> batalkanSesiTerakhir());
    }

    private void tampilkanModul(ModulTerapi modul) {
        modulTerpilih = modul;
        if (timerNapas != null && timerBerjalan) {
            timerNapas.cancel();
            timerBerjalan = false;
            tvFaseNapas.setText(R.string.latihan_fase_siap);
            tvDetikNapas.setText(R.string.latihan_detik_awal);
            btnMulaiNapas.setText(R.string.latihan_btn_mulai_napas);
        }

        tvDeskripsiModul.setText(modul.getDeskripsi());

        if (modul instanceof LatihanKognitif) {
            tvJenisModul.setText(getString(R.string.latihan_jenis_cbt, modul.getLevelKesulitan()));
            layoutTimerNapas.setVisibility(View.VISIBLE);
            layoutMisiPaparan.setVisibility(View.GONE);
            tvLabelSeekBar.setText(R.string.latihan_label_tenang);
        } else {
            tvJenisModul.setText(getString(R.string.latihan_jenis_paparan, modul.getLevelKesulitan()));
            layoutTimerNapas.setVisibility(View.GONE);
            layoutMisiPaparan.setVisibility(View.VISIBLE);
            tvDetailMisiPaparan.setText(getString(
                    R.string.latihan_misi_detail,
                    modul.getLevelKesulitan(),
                    modul.getDeskripsi()
            ));
            tvLabelSeekBar.setText(R.string.latihan_label_berani);
        }

        bangunCeklisLangkah(modul.getPanduanLangkah());
        perbaruiPratinjauSkor(sbNilaiLatihan.getProgress());
    }

    private void bangunCeklisLangkah(String panduan) {
        containerCeklisLangkah.removeAllViews();
        daftarCeklis.clear();

        if (panduan == null || panduan.trim().isEmpty()) {
            return;
        }

        String[] baris = panduan.split("\\n");
        for (String teks : baris) {
            String bersih = teks.trim();
            if (bersih.isEmpty()) {
                continue;
            }
            CheckBox cb = new CheckBox(this);
            cb.setText(bersih);
            cb.setTextColor(0xFF1E293B);
            cb.setTextSize(14f);
            cb.setMinimumHeight(dpToPx(48));
            cb.setPadding(dpToPx(4), dpToPx(6), dpToPx(4), dpToPx(6));
            containerCeklisLangkah.addView(cb);
            daftarCeklis.add(cb);
        }
    }

    private void jalankanAtauHentikanTimerNapas() {
        if (timerBerjalan && timerNapas != null) {
            timerNapas.cancel();
            timerBerjalan = false;
            tvFaseNapas.setText(R.string.latihan_fase_berhenti);
            tvDetikNapas.setText(R.string.latihan_detik_awal);
            btnMulaiNapas.setText(R.string.latihan_btn_mulai_napas);
            return;
        }

        timerBerjalan = true;
        btnMulaiNapas.setText(R.string.latihan_btn_henti_napas);
        timerNapas = new CountDownTimer(15000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                int sisaDetik = (int) Math.ceil(millisUntilFinished / 1000.0);
                int berjalan = 15 - sisaDetik;
                tvDetikNapas.setText(getString(R.string.latihan_detik_format, sisaDetik));

                if (berjalan < 4) {
                    tvFaseNapas.setText(R.string.latihan_fase_tarik);
                } else if (berjalan < 8) {
                    tvFaseNapas.setText(R.string.latihan_fase_tahan);
                } else {
                    tvFaseNapas.setText(R.string.latihan_fase_hembus);
                }
            }

            @Override
            public void onFinish() {
                timerBerjalan = false;
                tvDetikNapas.setText(R.string.latihan_detik_nol);
                tvFaseNapas.setText(R.string.latihan_fase_selesai);
                btnMulaiNapas.setText(R.string.latihan_btn_ulangi_napas);
            }
        }.start();
    }

    private void perbaruiPratinjauSkor(int nilaiInput) {
        tvNilaiSeekBar.setText(getString(R.string.latihan_nilai_refleksi, nilaiInput));
        if (modulTerpilih != null) {
            double skorModul = modulTerpilih.hitungSkorPemulihan(nilaiInput);
            tvPratinjauSkor.setText(getString(R.string.latihan_pratinjau_skor, skorModul));
        }
    }

    private void simpanSesi() {
        if (klienAktif == null || modulTerpilih == null) {
            Toast.makeText(this, "Data klien atau modul belum siap.", Toast.LENGTH_SHORT).show();
            return;
        }

        int belumDicentang = 0;
        for (CheckBox cb : daftarCeklis) {
            if (!cb.isChecked()) {
                belumDicentang++;
            }
        }
        if (belumDicentang > 0) {
            Toast.makeText(this, "Centang " + belumDicentang + " langkah panduan yang tersisa terlebih dahulu.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (stackUndo.isFull()) {
            Toast.makeText(this, "Tumpukan riwayat Undo sudah penuh. Mulai ulang halaman atau batalkan satu sesi.", Toast.LENGTH_SHORT).show();
            return;
        }

        int nilaiInput = sbNilaiLatihan.getProgress();
        double skorModul = modulTerpilih.hitungSkorPemulihan(nilaiInput);
        double skorLama = klienAktif.getSkorPemulihan();
        int levelLama = klienAktif.getLevelTerapi();

        double skorBaru = Math.max(0.0, Math.min(100.0, (skorLama * 0.7) + (skorModul * 0.3)));
        int levelBaru = Math.min(5, Math.max(1, (int) (skorBaru / 20.0) + 1));

        String idLog = "LOG-" + System.currentTimeMillis();
        String keterangan = "Selesai " + modulTerpilih.getNamaModul() + " (refleksi " + nilaiInput + "/100)";
        CatatanSesi catatan = new CatatanSesi(
                idLog,
                klienAktif.getKodeKlien(),
                modulTerpilih.getKodeModul(),
                skorModul,
                skorLama,
                keterangan
        );

        String statusSesi = (klienAktif.getStatusSesi() != null && !klienAktif.getStatusSesi().trim().isEmpty())
                ? klienAktif.getStatusSesi()
                : "Dalam Pendampingan";

        dbHelper.tambahRiwayatTerapi(catatan);
        dbHelper.updateSkorKlien(klienAktif.getKodeKlien(), skorBaru, levelBaru, statusSesi);

        klienAktif.setSkorPemulihan(skorBaru);
        klienAktif.setLevelTerapi(levelBaru);

        stackUndo.push(catatan);
        riwayatSkorSebelum.add(skorLama);
        riwayatLevelSebelum.add(levelLama);

        perbaruiInfoKlienAktif(skorBaru, levelBaru);

        for (CheckBox cb : daftarCeklis) {
            cb.setChecked(false);
        }

        Toast.makeText(this, "Sesi tersimpan. Skor diperbarui ke " + String.format(Locale.US, "%.1f", skorBaru) + ".", Toast.LENGTH_SHORT).show();
        perbaruiStatusUndo();
    }

    private void batalkanSesiTerakhir() {
        if (stackUndo.isEmpty()) {
            Toast.makeText(this, "Tidak ada sesi untuk dibatalkan (Stack kosong).", Toast.LENGTH_SHORT).show();
            return;
        }

        CatatanSesi dibatalkan = stackUndo.pop();
        if (dibatalkan == null) {
            return;
        }

        double skorKembali = dibatalkan.getSkorPemulihanSebelumnya();
        int levelKembali = 1;
        if (!riwayatSkorSebelum.isEmpty()) {
            skorKembali = riwayatSkorSebelum.remove(riwayatSkorSebelum.size() - 1);
            levelKembali = riwayatLevelSebelum.remove(riwayatLevelSebelum.size() - 1);
        }

        String statusSesi = (klienAktif != null && klienAktif.getStatusSesi() != null && !klienAktif.getStatusSesi().trim().isEmpty())
                ? klienAktif.getStatusSesi()
                : "Dalam Pendampingan";

        dbHelper.hapusRiwayatTerakhir(dibatalkan.getKodeKlien());
        dbHelper.updateSkorKlien(dibatalkan.getKodeKlien(), skorKembali, levelKembali, statusSesi);

        if (klienAktif != null && klienAktif.getKodeKlien().equalsIgnoreCase(dibatalkan.getKodeKlien())) {
            klienAktif.setSkorPemulihan(skorKembali);
            klienAktif.setLevelTerapi(levelKembali);
            perbaruiInfoKlienAktif(skorKembali, levelKembali);
        }

        Toast.makeText(this, "Sesi " + dibatalkan.getKodeModul() + " dibatalkan lewat Undo.", Toast.LENGTH_SHORT).show();
        perbaruiStatusUndo();
    }

    private void perbaruiStatusUndo() {
        if (stackUndo.isEmpty()) {
            btnUndoSesi.setEnabled(false);
            tvStatusUndo.setText(R.string.latihan_undo_kosong);
        } else {
            btnUndoSesi.setEnabled(true);
            CatatanSesi teratas = stackUndo.peek();
            String nama = (teratas != null) ? teratas.getKodeModul() : getString(R.string.placeholder_dash);
            tvStatusUndo.setText(getString(R.string.latihan_undo_teratas, nama));
        }
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}