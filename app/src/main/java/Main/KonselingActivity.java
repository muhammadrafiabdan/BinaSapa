package Main;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.binasapa.app.R;
import com.binasapa.app.database.DatabaseHelper;
import com.binasapa.app.model.Klien;
import com.binasapa.app.model.Konselor;
import com.binasapa.app.struktur.CustomCircularList;
import com.binasapa.app.struktur.CustomQueue;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Locale;

public class KonselingActivity extends AppCompatActivity {

    private TextView tvNamaKonselorAktif;
    private TextView tvPeranKonselorAktif;
    private TextView tvJumlahDitangani;
    private TextView tvStatusAntrean;
    private TextView tvDaftarAntrean;
    private TextView tvInfoLayananTerakhir;
    private EditText etKodeKlienAntrean;

    private MaterialButton btnKembaliKonseling;
    private MaterialButton btnPutarKonselor;
    private MaterialButton btnDaftarAntrean;
    private MaterialButton btnLayaniBerikutnya;

    private SesiKonselingManager sesiManager;
    private CustomQueue antreanKonseling;
    private CustomCircularList rotasiKonselor;
    private ArrayList<Klien> daftarKlienMaster;
    private ArrayList<Klien> cerminAntrean;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_konseling);

        inisialisasiView();
        muatDataAwal();
        pasangListener();
        perbaruiTampilan();
    }

    private void inisialisasiView() {
        tvNamaKonselorAktif = findViewById(R.id.tvNamaKonselorAktif);
        tvPeranKonselorAktif = findViewById(R.id.tvPeranKonselorAktif);
        tvJumlahDitangani = findViewById(R.id.tvJumlahDitangani);
        tvStatusAntrean = findViewById(R.id.tvStatusAntrean);
        tvDaftarAntrean = findViewById(R.id.tvDaftarAntrean);
        tvInfoLayananTerakhir = findViewById(R.id.tvInfoLayananTerakhir);
        etKodeKlienAntrean = findViewById(R.id.etKodeKlienAntrean);

        btnKembaliKonseling = findViewById(R.id.btnKembaliKonseling);
        btnPutarKonselor = findViewById(R.id.btnPutarKonselor);
        btnDaftarAntrean = findViewById(R.id.btnDaftarAntrean);
        btnLayaniBerikutnya = findViewById(R.id.btnLayaniBerikutnya);
    }

    private void muatDataAwal() {
        DatabaseHelper dbHelper = new DatabaseHelper(this);
        sesiManager = SesiKonselingManager.getInstance();
        antreanKonseling = sesiManager.getAntreanKonseling();
        rotasiKonselor = sesiManager.getRotasiKonselor();
        cerminAntrean = sesiManager.getCerminAntrean();
        daftarKlienMaster = dbHelper.getAllKlien();
        if (daftarKlienMaster == null) {
            daftarKlienMaster = new ArrayList<>();
        }

        tvInfoLayananTerakhir.setText(sesiManager.getInfoLayananTerakhir());

        String kodeDariIntent = getIntent().getStringExtra("KODE_KLIEN");
        if (kodeDariIntent != null && !kodeDariIntent.trim().isEmpty()) {
            etKodeKlienAntrean.setText(kodeDariIntent.trim());
        } else if (!daftarKlienMaster.isEmpty()) {
            etKodeKlienAntrean.setText(daftarKlienMaster.get(0).getKodeKlien());
        }
    }

    private void pasangListener() {
        btnKembaliKonseling.setOnClickListener(v -> finish());

        btnPutarKonselor.setOnClickListener(v -> {
            if (rotasiKonselor.isEmpty()) {
                Toast.makeText(this, "Belum ada pendamping yang bertugas saat ini.", Toast.LENGTH_SHORT).show();
                return;
            }
            rotasiKonselor.putarGiliranBerikutnya();
            perbaruiTampilanKonselor();
        });

        btnDaftarAntrean.setOnClickListener(v -> daftarAntreanAnonim());
        btnLayaniBerikutnya.setOnClickListener(v -> layaniAntreanTerdepan());
    }

    private void daftarAntreanAnonim() {
        String kodeInput = etKodeKlienAntrean.getText().toString().trim().toUpperCase(Locale.US);
        if (TextUtils.isEmpty(kodeInput)) {
            Toast.makeText(this, "Masukkan kode profil anonimmu terlebih dahulu.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (antreanKonseling.isFull()) {
            Toast.makeText(this, "Antrean sesi sedang penuh (maksimal " + SesiKonselingManager.KAPASITAS_ANTREAN + " orang).", Toast.LENGTH_SHORT).show();
            return;
        }

        Klien klien = cariKlienDiMaster(kodeInput);
        if (klien == null) {
            Toast.makeText(this, "Kode profil " + kodeInput + " belum ditemukan.", Toast.LENGTH_SHORT).show();
            return;
        }

        for (Klien k : cerminAntrean) {
            if (k.getKodeKlien().equalsIgnoreCase(kodeInput)) {
                Toast.makeText(this, "Profil " + kodeInput + " sudah masuk dalam antrean.", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        boolean berhasil = antreanKonseling.enqueue(klien);
        if (berhasil) {
            cerminAntrean.add(klien);
            etKodeKlienAntrean.setText("");
            Toast.makeText(this, "Berhasil masuk antrean urutan ke-" + antreanKonseling.getSize() + ".", Toast.LENGTH_SHORT).show();
            perbaruiTampilanAntrean();
        } else {
            Toast.makeText(this, "Belum bisa menambahkan ke antrean saat ini.", Toast.LENGTH_SHORT).show();
        }
    }

    private void layaniAntreanTerdepan() {
        if (antreanKonseling.isEmpty()) {
            Toast.makeText(this, "Belum ada yang menunggu di antrean saat ini.", Toast.LENGTH_SHORT).show();
            return;
        }
        if (rotasiKonselor.isEmpty()) {
            Toast.makeText(this, "Belum ada pendamping yang bertugas saat ini.", Toast.LENGTH_SHORT).show();
            return;
        }

        Klien klienDipanggil = antreanKonseling.dequeue();
        if (klienDipanggil == null) {
            return;
        }

        if (!cerminAntrean.isEmpty()) {
            cerminAntrean.remove(0);
        }

        Konselor konselorBertugas = rotasiKonselor.putarGiliranBerikutnya();
        String ringkasan = getString(
                R.string.konseling_ringkasan_layanan,
                klienDipanggil.getKodeKlien(),
                klienDipanggil.getInisial(),
                konselorBertugas.getNama(),
                konselorBertugas.getPeran()
        );
        sesiManager.setInfoLayananTerakhir(ringkasan);
        tvInfoLayananTerakhir.setText(ringkasan);

        perbaruiTampilan();
    }

    private Klien cariKlienDiMaster(String kodeKlien) {
        for (Klien k : daftarKlienMaster) {
            if (k.getKodeKlien().equalsIgnoreCase(kodeKlien)) {
                return k;
            }
        }
        return null;
    }

    private void perbaruiTampilan() {
        perbaruiTampilanKonselor();
        perbaruiTampilanAntrean();
    }

    private void perbaruiTampilanKonselor() {
        Konselor aktif = rotasiKonselor.getKonselorAktif();
        if (aktif == null) {
            tvNamaKonselorAktif.setText(R.string.konseling_konselor_kosong);
            tvPeranKonselorAktif.setText(R.string.konseling_peran_default);
            tvJumlahDitangani.setText(R.string.konseling_ditangani_default);
            return;
        }
        tvNamaKonselorAktif.setText(aktif.getNama());
        tvPeranKonselorAktif.setText(getString(R.string.konseling_peran_format, aktif.getPeran()));
        tvJumlahDitangani.setText(getString(R.string.konseling_ditangani_format, aktif.getJumlahDitangani()));
    }

    private void perbaruiTampilanAntrean() {
        if (antreanKonseling.isEmpty()) {
            tvStatusAntrean.setText(R.string.konseling_antrean_kosong);
            tvDaftarAntrean.setText(R.string.placeholder_dash);
            btnLayaniBerikutnya.setEnabled(false);
            return;
        }

        btnLayaniBerikutnya.setEnabled(true);
        Klien terdepan = antreanKonseling.peek();
        String kodeBerikutnya = (terdepan != null) ? terdepan.getKodeKlien() : getString(R.string.placeholder_dash);
        tvStatusAntrean.setText(getString(
                R.string.konseling_status_antrean,
                antreanKonseling.getSize(),
                SesiKonselingManager.KAPASITAS_ANTREAN,
                kodeBerikutnya
        ));
        tvDaftarAntrean.setText(formatDaftarAntrean());
    }

    private String formatDaftarAntrean() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cerminAntrean.size(); i++) {
            Klien k = cerminAntrean.get(i);
            sb.append(getString(
                    R.string.konseling_baris_antrean,
                    i + 1,
                    k.getKodeKlien(),
                    k.getInisial(),
                    k.getLevelTerapi()
            ));
            if (i < cerminAntrean.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }
}