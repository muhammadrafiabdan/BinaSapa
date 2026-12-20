package Main;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.binasapa.app.R;
import com.binasapa.app.database.DatabaseHelper;
import com.binasapa.app.model.CatatanSesi;
import com.binasapa.app.model.Klien;
import com.binasapa.app.struktur.CustomBST;
import com.binasapa.app.struktur.RekursiHelper;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Comparator;

public class RiwayatActivity extends AppCompatActivity {

    private MaterialButton btnKembaliRiwayat;
    private MaterialButton btnFilterKlienAktif;
    private MaterialButton btnFilterSemuaSesi;
    private MaterialButton btnMulaiDariRiwayat;
    private MaterialButton btnToggleInorder;

    private TextView tvJudulKlienRiwayat;
    private TextView tvSkorAwalRiwayat;
    private TextView tvSkorSekarangRiwayat;
    private TextView tvDeltaRiwayat;
    private TextView tvLevelRiwayat;
    private TextView tvStatusRiwayat;
    private TextView tvPesanKosongRiwayat;
    private TextView tvRataRataBST;
    private TextView tvKlienMinBST;
    private TextView tvKlienMaxBST;
    private TextView tvDaftarInorderBST;

    private LinearLayout containerDaftarRiwayat;
    private LinearLayout layoutKosongRiwayat;

    private DatabaseHelper dbHelper;
    private CustomBST bstKlien;
    private ArrayList<Klien> daftarKlien;
    private ArrayList<CatatanSesi> semuaRiwayat;
    private Klien klienAktif;
    private boolean filterHanyaKlienAktif = true;
    private boolean tampilInorder = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_riwayat);

        dbHelper = new DatabaseHelper(this);
        inisialisasiView();
        pasangListener();
        muatSemuaData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        muatSemuaData();
    }

    private void inisialisasiView() {
        btnKembaliRiwayat = findViewById(R.id.btnKembaliRiwayat);
        btnFilterKlienAktif = findViewById(R.id.btnFilterKlienAktif);
        btnFilterSemuaSesi = findViewById(R.id.btnFilterSemuaSesi);
        btnMulaiDariRiwayat = findViewById(R.id.btnMulaiDariRiwayat);
        btnToggleInorder = findViewById(R.id.btnToggleInorder);

        tvJudulKlienRiwayat = findViewById(R.id.tvJudulKlienRiwayat);
        tvSkorAwalRiwayat = findViewById(R.id.tvSkorAwalRiwayat);
        tvSkorSekarangRiwayat = findViewById(R.id.tvSkorSekarangRiwayat);
        tvDeltaRiwayat = findViewById(R.id.tvDeltaRiwayat);
        tvLevelRiwayat = findViewById(R.id.tvLevelRiwayat);
        tvStatusRiwayat = findViewById(R.id.tvStatusRiwayat);
        tvPesanKosongRiwayat = findViewById(R.id.tvPesanKosongRiwayat);
        tvRataRataBST = findViewById(R.id.tvRataRataBST);
        tvKlienMinBST = findViewById(R.id.tvKlienMinBST);
        tvKlienMaxBST = findViewById(R.id.tvKlienMaxBST);
        tvDaftarInorderBST = findViewById(R.id.tvDaftarInorderBST);

        containerDaftarRiwayat = findViewById(R.id.containerDaftarRiwayat);
        layoutKosongRiwayat = findViewById(R.id.layoutKosongRiwayat);
    }

    private void pasangListener() {
        btnKembaliRiwayat.setOnClickListener(v -> finish());

        btnFilterKlienAktif.setOnClickListener(v -> {
            filterHanyaKlienAktif = true;
            perbaruiGayaTombolFilter();
            renderDaftarRiwayat();
        });

        btnFilterSemuaSesi.setOnClickListener(v -> {
            filterHanyaKlienAktif = false;
            perbaruiGayaTombolFilter();
            renderDaftarRiwayat();
        });

        btnMulaiDariRiwayat.setOnClickListener(v -> {
            Intent intent = new Intent(this, LatihanActivity.class);
            if (klienAktif != null) {
                intent.putExtra("KODE_KLIEN", klienAktif.getKodeKlien());
            }
            startActivity(intent);
        });

        btnToggleInorder.setOnClickListener(v -> {
            tampilInorder = !tampilInorder;
            tvDaftarInorderBST.setVisibility(tampilInorder ? View.VISIBLE : View.GONE);
            btnToggleInorder.setText(tampilInorder
                    ? R.string.riwayat_btn_sembunyi_inorder
                    : R.string.riwayat_btn_tampil_inorder);
        });
    }

    private void muatSemuaData() {
        bstKlien = new CustomBST();
        daftarKlien = dbHelper.getAllKlien();
        if (daftarKlien == null) {
            daftarKlien = new ArrayList<>();
        }
        for (Klien k : daftarKlien) {
            bstKlien.insert(k);
        }

        semuaRiwayat = dbHelper.getAllRiwayatTerapi();
        if (semuaRiwayat == null) {
            semuaRiwayat = new ArrayList<>();
        }

        String kodeDariIntent = getIntent().getStringExtra("KODE_KLIEN");
        if (kodeDariIntent != null && !kodeDariIntent.trim().isEmpty()) {
            klienAktif = bstKlien.search(kodeDariIntent.trim());
        }
        if (klienAktif == null && !daftarKlien.isEmpty()) {
            klienAktif = daftarKlien.get(0);
        }

        renderKartuKlien();
        perbaruiGayaTombolFilter();
        renderDaftarRiwayat();
        renderRingkasanKonselor();
    }

    private void renderKartuKlien() {
        if (klienAktif == null) {
            tvJudulKlienRiwayat.setText(R.string.riwayat_klien_kosong);
            tvSkorAwalRiwayat.setText(R.string.placeholder_dash);
            tvSkorSekarangRiwayat.setText(R.string.placeholder_dash);
            tvDeltaRiwayat.setText(R.string.placeholder_dash);
            tvLevelRiwayat.setText(R.string.placeholder_dash);
            return;
        }
        double awal = klienAktif.getSkorTraumaAwal();
        double sekarang = klienAktif.getSkorPemulihan();
        double selisih = sekarang - awal;
        String tanda = selisih > 0 ? "+" : "";

        tvJudulKlienRiwayat.setText(getString(
                R.string.riwayat_klien_header,
                klienAktif.getKodeKlien(),
                klienAktif.getInisial()
        ));
        tvSkorAwalRiwayat.setText(getString(R.string.riwayat_format_awal, awal));
        tvSkorSekarangRiwayat.setText(getString(R.string.riwayat_format_sekarang, sekarang));
        tvDeltaRiwayat.setText(getString(R.string.riwayat_format_delta, tanda, selisih));
        tvLevelRiwayat.setText(String.valueOf(klienAktif.getLevelTerapi()));
    }

    private void perbaruiGayaTombolFilter() {
        int warnaAktif = ContextCompat.getColor(this, R.color.brand_primary);
        int warnaTeksAktif = ContextCompat.getColor(this, R.color.brand_on_primary);
        int warnaPermukaan = ContextCompat.getColor(this, R.color.bg_surface);
        int warnaTeksGelap = ContextCompat.getColor(this, R.color.text_primary);
        int warnaGaris = ContextCompat.getColor(this, R.color.border_subtle);

        if (filterHanyaKlienAktif) {
            btnFilterKlienAktif.setBackgroundTintList(ColorStateList.valueOf(warnaAktif));
            btnFilterKlienAktif.setTextColor(warnaTeksAktif);
            btnFilterKlienAktif.setStrokeWidth(0);

            btnFilterSemuaSesi.setBackgroundTintList(ColorStateList.valueOf(warnaPermukaan));
            btnFilterSemuaSesi.setTextColor(warnaTeksGelap);
            btnFilterSemuaSesi.setStrokeColor(ColorStateList.valueOf(warnaGaris));
            btnFilterSemuaSesi.setStrokeWidth(dpToPx(1));
        } else {
            btnFilterSemuaSesi.setBackgroundTintList(ColorStateList.valueOf(warnaAktif));
            btnFilterSemuaSesi.setTextColor(warnaTeksAktif);
            btnFilterSemuaSesi.setStrokeWidth(0);

            btnFilterKlienAktif.setBackgroundTintList(ColorStateList.valueOf(warnaPermukaan));
            btnFilterKlienAktif.setTextColor(warnaTeksGelap);
            btnFilterKlienAktif.setStrokeColor(ColorStateList.valueOf(warnaGaris));
            btnFilterKlienAktif.setStrokeWidth(dpToPx(1));
        }
    }

    private void renderDaftarRiwayat() {
        containerDaftarRiwayat.removeAllViews();

        ArrayList<CatatanSesi> tersaring = new ArrayList<>();
        if (filterHanyaKlienAktif && klienAktif != null) {
            String target = klienAktif.getKodeKlien();
            for (CatatanSesi sesi : semuaRiwayat) {
                if (sesi.getKodeKlien().equalsIgnoreCase(target)) {
                    tersaring.add(sesi);
                }
            }
        } else {
            tersaring.addAll(semuaRiwayat);
        }

        if (tersaring.isEmpty()) {
            tvStatusRiwayat.setText(R.string.riwayat_status_kosong);
            layoutKosongRiwayat.setVisibility(View.VISIBLE);
            if (filterHanyaKlienAktif && klienAktif != null) {
                tvPesanKosongRiwayat.setText(getString(
                        R.string.riwayat_pesan_kosong_klien,
                        klienAktif.getKodeKlien()
                ));
            } else {
                tvPesanKosongRiwayat.setText(R.string.riwayat_pesan_kosong_semua);
            }
            return;
        }

        layoutKosongRiwayat.setVisibility(View.GONE);
        tvStatusRiwayat.setText(getString(R.string.riwayat_status_jumlah, tersaring.size()));

        for (int i = tersaring.size() - 1; i >= 0; i--) {
            tambahkanBarisSesi(tersaring.get(i), i > 0);
        }
    }

    private void tambahkanBarisSesi(CatatanSesi sesi, boolean tampilPembatas) {
        LinearLayout baris = new LinearLayout(this);
        baris.setOrientation(LinearLayout.VERTICAL);
        baris.setPadding(0, dpToPx(10), 0, dpToPx(10));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView tvModul = new TextView(this);
        tvModul.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        tvModul.setText(getString(R.string.riwayat_baris_modul, sesi.getKodeModul(), sesi.getKodeKlien()));
        tvModul.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
        tvModul.setTextSize(14f);
        tvModul.setTypeface(tvModul.getTypeface(), Typeface.BOLD);
        header.addView(tvModul);

        TextView tvSkor = new TextView(this);
        tvSkor.setText(getString(R.string.riwayat_baris_skor, sesi.getSkorDidapat()));
        tvSkor.setTextColor(ContextCompat.getColor(this, R.color.brand_primary));
        tvSkor.setTextSize(14f);
        tvSkor.setTypeface(tvSkor.getTypeface(), Typeface.BOLD);
        header.addView(tvSkor);

        TextView tvKet = new TextView(this);
        tvKet.setText(sesi.getKeteranganAksi());
        tvKet.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
        tvKet.setTextSize(13f);
        tvKet.setPadding(0, dpToPx(2), 0, 0);

        baris.addView(header);
        baris.addView(tvKet);
        containerDaftarRiwayat.addView(baris);

        if (tampilPembatas) {
            View pembatas = new View(this);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dpToPx(1));
            pembatas.setLayoutParams(lp);
            pembatas.setBackgroundColor(ContextCompat.getColor(this, R.color.border_subtle));
            containerDaftarRiwayat.addView(pembatas);
        }
    }

    private void renderRingkasanKonselor() {
        if (daftarKlien.isEmpty()) {
            tvRataRataBST.setText(R.string.riwayat_rata_rata_kosong);
            tvKlienMinBST.setText(R.string.riwayat_min_default);
            tvKlienMaxBST.setText(R.string.riwayat_max_default);
            tvDaftarInorderBST.setText(R.string.placeholder_dash);
            return;
        }

        double rataRata = RekursiHelper.hitungRataRataSkorBST(bstKlien.getRoot());
        Klien minKlien = bstKlien.findMin();
        Klien maxKlien = bstKlien.findMax();

        tvRataRataBST.setText(getString(
                R.string.riwayat_rata_rata_format,
                daftarKlien.size(),
                rataRata
        ));
        String infoMin = (minKlien != null)
                ? getString(R.string.riwayat_node_skor, minKlien.getKodeKlien(), minKlien.getSkorPemulihan())
                : getString(R.string.placeholder_dash);
        String infoMax = (maxKlien != null)
                ? getString(R.string.riwayat_node_skor, maxKlien.getKodeKlien(), maxKlien.getSkorPemulihan())
                : getString(R.string.placeholder_dash);

        tvKlienMinBST.setText(getString(R.string.riwayat_min_format, infoMin));
        tvKlienMaxBST.setText(getString(R.string.riwayat_max_format, infoMax));
        tvDaftarInorderBST.setText(formatDaftarInorder());
    }

    private String formatDaftarInorder() {
        ArrayList<Klien> terurut = new ArrayList<>(daftarKlien);
        terurut.sort(Comparator.comparing(Klien::getKodeKlien));
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < terurut.size(); i++) {
            Klien k = terurut.get(i);
            sb.append(getString(
                    R.string.riwayat_baris_inorder,
                    k.getKodeKlien(),
                    k.getInisial(),
                    k.getSkorPemulihan(),
                    k.getLevelTerapi()
            ));
            if (i < terurut.size() - 1) {
                sb.append("\n");
            }
        }
        return sb.toString();
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}