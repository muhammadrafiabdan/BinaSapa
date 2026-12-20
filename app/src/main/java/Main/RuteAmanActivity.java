package Main;

import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.binasapa.app.R;
import com.binasapa.app.struktur.RekursiHelper;
import com.binasapa.app.struktur.WeightedGraph;
import com.google.android.material.button.MaterialButton;

public class RuteAmanActivity extends AppCompatActivity {

    private static final String SIMPUL_S1 = "S1_Gerbang_Utama";
    private static final String SIMPUL_S2 = "S2_Lobby_Gedung_A";
    private static final String SIMPUL_S3 = "S3_Lorong_Parkir";
    private static final String SIMPUL_S4 = "S4_Taman_Tengah";
    private static final String SIMPUL_S5 = "S5_Kantin_Belakang";
    private static final String SIMPUL_S6 = "S6_Perpustakaan";
    private static final String SIMPUL_S7 = "S7_Pos_Keamanan_Kampus";
    private static final String SIMPUL_TUJUAN = "S8_Ruang_Konseling_BinaSapa";

    private static final String[] kodeLokasiAsal = {
            SIMPUL_S1, SIMPUL_S2, SIMPUL_S3, SIMPUL_S4, SIMPUL_S5, SIMPUL_S6, SIMPUL_S7
    };

    private static final String[][] PETA_SIMPUL_4X4 = {
            {SIMPUL_S1, null, SIMPUL_S2, null},
            {SIMPUL_S3, null, SIMPUL_S5, SIMPUL_S4},
            {SIMPUL_S7, null, null, SIMPUL_S6},
            {null, SIMPUL_TUJUAN, null, null}
    };

    private MaterialButton btnKembaliRute;
    private MaterialButton btnSimulasiRawanS5;
    private MaterialButton btnResetPeta;
    private Spinner spLokasiAsal;
    private LinearLayout containerGridPeta;
    private TextView tvInfoFloodFill;
    private TextView tvTotalJarakMeter;
    private TextView tvUrutanJalurAman;

    private WeightedGraph grafKampus;
    private TextView[][] selViewGrid;
    private int[][] statusGrid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_rute);

        inisialisasiView();
        bangunGrafKampus();
        siapkanSpinner();
        bangunGridPeta4x4();
        pasangListener();
        cariDanTampilkanJalur();
    }

    private void inisialisasiView() {
        btnKembaliRute = findViewById(R.id.btnKembaliRute);
        btnSimulasiRawanS5 = findViewById(R.id.btnSimulasiRawanS5);
        btnResetPeta = findViewById(R.id.btnResetPeta);
        spLokasiAsal = findViewById(R.id.spLokasiAsal);
        containerGridPeta = findViewById(R.id.containerGridPeta);
        tvInfoFloodFill = findViewById(R.id.tvInfoFloodFill);
        tvTotalJarakMeter = findViewById(R.id.tvTotalJarakMeter);
        tvUrutanJalurAman = findViewById(R.id.tvUrutanJalurAman);

        selViewGrid = new TextView[4][4];
        statusGrid = new int[4][4];
    }

    private void bangunGrafKampus() {
        grafKampus = new WeightedGraph();
        for (String simpul : kodeLokasiAsal) {
            grafKampus.tambahSimpul(simpul, false);
        }
        grafKampus.tambahSimpul(SIMPUL_TUJUAN, false);

        grafKampus.tambahSisi(SIMPUL_S1, SIMPUL_S2, 60, false);
        grafKampus.tambahSisi(SIMPUL_S1, SIMPUL_S3, 50, false);
        grafKampus.tambahSisi(SIMPUL_S2, SIMPUL_S4, 45, false);
        grafKampus.tambahSisi(SIMPUL_S2, SIMPUL_S6, 70, false);
        grafKampus.tambahSisi(SIMPUL_S3, SIMPUL_S5, 40, false);
        grafKampus.tambahSisi(SIMPUL_S3, SIMPUL_S7, 65, false);
        grafKampus.tambahSisi(SIMPUL_S4, SIMPUL_S5, 55, false);
        grafKampus.tambahSisi(SIMPUL_S4, SIMPUL_S6, 50, false);
        grafKampus.tambahSisi(SIMPUL_S5, SIMPUL_TUJUAN, 45, false);
        grafKampus.tambahSisi(SIMPUL_S6, SIMPUL_TUJUAN, 80, false);
        grafKampus.tambahSisi(SIMPUL_S7, SIMPUL_TUJUAN, 75, false);
        grafKampus.tambahSisi(SIMPUL_S7, SIMPUL_S4, 60, false);
    }

    private void siapkanSpinner() {
        String[] label = new String[kodeLokasiAsal.length];
        for (int i = 0; i < kodeLokasiAsal.length; i++) {
            label[i] = formatNamaLokasi(kodeLokasiAsal[i]);
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                label
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spLokasiAsal.setAdapter(adapter);
    }

    private void bangunGridPeta4x4() {
        containerGridPeta.removeAllViews();
        int jarak = dpToPx(5);
        int paddingH = dpToPx(6);
        Typeface fontRingan = Typeface.create("sans-serif-light", Typeface.NORMAL);

        for (int r = 0; r < 4; r++) {
            LinearLayout baris = new LinearLayout(this);
            baris.setOrientation(LinearLayout.HORIZONTAL);
            baris.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));

            for (int c = 0; c < 4; c++) {
                TextView sel = new TextView(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dpToPx(56), 1f);
                lp.setMargins(jarak, jarak, jarak, jarak);
                sel.setLayoutParams(lp);
                sel.setGravity(Gravity.CENTER);
                sel.setPadding(paddingH, 0, paddingH, 0);
                sel.setTypeface(fontRingan);
                sel.setTextSize(11.5f);
                sel.setMaxLines(2);

                final int rr = r;
                final int cc = c;
                sel.setOnClickListener(v -> onSelGridDiklik(rr, cc));

                baris.addView(sel);
                selViewGrid[r][c] = sel;
            }
            containerGridPeta.addView(baris);
        }

        perbaruiTampilanGrid();
    }

    private void pasangListener() {
        btnKembaliRute.setOnClickListener(v -> finish());

        spLokasiAsal.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                cariDanTampilkanJalur();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        btnSimulasiRawanS5.setOnClickListener(v -> tandaiRawanViaFloodFill(1, 2));

        btnResetPeta.setOnClickListener(v -> {
            for (int r = 0; r < 4; r++) {
                for (int c = 0; c < 4; c++) {
                    statusGrid[r][c] = 0;
                    String namaSimpul = PETA_SIMPUL_4X4[r][c];
                    if (namaSimpul != null) {
                        grafKampus.setSimpulRawan(namaSimpul, false);
                    }
                }
            }
            tvInfoFloodFill.setText(R.string.rute_info_aman_semua);
            perbaruiTampilanGrid();
            cariDanTampilkanJalur();
        });
    }

    private void onSelGridDiklik(int r, int c) {
        String simpul = PETA_SIMPUL_4X4[r][c];
        if (simpul == null) {
            return;
        }
        if (simpul.equals(SIMPUL_TUJUAN)) {
            Toast.makeText(this, "Ruang Konseling adalah tujuan akhirmu.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (grafKampus.isSimpulRawan(simpul)) {
            statusGrid[r][c] = 0;
            grafKampus.setSimpulRawan(simpul, false);
            tvInfoFloodFill.setText(getString(R.string.rute_info_pulih, formatNamaLokasi(simpul)));
            perbaruiTampilanGrid();
            cariDanTampilkanJalur();
        } else {
            tandaiRawanViaFloodFill(r, c);
        }
    }

    private void tandaiRawanViaFloodFill(int rAwal, int cAwal) {
        statusGrid[rAwal][cAwal] = 1;
        int luas = RekursiHelper.floodFillZonaRawan(statusGrid, rAwal, cAwal);
        if (luas == 0) {
            statusGrid[rAwal][cAwal] = 2;
            luas = 1;
        }

        int jumlahSimpulRawan = 0;
        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                String nama = PETA_SIMPUL_4X4[r][c];
                if (nama == null || nama.equals(SIMPUL_TUJUAN)) {
                    continue;
                }
                if (statusGrid[r][c] == 2 || statusGrid[r][c] == 1) {
                    grafKampus.setSimpulRawan(nama, true);
                    jumlahSimpulRawan++;
                }
            }
        }

        String namaTitik = PETA_SIMPUL_4X4[rAwal][cAwal];
        tvInfoFloodFill.setText(getString(
                R.string.rute_info_flood_fill,
                luas,
                formatNamaLokasi(namaTitik),
                jumlahSimpulRawan
        ));
        perbaruiTampilanGrid();
        cariDanTampilkanJalur();
    }

    private void perbaruiTampilanGrid() {
        int bgTujuan = ContextCompat.getColor(this, R.color.primary);
        int teksTujuan = ContextCompat.getColor(this, R.color.on_primary);
        int bgRawan = ContextCompat.getColor(this, R.color.error_tint_10);
        int teksRawan = ContextCompat.getColor(this, R.color.error);
        int bgAman = ContextCompat.getColor(this, R.color.secondary_tint_10);
        int teksAman = ContextCompat.getColor(this, R.color.secondary);

        for (int r = 0; r < 4; r++) {
            for (int c = 0; c < 4; c++) {
                TextView sel = selViewGrid[r][c];
                String simpul = PETA_SIMPUL_4X4[r][c];
                if (simpul == null) {
                    sel.setVisibility(View.INVISIBLE);
                    sel.setClickable(false);
                } else if (simpul.equals(SIMPUL_TUJUAN)) {
                    sel.setVisibility(View.VISIBLE);
                    sel.setClickable(true);
                    sel.setBackground(buatKapsulSel(bgTujuan));
                    sel.setText(R.string.rute_sel_tujuan);
                    sel.setTextColor(teksTujuan);
                    sel.setContentDescription(getString(R.string.rute_cd_tujuan));
                } else {
                    sel.setVisibility(View.VISIBLE);
                    sel.setClickable(true);
                    String namaPendek = formatNamaPendek(simpul);
                    boolean rawan = grafKampus.isSimpulRawan(simpul);
                    if (rawan) {
                        sel.setBackground(buatKapsulSel(bgRawan));
                        sel.setText(getString(R.string.rute_sel_rawan, namaPendek));
                        sel.setTextColor(teksRawan);
                        sel.setContentDescription(getString(R.string.rute_cd_rawan, formatNamaLokasi(simpul)));
                    } else {
                        sel.setBackground(buatKapsulSel(bgAman));
                        sel.setText(getString(R.string.rute_sel_aman, namaPendek));
                        sel.setTextColor(teksAman);
                        sel.setContentDescription(getString(R.string.rute_cd_aman, formatNamaLokasi(simpul)));
                    }
                }
            }
        }
    }

    private GradientDrawable buatKapsulSel(int warnaLatar) {
        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(dpToPx(20));
        bg.setColor(warnaLatar);
        return bg;
    }

    private void cariDanTampilkanJalur() {
        int posisi = spLokasiAsal.getSelectedItemPosition();
        if (posisi < 0 || posisi >= kodeLokasiAsal.length) {
            Toast.makeText(this, "Pilih lokasimu saat ini terlebih dahulu.", Toast.LENGTH_SHORT).show();
            return;
        }

        String simpulAsal = kodeLokasiAsal[posisi];
        String hasilRute = grafKampus.dijkstraRuteAman(simpulAsal, SIMPUL_TUJUAN);

        if (hasilRute == null
                || hasilRute.contains("Tidak ditemukan rute aman")
                || hasilRute.contains("sedang berstatus RAWAN")) {
            tvTotalJarakMeter.setText(R.string.rute_status_terblokir);
            tvUrutanJalurAman.setText(getString(R.string.rute_tidak_ditemukan));
            return;
        }

        String penandaJarak = "Total Jarak Tempuh: ";
        int indeksJarak = hasilRute.indexOf(penandaJarak);
        if (indeksJarak != -1) {
            String teksJarak = hasilRute.substring(indeksJarak + penandaJarak.length()).trim();
            String teksJalur = hasilRute.substring(0, indeksJarak).trim();
            tvTotalJarakMeter.setText(teksJarak);
            tvUrutanJalurAman.setText(bersihkanTeksJalur(teksJalur));
        } else {
            tvTotalJarakMeter.setText(R.string.rute_jarak_nol);
            tvUrutanJalurAman.setText(bersihkanTeksJalur(hasilRute));
        }
    }

    private String bersihkanTeksJalur(String teks) {
        if (teks == null) {
            return getString(R.string.placeholder_dash);
        }
        return teks.replaceAll("S\\d+_", "")
                .replace("_", " ")
                .replace("->", "→");
    }

    private String formatNamaLokasi(String kodeSimpul) {
        if (kodeSimpul == null) {
            return getString(R.string.placeholder_dash);
        }
        return kodeSimpul.replaceAll("^S\\d+_", "").replace("_", " ");
    }

    private String formatNamaPendek(String kodeSimpul) {
        if (SIMPUL_S1.equals(kodeSimpul)) {
            return "Gerbang";
        }
        if (SIMPUL_S2.equals(kodeSimpul)) {
            return "Lobby A";
        }
        if (SIMPUL_S3.equals(kodeSimpul)) {
            return "Parkir";
        }
        if (SIMPUL_S4.equals(kodeSimpul)) {
            return "Taman";
        }
        if (SIMPUL_S5.equals(kodeSimpul)) {
            return "Kantin";
        }
        if (SIMPUL_S6.equals(kodeSimpul)) {
            return "Perpus";
        }
        if (SIMPUL_S7.equals(kodeSimpul)) {
            return "Pos Jaga";
        }
        return formatNamaLokasi(kodeSimpul);
    }

    private int dpToPx(int dp) {
        return Math.round(dp * getResources().getDisplayMetrics().density);
    }
}