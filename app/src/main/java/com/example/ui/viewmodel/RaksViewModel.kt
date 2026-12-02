package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.BarberCatalog
import com.example.data.model.ReminderOption
import com.example.data.model.ServiceItem
import com.example.data.remote.AppointmentModel
import com.example.data.remote.BarberBlockModel
import com.example.data.remote.RaksFirestoreRepository
import com.example.data.remote.ShopSettingsModel
import com.example.data.remote.StaffModel
import com.example.data.remote.UserProfileModel
import com.example.reminder.ReminderScheduler
import com.example.util.DateTimeUtils
import com.example.util.DayOption
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class AppointmentsFilter(val label: String) {
    BOOKED("Dolu Randevular"),
    MINE("Benim Randevularım"),
    ALL("Tümü"),
    CANCELLED("İptal Edilenler")
}

data class BookingDraftState(
    val customerName: String = "",
    val customerPhone: String = "",
    val customerNote: String = "",
    val selectedService: ServiceItem = BarberCatalog.services[2],
    val selectedHairStyle: String = "Fade",
    val selectedBeardStyle: String = "Ustura tıraşı",
    val selectedStaffId: String? = null,
    val selectedDateIso: String = DateTimeUtils.todayIso(),
    val selectedTimeSlot: String? = null,
    val reminderOption: ReminderOption = ReminderOption.HOUR_1,
    val isSubmitting: Boolean = false
)

class RaksViewModel(
    private val repository: RaksFirestoreRepository,
    private val currentUserId: String,
    private val userDisplayName: String,
    private val appContext: Context
) : ViewModel() {

    val days: List<DayOption> = DateTimeUtils.upcomingDays(7)
    val isAdmin: Boolean = repository.isCurrentUserAdmin()

    private val _draft = MutableStateFlow(BookingDraftState(customerName = userDisplayName))
    val draft: StateFlow<BookingDraftState> = _draft.asStateFlow()

    private val _lastBookedAppointment = MutableStateFlow<Pair<AppointmentModel, ReminderOption>?>(null)
    val lastBookedAppointment: StateFlow<Pair<AppointmentModel, ReminderOption>?> =
        _lastBookedAppointment.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _appointmentsFilter = MutableStateFlow(AppointmentsFilter.BOOKED)
    val appointmentsFilter: StateFlow<AppointmentsFilter> = _appointmentsFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private var profilePrefilled = false

    val staffState: StateFlow<UiState<List<StaffModel>>> = repository.observeStaff()
        .map<List<StaffModel>, UiState<List<StaffModel>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing staff", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Personel listesi alınamadı."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val appointmentsState: StateFlow<UiState<List<AppointmentModel>>> = repository.observeAppointments()
        .map<List<AppointmentModel>, UiState<List<AppointmentModel>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val rootError = firestoreError ?: error
            Log.w(TAG, "Error observing appointments", rootError)
            emit(UiState.Error(rootError.localizedMessage ?: "Randevular alınamadı."))
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = UiState.Loading
        )

    val blocksState: StateFlow<List<BarberBlockModel>> = repository.observeBarberBlocks()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing blocks", firestoreError ?: error)
            emit(emptyList())
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val userProfile: StateFlow<UserProfileModel?> = repository.observeUserProfile(currentUserId)
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing user profile", firestoreError ?: error)
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    val shopSettings: StateFlow<ShopSettingsModel?> = repository.observeShopSettings()
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing shop settings", firestoreError ?: error)
            emit(null)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    val remindersMap: StateFlow<Map<String, Int>> = repository.observeReminders()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyMap()
        )

    val staffList: StateFlow<List<StaffModel>> = staffState
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val activeStaff: StateFlow<List<StaffModel>> = staffList
        .map { list -> list.filter { it.active } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val allAppointments: StateFlow<List<AppointmentModel>> = appointmentsState
        .map { (it as? UiState.Success)?.data ?: emptyList() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val bookedSlotsForSelection: StateFlow<Map<String, AppointmentModel>> =
        combine(_draft, allAppointments) { draftState, appointments ->
            val staffId = draftState.selectedStaffId ?: return@combine emptyMap()
            appointments
                .filter {
                    it.dateIso == draftState.selectedDateIso &&
                        it.staffId == staffId &&
                        it.status == AppointmentModel.STATUS_CONFIRMED
                }
                .associateBy { it.timeSlot }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyMap())

    val blockedSlotsForSelection: StateFlow<Map<String, BarberBlockModel>> =
        combine(_draft, blocksState) { draftState, blocks ->
            val staffId = draftState.selectedStaffId ?: return@combine emptyMap()
            blocks
                .filter { it.dateIso == draftState.selectedDateIso && it.staffId == staffId }
                .associateBy { it.timeSlot }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyMap())

    val dayOccupiedAppointments: StateFlow<List<AppointmentModel>> =
        combine(_draft, allAppointments) { draftState, appointments ->
            appointments
                .filter {
                    it.dateIso == draftState.selectedDateIso &&
                        it.status == AppointmentModel.STATUS_CONFIRMED
                }
                .sortedBy { it.timeSlot }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    val filteredAppointments: StateFlow<List<AppointmentModel>> =
        combine(allAppointments, _appointmentsFilter, _searchQuery) { list, filter, query ->
            val byStatus = when (filter) {
                AppointmentsFilter.BOOKED ->
                    list.filter { it.status == AppointmentModel.STATUS_CONFIRMED }
                AppointmentsFilter.MINE ->
                    list.filter { it.userId == currentUserId }
                AppointmentsFilter.CANCELLED ->
                    list.filter { it.status == AppointmentModel.STATUS_CANCELLED }
                AppointmentsFilter.ALL -> list
            }
            val cleanQuery = query.trim().lowercase()
            if (cleanQuery.isEmpty()) {
                byStatus
            } else {
                byStatus.filter {
                    it.customerName.lowercase().contains(cleanQuery) ||
                        it.staffName.lowercase().contains(cleanQuery) ||
                        it.serviceName.lowercase().contains(cleanQuery)
                }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureUserProfileInitialized(userDisplayName)
            repository.ensureDefaultStaffSeeded()
        }
        viewModelScope.launch {
            activeStaff.collect { staff ->
                val currentId = _draft.value.selectedStaffId
                if (staff.isNotEmpty() && (currentId == null || staff.none { it.id == currentId })) {
                    val fav = userProfile.value?.favoriteStaffId
                    val target = staff.firstOrNull { it.id == fav } ?: staff.first()
                    _draft.update { it.copy(selectedStaffId = target.id) }
                }
            }
        }
        viewModelScope.launch {
            userProfile.collect { profile ->
                if (profile != null && !profilePrefilled) {
                    profilePrefilled = true
                    _draft.update { cur ->
                        cur.copy(
                            customerName = profile.fullName.ifBlank { cur.customerName },
                            customerPhone = profile.phone.orEmpty(),
                            selectedHairStyle = profile.preferredHairStyle.ifBlank { cur.selectedHairStyle },
                            selectedBeardStyle = profile.preferredBeardStyle.ifBlank { cur.selectedBeardStyle },
                            selectedStaffId = profile.favoriteStaffId ?: cur.selectedStaffId
                        )
                    }
                }
            }
        }
    }

    fun updateCustomerName(value: String) {
        _draft.update { it.copy(customerName = value) }
    }

    fun updateCustomerPhone(value: String) {
        _draft.update { it.copy(customerPhone = value) }
    }

    fun updateCustomerNote(value: String) {
        _draft.update { it.copy(customerNote = value) }
    }

    fun selectService(service: ServiceItem) {
        _draft.update { it.copy(selectedService = service) }
    }

    fun selectHairStyle(style: String) {
        _draft.update { it.copy(selectedHairStyle = style) }
    }

    fun selectBeardStyle(style: String) {
        _draft.update { it.copy(selectedBeardStyle = style) }
    }

    fun selectStaff(staffId: String) {
        _draft.update { it.copy(selectedStaffId = staffId, selectedTimeSlot = null) }
    }

    fun selectDate(dateIso: String) {
        _draft.update { it.copy(selectedDateIso = dateIso, selectedTimeSlot = null) }
    }

    fun selectTimeSlot(slot: String) {
        _draft.update { it.copy(selectedTimeSlot = slot) }
    }

    fun selectReminderOption(option: ReminderOption) {
        _draft.update { it.copy(reminderOption = option) }
    }

    fun setAppointmentsFilter(filter: AppointmentsFilter) {
        _appointmentsFilter.value = filter
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun clearMessage() {
        _snackbarMessage.value = null
    }

    fun validateBookingStep(): Boolean {
        val settings = shopSettings.value
        if (settings != null && !settings.shopOpen) {
            _snackbarMessage.value = "Dükkan şu anda randevuya kapalı görünüyor."
            return false
        }
        val name = _draft.value.customerName.trim()
        if (name.isEmpty()) {
            _snackbarMessage.value = "Randevu almak için lütfen adınızı ve soyadınızı yazın."
            return false
        }
        if (name.split(Regex("\\s+")).size < 2) {
            _snackbarMessage.value = "Lütfen hem adınızı hem de soyadınızı yazın (ör. Ahmet Yılmaz)."
            return false
        }
        if (_draft.value.selectedStaffId == null) {
            _snackbarMessage.value = "Lütfen müsait bir personel seçin."
            return false
        }
        return true
    }

    fun confirmBooking(onSuccess: () -> Unit) {
        val current = _draft.value
        if (current.isSubmitting) return
        val staff = staffList.value.firstOrNull { it.id == current.selectedStaffId }
        val timeSlot = current.selectedTimeSlot
        if (staff == null || timeSlot == null) {
            _snackbarMessage.value = "Lütfen gün, saat ve personel seçin."
            return
        }

        val startMillis = DateTimeUtils.slotStartEpochMillis(current.selectedDateIso, timeSlot)
        val hairText = if (current.selectedService.includesHair) current.selectedHairStyle else "—"
        val beardText = if (current.selectedService.includesBeard) current.selectedBeardStyle else "—"

        val newAppointment = AppointmentModel(
            userId = currentUserId,
            customerName = current.customerName.trim(),
            serviceId = current.selectedService.id,
            serviceName = current.selectedService.name,
            priceTl = current.selectedService.priceTl.toLong(),
            durationMinutes = current.selectedService.durationMinutes.toLong(),
            hairStyle = hairText,
            beardStyle = beardText,
            staffId = staff.id,
            staffName = staff.name,
            dateIso = current.selectedDateIso,
            timeSlot = timeSlot,
            startEpochMillis = startMillis,
            note = current.customerNote.trim().ifEmpty { null },
            status = AppointmentModel.STATUS_CONFIRMED
        )

        _draft.update { it.copy(isSubmitting = true) }
        viewModelScope.launch {
            val result = repository.bookAppointmentTransactional(newAppointment, current.customerPhone)
            _draft.update { it.copy(isSubmitting = false) }
            result.fold(
                onSuccess = { saved ->
                    val reminderOpt = current.reminderOption
                    if (reminderOpt.minutesBefore != null) {
                        repository.setReminderConfig(saved.id, reminderOpt.minutesBefore)
                        ReminderScheduler.scheduleReminder(appContext, saved, reminderOpt.minutesBefore)
                    }
                    _lastBookedAppointment.value = saved to reminderOpt
                    _draft.update { it.copy(selectedTimeSlot = null, customerNote = "") }
                    onSuccess()
                },
                onFailure = { error ->
                    _snackbarMessage.value = error.localizedMessage ?: "Randevu kaydedilemedi."
                }
            )
        }
    }

    fun resetDraftForNewBooking() {
        val currentName = _draft.value.customerName
        val currentPhone = _draft.value.customerPhone
        val firstStaffId = activeStaff.value.firstOrNull()?.id
        _draft.value = BookingDraftState(
            customerName = currentName,
            customerPhone = currentPhone,
            selectedStaffId = firstStaffId,
            selectedDateIso = DateTimeUtils.todayIso()
        )
    }

    fun rebookFrom(appointment: AppointmentModel, onReady: () -> Unit) {
        val service = BarberCatalog.services.firstOrNull { it.id == appointment.serviceId }
            ?: BarberCatalog.services.first()
        val matchingStaff = activeStaff.value.firstOrNull { it.id == appointment.staffId }
            ?: activeStaff.value.firstOrNull()
        _draft.update {
            it.copy(
                customerName = appointment.customerName,
                selectedService = service,
                selectedHairStyle = if (appointment.hairStyle != "—") appointment.hairStyle else it.selectedHairStyle,
                selectedBeardStyle = if (appointment.beardStyle != "—") appointment.beardStyle else it.selectedBeardStyle,
                selectedStaffId = matchingStaff?.id,
                selectedDateIso = DateTimeUtils.todayIso(),
                selectedTimeSlot = null
            )
        }
        onReady()
    }

    fun cancelAppointment(appointment: AppointmentModel) {
        viewModelScope.launch {
            repository.cancelAppointmentTransactional(appointment).fold(
                onSuccess = {
                    ReminderScheduler.cancelReminder(appContext, appointment.id)
                    _snackbarMessage.value = "Randevu iptal edildi."
                },
                onFailure = { error ->
                    _snackbarMessage.value = error.localizedMessage ?: "İptal işlemi başarısız."
                }
            )
        }
    }

    fun updateAppointmentReminder(appointment: AppointmentModel, option: ReminderOption) {
        viewModelScope.launch {
            repository.setReminderConfig(appointment.id, option.minutesBefore)
            ReminderScheduler.scheduleReminder(appContext, appointment, option.minutesBefore)
            _snackbarMessage.value = if (option.minutesBefore != null) {
                "Hatırlatıcı ayarlandı: ${option.label}"
            } else {
                "Hatırlatıcı kapatıldı."
            }
        }
    }

    fun addStaff(name: String, role: String, workingHours: String, photoUri: Uri?) {
        viewModelScope.launch {
            repository.addStaff(name, role, workingHours, photoUri).fold(
                onSuccess = { _snackbarMessage.value = "Yeni personel tüm cihazlara eklendi." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Personel eklenemedi." }
            )
        }
    }

    fun updateStaffPhoto(staff: StaffModel, photoUri: Uri) {
        viewModelScope.launch {
            repository.updateStaffPhoto(staff, photoUri).fold(
                onSuccess = { _snackbarMessage.value = "Personel fotoğrafı güncellendi." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Fotoğraf güncellenemedi." }
            )
        }
    }

    fun toggleStaffActive(staff: StaffModel) {
        viewModelScope.launch {
            repository.toggleStaffActive(staff, staffList.value.size).fold(
                onSuccess = {
                    val stateText = if (!staff.active) "müsait" else "izinli"
                    _snackbarMessage.value = "${staff.name} $stateText olarak işaretlendi."
                },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Durum güncellenemedi." }
            )
        }
    }

    fun removeStaff(staff: StaffModel) {
        viewModelScope.launch {
            repository.removeStaff(staff, staffList.value.size).fold(
                onSuccess = { _snackbarMessage.value = "Personel listeden çıkarıldı." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Personel çıkarılamadı." }
            )
        }
    }

    fun toggleBarberBreak(
        staff: StaffModel,
        dateIso: String,
        timeSlot: String,
        existingBlock: BarberBlockModel?
    ) {
        viewModelScope.launch {
            repository.toggleBarberBreakBlock(staff, dateIso, timeSlot, existingBlock).fold(
                onSuccess = {
                    _snackbarMessage.value = if (existingBlock != null) {
                        "$timeSlot saati tekrar randevuya açıldı."
                    } else {
                        "$timeSlot saati mola/kapalı olarak işaretlendi."
                    }
                },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Saat güncellenemedi." }
            )
        }
    }

    fun updateShopSettings(announcement: String, shopOpen: Boolean) {
        viewModelScope.launch {
            repository.saveShopSettings(announcement, shopOpen).fold(
                onSuccess = { _snackbarMessage.value = "Dükkan durumu ve duyuru güncellendi." },
                onFailure = { _snackbarMessage.value = it.localizedMessage ?: "Ayarlar kaydedilemedi." }
            )
        }
    }

    fun canManageStaff(staff: StaffModel): Boolean {
        return isAdmin || staff.createdByUid == currentUserId
    }

    fun canCancelAppointment(appointment: AppointmentModel): Boolean {
        return isAdmin || appointment.userId == currentUserId
    }

    private companion object {
        const val TAG = "RaksViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
