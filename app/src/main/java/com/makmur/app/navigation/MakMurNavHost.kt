package com.makmur.app.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusTarget
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.makmur.app.data.session.SessionStore
import com.makmur.app.data.submission.SubmissionType
import com.makmur.app.ui.component.FavoriteControls
import com.makmur.app.ui.component.LoginRequiredSheet
import com.makmur.app.ui.screen.admin.AdminCategoriesScreen
import com.makmur.app.ui.screen.admin.AdminHomeScreen
import com.makmur.app.ui.screen.admin.AdminMenusScreen
import com.makmur.app.ui.screen.admin.AdminPlacesScreen
import com.makmur.app.ui.screen.admin.AdminSubmissionScreen
import com.makmur.app.ui.screen.admin.AdminSubmissionsScreen
import com.makmur.app.ui.screen.auth.AuthFormScreen
import com.makmur.app.ui.screen.auth.AuthViewModel
import com.makmur.app.ui.screen.auth.WelcomeScreen
import com.makmur.app.ui.screen.catalog.CategoryScreen
import com.makmur.app.ui.screen.catalog.PlaceDetailScreen
import com.makmur.app.ui.screen.favorite.FavoritesScreen
import com.makmur.app.ui.screen.favorite.FavoritesViewModel
import com.makmur.app.ui.screen.home.HomeScreen
import com.makmur.app.ui.screen.profile.ProfileScreen
import com.makmur.app.ui.screen.submission.SubmissionScreen

@Composable
fun MakMurNavHost() {
    val nav = rememberNavController()
    val auth: AuthViewModel = viewModel()
    val favorites: FavoritesViewModel = viewModel()
    val session by auth.session.collectAsState()
    val user = session?.user
    val currentRoute = nav.currentBackStackEntryAsState().value?.destination?.route
    val snackbar = remember { SnackbarHostState() }
    var askLogin by rememberSaveable { mutableStateOf(false) }

    // Budget yang dipilih di Home, diteruskan sekali ke halaman Kategori.
    var budget by rememberSaveable { mutableStateOf<Int?>(null) }

    // Kalau sesi tersimpan masih ada, aplikasi langsung membuka Home.
    val startRoute = rememberSaveable { if (user == null) "welcome" else MainTab.HOME.route }

    // Sesi bisa berakhir dari layar mana saja (logout atau ditolak server), lalu kembali ke awal.
    var signedIn by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(user?.id) {
        favorites.useAccount(user?.id)
        if (user != null) {
            signedIn = true
        } else if (signedIn) {
            signedIn = false
            nav.navigate("welcome") {
                popUpTo(nav.graph.id) { inclusive = true }
                launchSingleTop = true
            }
            if (SessionStore.endedByServer) snackbar.showSnackbar("Sesi kamu sudah berakhir. Silakan masuk lagi.")
        }
    }

    LaunchedEffect(favorites.message) {
        favorites.message?.let {
            snackbar.showSnackbar(it)
            favorites.clearMessage()
        }
    }

    val openPlace: (Long) -> Unit = { nav.navigate("place/$it") { launchSingleTop = true } }
    val openAdmin = { nav.navigate("admin_home") { launchSingleTop = true } }
    val openAdminPlaces = { nav.navigate("admin_places") { launchSingleTop = true } }
    val openSubmission: (String) -> Unit = { type -> nav.navigate("submission/$type") { launchSingleTop = true } }
    val openLogin = {
        auth.clearErrors()
        nav.navigate("login") { launchSingleTop = true }
    }
    // Pindah antara Masuk dan Daftar tanpa menumpuk layar.
    val switchForm: (String, String) -> Unit = { from, to ->
        auth.clearErrors()
        nav.navigate(to) {
            popUpTo(from) { inclusive = true }
            launchSingleTop = true
        }
    }
    val openRegister = {
        auth.clearErrors()
        nav.navigate("register") { launchSingleTop = true }
    }
    // Guest yang memilih fitur khusus akun ditawari login, bukan dipindahkan (REQ-AUTH-007).
    val openTab: (MainTab) -> Unit = { tab ->
        if (tab.needsAccount && user == null) {
            askLogin = true
        } else {
            auth.clearErrors()
            nav.navigate(tab.route) {
                popUpTo(MainTab.HOME.route) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }
    }
    val favoriteControls = FavoriteControls(favorites.ids, favorites.pending) { place ->
        if (user == null) askLogin = true else favorites.toggle(place)
    }

    Scaffold(
        // Android 8 memberi fokus ke bagian pertama yang bisa menerimanya saat aplikasi dibuka.
        // Tanpa ini kolom cari yang kena, lalu keyboard muncul sendiri.
        modifier = Modifier.focusTarget(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (MainTab.entries.any { it.route == currentRoute }) MakMurBottomBar(currentRoute, openTab)
        }
    ) { innerPadding ->
        NavHost(
            navController = nav,
            startDestination = startRoute,
            modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding),
            // Animasi bawaannya 0,7 detik, terlalu dekat dengan batas 1 detik di PERF-001.
            enterTransition = { fadeIn(tween(150)) },
            exitTransition = { fadeOut(tween(150)) }
        ) {
            composable("welcome") {
                WelcomeScreen(
                    onLoginClick = openLogin,
                    onRegisterClick = openRegister,
                    onGuestClick = { nav.navigate(MainTab.HOME.route) { launchSingleTop = true } }
                )
            }

            composable("login") {
                LaunchedEffect(user == null) {
                    if (user != null) {
                        nav.navigate(MainTab.HOME.route) {
                            popUpTo(nav.graph.id) { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                }

                AuthFormScreen(
                    isRegister = false,
                    onBack = nav::back,
                    onSwitch = { switchForm("login", "register") },
                    initialEmail = auth.loginEmail,
                    busy = auth.busy,
                    fieldErrors = auth.fieldErrors,
                    serverMessage = auth.message,
                    successMessage = auth.successMessage,
                    onEdited = auth::clearErrors,
                    onSubmit = { _, email, password -> auth.login(email, password) }
                )
            }

            composable("register") {
                LaunchedEffect(auth.registeredEmail) {
                    if (auth.registeredEmail != null) {
                        nav.navigate("login") {
                            popUpTo("register") { inclusive = true }
                            launchSingleTop = true
                        }
                        auth.clearRegistration()
                    }
                }

                AuthFormScreen(
                    isRegister = true,
                    onBack = nav::back,
                    onSwitch = { switchForm("register", "login") },
                    busy = auth.busy,
                    fieldErrors = auth.fieldErrors,
                    serverMessage = auth.message,
                    onEdited = auth::clearErrors,
                    onSubmit = auth::register
                )
            }

            composable(MainTab.HOME.route) {
                HomeScreen(
                    user = user,
                    favorites = favoriteControls,
                    onProfile = { openTab(MainTab.PROFILE) },
                    onAdmin = openAdmin,
                    onBudget = {
                        budget = it
                        openTab(MainTab.CATEGORY)
                    },
                    onOpenPlace = openPlace
                )
            }

            composable(MainTab.CATEGORY.route) {
                CategoryScreen(budget, onBudgetUsed = { budget = null }, onOpenPlace = openPlace)
            }

            composable(MainTab.FAVORITES.route) {
                if (user != null) FavoritesScreen(favorites, favoriteControls, openPlace, onBrowse = { openTab(MainTab.HOME) })
            }

            composable(MainTab.PROFILE.route) {
                if (user != null) ProfileScreen(
                    user = user,
                    busy = auth.busy,
                    error = auth.message,
                    onFavorites = { openTab(MainTab.FAVORITES) },
                    onSuggestPlace = { openSubmission(SubmissionType.PLACE) },
                    onFeedback = { openSubmission(SubmissionType.FEEDBACK) },
                    onAdmin = openAdmin,
                    onLogout = auth::logout
                )
            }

            composable(
                route = "place/{placeId}",
                arguments = listOf(navArgument("placeId") { type = NavType.LongType })
            ) { entry ->
                val placeId = requireNotNull(entry.arguments).getLong("placeId")
                PlaceDetailScreen(placeId, favoriteControls, onBack = nav::back)
            }

            // Dibuka dari Profil, jadi Guest selalu ditawari login lebih dulu (REQ-SUB-008).
            composable("submission/{type}") {
                if (user != null) SubmissionScreen(onBack = nav::back)
            }

            // Layar Admin hanya ditampilkan untuk role admin. Server juga memeriksa role di setiap permintaan.
            composable("admin_home") {
                if (user?.isAdmin == true) AdminHomeScreen(
                    onBack = nav::back,
                    onPlaces = openAdminPlaces,
                    onCategories = { nav.navigate("admin_categories") { launchSingleTop = true } },
                    onSubmissions = { nav.navigate("admin_submissions") { launchSingleTop = true } }
                )
            }

            composable("admin_places") {
                if (user?.isAdmin == true) AdminPlacesScreen(
                    onBack = nav::back,
                    onMenus = { nav.navigate("admin_menus/$it") { launchSingleTop = true } }
                )
            }

            composable("admin_categories") {
                if (user?.isAdmin == true) AdminCategoriesScreen(onBack = nav::back)
            }

            composable(
                route = "admin_menus/{placeId}",
                arguments = listOf(navArgument("placeId") { type = NavType.LongType })
            ) {
                if (user?.isAdmin == true) AdminMenusScreen(onBack = nav::back)
            }

            composable("admin_submissions") {
                if (user?.isAdmin == true) AdminSubmissionsScreen(
                    onBack = nav::back,
                    onOpen = { nav.navigate("admin_submission/$it") { launchSingleTop = true } }
                )
            }

            composable(
                route = "admin_submission/{submissionId}",
                arguments = listOf(navArgument("submissionId") { type = NavType.LongType })
            ) {
                if (user?.isAdmin == true) AdminSubmissionScreen(onBack = nav::back, onPlaces = openAdminPlaces)
            }
        }
    }

    if (askLogin) {
        LoginRequiredSheet(
            onLogin = {
                askLogin = false
                openLogin()
            },
            onRegister = {
                askLogin = false
                openRegister()
            },
            onDismiss = { askLogin = false }
        )
    }
}

// Ketukan ganda pada tombol Kembali hanya dihitung sekali, supaya tidak berakhir di layar kosong.
private fun NavController.back() {
    if (currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED) popBackStack()
}
