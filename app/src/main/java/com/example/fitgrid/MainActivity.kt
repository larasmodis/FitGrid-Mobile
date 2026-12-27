package com.example.fitgrid


import android.os.Bundle
import androidx.compose.animation.core.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import java.text.Normalizer
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import java.util.Locale
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fitgrid.data.local.ServiceCache
import com.example.fitgrid.data.remote.ApiClient
import com.example.fitgrid.data.remote.ServiceDto
import com.example.fitgrid.data.remote.UserDto
import com.example.fitgrid.ui.auth.AuthUiState
import com.example.fitgrid.ui.auth.AuthViewModel
import com.example.fitgrid.ui.auth.LoginScreen
import com.example.fitgrid.ui.auth.RegisterScreen
import com.example.fitgrid.ui.auth.RegisterViewModel
import com.example.fitgrid.ui.bookings.BookingScreen
import com.example.fitgrid.ui.bookings.BookingViewModel
import com.example.fitgrid.ui.bookings.MyBookingsScreen
import com.example.fitgrid.ui.bookings.MyBookingsViewModel
import com.example.fitgrid.ui.bookings.BookingTab
import com.example.fitgrid.ui.bookings.ManageTimeSlotsScreen
import com.example.fitgrid.ui.bookings.ManageTimeSlotsViewModel
import com.example.fitgrid.ui.bookings.ManageBookingsScreen
import com.example.fitgrid.ui.bookings.ManageBookingsViewModel
import com.example.fitgrid.ui.services.ServiceDetailScreen
import com.example.fitgrid.ui.services.ServiceEditorScreen
import com.example.fitgrid.ui.services.ServiceEditorViewModel
import com.example.fitgrid.ui.services.ServiceFiltersScreen
import com.example.fitgrid.ui.services.ServicesUiState
import com.example.fitgrid.ui.services.ServicesViewModel
import com.example.fitgrid.ui.theme.FitGridTheme
import com.example.fitgrid.ui.bookings.MyBookingItem
import com.example.fitgrid.ui.reviews.ReviewEditorScreen
import com.example.fitgrid.ui.reviews.ReviewEditorViewModel
import androidx.activity.compose.BackHandler
import com.example.fitgrid.ui.components.FitGridBottomBar
import com.example.fitgrid.ui.components.FitGridTab
import com.example.fitgrid.ui.profile.ProfileScreen


class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        ApiClient.initialize(applicationContext)
        ServiceCache.initialize(applicationContext)

        enableEdgeToEdge()

        setContent {
            FitGridTheme {
                FitGridApp()
            }
        }
    }
}


// ==============================
// GLAVNA APLIKACIJA
// ==============================

@Composable
fun FitGridApp(
    authViewModel: AuthViewModel = viewModel()
) {

    val authState by
    authViewModel.state.collectAsStateWithLifecycle()

    var guestMode by rememberSaveable {
        mutableStateOf(false)
    }

    var selectedServiceId by rememberSaveable {
        mutableStateOf<Int?>(null)
    }

    // ==============================
// REGISTRACIJA
// ==============================

    val registerViewModel: RegisterViewModel =
        viewModel()

    var showRegistration by rememberSaveable {
        mutableStateOf(false)
    }

    when (val current = authState) {


        // ==============================
        // PREVERJANJE SEJE
        // ==============================

        AuthUiState.Checking -> {

            Scaffold { padding ->

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentAlignment = Alignment.Center
                ) {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator()

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        Text("Preverjam prijavo ...")
                    }
                }
            }
        }


        // ==============================
        // NEPRIJAVLJEN UPORABNIK
        // ==============================

        is AuthUiState.SignedOut -> {

            when {

                // ==============================
                // REGISTRACIJSKI ZASLON
                // ==============================

                showRegistration -> {

                    RegisterScreen(

                        viewModel = registerViewModel,

                        onBack = {

                            registerViewModel.clear()

                            showRegistration = false

                            guestMode = false

                            selectedServiceId = null
                        },

                        onRegistered = {

                            registerViewModel.clear()

                            showRegistration = false

                            guestMode = false

                            selectedServiceId = null
                        }
                    )
                }


                // ==============================
                // GOSTUJOČI UPORABNIK
                // ==============================

                guestMode -> {
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.weight(1f).fillMaxWidth()) {
                            BrowseScreen(
                                user = null,
                                selectedServiceId = selectedServiceId,
                                onServiceClick = { selectedServiceId = it },
                                onBack = { selectedServiceId = null },
                                onSessionAction = {
                                    guestMode = false
                                    selectedServiceId = null
                                },
                                onLogin = {
                                    guestMode = false
                                    selectedServiceId = null
                                },
                                useBottomNavigation = true
                            )
                        }
                        if (selectedServiceId == null) {
                            FitGridBottomBar(
                                userRole = null,
                                selectedTab = FitGridTab.DISCOVER,
                                onTabSelected = { tab ->
                                    if (tab == FitGridTab.LOGIN) {
                                        selectedServiceId = null
                                        guestMode = false
                                    }
                                }
                            )
                        }
                    }
                }


                // ==============================
                // PRIJAVNI ZASLON
                // ==============================

                else -> {

                    LaunchedEffect(Unit) {

                        selectedServiceId = null
                    }


                    LoginScreen(

                        state = current,

                        onLogin = { email, password ->

                            authViewModel.login(
                                email,
                                password
                            )
                        },

                        onGuest = {

                            showRegistration = false

                            guestMode = true
                        },

                        onRegister = {

                            if (!current.isLoading) {

                                registerViewModel.clear()

                                selectedServiceId = null

                                guestMode = false

                                showRegistration = true
                            }
                        }
                    )
                }
            }
        }

        // ==============================
        // PRIJAVLJEN UPORABNIK
        // ==============================

        is AuthUiState.SignedIn -> {

            LaunchedEffect(Unit) {

                guestMode = false

                showRegistration = false

                registerViewModel.clear()
            }

            val user = current.user


            // ==============================
            // VIEW MODELI
            // ==============================

            val servicesViewModel: ServicesViewModel =
                viewModel()

            val editorViewModel: ServiceEditorViewModel =
                viewModel(key = "editor-${user.id}")

            val bookingViewModel: BookingViewModel =
                viewModel(key = "booking-${user.id}")

            val myBookingsViewModel: MyBookingsViewModel =
                viewModel(key = "my-bookings-${user.id}")

            val manageTimeSlotsViewModel: ManageTimeSlotsViewModel =
                viewModel(key = "manage-slots-${user.id}")

            val manageBookingsViewModel: ManageBookingsViewModel =
                viewModel(key = "manage-bookings-${user.id}")

            val reviewEditorViewModel: ReviewEditorViewModel =
                viewModel(key = "review-editor-${user.id}")


            // ==============================
            // STANJA VIEW MODELOV
            // ==============================

            val editorState by
            editorViewModel.state.collectAsStateWithLifecycle()

            val bookingState by
            bookingViewModel.state.collectAsStateWithLifecycle()

            val manageTimeSlotsState by
            manageTimeSlotsViewModel.state.collectAsStateWithLifecycle()

            val manageBookingsState by
            manageBookingsViewModel.state.collectAsStateWithLifecycle()

            val reviewEditorState by
            reviewEditorViewModel.state.collectAsStateWithLifecycle()


            // ==============================
            // STANJE NAVIGACIJE
            // ==============================

            var editorTarget by rememberSaveable(user.id) {
                mutableStateOf<Int?>(null)
            }

            var bookingTarget by rememberSaveable(user.id) {
                mutableStateOf<Int?>(null)
            }

            var showMyBookings by rememberSaveable(user.id) {
                mutableStateOf(false)
            }

            var showProfile by rememberSaveable(user.id) {
                mutableStateOf(false)
            }

            var showOwnOffer by rememberSaveable(user.id) {
                mutableStateOf(false)
            }

            var showManageTimeSlots by remember(user.id) {
                mutableStateOf(false)
            }

            var showManageBookings by remember(user.id) {
                mutableStateOf(false)
            }

            var showReviewEditor by rememberSaveable(user.id) {
                mutableStateOf(false)
            }

            val canAccessMyBookings =
                user.role in listOf("athlete", "owner")




            // ==============================
            // PREVERJANJE AKTIVNIH ZAHTEV
            // ==============================

            fun hasActiveOperation(): Boolean {

                return bookingViewModel.state.value.submitting ||
                        editorViewModel.state.value.saving ||
                        myBookingsViewModel.state.value
                            .cancellingBookingId != null ||
                        manageTimeSlotsViewModel.state.value.busy ||
                        manageBookingsViewModel.state.value.busy ||
                        reviewEditorViewModel.state.value.submitting
            }


            // ==============================
            // ZAPIRANJE POMOŽNIH ZASLONOV
            // ==============================

            fun resetSecondaryScreens() {

                showProfile = false

                bookingViewModel.close()
                bookingTarget = null

                editorViewModel.close()
                editorTarget = null

                myBookingsViewModel.clear()
                showMyBookings = false

                manageTimeSlotsViewModel.close()
                showManageTimeSlots = false

                manageBookingsViewModel.close()
                showManageBookings = false

                reviewEditorViewModel.close()
                showReviewEditor = false
            }


            // ==============================
            // OBNOVITEV NAVIGACIJE
            // ==============================

            LaunchedEffect(
                bookingTarget,
                bookingState.service?.id
            ) {

                if (
                    bookingTarget != null &&
                    bookingState.service?.id != bookingTarget
                ) {

                    bookingTarget = null
                }
            }

            LaunchedEffect(
                showReviewEditor,
                reviewEditorState.bookingId,
                reviewEditorState.userId
            ) {

                if (
                    showReviewEditor &&
                    (
                            reviewEditorState.bookingId == null ||
                                    reviewEditorState.userId != user.id
                            )
                ) {

                    showReviewEditor = false
                }
            }


            // ==============================
            // ODPIRANJE UREJEVALNIKA
            // ==============================

            fun openEditor(target: Int) {

                if (
                    user.role != "owner" ||
                    hasActiveOperation()
                ) return

                resetSecondaryScreens()

                editorViewModel.open(target)
                editorTarget = target
            }


            // ==============================
            // ODPIRANJE REZERVACIJE
            // ==============================

            fun openBooking(service: ServiceDto) {

                val canBook =
                    canAccessMyBookings &&
                            user.id != service.ownerId &&
                            !hasActiveOperation()

                if (!canBook) return

                resetSecondaryScreens()

                bookingViewModel.open(service)
                bookingTarget = service.id
            }


            // ==============================
            // ZAPIRANJE REZERVACIJE
            // ==============================

            fun closeBooking() {

                if (
                    bookingViewModel.state.value.submitting
                ) return

                bookingViewModel.close()
                bookingTarget = null
            }


            // ==============================
            // ODPIRANJE MOJIH REZERVACIJ
            // ==============================

            fun openMyBookings() {

                if (
                    !canAccessMyBookings ||
                    hasActiveOperation()
                ) return

                resetSecondaryScreens()

                selectedServiceId = null

                myBookingsViewModel.selectTab(
                    BookingTab.UPCOMING
                )

                showOwnOffer = false
                showMyBookings = true
            }


            // ==============================
            // ZAPIRANJE MOJIH REZERVACIJ
            // ==============================

            fun closeMyBookings() {

                if (
                    myBookingsViewModel.state.value
                        .cancellingBookingId != null
                ) return

                myBookingsViewModel.clear()

                showMyBookings = false
                selectedServiceId = null
            }

            // ==============================
// ODPIRANJE UREJEVALNIKA OCENE
// ==============================

            fun openReviewEditor(item: MyBookingItem) {

                if (
                    !canAccessMyBookings ||
                    !showMyBookings ||
                    hasActiveOperation()
                ) return


                val opened =
                    reviewEditorViewModel.open(
                        item = item,
                        user = user
                    )


                if (opened) {

                    showReviewEditor = true
                }
            }


// ==============================
// ZAPIRANJE UREJEVALNIKA OCENE
// ==============================

            fun closeReviewEditor() {

                if (
                    reviewEditorViewModel.state.value.submitting
                ) return


                reviewEditorViewModel.close()

                showReviewEditor = false

                selectedServiceId = null


                myBookingsViewModel.selectTab(
                    BookingTab.PAST
                )

                showMyBookings = true
            }


            // ==============================
            // ODPIRANJE UPRAVLJANJA TERMINOV
            // ==============================

            fun openManageTimeSlots(service: ServiceDto) {

                if (
                    user.role != "owner" ||
                    user.id != service.ownerId ||
                    hasActiveOperation()
                ) return

                resetSecondaryScreens()

                selectedServiceId = null

                manageTimeSlotsViewModel.open(service)

                showManageTimeSlots = true
            }


            // ==============================
            // ZAPIRANJE UPRAVLJANJA TERMINOV
            // ==============================

            fun closeManageTimeSlots() {

                if (
                    manageTimeSlotsViewModel.state.value.busy
                ) return

                manageTimeSlotsViewModel.close()

                showManageTimeSlots = false
                selectedServiceId = null
            }


            // ==============================
            // ODPIRANJE REZERVACIJ STORITVE
            // ==============================

            fun openManageBookings(service: ServiceDto) {

                if (
                    user.role != "owner" ||
                    user.id != service.ownerId ||
                    hasActiveOperation()
                ) return

                resetSecondaryScreens()

                selectedServiceId = null

                manageBookingsViewModel.open(service)

                showManageBookings = true
            }


            // ==============================
            // ZAPIRANJE REZERVACIJ STORITVE
            // ==============================

            fun closeManageBookings() {

                if (
                    manageBookingsViewModel.state.value.busy
                ) return

                manageBookingsViewModel.close()

                showManageBookings = false
                selectedServiceId = null
            }

            fun logoutFromApp() {

                if (hasActiveOperation()) return

                resetSecondaryScreens()

                manageTimeSlotsViewModel.clear()
                manageBookingsViewModel.clear()
                reviewEditorViewModel.clear()

                showProfile = false
                showOwnOffer = false

                selectedServiceId = null
                guestMode = false

                servicesViewModel.clearFilters()

                authViewModel.logout()
            }

            fun selectBottomTab(tab: FitGridTab) {

                if (hasActiveOperation()) return

                when (tab) {

                    FitGridTab.DISCOVER -> {

                        resetSecondaryScreens()

                        showOwnOffer = false
                        selectedServiceId = null

                        servicesViewModel.clearFilters()
                    }

                    FitGridTab.OFFER -> {

                        if (user.role != "owner") return

                        resetSecondaryScreens()

                        selectedServiceId = null
                        showOwnOffer = true

                        servicesViewModel.clearFilters()
                    }

                    FitGridTab.BOOKINGS -> {

                        if (!canAccessMyBookings ||
                            (servicesViewModel.state.value as? ServicesUiState.Success)?.offline == true
                        ) return

                        showOwnOffer = false

                        openMyBookings()
                    }

                    FitGridTab.PROFILE -> {

                        resetSecondaryScreens()

                        selectedServiceId = null
                        showOwnOffer = false
                        showProfile = true
                    }

                    FitGridTab.LOGIN -> Unit
                }
            }


            // ==============================
            // PREVERJANJE DOSTOPA
            // ==============================

            val target = editorTarget

            val canShowBooking =
                bookingTarget != null &&
                        bookingState.service?.id == bookingTarget &&
                        bookingState.service?.ownerId != user.id &&
                        canAccessMyBookings

            val canShowManageTimeSlots =
                showManageTimeSlots &&
                        user.role == "owner" &&
                        manageTimeSlotsState.service?.ownerId == user.id

            val canShowManageBookings =
                showManageBookings &&
                        user.role == "owner" &&
                        manageBookingsState.service?.ownerId == user.id

            val canShowReviewEditor =

                showReviewEditor &&

                        showMyBookings &&

                        canAccessMyBookings &&

                        reviewEditorState.serviceId != null &&

                        reviewEditorState.bookingId != null &&

                        reviewEditorState.userId == user.id


            // ==============================
            // NAVIGACIJA
            // ==============================

            val myBookingsState by
            myBookingsViewModel.state.collectAsStateWithLifecycle()

            val servicesState by
            servicesViewModel.state.collectAsStateWithLifecycle()
            val servicesOffline =
                (servicesState as? ServicesUiState.Success)?.offline == true

            val selectedBottomTab = when {

                showProfile -> FitGridTab.PROFILE

                showMyBookings -> FitGridTab.BOOKINGS

                showOwnOffer && user.role == "owner" ->
                    FitGridTab.OFFER

                else -> FitGridTab.DISCOVER
            }

            val showBottomNavigation =
                selectedServiceId == null &&
                        editorTarget == null &&
                        bookingTarget == null &&
                        !showManageTimeSlots &&
                        !showManageBookings &&
                        !showReviewEditor

            Column(
                modifier = Modifier.fillMaxSize()
            ) {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {


                    when {

                        // ==============================
                        // ODDAJANJE OCENE
                        // ==============================

                        canShowReviewEditor -> {

                            ReviewEditorScreen(

                                viewModel = reviewEditorViewModel,

                                onBack = {

                                    closeReviewEditor()
                                },

                                onFinished = {

                                    closeReviewEditor()

                                    servicesViewModel.refresh()
                                }
                            )
                        }


                        // ==============================
                        // REZERVACIJE LASTNIKOVE STORITVE
                        // ==============================

                        canShowManageBookings -> {

                            ManageBookingsScreen(
                                viewModel = manageBookingsViewModel,

                                onBack = {
                                    closeManageBookings()
                                }
                            )
                        }


                        // ==============================
                        // UPRAVLJANJE TERMINOV
                        // ==============================

                        canShowManageTimeSlots -> {

                            ManageTimeSlotsScreen(
                                viewModel = manageTimeSlotsViewModel,

                                onBack = {
                                    closeManageTimeSlots()
                                }
                            )
                        }


                        // ==============================
                        // MOJE REZERVACIJE
                        // ==============================

                        showMyBookings && canAccessMyBookings -> {

                            MyBookingsScreen(

                                viewModel = myBookingsViewModel,

                                onBack = {

                                    closeMyBookings()
                                },

                                onReview = { item ->

                                    openReviewEditor(item)
                                }
                            )
                        }

                        // ==============================
                        // ZASLON ZA REZERVACIJO
                        // ==============================

                        canShowBooking -> {

                            BookingScreen(
                                viewModel = bookingViewModel,

                                onBack = {

                                    if (
                                        bookingViewModel.state.value
                                            .submissionUncertain
                                    ) {

                                        openMyBookings()

                                    } else {

                                        closeBooking()
                                    }
                                },

                                onFinished = {

                                    openMyBookings()

                                    servicesViewModel.refresh()
                                }
                            )
                        }


                        // ==============================
                        // USTVARJANJE IN UREJANJE STORITVE
                        // ==============================

                        user.role == "owner" && target != null -> {

                            LaunchedEffect(target) {

                                if (
                                    editorViewModel.state.value.target != target
                                ) {

                                    editorViewModel.open(target)
                                }
                            }

                            ServiceEditorScreen(
                                state = editorState,
                                viewModel = editorViewModel,

                                onBack = {

                                    editorViewModel.close()
                                    editorTarget = null
                                },

                                onSaved = {

                                    editorViewModel.close()
                                    editorTarget = null
                                    selectedServiceId = null

                                    servicesViewModel.clearFilters()
                                    servicesViewModel.refresh()
                                }
                            )
                        }

                        // ==============================
                        // UPORABNIŠKI PROFIL
                        // ==============================

                        showProfile -> {

                            BackHandler {
                                selectBottomTab(FitGridTab.DISCOVER)
                            }

                            ProfileScreen(
                                user = user,

                                onLogout = {
                                    logoutFromApp()
                                },

                                logoutEnabled = !hasActiveOperation(),

                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                            )
                        }


                        // ==============================
                        // SEZNAM IN PODROBNOSTI STORITEV
                        // ==============================

                        else -> {

                            BrowseScreen(
                                user = user,

                                selectedServiceId = selectedServiceId,

                                onServiceClick = {
                                    selectedServiceId = it
                                },

                                onBack = {
                                    selectedServiceId = null
                                },


                                // ==============================
                                // ODJAVA
                                // ==============================

                                onSessionAction = {

                                    if (!hasActiveOperation()) {

                                        resetSecondaryScreens()

                                        manageTimeSlotsViewModel.clear()
                                        manageBookingsViewModel.clear()
                                        reviewEditorViewModel.clear()

                                        selectedServiceId = null
                                        guestMode = false

                                        servicesViewModel.clearFilters()

                                        authViewModel.logout()
                                    }
                                },


                                // ==============================
                                // USTVARJANJE STORITVE
                                // ==============================

                                onCreateService =
                                    if (user.role == "owner") {

                                        { openEditor(0) }

                                    } else {

                                        null
                                    },


                                // ==============================
                                // UREJANJE STORITVE
                                // ==============================

                                onEditService =
                                    if (user.role == "owner") {

                                        { id -> openEditor(id) }

                                    } else {

                                        null
                                    },


                                // ==============================
                                // REZERVIRANJE TERMINA
                                // ==============================

                                onBook =
                                    if (canAccessMyBookings) {

                                        { service ->
                                            openBooking(service)
                                        }

                                    } else {

                                        null
                                    },


                                // ==============================
                                // MOJE REZERVACIJE
                                // ==============================

                                onMyBookings =
                                    if (canAccessMyBookings) {

                                        { openMyBookings() }

                                    } else {

                                        null
                                    },


                                // ==============================
                                // UPRAVLJANJE TERMINOV
                                // ==============================

                                onManageTimeSlots =
                                    if (user.role == "owner") {

                                        { service ->
                                            openManageTimeSlots(service)
                                        }

                                    } else {

                                        null
                                    },


                                // ==============================
                                // REZERVACIJE LASTNIKOVE STORITVE
                                // ==============================

                                onManageBookings =
                                    if (user.role == "owner") {

                                        { service ->
                                            openManageBookings(service)
                                        }

                                    } else {

                                        null
                                    },

                                servicesViewModel = servicesViewModel,
                                ownOfferOnly = showOwnOffer,
                                useBottomNavigation = true
                            )
                        }
                    }
                }

                if (showBottomNavigation) {

                    FitGridBottomBar(

                        userRole = user.role,

                        selectedTab = selectedBottomTab,

                        onTabSelected = { tab ->

                            selectBottomTab(tab)
                        },

                        enabled =
                            !hasActiveOperation() &&
                                    myBookingsState.cancellingBookingId == null,
                        bookingsEnabled = !servicesOffline || showMyBookings
                    )
                }
            }
        }


        // ==============================
        // NAPAKA PRI PREVERJANJU SEJE
        // ==============================

        is AuthUiState.SessionError -> {

            var offlineBrowseMode by rememberSaveable {
                mutableStateOf(false)
            }

            if (offlineBrowseMode) {

                BrowseScreen(
                    user = null,

                    selectedServiceId = selectedServiceId,

                    onServiceClick = {
                        selectedServiceId = it
                    },

                    onBack = {
                        selectedServiceId = null
                    },

                    onSessionAction = {
                        selectedServiceId = null
                        offlineBrowseMode = false
                    },

                    sessionActionLabel = "Preveri sejo"
                )

            } else {

                Scaffold { padding ->

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(padding)
                            .padding(24.dp),

                        verticalArrangement =
                            Arrangement.Center,

                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text = current.message,
                            color = MaterialTheme.colorScheme.error
                        )

                        Spacer(
                            modifier = Modifier.height(16.dp)
                        )

                        Button(
                            onClick = {
                                authViewModel.observeSession()
                            }
                        ) {
                            Text("Poskusi znova")
                        }

                        OutlinedButton(
                            onClick = {
                                selectedServiceId = null
                                offlineBrowseMode = true
                            }
                        ) {
                            Text("Nadaljuj brez povezave")
                        }

                        TextButton(
                            onClick = {
                                selectedServiceId = null
                                guestMode = false
                                authViewModel.logout()
                            }
                        ) {
                            Text("Odjava")
                        }
                    }
                }
            }
        }
    }
}


// ==============================
// NAVIGACIJA MED STORITVAMI
// ==============================

@Composable
fun BrowseScreen(
    user: UserDto?,
    selectedServiceId: Int?,
    onServiceClick: (Int) -> Unit,
    onBack: () -> Unit,
    onSessionAction: () -> Unit,
    onCreateService: (() -> Unit)? = null,
    onEditService: ((Int) -> Unit)? = null,
    servicesViewModel: ServicesViewModel = viewModel(),
    sessionActionLabel: String? = null,
    onBook: ((ServiceDto) -> Unit)? = null,
    onLogin: (() -> Unit)? = null,
    onMyBookings: (() -> Unit)? = null,
    onManageTimeSlots: ((ServiceDto) -> Unit)? = null,
    onManageBookings: ((ServiceDto) -> Unit)? = null,
    ownOfferOnly: Boolean = false,
    useBottomNavigation: Boolean = false
) {

    if (selectedServiceId == null) {

        ServicesScreen(
            user = user,

            onServiceClick = onServiceClick,

            onSessionAction = onSessionAction,

            onCreateService = onCreateService,

            onEditService = onEditService,

            viewModel = servicesViewModel,

            sessionActionLabel = sessionActionLabel,

            onMyBookings = onMyBookings,

            onManageTimeSlots = onManageTimeSlots,

            onManageBookings = onManageBookings,
            ownOfferOnly = ownOfferOnly,
            useBottomNavigation = useBottomNavigation
        )

    } else {

        ServiceDetailScreen(
            serviceId = selectedServiceId,

            onBack = onBack,

            user = user,

            onBook = onBook,

            onLogin = onLogin
        )
    }
}


// ==============================
// SEZNAM ŠPORTNIH STORITEV
// ==============================

@Composable
fun ServicesScreen(
    user: UserDto?,
    onServiceClick: (Int) -> Unit,
    onSessionAction: () -> Unit,
    onCreateService: (() -> Unit)? = null,
    onEditService: ((Int) -> Unit)? = null,
    viewModel: ServicesViewModel = viewModel(),
    sessionActionLabel: String? = null,
    onMyBookings: (() -> Unit)? = null,
    onManageTimeSlots: ((ServiceDto) -> Unit)? = null,
    onManageBookings: ((ServiceDto) -> Unit)? = null,
    ownOfferOnly: Boolean = false,
    useBottomNavigation: Boolean = false
) {

    val state by viewModel.state.collectAsStateWithLifecycle()
    val filters by viewModel.filters.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("fitgrid_recent", Context.MODE_PRIVATE) }
    val historyKey = "recent_${user?.id ?: "guest"}"
    var recent by remember(historyKey) {
        mutableStateOf(prefs.getString(historyKey, "").orEmpty().split(",").mapNotNull { it.toIntOrNull() }.distinct().take(10))
    }
    var category by rememberSaveable(historyKey, ownOfferOnly) { mutableStateOf("Vse") }
    val green = Color(0xFF12372A)
    val lime = Color(0xFFD4F478)
    Scaffold(containerColor = Color(0xFFF6F7F4)) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).consumeWindowInsets(padding).imePadding(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(bottom = 12.dp)
        ) {
            item(key = "hero") {
                val greetingProgress = remember { Animatable(0f) }
                LaunchedEffect(user?.id, ownOfferOnly) {
                    greetingProgress.snapTo(0f)
                    greetingProgress.animateTo(1f, tween(durationMillis = 450, easing = FastOutSlowInEasing))
                }
                val firstName = user?.fullName?.trim()?.substringBefore(" ").orEmpty()
                Column(
                    Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 26.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("FitGrid.", color = green, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.weight(1f))
                        if (!useBottomNavigation) TextButton(onClick = onSessionAction) {
                            Text(sessionActionLabel ?: if (user == null) "Prijava" else "Odjava")
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                alpha = greetingProgress.value
                                translationY = (1f - greetingProgress.value) * 8.dp.toPx()
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = when {
                                ownOfferOnly -> "Moja ponudba"
                                firstName.isNotBlank() -> "Živjo, $firstName!"
                                else -> "Živjo!"
                            },
                            color = green,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (ownOfferOnly) "Storitve, termini in rezervacije." else "Kakšno vadbo iščeš danes?",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            if (!useBottomNavigation && user?.role in listOf("athlete", "owner") && onMyBookings != null) {
                item { OutlinedButton(onClick = onMyBookings, enabled = (state as? ServicesUiState.Success)?.offline != true, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) { Text("Moje rezervacije") } }
            }
            when (val current = state) {
                ServicesUiState.Loading -> item { Column(Modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) { CircularProgressIndicator(); Spacer(Modifier.height(12.dp)); Text("Nalagam športne storitve ...") } }
                is ServicesUiState.Error -> item { Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) { Text(current.message, color = MaterialTheme.colorScheme.error); Button(onClick = viewModel::refresh) { Text("Poskusi znova") } } }
                is ServicesUiState.Success -> {
                    val base = if (ownOfferOnly) current.services.filter { user?.role == "owner" && it.ownerId == user.id } else current.services
                    // Keep the filters accessible when a search has no results.
                    val emptyOwnOffer = ownOfferOnly && user?.role == "owner" &&
                            !current.offline && base.isEmpty() &&
                            !filters.hasActiveFilters && filters.priceError == null
                    val activeCategory = if (ownOfferOnly || current.offline || (user == null && category == "Priljubljeno")) "Vse" else category
                    val visible = when (activeCategory) {
                        "Priljubljeno" -> base.filter { it.reviewCount > 0 }.sortedByDescending { it.reviewCount }
                        "Nedavno" -> recent.mapNotNull { id -> base.firstOrNull { it.id == id } }
                        "Ugodno" -> base.sortedBy { it.pricePerSlot }
                        else -> base
                    }
                    if (user?.role == "owner" && onCreateService != null && (ownOfferOnly || !useBottomNavigation)) {
                        item {
                            Button(
                                onClick = onCreateService,
                                enabled = !current.offline,
                                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                                    .then(if (ownOfferOnly) Modifier.heightIn(min = 52.dp) else Modifier)
                            ) { Text("+ Nova storitev") }
                        }
                    }
                    if (current.offline) {
                        item { Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)) { Text("Ni internetne povezave. Prikazani so zadnji shranjeni podatki.", Modifier.padding(16.dp), color = MaterialTheme.colorScheme.onErrorContainer) } }
                    } else {
                        if (!emptyOwnOffer) {
                            item { Box(Modifier.padding(horizontal = 16.dp)) { ServiceFiltersScreen(viewModel) } }
                        }
                        if (!ownOfferOnly) item {
                            Column(Modifier.padding(horizontal = 16.dp)) {
                                Text("Odkrij po svoje", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(12.dp))
                                Row(Modifier.fillMaxWidth().selectableGroup(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    val categories = if (user == null) listOf("Vse", "Nedavno", "Ugodno") else listOf("Vse", "Priljubljeno", "Nedavno", "Ugodno")
                                    categories.forEach { name ->
                                        val selected = activeCategory == name
                                        Column(Modifier.weight(1f).selectable(selected = selected, role = Role.Tab, onClick = { category = name }).padding(vertical = 2.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                                            Surface(shape = RoundedCornerShape(17.dp), color = if (selected) lime else Color(0xFFE0EEE4)) {
                                                Box(Modifier.size(58.dp), contentAlignment = Alignment.Center) {
                                                    DiscoverCategoryIcon(name, Modifier.size(26.dp))
                                                }
                                            }
                                            Text(name, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    item {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(if (ownOfferOnly) "Moje storitve" else "Športne aktivnosti", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(if (filters.priceError != null && !current.offline) "Preverite vnos cene." else "${visible.size} storitev", style = MaterialTheme.typography.bodySmall)
                            }
                            TextButton(onClick = viewModel::refresh) { Text("Osveži") }
                        }
                    }
                    if (!current.offline && filters.priceError != null) {
                        item { Text(filters.priceError.orEmpty(), Modifier.padding(16.dp), color = MaterialTheme.colorScheme.error) }
                    } else if (emptyOwnOffer) {
                        item(key = "empty-own-offer") {
                            EmptyOwnOffer(onCreateService = onCreateService)
                        }
                    } else if (visible.isEmpty()) {
                        item { Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(when { filters.hasActiveFilters -> "Ni najdenih storitev."; activeCategory == "Nedavno" -> "Še ni nedavno ogledanih storitev."; activeCategory == "Priljubljeno" -> "Še ni ocenjenih storitev."; ownOfferOnly && current.offline -> "Ni shranjenih storitev za prikaz."; ownOfferOnly -> "Še nimaš objavljenih storitev."; else -> "Trenutno ni športnih storitev." })
                            if (filters.hasActiveFilters) TextButton(onClick = viewModel::clearFilters) { Text("Ponastavi filtre") }
                        } }
                    } else items(visible, key = { it.id }) { service ->
                        val canManage = !current.offline && user?.role == "owner" && user.id == service.ownerId && (ownOfferOnly || !useBottomNavigation)
                        Box(Modifier.padding(horizontal = 16.dp)) {
                            ServiceCard(service = service, showRatings = user != null && !current.offline,
                                onClick = {
                                    recent = (listOf(service.id) + recent).distinct().take(10)
                                    prefs.edit().putString(historyKey, recent.joinToString(",")).apply()
                                    onServiceClick(service.id)
                                },
                                onEdit = if (canManage && onEditService != null) ({ onEditService(service.id) }) else null,
                                onManageTimeSlots = if (canManage && onManageTimeSlots != null) ({ onManageTimeSlots(service) }) else null,
                                onManageBookings = if (canManage && onManageBookings != null) ({ onManageBookings(service) }) else null)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyOwnOffer(onCreateService: (() -> Unit)?) {
    val green = Color(0xFF12372A)
    val muted = Color(0xFF68746B)
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 38.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(shape = RoundedCornerShape(20.dp), color = Color(0xFFE0EEE4)) {
            Box(Modifier.size(72.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(32.dp)) {
                    val cell = size.width * 0.34f
                    val gap = size.width * 0.12f
                    val origin = (size.width - 2 * cell - gap) / 2f
                    for (x in 0..1) for (y in 0..1) {
                        drawRoundRect(
                            color = green,
                            topLeft = Offset(origin + x * (cell + gap), origin + y * (cell + gap)),
                            size = Size(cell, cell),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
                            style = Stroke(1.7.dp.toPx())
                        )
                    }
                }
            }
        }
        Text(
            "Tvoja ponudba je še prazna",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = green,
            textAlign = TextAlign.Center
        )
        Text(
            "Ustvari svojo prvo športno storitev, dodaj termine in začni sprejemati rezervacije.",
            style = MaterialTheme.typography.bodyMedium,
            color = muted,
            textAlign = TextAlign.Center
        )
        if (onCreateService != null) {
            TextButton(onClick = onCreateService) {
                Text("Ustvari prvo storitev →", color = green, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

@Composable
fun ServiceCard(
    service: ServiceDto,
    onClick: () -> Unit,
    onEdit: (() -> Unit)? = null,
    onManageTimeSlots: (() -> Unit)? = null,
    onManageBookings: (() -> Unit)? = null,
    showRatings: Boolean = false
) {
    val green = Color(0xFF214B32)
    val muted = Color(0xFF68746B)
    val ink = Color(0xFF19271E)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White, contentColor = ink),
        border = BorderStroke(1.dp, Color(0xFFE3E7E1)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier.width(82.dp).height(100.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFE7EDE3)),
                    contentAlignment = Alignment.Center
                ) {
                    val illustration = sportIllustration(service)
                    if (illustration != null) {
                        Image(painter = painterResource(illustration), contentDescription = null,
                            modifier = Modifier.fillMaxSize().padding(6.dp), contentScale = ContentScale.Fit)
                    } else {
                        Canvas(Modifier.size(40.dp)) {
                            val r = size.minDimension * .4f
                            drawCircle(green, r, style = Stroke(2.dp.toPx()))
                            drawLine(green, Offset(center.x-r, center.y), Offset(center.x+r, center.y), 2.dp.toPx())
                            drawLine(green, Offset(center.x, center.y-r), Offset(center.x, center.y+r), 2.dp.toPx())
                        }
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(service.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = ink)
                    Text(service.venueName, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF515C54))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Canvas(Modifier.size(13.dp)) {
                            val p = Path().apply {
                                moveTo(size.width / 2, size.height * .95f)
                                cubicTo(0f, size.height * .5f, 0f, size.height * .08f, size.width / 2, size.height * .08f)
                                cubicTo(size.width, size.height * .08f, size.width, size.height * .5f, size.width / 2, size.height * .95f)
                                close()
                            }
                            drawPath(p, muted, style = Stroke(1.3.dp.toPx()))
                            drawCircle(muted, size.width * .12f, Offset(size.width / 2, size.height * .35f))
                        }
                        Text(service.location, style = MaterialTheme.typography.bodySmall, color = muted)
                    }
                    if (showRatings) {
                        val rating = service.averageRating
                        if (rating != null && service.reviewCount > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text("★", color = Color(0xFFB77D18), style = MaterialTheme.typography.bodyMedium)
                                Text(String.format(Locale.forLanguageTag("sl-SI"), "%.1f", rating), fontWeight = FontWeight.Medium, style = MaterialTheme.typography.bodyMedium)
                                Text("(${service.reviewCount} ${reviewCountLabel(service.reviewCount)})", color = muted, style = MaterialTheme.typography.bodySmall)
                            }
                        } else Text("Še brez ocen", color = muted, style = MaterialTheme.typography.bodySmall)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(String.format(Locale.forLanguageTag("sl-SI"), "%.2f €", service.pricePerSlot), style = MaterialTheme.typography.titleMedium, color = green, fontWeight = FontWeight.Bold)
                        Text("/ termin", style = MaterialTheme.typography.bodySmall, color = muted)
                        Spacer(Modifier.weight(1f))
                        Canvas(Modifier.size(14.dp)) {
                            drawLine(green, Offset(size.width*.35f,size.height*.2f), Offset(size.width*.65f,size.height*.5f), 1.7.dp.toPx(), StrokeCap.Round)
                            drawLine(green, Offset(size.width*.65f,size.height*.5f), Offset(size.width*.35f,size.height*.8f), 1.7.dp.toPx(), StrokeCap.Round)
                        }
                    }
                }
            }
            if (onEdit != null || onManageTimeSlots != null || onManageBookings != null) {
                Spacer(Modifier.height(12.dp))
                HorizontalDivider(color = Color(0xFFE3E7E1))
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (onEdit != null) OutlinedButton(onClick = onEdit, modifier = Modifier.weight(1f)) { Text("Uredi") }
                    if (onManageTimeSlots != null) OutlinedButton(onClick = onManageTimeSlots, modifier = Modifier.weight(1f)) { Text("Termini") }
                }
                if (onManageBookings != null) Button(onClick = onManageBookings, modifier = Modifier.fillMaxWidth()) { Text("Rezervacije") }
            }
        }
    }
}


private fun sportIllustration(service: ServiceDto): Int? {
    val name = Normalizer.normalize("${service.sport} ${service.title}", Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "").lowercase(Locale.ROOT)
    fun matches(vararg words: String) = words.any { name.contains(it) }
    return when {
        matches("namizni tenis", "ping pong", "ping-pong", "table tennis") -> R.drawable.sport_table_tennis
        matches("osebni trener", "osebno trenerstvo", "personal train", "osebna vadba") -> R.drawable.sport_personal_trainer
        matches("pilates") -> R.drawable.sport_pilates
        matches("funkcional", "functional", "crossfit") -> R.drawable.sport_functional
        matches("badminton") -> R.drawable.sport_badminton
        matches("tenis", "tennis") -> R.drawable.sport_tennis
        matches("odbojk", "volleyball") -> R.drawable.sport_volleyball
        matches("kosark", "basketball") -> R.drawable.sport_basketball
        matches("nogomet", "football", "soccer") -> R.drawable.sport_football
        matches("plavan", "swim") -> R.drawable.sport_swimming
        matches("golf") -> R.drawable.sport_golf
        matches("ples", "dance", "zumba") -> R.drawable.sport_dance
        matches("fitnes", "fitness", "gym") -> R.drawable.sport_fitness
        else -> null
    }
}

@Composable
private fun DiscoverCategoryIcon(name: String, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val u = size.minDimension / 24f
        val c = Color(0xFF12372A)
        val stroke = Stroke(1.8f*u, cap = StrokeCap.Round)
        fun line(x: Float,y: Float,a: Float,b: Float) = drawLine(c, Offset(x*u,y*u), Offset(a*u,b*u), stroke.width, StrokeCap.Round)
        fun path(block: Path.() -> Unit) = drawPath(Path().apply(block), c, style = stroke)
        when (name) {
            "Vse" -> for (x in listOf(3f,13f)) for (y in listOf(3f,13f)) {
                drawCircle(c, 3.2f*u, Offset((x+4)*u,(y+4)*u), style = stroke)
            }
            "Priljubljeno" -> path {
                moveTo(12*u,2*u); cubicTo(14*u,8*u,20*u,9*u,20*u,15*u)
                cubicTo(20*u,24*u,4*u,24*u,4*u,15*u)
                cubicTo(4*u,11*u,8*u,8*u,8*u,6*u); lineTo(10*u,11*u); quadraticTo(14*u,7*u,12*u,2*u); close()
            }
            "Nedavno" -> {
                drawArc(c, 215f, 300f, false, Offset(3*u,3*u), Size(18*u,18*u), style = stroke)
                line(3f,4f,3f,10f); line(3f,10f,9f,10f); line(12f,7f,12f,12f); line(12f,12f,16f,14f)
            }
            else -> {
                path { moveTo(3*u,3*u); lineTo(12*u,3*u); lineTo(22*u,13*u); lineTo(13*u,22*u); lineTo(3*u,12*u); close() }
                drawCircle(c, 1.5f*u, Offset(8*u,8*u), style = stroke)
            }
        }
    }
}

private fun reviewCountLabel(count: Int): String = when (count % 100) {
    1 -> "ocena"
    2 -> "oceni"
    3, 4 -> "ocene"
    else -> "ocen"
}
