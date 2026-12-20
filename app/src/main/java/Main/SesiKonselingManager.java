package Main;

import com.binasapa.app.model.CatatanSesi;
import com.binasapa.app.model.HasilRute;
import com.binasapa.app.model.Klien;
import com.binasapa.app.model.Konselor;
import com.binasapa.app.model.LatihanKognitif;
import com.binasapa.app.model.LokasiKampus;
import com.binasapa.app.model.ModulTerapi;
import com.binasapa.app.model.SimulasiPaparanSosial;
import com.binasapa.app.struktur.CustomBST;
import com.binasapa.app.struktur.CustomCircularList;
import com.binasapa.app.struktur.CustomLinkedList;
import com.binasapa.app.struktur.CustomQueue;
import com.binasapa.app.struktur.CustomStack;
import com.binasapa.app.struktur.RekursiHelper;
import com.binasapa.app.struktur.WeightedGraph;

import java.util.ArrayList;

public class SesiKonselingManager {

    public static final int KAPASITAS_ANTREAN = 25;
    public static final int KAPASITAS_ANTREAN_DEFAULT = KAPASITAS_ANTREAN;
    public static final int KAPASITAS_UNDO_DEFAULT = 30;
    public static final double BATAS_SKOR_PRIORITAS = 40.0;

    public static final class HasilAksi {
        private final boolean berhasil;
        private final String pesan;

        private HasilAksi(boolean berhasil, String pesan) {
            this.berhasil = berhasil;
            this.pesan = pesan;
        }

        public static HasilAksi sukses(String pesan) {
            return new HasilAksi(true, pesan);
        }

        public static HasilAksi gagal(String pesan) {
            return new HasilAksi(false, pesan);
        }

        public boolean isBerhasil() {
            return berhasil;
        }

        public String getPesan() {
            return pesan;
        }
    }

    public static final class HasilPenugasan {
        private final boolean berhasil;
        private final Klien klien;
        private final Konselor konselor;
        private final String pesan;

        private HasilPenugasan(boolean berhasil, Klien klien, Konselor konselor, String pesan) {
            this.berhasil = berhasil;
            this.klien = klien;
            this.konselor = konselor;
            this.pesan = pesan;
        }

        public static HasilPenugasan sukses(Klien klien, Konselor konselor, String pesan) {
            return new HasilPenugasan(true, klien, konselor, pesan);
        }

        public static HasilPenugasan gagal(String pesan) {
            return new HasilPenugasan(false, null, null, pesan);
        }

        public boolean isBerhasil() {
            return berhasil;
        }

        public Klien getKlien() {
            return klien;
        }

        public Konselor getKonselor() {
            return konselor;
        }

        public String getPesan() {
            return pesan;
        }
    }

    private static final class SnapshotUndo {
        private final String kodeKlien;
        private final int skorSebelumnya;
        private final String statusSebelumnya;

        private SnapshotUndo(String kodeKlien, int skorSebelumnya, String statusSebelumnya) {
            this.kodeKlien = kodeKlien;
            this.skorSebelumnya = skorSebelumnya;
            this.statusSebelumnya = statusSebelumnya;
        }
    }

    private static SesiKonselingManager instance;

    private CustomBST pohonKlien;
    private final CustomLinkedList daftarModul;
    private final CustomCircularList rotasiKonselor;
    private final CustomQueue antreanKonseling;
    private final CustomStack riwayatSesi;
    private final WeightedGraph petaKampus;

    private final ArrayList<Klien> daftarKlienAktif;
    private final ArrayList<ModulTerapi> daftarModulAktif;
    private final ArrayList<Konselor> daftarKonselorAktif;
    private final ArrayList<Klien> cerminAntrean;
    private final ArrayList<SnapshotUndo> jejakUndo;

    private Konselor konselorAktifTerakhir;
    private String infoLayananTerakhir;
    private int urutanLog;
    private boolean sudahTersinkron;

    private SesiKonselingManager() {
        this.pohonKlien = new CustomBST();
        this.daftarModul = new CustomLinkedList();
        this.rotasiKonselor = new CustomCircularList();
        this.antreanKonseling = new CustomQueue(KAPASITAS_ANTREAN);
        this.riwayatSesi = new CustomStack(KAPASITAS_UNDO_DEFAULT);
        this.petaKampus = new WeightedGraph();

        this.daftarKlienAktif = new ArrayList<>();
        this.daftarModulAktif = new ArrayList<>();
        this.daftarKonselorAktif = new ArrayList<>();
        this.cerminAntrean = new ArrayList<>();
        this.jejakUndo = new ArrayList<>();

        this.infoLayananTerakhir = "Belum ada sesi konseling yang dilayani.";
        this.urutanLog = 0;
        this.sudahTersinkron = false;

        this.petaKampus.muatPetaKampusDefault();
        muatModulDefault();
        muatKonselorDefault();
    }

    public static synchronized SesiKonselingManager getInstance() {
        if (instance == null) {
            instance = new SesiKonselingManager();
        }
        return instance;
    }

    public static synchronized void resetInstanceUntukUji() {
        instance = null;
    }

    public CustomQueue getAntreanKonseling() {
        return this.antreanKonseling;
    }

    public CustomCircularList getRotasiKonselor() {
        return this.rotasiKonselor;
    }

    public ArrayList<Klien> getCerminAntrean() {
        return this.cerminAntrean;
    }

    public String getInfoLayananTerakhir() {
        return this.infoLayananTerakhir;
    }

    public void setInfoLayananTerakhir(String infoLayananTerakhir) {
        if (infoLayananTerakhir == null || infoLayananTerakhir.trim().isEmpty()) {
            this.infoLayananTerakhir = "Belum ada sesi konseling yang dilayani.";
            return;
        }
        this.infoLayananTerakhir = infoLayananTerakhir.trim();
    }

    public void sinkronkanDataKlien(Klien[] daftarKlien) {
        this.pohonKlien = new CustomBST();
        this.daftarKlienAktif.clear();
        this.antreanKonseling.clear();
        this.cerminAntrean.clear();

        if (daftarKlien != null) {
            for (Klien klien : daftarKlien) {
                if (klien == null || klien.getKodeKlien() == null || klien.getKodeKlien().trim().isEmpty()) {
                    continue;
                }
                if (cariKlienDiDaftar(klien.getKodeKlien()) != null) {
                    continue;
                }
                this.pohonKlien.insert(klien);
                this.daftarKlienAktif.add(klien);

                if ("Menunggu Antrean".equalsIgnoreCase(klien.getStatusSesi())
                        && !this.antreanKonseling.isFull()) {
                    this.antreanKonseling.enqueue(klien);
                    this.cerminAntrean.add(klien);
                }
            }
        }
        this.sudahTersinkron = true;
    }

    public boolean isSudahTersinkron() {
        return sudahTersinkron;
    }

    public boolean tambahKlien(Klien klien) {
        if (klien == null || klien.getKodeKlien() == null || klien.getKodeKlien().trim().isEmpty()) {
            return false;
        }
        if (cariKlienDiDaftar(klien.getKodeKlien()) != null) {
            return false;
        }
        this.pohonKlien.insert(klien);
        this.daftarKlienAktif.add(klien);
        return true;
    }

    public Klien cariKlien(String kodeKlien) {
        if (kodeKlien == null || kodeKlien.trim().isEmpty()) {
            return null;
        }
        return this.pohonKlien.search(kodeKlien.trim());
    }

    public Klien[] getDaftarKlien() {
        return this.daftarKlienAktif.toArray(new Klien[0]);
    }

    public int getJumlahKlien() {
        return this.daftarKlienAktif.size();
    }

    public double hitungRataRataSkorPemulihan() {
        return RekursiHelper.hitungRataRataSkor(kumpulkanArraySkor());
    }

    public int hitungJumlahKlienPrioritas() {
        return hitungJumlahKlienPrioritas(BATAS_SKOR_PRIORITAS);
    }

    public int hitungJumlahKlienPrioritas(double batasMaksimalSkor) {
        return RekursiHelper.hitungJumlahPrioritasRekursif(kumpulkanArraySkor(), batasMaksimalSkor);
    }

    public ModulTerapi[] getDaftarModul() {
        return this.daftarModulAktif.toArray(new ModulTerapi[0]);
    }

    public ModulTerapi cariModul(String kodeModul) {
        if (kodeModul == null || kodeModul.trim().isEmpty()) {
            return null;
        }
        String target = kodeModul.trim();
        for (ModulTerapi modul : this.daftarModulAktif) {
            if (modul.getKodeModul().equalsIgnoreCase(target)) {
                return modul;
            }
        }
        return null;
    }

    public boolean tambahKonselor(Konselor konselor) {
        if (konselor == null || konselor.getIdKonselor() == null || konselor.getIdKonselor().trim().isEmpty()) {
            return false;
        }
        for (Konselor ada : this.daftarKonselorAktif) {
            if (ada.getIdKonselor().equalsIgnoreCase(konselor.getIdKonselor().trim())) {
                return false;
            }
        }
        this.rotasiKonselor.insertKonselor(konselor);
        this.daftarKonselorAktif.add(konselor);
        return true;
    }

    public boolean hapusKonselor(String idKonselor) {
        if (idKonselor == null || idKonselor.trim().isEmpty()) {
            return false;
        }
        String target = idKonselor.trim();
        int indeksHapus = -1;
        for (int i = 0; i < this.daftarKonselorAktif.size(); i++) {
            if (this.daftarKonselorAktif.get(i).getIdKonselor().equalsIgnoreCase(target)) {
                indeksHapus = i;
                break;
            }
        }
        if (indeksHapus == -1) {
            return false;
        }
        this.rotasiKonselor.hapusKonselor(target);
        Konselor terhapus = this.daftarKonselorAktif.remove(indeksHapus);
        if (this.konselorAktifTerakhir != null
                && this.konselorAktifTerakhir.getIdKonselor().equalsIgnoreCase(terhapus.getIdKonselor())) {
            this.konselorAktifTerakhir = null;
        }
        return true;
    }

    public Konselor[] getDaftarKonselor() {
        return this.daftarKonselorAktif.toArray(new Konselor[0]);
    }

    public Konselor getKonselorAktifTerakhir() {
        return this.konselorAktifTerakhir;
    }

    public Konselor putarKonselorBerikutnya() {
        if (this.daftarKonselorAktif.isEmpty()) {
            return null;
        }
        Konselor bertugas = this.rotasiKonselor.putarGiliranBerikutnya();
        if (bertugas != null) {
            this.konselorAktifTerakhir = bertugas;
        }
        return bertugas;
    }

    public HasilAksi daftarAntreanKonseling(String kodeKlien) {
        if (kodeKlien == null || kodeKlien.trim().isEmpty()) {
            return HasilAksi.gagal("Masukkan kode klien terlebih dahulu.");
        }
        String kodeBersih = kodeKlien.trim();
        Klien klien = cariKlien(kodeBersih);
        if (klien == null) {
            return HasilAksi.gagal("Kode klien " + kodeBersih + " tidak ditemukan.");
        }
        if (apakahDalamAntrean(klien.getKodeKlien())) {
            return HasilAksi.gagal("Klien " + klien.getKodeKlien() + " sudah berada dalam antrean konseling.");
        }
        if (this.antreanKonseling.isFull()) {
            return HasilAksi.gagal("Antrean konseling sedang penuh. Layani sesi yang berjalan terlebih dahulu.");
        }

        this.antreanKonseling.enqueue(klien);
        this.cerminAntrean.add(klien);
        klien.setStatusSesi("Menunggu Antrean");

        return HasilAksi.sukses(
                "Klien " + klien.getKodeKlien() + " terdaftar di antrean nomor " + this.cerminAntrean.size() + "."
        );
    }

    public HasilPenugasan layaniAntreanBerikutnya() {
        if (this.antreanKonseling.isEmpty()) {
            return HasilPenugasan.gagal("Belum ada klien dalam antrean konseling saat ini.");
        }
        if (this.daftarKonselorAktif.isEmpty()) {
            return HasilPenugasan.gagal("Belum ada konselor yang tersedia untuk menerima sesi.");
        }

        Konselor konselor = this.rotasiKonselor.putarGiliranBerikutnya();
        if (konselor == null) {
            return HasilPenugasan.gagal("Jadwal rotasi konselor belum tersedia.");
        }

        Klien klien = this.antreanKonseling.dequeue();
        if (klien == null) {
            return HasilPenugasan.gagal("Antrean konseling kosong.");
        }

        hapusDariCerminAntrean(klien.getKodeKlien());
        klien.setStatusSesi("Aktif");
        konselor.setJumlahDitangani(konselor.getJumlahDitangani() + 1);
        this.konselorAktifTerakhir = konselor;

        String ringkasan = "Sesi " + klien.getKodeKlien() + " (" + klien.getInisial()
                + ") ditangani oleh " + konselor.getNama() + ".";
        this.infoLayananTerakhir = ringkasan;

        return HasilPenugasan.sukses(klien, konselor, ringkasan);
    }

    public int getJumlahAntrean() {
        return this.cerminAntrean.size();
    }

    public boolean isAntreanKosong() {
        return this.antreanKonseling.isEmpty();
    }

    public String[] getDaftarKodeAntrean() {
        String[] hasil = new String[this.cerminAntrean.size()];
        for (int i = 0; i < this.cerminAntrean.size(); i++) {
            hasil[i] = this.cerminAntrean.get(i).getKodeKlien();
        }
        return hasil;
    }

    public HasilAksi catatSesiLatihan(String kodeKlien, String kodeModul, int skorInput) {
        if (kodeKlien == null || kodeKlien.trim().isEmpty()) {
            return HasilAksi.gagal("Pilih klien terlebih dahulu sebelum menyimpan latihan.");
        }
        if (kodeModul == null || kodeModul.trim().isEmpty()) {
            return HasilAksi.gagal("Pilih modul latihan terlebih dahulu.");
        }
        if (skorInput < 0 || skorInput > 100) {
            return HasilAksi.gagal("Skor latihan harus berada di rentang 0 sampai 100.");
        }

        Klien klien = cariKlien(kodeKlien);
        if (klien == null) {
            return HasilAksi.gagal("Data klien " + kodeKlien.trim() + " tidak ditemukan.");
        }

        ModulTerapi modul = cariModul(kodeModul);
        if (modul == null) {
            return HasilAksi.gagal("Modul latihan " + kodeModul.trim() + " tidak ditemukan.");
        }

        if (this.riwayatSesi.isFull()) {
            return HasilAksi.gagal("Riwayat pembatalan sesi penuh. Bersihkan riwayat sesi terlebih dahulu.");
        }

        double skorSebelumnyaRaw = klien.getSkorPemulihan();
        int skorSebelumnya = (int) Math.round(skorSebelumnyaRaw);
        String statusSebelumnya = klien.getStatusSesi();

        double skorTerhitung = Math.max(0.0, Math.min(100.0, modul.hitungSkorPemulihan(skorInput)));
        int skorBaru = (int) Math.round(skorTerhitung);

        klien.setSkorPemulihan(skorBaru);
        klien.setStatusSesi(tentukanStatusDariSkor(skorBaru));

        this.urutanLog++;
        String idLog = formatIdLog(this.urutanLog);
        String keterangan = "Latihan " + modul.getNamaModul() + " (skor " + skorSebelumnya + " -> " + skorBaru + ")";
        CatatanSesi catatan = new CatatanSesi(
                idLog,
                klien.getKodeKlien(),
                modul.getKodeModul(),
                skorTerhitung,
                skorSebelumnyaRaw,
                keterangan
        );

        this.riwayatSesi.push(catatan);
        this.jejakUndo.add(new SnapshotUndo(klien.getKodeKlien(), skorSebelumnya, statusSebelumnya));

        return HasilAksi.sukses(
                "Latihan tersimpan (" + idLog + "). Skor pemulihan " + klien.getKodeKlien() + " menjadi " + skorBaru + "."
        );
    }

    public HasilAksi batalkanSesiTerakhir() {
        if (this.riwayatSesi.isEmpty()) {
            return HasilAksi.gagal("Belum ada catatan latihan yang bisa dibatalkan.");
        }

        CatatanSesi dibatalkan = this.riwayatSesi.pop();
        if (dibatalkan == null) {
            return HasilAksi.gagal("Catatan sesi terakhir tidak tersedia.");
        }

        if (!this.jejakUndo.isEmpty()) {
            SnapshotUndo snapshot = this.jejakUndo.remove(this.jejakUndo.size() - 1);
            Klien klien = cariKlien(snapshot.kodeKlien);
            if (klien != null) {
                klien.setSkorPemulihan(snapshot.skorSebelumnya);
                klien.setStatusSesi(snapshot.statusSebelumnya);
            }
        }

        return HasilAksi.sukses(
                "Catatan " + dibatalkan.getIdLog() + " dibatalkan. Skor dan status klien dikembalikan."
        );
    }

    public CatatanSesi lihatSesiTerakhir() {
        if (this.riwayatSesi.isEmpty()) {
            return null;
        }
        return this.riwayatSesi.peek();
    }

    public boolean adaRiwayatUndo() {
        return !this.riwayatSesi.isEmpty();
    }

    public void bersihkanRiwayatUndo() {
        this.riwayatSesi.clear();
        this.jejakUndo.clear();
    }

    public LokasiKampus[] getDaftarLokasiAwal() {
        return LokasiKampus.daftarTitikAwal();
    }

    public LokasiKampus[] getDaftarLokasiDapatDitandaiRawan() {
        return LokasiKampus.daftarDapatDitandaiRawan();
    }

    public boolean setTitikRawan(String kodeSimpul, boolean statusRawan) {
        return this.petaKampus.setSimpulRawan(kodeSimpul, statusRawan);
    }

    public boolean isTitikRawan(String kodeSimpul) {
        return this.petaKampus.isSimpulRawan(kodeSimpul);
    }

    public String[] getDaftarTitikRawan() {
        return this.petaKampus.getDaftarSimpulRawan();
    }

    public void resetTitikRawanDefault() {
        this.petaKampus.terapkanStatusRawanDefault();
    }

    public void bersihkanSemuaTitikRawan() {
        this.petaKampus.resetSemuaSimpulRawan();
    }

    public HasilRute cariRuteAmanKeKonseling(String kodeAsal) {
        return this.petaKampus.dijkstraRuteAmanDetail(kodeAsal, LokasiKampus.KODE_TUJUAN_KONSELING);
    }

    public HasilRute cariRuteAman(String kodeAsal, String kodeTujuan) {
        return this.petaKampus.dijkstraRuteAmanDetail(kodeAsal, kodeTujuan);
    }

    public String[] getSimpulAmanTerjangkau(String kodeAsal) {
        return RekursiHelper.telusuriSimpulAmanTerjangkau(this.petaKampus, kodeAsal);
    }

    public int getJumlahSimpulAmanTerjangkau(String kodeAsal) {
        return RekursiHelper.hitungSimpulAmanTerjangkau(this.petaKampus, kodeAsal);
    }

    public boolean isKonselingTerjangkau(String kodeAsal) {
        return RekursiHelper.apakahKonselingTerjangkau(this.petaKampus, kodeAsal);
    }

    public WeightedGraph getPetaKampus() {
        return this.petaKampus;
    }

    private void muatModulDefault() {
        ModulTerapi[] modulBawaan = new ModulTerapi[]{
                new LatihanKognitif(
                        "CBT-01",
                        "Napas Tenang 4-4-4",
                        1,
                        "Latihan pernapasan teratur 15 detik untuk menurunkan ketegangan tubuh saat cemas.",
                        "Pernapasan Kotak 4-4-4"
                ),
                new LatihanKognitif(
                        "CBT-02",
                        "Jeda Pikiran Negatif",
                        2,
                        "Mengenali pikiran menyalahkan diri dan menggantinya dengan penilaian yang lebih seimbang.",
                        "Grounding 5-4-3-2-1"
                ),
                new LatihanKognitif(
                        "CBT-03",
                        "Jurnal Fakta dan Perasaan",
                        3,
                        "Memisahkan kejadian nyata dari asumsi sosial yang memicu rasa takut berlebih.",
                        "Relaksasi Otot Progresif"
                ),
                new SimulasiPaparanSosial(
                        "EXP-01",
                        "Menyapa Teman Dekat",
                        2,
                        "Latihan membuka obrolan singkat dengan satu orang yang sudah dipercaya.",
                        "Menyapa satu teman di lorong kampus dan menanyakan kabar selama 1 menit"
                ),
                new SimulasiPaparanSosial(
                        "EXP-02",
                        "Bertanya di Kelas Kecil",
                        4,
                        "Simulasi menyampaikan satu pertanyaan singkat pada sesi diskusi kelompok.",
                        "Mengangkat tangan dan mengajukan satu pertanyaan pada diskusi kelompok kecil"
                ),
                new SimulasiPaparanSosial(
                        "EXP-03",
                        "Menolak dengan Asertif",
                        5,
                        "Latihan menetapkan batas pribadi secara tenang saat menghadapi komentar tidak nyaman.",
                        "Menyatakan ketidaknyamanan dengan kalimat tegas dan tenang saat mendapat candaan berlebihan"
                )
        };

        for (ModulTerapi modul : modulBawaan) {
            this.daftarModul.insertBelakang(modul);
            this.daftarModulAktif.add(modul);
        }
    }

    private void muatKonselorDefault() {
        tambahKonselor(new Konselor("KSL-01", "Nadya Pratama, M.Psi.", "Psikolog", 0));
        tambahKonselor(new Konselor("KSL-02", "Raka Mahendra", "Peer Counselor", 0));
        tambahKonselor(new Konselor("KSL-03", "Siti Rahmawati", "Peer Counselor", 0));
    }

    private Klien cariKlienDiDaftar(String kodeKlien) {
        if (kodeKlien == null) {
            return null;
        }
        String target = kodeKlien.trim();
        for (Klien klien : this.daftarKlienAktif) {
            if (klien.getKodeKlien().equalsIgnoreCase(target)) {
                return klien;
            }
        }
        return null;
    }

    private double[] kumpulkanArraySkor() {
        double[] daftarSkor = new double[this.daftarKlienAktif.size()];
        for (int i = 0; i < this.daftarKlienAktif.size(); i++) {
            daftarSkor[i] = this.daftarKlienAktif.get(i).getSkorPemulihan();
        }
        return daftarSkor;
    }

    private boolean apakahDalamAntrean(String kodeKlien) {
        for (Klien item : this.cerminAntrean) {
            if (item.getKodeKlien().equalsIgnoreCase(kodeKlien)) {
                return true;
            }
        }
        return false;
    }

    private void hapusDariCerminAntrean(String kodeKlien) {
        for (int i = 0; i < this.cerminAntrean.size(); i++) {
            if (this.cerminAntrean.get(i).getKodeKlien().equalsIgnoreCase(kodeKlien)) {
                this.cerminAntrean.remove(i);
                return;
            }
        }
    }

    private String tentukanStatusDariSkor(int skor) {
        if (skor >= 80) {
            return "Mandiri";
        }
        if (skor <= 40) {
            return "Prioritas Tinggi";
        }
        return "Aktif";
    }

    private String formatIdLog(int nomor) {
        if (nomor < 10) {
            return "LOG-00" + nomor;
        }
        if (nomor < 100) {
            return "LOG-0" + nomor;
        }
        return "LOG-" + nomor;
    }
}