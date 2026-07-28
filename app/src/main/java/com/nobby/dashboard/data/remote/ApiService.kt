package com.nobby.dashboard.data.remote

import androidx.compose.ui.platform.LocalContext
import com.google.gson.annotations.SerializedName
import com.nobby.dashboard.data.pref.AuthPref
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

// ===================
// RESPON LOGIN
// ===================
data class LoginResponse(
    val status: String,
    val message: String,

    @SerializedName("can_broadcast")
    val canBroadcast: String,

    @SerializedName("aktif_broadcast")
    val aktifBroadcast: String,

    @SerializedName("departemen")
    val departemen: String,

    @SerializedName("kode_cabang")
    val kode_cabang: String
)


// ===================
// MENU DASHBOARD
// ===================
data class DashboardMenuResponse(
    val divisions: List<Division>
)

data class Division(
    @SerializedName("title")
    val name: String,
    val menus: List<MenuItem>
)

data class MenuItem(
    val title: String,
    val url: String
)

data class CountKaryawanResponse(
    val status: String,
    @SerializedName("total_karyawan_aktif")
    val total: Int
)

data class TrackRecordResponse(
    val status: String,
    val nik: String?,
    val data: TrackRecordData?
)

data class TrackRecordData(
    val misconducts: Int,
    val accomplishment: Int,
    val sertifikat: Int,
    val assesments: Int
)

data class KaryawanResponse(
    val status: String,
    val data: Karyawan? = null,
    val message: String? = null
)

data class Karyawan(
    val kode_cabang: String?,
    val nama_cabang: String?,
    val nik: String,
    val nama: String,
    val tgl_gabung: String?,
    val tgl_pisah: String?,
    val ket_pisah: String?,
    val departemen: String?,
    val nama_departemen: String?,
    val level: String?,
    val nama_level: String?,
    val level_detail: String?,
    val jabatan1: String?,
    val jabatan2: String?,
    val atasan: String?,
    val nama_atasan: String?,
    val kelamin: String?,
    val status: String?,
    val marital: String?,
    val pendidikan: String?,
    val tempat_lahir: String?,
    val tgl_lahir: String?,
    val alamat: String?,
    val provinsi: String?,
    val telp1: String?,
    val telp2: String?,
    val email: String?,
    val emailslip: String?,
    val ktp: String?,
    val kk: String?,
    val rekening: String?,
    val atas_nama: String?,
    val kode_bank: String?,
    val foto_ktp: String?,
    val foto_diri: String?,
    val jenis_kontrak: String?,
    val kontrakke: String?,
    val tgl_awal: String?,
    val tgl_akhir: String?,
    val deskripsi: String?,
    val refnik: String?,
    val aktif: String?,
    val tgl_nonaktif: String?,
    val tgl_input: String?,
    val user_update: String?,
    val tgl_update: String?,
    val koordinat_alamat: String?
)

data class CalendarNote(
    val id: String,
    val nik: String,
    val event_date: String,
    val note: String
)

data class CalendarResponse(
    val status: String,
    val data: List<CalendarNote>
)

data class MisconductResponse(
    val status: String,
    val data: List<MisconductItem>
)

data class MisconductItem(
    val tanggal: String,
    val cabang: String,
    val departemen: String,
    val level: String,
    val kronologi: String,
    val potensi_kerugian: String,
    val sanksi: String,
    val pertanggungjawaban: String,
    val path_file: String?,
    val user_update: String,
    val tgl_update: String
)

data class AccomplishmentItem(
    val tanggal: String,
    val cabang: String,
    val departemen: String,
    val level: String,
    val kronologi: String,
    val reward: String,
    val path_file: String?,
    val user_update: String,
    val tgl_update: String
)

data class AccomplishmentResponse(
    val status: String,
    val data: List<AccomplishmentItem>
)

data class SertifikatItem(
    val tgl_sertifikat: String,
    val deskripsi: String,
    val gambar: String?,
    val user_update: String,
    val tgl_update: String
)

data class SertifikatResponse(
    val status: String,
    val data: List<SertifikatItem>
)

data class AssessmentItem(
    val tgl_input: String,
    val cabang: String,
    val level: String,
    val judul: String,
    val nilai: String,
    val user_update: String,
    val tgl_update: String
)

data class AssessmentResponse(
    val status: String,
    val data: List<AssessmentItem>
)

data class ChatMessage(
    val id: String,
    val text: String?,
    val imageUrl: String?,
    val fileName: String?,
    val isMe: Boolean,
    val time: String
)

data class ChatHeaderResponse(
    val status: String,
    val total: Int,
    val data: List<ChatHeaderItem>
)

data class ChatHeaderItem(
    @SerializedName("kode_chat")
    val id: String,

    @SerializedName("judul")
    val name: String,

    @SerializedName("last_message")
    val lastMessage: String?,

    @SerializedName("last_time")
    val time: String?,

    @SerializedName("jml")
    val totalMessage: Int
)


data class ChatItem(
    val id: String,
    val name: String,
    val lastMessage: String,
    val time: String,
    val online: Boolean = false
)

data class ChatDetail(
    val id: String,
    val kode_chat: String,
    val kode_chat_detail: String,
    val tgl_detail: String,
    val user_input: String,
    val privacy: String,
    val komentar: String,
    val image_path: String,
    val file_name: String,
    val is_delete: String,
    val user_update: String,
    val tgl_update: String
)

data class ChatDetailResponse(
    val status: String,
    val total: Int,
    val data: List<ChatDetail>
)

data class SendChatResponse(
    val status: String,
    val message: String,
    val data: SendChatData?
)

data class SendChatData(
    val kode_chat: String,
    val kode_chat_detail: String,
    val comment: String
)

data class ChatParticipantResponse(
    val status: String,
    val type: String,
    val count: Int,
    val data: List<ChatParticipant>
)

data class ChatParticipant(
    val nik: String? = null,
    val nama: String? = null,
    val kode_cabang: String? = null,
    val nama_cabang: String? = null
)

data class Cabang(
    val kode: String,
    val nama: String
)

data class CabangResponse(
    val status: String,
    val count: Int,
    val data: List<CabangItem>
)

data class CabangItem(
    val kode_cabang: String,
    val nama_cabang: String
)

data class AddParticipantResponse(
    val status: String,
    val message: String,
    val inserted: Int?,
    val skipped: Int?
)

data class UpdateChatResponse(
    val status: String,
    val message: String
)

data class ChatPeserta(
    val nik: String,
    val nama: String,
    val user_input: String,
    val tgl_input: String
)

data class ChatPesertaResponse(
    val status: String,
    val message: String,
    val data: List<ChatPeserta>
)

data class ApiResponse(
    val status: String,
    val message: String,
    val error: String? = null
)

data class CloseChatResponse(
    val status: String,
    val message: String
)

data class EmployeeDocumentResponse(
    val status: String,
    val data: EmployeeDocument? = null,
    val message: String? = null
)

data class EmployeeDocument(
    val nik: String,

    val ktp: String?,
    val kk: String?,

    @SerializedName("ijazah_terakhir")
    val ijazahTerakhir: String?,

    @SerializedName("buku_nikah")
    val bukuNikah: String?,

    val paspor: String?,
    val npwp: String?
)

data class KaryawanListResponse(
    val status: String,
    val total: Int,
    val data: List<KaryawanListItem>
)

data class KaryawanListItem(
    val nik: String,
    val nama: String,
    val departemen: String
)

data class WidgetResponse(
    val status: String,
    val data: List<Widget>
)

data class Widget(
    val id: Int,
    val widget_key: String,
    val widget_name: String,
    val icon: String,
    val is_selected: Int
)

data class WidgetDeptResponse(
    val status: String,
    val data: List<WidgetDept>
)

data class WidgetDept(
    val id: Int,
    val widget_key: String,
    val widget_name: String,
    val icon: String,
    val is_selected: String
)

data class UserWidgetResponse(
    val status: String,
    val data: List<UserWidget>
)

data class UserWidget(
    val id: Int = 0,
    val widget_id: Int = 0,
    val position: Int = 0,
    val widget_key: String = "",
    val widget_name: String = "",
    val icon: String = "",
    val is_visible: String = "Y"
)

data class WidgetPosition(
    val id: Int,
    val position: Int
)

data class UpdateWidgetRequest(
    val nik: String,
    val widgets: List<WidgetPosition>
)

data class ITServiceSummaryResponse(
    val status: String,
    val data: ITServiceSummaryData
)

data class ITServiceSummaryData(
    val confirmed: Int,
    val onprocess: Int
)

data class MarcomSummaryResponse(
    val status: String,
    val data: MarcomSummaryData
)

data class MarcomSummaryData(
    val on_process: Int,
    val confirmed: Int,
    val deadline_near: Int,
    val categories: List<MarcomCategory>
)

data class MarcomCategory(
    val nama_kategori: String,
    val total: Int
)

data class ShippingSummaryResponse(
    val status: String,
    val data: ShippingSummaryData
)

data class ShippingSummaryData(
    val total: Int,
    val packing: Int,
    val otw: Int,
    val diterima: Int,
    val sampai: Int,
    val prepare: Int,
    val total_qty: Int,
    val total_berat: Double,
    val terlambat: Int,
    val top_ekspedisi: List<Ekspedisi>
)

data class Ekspedisi(
    val nama_ekspedisi: String,
    val total: Int
)

data class ProgressData(
    val ids: Int,
    val kode_progress: String,
    val nik: String,
    val nama: String,
    val dept: String,
    val deskripsi: String,
    val lampiran: String,
    val tgl_kejadian: String,
    val last_status: String,
    val user_input: String,
    val tgl_input: String?
)

data class ProgressResponse(
    val status: String,
    val data: ProgressData?
)

data class AddProgressRequest(
    val kode_progress: String,
    val nik: String,
    val nama: String,
    val dept: String,
    val deskripsi: String,
    val lampiran: String,
    val tgl_kejadian: String,
    val last_status: String,
    val user_input: String
)

data class AppItem(
    val kode_app: String,
    val nama_app: String,
    val link_app: String,
    val kode_dept: String,
    val nama_dept: String,
    val is_online_menu: String,
    val lokasi: String
)

data class AppSummaryData(
    val total_online: Int,
    val total_offline: Int,
    val apps: List<AppItem>
)

data class AppSummaryResponse(
    val status: String,
    val data: AppSummaryData
)

data class FasrResponse(
    val status: String,
    val data: FasrData
)

data class FasrData(
    val total: Int,

    val request: Int,
    val confirmed: Int,
    val terima: Int,
    val pay: Int,
    val paid: Int,
    val closed: Int,

    val total_biaya: Double,
    val pending: Int,

    val categories: List<FasrCategory>
)

data class FasrCategory(
    val nama_kategori: String,
    val total: Int
)

data class HrgasrResponse(
    val status: String,
    val data: HrgasrData
)

data class HrgasrData(
    val total: Int,
    val categories: HrgasrCategories
)

data class HrgasrCategories(
    val PENGADAAN: HrgasrItem,
    val PERBAIKAN: HrgasrItem,
    val REIMBURSE: HrgasrItem,
    val UPD: HrgasrItem
)

data class HrgasrItem(
    val request: Int,
    val confirmed: Int,
    val onprocess: Int,
    val total: Int
)

data class ElearningResponse(
    val status: String,
    val data: ElearningData
)

data class ElearningData(
    val total: Int,

    val im: Int,
    val sop: Int,
    val materi: Int,
    val tutorial: Int,
    val lainnya: Int,
    val sk: Int,

    val latest: List<ElearningItem>
)

data class ElearningItem(
    val kd_modul: String,
    val jenis_modul: String,
    val judul: String,
    val deskripsi: String,
    val tgl_input: String,
    val inisial: String
)

data class SalesCabang(
    val namaCabang: String,
    val totalSales: Long,
    val totalNota: Int
)

data class DepartemenResponse(
    val status: String,
    val data: List<Departemen>
)

data class Departemen(
    val kode_dept: String,
    val nama: String
)

data class RekapAbsensiResponse(
    val status: String,
    val data: List<RekapAbsensiItem>,
    val summary: RekapAbsensiSummary
)

data class RekapAbsensiItem(
    val nik: String,
    val nama: String,
    val cabang: String,
    val tgl_gabung: String,
    val jabatan: String,
    val lama_kerja: String,

    val jumlah_hari: Int,
    val jumlah_finger: Double,

    val cuti_tahunan: Double,
    val cuti_khusus: Double,
    val hlt: Double,
    val khusus: Double,
    val sakit: Double,
    val ijin: Double,

    val telat: Double,
    val pulang_cepat: Double,
    val tidak_absen_masuk: Double,
    val tidak_absen_pulang: Double,

    val no_fulltime: Double
)

data class RekapAbsensiSummary(
    val total_karyawan: Int,
    val total_telat: Double,
    val total_ijin: Double,
    val total_sakit: Double,
    val total_cuti: Double,
    val total_alpha: Double
)

data class AbsensiResponse(
    val status: String,
    val data: AbsensiData?
)

data class AbsensiData(
    val tanggal: String?,
    val nik: String?,
    val nama: String?,

    val waktu_in: String?,
    val waktu_out: String?,

    val ket_in: String?,
    val ket_out: String?,
    val ket_akhir: String?,

    val status: String?
)

data class RekapAbsensiResponse2(
    val status: String,
    val data: RekapAbsensiItem2?,
    val summary: RekapAbsensiSummary2?,
)

data class RekapAbsensiSummary2(
    val total_cuti: Int,
    val total_absen: Int,
    val total_telat: Int,
    val total_alpha: Int,
    val total_sakit: Int,
    val total_ijin: Int,
    val total_hlt: Int
)

data class RekapAbsensiItem2(
    val nik: String?,
    val nama: String?,
    val cabang: String?,
    val jenis_kontrak: String?,
    val tgl_gabung: String?,
    val jabatan: String?,
    val lama_kerja: String?,

    val jumlah_hari: Int?,
    val jumlah_finger: Int?,

    val cuti_tahunan: Int?,
    val cuti_khusus: Int?,
    val hlt: Int?,
    val khusus: Int?,
    val sakit: Int?,
    val ijin: Int?,

    val telat: Int?,
    val pulang_cepat: Int?,
    val tidak_absen_masuk: Int?,
    val tidak_absen_pulang: Int?,

    val no_fulltime: Int?
)

data class DevProjectResponse(
    val status: String,
    val data: List<DevProject> = emptyList(),
    val message: String? = null
)

data class DevProject(
    val ids: Int,
    val kode_project: String,
    val nama_project: String,
    val deskripsi: String?,
    val ongoing_version: String?,
    val pic_utama: String?,
    val pic_dept: String?,
    val aktif: String?,
    val tgl_update: String?
)

data class LeaveResponse(
    val status: String,
    val data: List<LeaveItem> = emptyList(),
    val message: String? = null
)

data class LeaveItem(
    val id: Int,
    val kode_keluar: String,
    val tanggal: String,
    val keterangan: String,
    val jam_keluar: String,
    val jam_plan_kembali: String,
    val jam_real_kembali: String,
    val durasi_keluar: String,
    val status: String
)

data class PaResponse(
    val status: String,
    val data: List<PaItem> = emptyList(),
    val message: String? = null
)

data class PaItem(
    val id: Int,
    val kode_pa: String,
    val jenis_pa: String,
    val nama: String,
    val jabatan: String,
    val periode: String,
    val nilai_ratarata: Double,
    val nilai_kpi: Double,
    val kategori_nilai: String,
    val kuadran_kompetensi: String,
    val status: String,
    val tgl_penilaian: String
)

data class TrainingResponse(
    val status: String,
    val data: List<TrainingItem> = emptyList(),
    val message: String? = null
)

data class TrainingItem(
    val id: Int,
    val kode_treport: String,
    val judul: String,
    val tgl_treport_mulai: String,
    val tgl_treport_selesai: String,
    val lokasi: String,
    val nama_kategori: String,
    val nama_subkategori: String,
    val jumlah_trainee: Int,
    val status: String
)

data class MeetingResponse(
    val status: String,
    val data: List<MeetingItem> = emptyList(),
    val message: String? = null
)

data class MeetingItem(
    val id_meeting: Int,
    val kode_meeting: String,
    val judul_meeting: String,
    val tanggal_meeting: String,
    val hari_meeting: String?,
    val lokasi_meeting: String?,
    val jenis_meeting: String?,
    val durasi: String?,
    val status_meeting: String,
    val incharge_nama: String?
)

data class EventResponse(
    val status: String,
    val total: Int = 0,
    val data: List<EventItem> = emptyList(),
    val message: String? = null
)

data class EventItem(
    val id: Int,
    val kode_event: String,
    val kategori_event: String,
    val nama_event: String,
    val tgl_mulai: String,
    val tgl_akhir: String,
    val deskripsi: String,
    val gambar: String,
    val status: String,
    val sisa_hari: Int,
    val statistik: EventStatistik?
)

data class EventStatistik(
    val views: Int,
    val likes: Int,
    val komentar: Int,
    val share: Int
)

data class CheckupResponse(
    val status: String,
    val summary: Summary,
    val alert: Alert,
    val recent: List<RecentItem>
)

data class Summary(
    val total: Int,
    val baik: Int,
    val bermasalah: Int
)

data class Alert(
    val qr_error: Int,
    val tidak_terdaftar: Int,
    val kondisi_buruk: Int
)

data class RecentItem(
    val nama_asset: String,
    val lokasi: String,
    val kondisi: String,
    val pic: String,
    val tanggal: String
)

data class HistToko(
    val id: Int,
    val kode_cabang: String,
    val kategori: String,
    val tanggal1: String,
    val tanggal2: String,
    val is_relokasi: String,
    val user_update: String,
    val tgl_update: String,
    val keterangan: String
)

data class HistTokoResponse(
    val status: String,
    val data: HistToko?
)

data class AllKaryawan(
    val nik: String,
    val nama: String,
    val departemen: String,
    val nama_departemen: String,
    val kode_cabang: String,
    val nama_cabang: String
)

data class AllKaryawanResponse(
    val status: String,
    val data: List<AllKaryawan>
)

data class MasterWidget(
    val id: Int,
    val widget_key: String,
    val widget_name: String,
    val icon: String,
    val is_active: Int,
    val selected: Int
)

data class MasterWidgetResponse(
    val status: String,
    val data: List<MasterWidget>
)

data class GeneralResponse(
    val status: String,
    val message: String
)

data class AttendanceDetail(
    val date: String,
    val day: String,
    val status: String,
    val time: String,
    val note: String = ""
)

data class SyncPasswordResponse(
    val success: Boolean,
    val pass: String,
    val pass2: String
)

data class SalesCabang2(
    @SerializedName("kode_cabang")
    val kodeCabang: String,

    @SerializedName("nama_cabang")
    val namaCabang: String,

    @SerializedName("total_sales")
    val totalSales: Long,

    @SerializedName("total_nota")
    val totalNota: Int,

    @SerializedName("target_sales")
    val targetSales: Long,

    @SerializedName("achievement")
    val achievement: Double,

    @SerializedName("selisih_target")
    val selisihTarget: Long
)

data class SalesRankingResponse(
    @SerializedName("status")
    val status: String,

    @SerializedName("data")
    val data: List<SalesCabang2>
)

interface ApiService {

    @GET("get_ranking_sales.php")
    suspend fun getRankingSales(
        @Query("filter") filter: String,
        @Query("period") period: String
    ): SalesRankingResponse

    @FormUrlEncoded
    @POST("sync_password.php")
    suspend fun syncPassword(
        @Field("nik") nik: String
    ): SyncPasswordResponse

    @GET("get_master_widgets_many_nik.php")
    suspend fun getMasterWidgetsManyNik(): MasterWidgetResponse

    @FormUrlEncoded
    @POST("save_widget_karyawan_by_nik.php")
    suspend fun saveWidgetKaryawanByNik(
        @Field("nik") nik: String,
        @Field("widget_ids[]") widgetIds: List<Int>
    ): GeneralResponse

    @FormUrlEncoded
    @POST("save_widget_karyawan_many_nik.php")
    suspend fun saveWidgetKaryawanManyNik(
        @Field("nik[]") nik: List<String>,
        @Field("widget_ids[]") widgetIds: List<Int>
    ): GeneralResponse

    @GET("get_master_widgets_by_nik.php")
    suspend fun getMasterWidgetsByNik(
        @Query("nik") nik: String
    ): MasterWidgetResponse

    @GET("get_all_karyawan.php")
    suspend fun getAllKaryawan(): AllKaryawanResponse

    @GET("get_history_toko.php")
    suspend fun getHistToko(
        @Query("kode_cabang") kodeCabang: String? = null
    ): HistTokoResponse

    @GET("get_checkup_asset.php")
    suspend fun getCheckupAsset(): CheckupResponse

    @GET("get_event.php")
    suspend fun getEventOngoing(
        @Query("kategori") kategori: String? = null
    ): EventResponse

    @GET("get_meeting_by_nik.php")
    suspend fun getMeetingByNik(
        @Query("nik") nik: String
    ): MeetingResponse

    @GET("get_training.php")
    suspend fun getTraining(): TrainingResponse

    @GET("get_pa_by_nik.php")
    suspend fun getPaByNik(
        @Query("nik") nik: String
    ): PaResponse

    @GET("get_leave_by_nik.php")
    suspend fun getLeaveByNik(
        @Query("nik") nik: String
    ): LeaveResponse

    @GET("get_projects.php")
    suspend fun getProjects(): DevProjectResponse

    @GET("get_rekap_absensi_by_nik.php")
    suspend fun getRekapAbsensiByNik(
        @Query("nik") nik: String
    ): RekapAbsensiResponse2

    @GET("get_absensi_saya.php")
    suspend fun getAbsensiSaya(
        @Query("nik") nik: String
    ): AbsensiResponse

    @GET("get_rekap_absensi.php")
    suspend fun getRekapAbsensi(
        @Query("cabang") cabang: String? = null,
        @Query("search") search: String? = null
    ): RekapAbsensiResponse

    @FormUrlEncoded
    @POST("save_widget_departemen.php")
    suspend fun saveWidgetDepartemen(
        @Field("departemen") departemen: String,
        @Field("widget_ids[]") widgetIds: List<Int>
    ): ApiResponse

    @FormUrlEncoded
    @POST("delete_widget_departemen.php")
    suspend fun deleteWidgetDepartemen(
        @Field("departemen") departemen: String,
        @Field("widget_id") widgetId: Int
    ): ApiResponse

    @GET("get_departemen.php")
    suspend fun getDepartemen(): DepartemenResponse

    @GET("getElearningSummary.php")
    suspend fun getElearningSummary(): ElearningResponse

    @GET("get_hrgasr_summary.php")
    suspend fun getHrgasrSummary(): HrgasrResponse

    @GET("get_fasr_summary.php")
    suspend fun getFasrSummary(): FasrResponse

    @GET("get_apps_summary.php")
    suspend fun getApps(): AppSummaryResponse

    @GET("get_progress.php")
    suspend fun getProgress(
        @Query("nik") nik: String
    ): ProgressResponse

    @GET("get_shipping_summary.php")
    suspend fun getShippingSummary(): ShippingSummaryResponse

    @GET("get_marcomsr_summary.php")
    suspend fun getMarcomSummary(): MarcomSummaryResponse

    @GET("it_service_summary.php")
    suspend fun getITServiceSummary(): ITServiceSummaryResponse

    @FormUrlEncoded
    @POST("update_widget_visibility.php")
    suspend fun updateWidgetVisibility(
        @Field("id") id: Int,
        @Field("nik") nik: String,
        @Field("is_visible") isVisible: String
    ): ApiResponse

    // 🔐 LOGIN
    @FormUrlEncoded
    @POST("login.php")
    suspend fun login(
        @Field("nik") nik: String,
        @Field("pass2") password: String
    ): LoginResponse

    @POST("update_widget_position.php")
    suspend fun updateWidgetPosition(
        @Body request: UpdateWidgetRequest
    ): ApiResponse

    @GET("get_master_widgets.php")
    suspend fun getMasterWidgets(
        @Query("departemen") departemen: String
    ): WidgetResponse

    @GET("get_master_widgets_by_dept.php")
    suspend fun getMasterWidgetsbyDept(
        @Query("nik") nik: String
    ): WidgetDeptResponse

    @FormUrlEncoded
    @POST("add_user_widget.php")
    suspend fun addUserWidget(
        @Field("nik") nik: String,
        @Field("widget_id") widgetId: Int
    ): ApiResponse

    @GET("get_user_widgets.php")
    suspend fun getUserWidgets(
        @Query("nik") nik: String,
        @Query("departemen") departemen: String
    ): UserWidgetResponse

    // 🔥 DASHBOARD MENU
    @GET("dashboard_menu.dat")
    suspend fun getDashboardMenu(): DashboardMenuResponse

    @GET("count_karyawan.php")
    suspend fun getCountKaryawan(): CountKaryawanResponse

    @FormUrlEncoded
    @POST("track_record_count.php")
    suspend fun getTrackRecord(
        @Field("nik") nik: String
    ): TrackRecordResponse

    @FormUrlEncoded
    @POST("get_karyawan.php")
    suspend fun getKaryawan(
        @Field("nik") nik: String
    ): KaryawanResponse

    @GET("get_calendar_events.php")
    suspend fun fetchNotes(
        @Query("nik") nik: String,
        @Query("month") month: String
    ): CalendarResponse

    @FormUrlEncoded
    @POST("add_calendar_event.php")
    suspend fun addNote(
        @Field("nik") nik: String,
        @Field("event_date") date: String,
        @Field("note") note: String
    ): Response<Unit>

    @GET("get_misconduct.php")
    suspend fun getMisconduct(
        @Query("nik") nik: String
    ): MisconductResponse

    @GET("get_accomplishment.php")
    suspend fun getAccomplishment(
        @Query("nik") nik: String
    ): AccomplishmentResponse

    @GET("get_sertifikat.php")
    suspend fun getSertifikat(
        @Query("nik") nik: String
    ): SertifikatResponse

    @GET("get_assessments.php")
    suspend fun getAssessments(
        @Query("nik") nik: String
    ): AssessmentResponse

    // 💬 CHAT LIST (HEADER)
    @GET("get_chat_header.php")
    suspend fun getChatHeaders(
        @Query("nik") nik: String
    ): ChatHeaderResponse

    @GET("get_chat_detail.php")
    suspend fun getChatDetail(
        @Query("kode") kodeChat: String
    ): ChatDetailResponse

    @FormUrlEncoded
    @POST("simpan_comment.php")
    suspend fun sendChat(
        @Field("kode_chat") kodeChat: String,
        @Field("comment") comment: String,
        @Field("nik") nik: String
    ): Response<SendChatResponse>

    @FormUrlEncoded
    @POST("get_chat_participants.php")
    suspend fun getChatParticipants(
        @Field("nik") nik: String,
        @Field("type") type: String,
        @Field("kode_cabang") kodeCabang: String
    ): ChatParticipantResponse

    @GET("get_cabang_list.php")
    suspend fun getCabangList(): CabangResponse

    @FormUrlEncoded
    @POST("chat_add_participants.php")
    suspend fun addChatParticipants(
        @Field("kode_chat") kodeChat: String,
        @Field("user_input") userInput: String,
        @Field("type") type: String, // KARYAWAN / CABANG

        // MODE KARYAWAN
        @Field("nik_list[]") nikList: List<String>? = null,

        // MODE CABANG
        @Field("kode_cabang") kodeCabang: String? = null
    ): AddParticipantResponse

    @FormUrlEncoded
    @POST("chat_update_judul.php")
    suspend fun updateChatTitle(
        @Field("kode_chat") kodeChat: String,
        @Field("judul") judul: String,
        @Field("user_update") userUpdate: String
    ): UpdateChatResponse

    @FormUrlEncoded
    @POST("chat_get_peserta.php")
    suspend fun getChatPeserta(
        @Field("kode_chat") kodeChat: String
    ): ChatPesertaResponse

    @FormUrlEncoded
    @POST("remove_chat_participant.php")
    suspend fun removeChatParticipant(
        @Field("kode_chat") kodeChat: String,
        @Field("nik") nik: String,
        @Field("user_input") userInput: String
    ): ApiResponse

    @GET("close_chat.php")
    suspend fun closeChat(
        @Query("kode_chat") kodeChat: String,
        @Query("nik") nik: String
    ): CloseChatResponse

    @GET("get_karyawan_documents.php")
    suspend fun getKaryawanDocuments(
        @Query("nik") nik: String
    ): EmployeeDocumentResponse

    @GET("karyawan_list.php")
    suspend fun getKaryawanList(): KaryawanListResponse

}
