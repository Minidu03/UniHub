package com.minidu03.unihub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.minidu03.unihub.data.model.*
import com.minidu03.unihub.navigation.Routes
import com.minidu03.unihub.ui.screens.auth.*
import com.minidu03.unihub.ui.screens.boarding.*
import com.minidu03.unihub.ui.screens.eduhub.*
import com.minidu03.unihub.ui.screens.home.HomeScreen
import com.minidu03.unihub.ui.screens.marketplace.*
import com.minidu03.unihub.ui.screens.onboarding.OnboardingScreen
import com.minidu03.unihub.ui.screens.profile.ProfileScreen
import com.minidu03.unihub.ui.screens.splash.SplashScreen
import com.minidu03.unihub.ui.screens.uniride.*
import com.minidu03.unihub.ui.theme.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            UniHubTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    UniHubApp()
                }
            }
        }
    }
}

// Routes that show the bottom navigation bar
val bottomNavRoutes = setOf(
    Routes.HOME,
    Routes.MARKETPLACE,
    Routes.BOARDING,
    Routes.EDU_HUB,
    Routes.PROFILE,
    Routes.UNI_RIDE
)

@Composable
fun UniHubApp() {
    val navController = rememberNavController()
    val isLoggedIn = FirebaseAuth.getInstance().currentUser != null

    var selectedBoardingPlace by remember { mutableStateOf<BoardingPlace?>(null) }
    var selectedBusiness by remember { mutableStateOf<Business?>(null) }
    var selectedMaterial by remember { mutableStateOf<EduMaterial?>(null) }
    var selectedTutor by remember { mutableStateOf<TutorListing?>(null) }
    var selectedRide by remember { mutableStateOf<Ride?>(null) }

    // Observe current route
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Show bottom nav only on main screens
    val showBottomNav = currentRoute in bottomNavRoutes

    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                UniHubBottomNav(
                    currentRoute = currentRoute,
                    navController = navController
                )
            }
        }
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            NavHost(
                navController = navController,
                startDestination = Routes.SPLASH
            ) {
                composable(Routes.SPLASH) {
                    SplashScreen(
                        onNavigate = {
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(Routes.SPLASH) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onGetStarted = { navController.navigate(Routes.REGISTER_STEP1) },
                        onLogin = { navController.navigate(Routes.LOGIN) }
                    )
                }
                composable(Routes.LOGIN) {
                    LoginScreen(
                        onLoginSuccess = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        },
                        onRegister = { navController.navigate(Routes.REGISTER_STEP1) },
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.REGISTER_STEP1) {
                    RegisterStep1Screen(
                        onNext = { navController.navigate(Routes.REGISTER_STEP2) },
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.REGISTER_STEP2) {
                    RegisterStep2Screen(
                        onNext = { navController.navigate(Routes.REGISTER_STEP3) },
                        onBack = { navController.popBackStack() }
                    )
                }
                composable(Routes.REGISTER_STEP3) {
                    RegisterStep3Screen(
                        onComplete = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        },
                        onBack = { navController.popBackStack() }
                    )
                }

                // ── Main screens with bottom nav ──
                composable(Routes.HOME) {
                    HomeScreen(navController = navController)
                }
                composable(Routes.MARKETPLACE) {
                    MarketplaceScreen(
                        onAddBusiness = { navController.navigate("register_business") },
                        onViewBusiness = { business ->
                            selectedBusiness = business
                            navController.navigate("business_detail")
                        }
                    )
                }
                composable(Routes.BOARDING) {
                    BoardingScreen(
                        onAddListing = { navController.navigate(Routes.ADD_BOARDING) },
                        onViewMap = { navController.navigate(Routes.MAP_VIEW) },
                        onBookVisit = { listing ->
                            selectedBoardingPlace = listing
                            navController.navigate("book_visit_screen")
                        }
                    )
                }
                composable(Routes.EDU_HUB) {
                    EduHubScreen(
                        onAddMaterial = { navController.navigate("add_material") },
                        onBecomeTutor = { navController.navigate("become_tutor") },
                        onViewMaterial = { material ->
                            selectedMaterial = material
                            navController.navigate("material_detail")
                        },
                        onViewTutor = { tutor ->
                            selectedTutor = tutor
                            navController.navigate("book_tutor")
                        }
                    )
                }
                composable(Routes.UNI_RIDE) {
                    UniRideScreen(
                        onPostRide = { navController.navigate("post_ride") },
                        onViewRide = { ride ->
                            selectedRide = ride
                            navController.navigate("book_ride")
                        },
                        onViewMyRides = { navController.navigate("my_rides") }
                    )
                }
                composable(Routes.PROFILE) {
                    ProfileScreen(
                        onLogout = {
                            navController.navigate(Routes.ONBOARDING) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onViewOrders = { navController.navigate("my_orders") },
                        onViewRideHistory = { navController.navigate("my_rides") },
                        onViewMyListings = { navController.navigate("my_listings") }
                    )
                }

                // ── Sub-screens (no bottom nav) ──
                composable(Routes.ADD_BOARDING) {
                    AddBoardingScreen(
                        onBack = { navController.popBackStack() },
                        onSuccess = { navController.popBackStack() }
                    )
                }
                composable(Routes.MAP_VIEW) {
                    BoardingMapScreen(onBack = { navController.popBackStack() })
                }
                composable("book_visit_screen") {
                    selectedBoardingPlace?.let { listing ->
                        BookVisitScreen(
                            listing = listing,
                            onBack = { navController.popBackStack() },
                            onSuccess = {
                                navController.popBackStack()
                                navController.popBackStack()
                            }
                        )
                    }
                }
                composable("register_business") {
                    RegisterBusinessScreen(
                        onBack = { navController.popBackStack() },
                        onSuccess = { navController.popBackStack() }
                    )
                }
                composable("business_detail") {
                    selectedBusiness?.let { business ->
                        BusinessDetailScreen(
                            business = business,
                            onBack = { navController.popBackStack() },
                            onOrderPlaced = { navController.popBackStack() }
                        )
                    }
                }
                composable("add_material") {
                    AddMaterialScreen(
                        onBack = { navController.popBackStack() },
                        onSuccess = { navController.popBackStack() }
                    )
                }
                composable("become_tutor") {
                    BecomeTutorScreen(
                        onBack = { navController.popBackStack() },
                        onSuccess = { navController.popBackStack() }
                    )
                }
                composable("book_tutor") {
                    selectedTutor?.let { tutor ->
                        BookTutorScreen(
                            tutor = tutor,
                            onBack = { navController.popBackStack() },
                            onSuccess = { navController.popBackStack() }
                        )
                    }
                }
                composable("material_detail") {
                    selectedMaterial?.let { material ->
                        MaterialDetailScreen(
                            material = material,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
                composable("post_ride") {
                    PostRideScreen(
                        onBack = { navController.popBackStack() },
                        onSuccess = { navController.popBackStack() }
                    )
                }
                composable("book_ride") {
                    selectedRide?.let { ride ->
                        BookRideScreen(
                            ride = ride,
                            onBack = { navController.popBackStack() },
                            onSuccess = { navController.popBackStack() }
                        )
                    }
                }
                composable("my_rides") {
                    MyRidesScreen(onBack = { navController.popBackStack() })
                }
                composable("my_orders") {
                    PlaceholderScreen(title = "My Orders", navController = navController)
                }
                composable("my_listings") {
                    PlaceholderScreen(title = "My Listings", navController = navController)
                }
            }
        }
    }
}

@Composable
fun UniHubBottomNav(
    currentRoute: String?,
    navController: NavController
) {
    NavigationBar(
        containerColor = CardWhite,
        tonalElevation = 8.dp
    ) {
        val tabs = listOf(
            Triple("Home", Icons.Default.Home, Routes.HOME),
            Triple("Marketplace", Icons.Default.Store, Routes.MARKETPLACE),
            Triple("Boarding", Icons.Default.Apartment, Routes.BOARDING),
            Triple("EduHub", Icons.Default.MenuBook, Routes.EDU_HUB),
            Triple("Profile", Icons.Default.Person, Routes.PROFILE)
        )

        tabs.forEach { (label, icon, route) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = {
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(Routes.HOME) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, fontSize = 10.sp) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = NavyDark,
                    selectedTextColor = NavyDark,
                    indicatorColor = Gold.copy(alpha = 0.2f),
                    unselectedIconColor = TextSecondary,
                    unselectedTextColor = TextSecondary
                )
            )
        }
    }
}

@Composable
fun PlaceholderScreen(title: String, navController: NavController) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundWarm),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = title, fontSize = 24.sp,
                fontWeight = FontWeight.Bold, color = NavyDark)
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { navController.popBackStack() },
                colors = ButtonDefaults.buttonColors(containerColor = NavyDark),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("← Back", color = Gold)
            }
        }
    }
}