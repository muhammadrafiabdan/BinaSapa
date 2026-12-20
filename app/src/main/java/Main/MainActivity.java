package Main;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.binasapa.app.R;
import com.binasapa.app.database.DatabaseHelper;
import com.binasapa.app.model.Klien;
import com.binasapa.app.model.Konselor;
import com.binasapa.app.struktur.CustomBST;
import com.binasapa.app.struktur.CustomLinkedList;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private MaterialButton btnGantiKlien;
    private MaterialButton btnMulaiLatihanUtama;
    private LinearLayout rowMenuRute;
    private LinearLayout rowMenuKonseling;
    private LinearLayout rowMenuRiwayat;

    private TextView tvKodeKlienUtama;
    private TextView tvInisialKategori;
    private TextView tvSkorAwalUtama;
    private TextView tvSkorSekarangUtama;
    private TextView tvSelisihSkorUtama;
    private TextView tvLevelUtama;
    private TextView tvSubKonselingUtama;
    private TextView tvRingkasanSinkron;
    private ProgressBar pbProgresUtama;

    private DatabaseHelper dbHelper;
    private CustomBST bstKlien;
    private ArrayList<Klien> daftarKlien;
    private Klien klienAktif;
    private String kodeKlienTerpilih;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        inisialisasiView();
        pasangListener();
        sinkronkanDariSQLite();
    }

    @Override
    protected void onResume() {
        super.onResume();
        sinkronkanDariSQLite();
    }

    private void inisialisasiView() {
        btnGantiKlien = findViewById(R.id.btnGantiKlien);
        btnMulaiLatihanUtama = findViewById(R.id.btnMulaiLatihanUtama);
        rowMenuRute = findViewById(R.id.rowMenuRute);
        rowMenuKonseling = findViewById(R.id.rowMenuKonseling);
        rowMenuRiwayat = findViewById(R.id.rowMenuRiwayat);

        tvKodeKlienUtama = findViewById(R.id.tvKodeKlienUtama);
        tvInisialKategori = findViewById(R.id.tvInisialKategori);
        tvSkorAwalUtama = findViewById(R.id.tvSkorAwalUtama);
        tvSkorSekarangUtama = findViewById(R.id.tvSkorSekarangUtama);
        tvSelisihSkorUtama = findViewById(R.id.tvSelisihSkorUtama);
        tvLevelUtama = findViewById(R.id.tvLevelUtama);
        tvSubKonselingUtama = findViewById(R.id.tvSubKonselingUtama);
        tvRingkasanSinkron = findViewById(R.id.tvRingkasanSinkron);
        pbProgresUtama = findViewById(R.id.pbProgresUtama);
    }

    private void pasangListener() {
        btnGantiKlien.setOnClickListener(v -> tampilkanDialogCariKlien());

        btnMulaiLatihanUtama.setOnClickListener(v -> bukaHalaman(LatihanActivity.class));
        rowMenuRute.setOnClickListener(v -> bukaHalaman(RuteAmanActivity.class));
        rowMenuKonseling.setOnClickListener(v -> bukaHalaman(KonselingActivity.class));
        rowMenuRiwayat.setOnClickListener(v -> bukaHalaman(RiwayatActivity.class));
    }

    private void bukaHalaman(Class<?> tujuan) {
        Intent intent = new Intent(this, tujuan);
        if (klienAktif != null) {
            intent.putExtra("KODE_KLIEN", klienAktif.getKodeKlien());
        }
        startActivity(intent);
    }

    private void sinkronkanDariSQLite() {
        bstKlien = new CustomBST();
        CustomLinkedList listKlien = new CustomLinkedList();
        daftarKlien = dbHelper.getAllKlien();
        if (daftarKlien == null) {
            daftarKlien = new ArrayList<>();
        }

        for (Klien klien : daftarKlien) {
            bstKlien.insert(klien);
            listKlien.insertBelakang(klien);
        }

        if (daftarKlien.isEmpty()) {
            klienAktif = null;
        } else if (kodeKlienTerpilih != null) {
            Klien hasil = bstKlien.search(kodeKlienTerpilih);
            klienAktif = (hasil != null) ? hasil : daftarKlien.get(0);
        } else {
            klienAktif = daftarKlien.get(0);
            kodeKlienTerpilih = klienAktif.getKodeKlien();
        }

        perbaruiTampilanBeranda();
    }

    private void perbaruiTampilanBeranda() {
        if (klienAktif == null) {
            tvKodeKlienUtama.setText(R.string.main_belum_ada_klien);
            tvInisialKategori.setText(R.string.main_db_kosong);
            tvSkorAwalUtama.setText(R.string.placeholder_dash);
            tvSkorSekarangUtama.setText(R.string.placeholder_dash);
            tvSelisihSkorUtama.setText(R.string.placeholder_dash);
            tvLevelUtama.setText(R.string.main_level_default);
            pbProgresUtama.setProgress(0);
            btnMulaiLatihanUtama.setEnabled(false);
        } else {
            btnMulaiLatihanUtama.setEnabled(true);
            double skorAwal = klienAktif.getSkorTraumaAwal();
            double skorSekarang = klienAktif.getSkorPemulihan();
            double selisih = skorSekarang - skorAwal;
            int progres = (int) Math.max(0, Math.min(100, Math.round(skorSekarang)));

            tvKodeKlienUtama.setText(getString(
                    R.string.main_klien_kode_inisial,
                    "Halo, " + klienAktif.getInisial(),
                    klienAktif.getKodeKlien()
            ));
            tvInisialKategori.setText(getString(
                    R.string.main_fokus_trauma,
                    klienAktif.getKategoriTrauma()
            ));
            tvSkorAwalUtama.setText(getString(R.string.main_skor_awal_format, skorAwal));
            tvSkorSekarangUtama.setText(getString(R.string.main_skor_sekarang_format, skorSekarang));
            String tanda = selisih > 0 ? "+" : "";
            tvSelisihSkorUtama.setText(getString(R.string.main_selisih_format, tanda, selisih));
            tvLevelUtama.setText(getString(R.string.main_level_format, klienAktif.getLevelTerapi()));
            pbProgresUtama.setProgress(progres);
        }

        SesiKonselingManager manager = SesiKonselingManager.getInstance();
        int jumlahAntrean = manager.getAntreanKonseling().getSize();
        Konselor konselorAktif = manager.getRotasiKonselor().getKonselorAktif();
        String namaKonselor = (konselorAktif != null)
                ? konselorAktif.getNama()
                : getString(R.string.main_belum_ada_konselor);
        tvSubKonselingUtama.setText(getString(
                R.string.main_sub_konseling,
                jumlahAntrean,
                namaKonselor
        ));

        tvRingkasanSinkron.setText(getString(R.string.main_ringkasan_sinkron, daftarKlien.size()));
    }

    private void tampilkanDialogCariKlien() {
        if (daftarKlien.isEmpty()) {
            Toast.makeText(this, "Belum ada profil yang tersimpan.", Toast.LENGTH_SHORT).show();
            return;
        }

        Typeface fontRingan = Typeface.create("sans-serif-light", Typeface.NORMAL);

        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = dpToPx(20);
        container.setPadding(pad, dpToPx(10), pad, 0);

        TextView info = new TextView(this);
        info.setText(getString(R.string.main_dialog_cari_info, daftarKlien.get(0).getKodeKlien()));
        info.setTextColor(ContextCompat.getColor(this, R.color.on_surface_variant));
        info.setTypeface(fontRingan);
        info.setTextSize(13f);
        container.addView(info);

        EditText inputKode = new EditText(this);
        inputKode.setHint(R.string.main_dialog_cari_hint);
        inputKode.setTextColor(ContextCompat.getColor(this, R.color.on_surface));
        inputKode.setHintTextColor(ContextCompat.getColor(this, R.color.on_surface_variant));
        inputKode.setTypeface(fontRingan);
        inputKode.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        inputKode.setBackgroundResource(R.drawable.bg_input_field);
        inputKode.setMinHeight(dpToPx(48));
        inputKode.setPadding(dpToPx(14), dpToPx(12), dpToPx(14), dpToPx(12));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.topMargin = dpToPx(14);
        inputKode.setLayoutParams(params);
        container.addView(inputKode);

        new AlertDialog.Builder(this)
                .setTitle(R.string.main_dialog_cari_judul)
                .setView(container)
                .setNegativeButton(R.string.btn_batal, null)
                .setPositiveButton(R.string.btn_cari, (dialog, which) -> {
                    String kodeCari = inputKode.getText().toString().trim().toUpperCase(Locale.US);
                    if (TextUtils.isEmpty(kodeCari)) {
                        Toast.makeText(this, "Masukkan kode profil terlebih dahulu.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Klien ditemukan = bstKlien.search(kodeCari);
                    if (ditemukan == null) {
                        Toast.makeText(this, "Profil " + kodeCari + " belum ditemukan.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    klienAktif = ditemukan;
                    kodeKlienTerpilih = ditemukan.getKodeKlien();
                    perbaruiTampilanBeranda();
                    Toast.makeText(
                            this,
                            "Beralih ke profil " + ditemukan.getInisial() + " (" + ditemukan.getKodeKlien() + ").",
                            Toast.LENGTH_SHORT
                    ).show();
                })
                .show();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}