package page.ooooo.geoshare.ui

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.serialization.Serializable

@Serializable
data object AboutRoute

@Serializable
data object BillingRoute

@Serializable
data class FaqRoute(val itemId: FaqItemId? = null)

@Serializable
data class InputsRoute(val groupId: String? = null)

@Serializable
data object LicensesRoute

@Serializable
data object LinkRoute

@Serializable
data object MainRoute

@Serializable
data class ServerRoute(val uid: Int? = null)

@Serializable
data class UserPreferencesRoute(val groupId: UserPreferenceGroupId? = null)

private const val TAG = "MainNavigation"

@Composable
fun MainNavigation(
    billingViewModel: BillingViewModel,
    mainViewModel: MainViewModel = hiltViewModel(),
    onFinish: () -> Unit = {},
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val navController = rememberNavController()

    /**
     * Go to main screen when we're on another screen and a map link is shared with the app,
     */
    LaunchedEffect(mainViewModel, lifecycleOwner) {
        // Collect the flow inside the LaunchedEffect instead of collecting it using collectAsStateWithLifecycle() and
        // passing the source value as the LaunchedEffect key. This way we get each emission, even when the same map
        // link is shared with the app repeatedly and thus the source value doesn't change between emissions.
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            mainViewModel.receivedSource.collect {
                if (navController.currentBackStackEntry?.destination?.hasRoute<MainRoute>() == false) {
                    Log.d(TAG, "Navigating to main screen")
                    navController.navigate(MainRoute)
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = MainRoute) {
        composable<AboutRoute> {
            AboutScreen(
                onBack = { if (!navController.popBackStack()) navController.navigate(MainRoute) },
                onNavigateToLicensesScreen = { navController.navigate(LicensesRoute) },
                billingViewModel = billingViewModel,
            )
        }
        composable<FaqRoute> { backStackEntry ->
            val route: FaqRoute = backStackEntry.toRoute()
            FaqScreen(
                initialExpandedItemId = route.itemId,
                onBack = { if (!navController.popBackStack()) navController.navigate(MainRoute) },
                onNavigateToUserPreferencesScreen = { groupId ->
                    navController.navigate(UserPreferencesRoute(groupId))
                },
            )
        }
        composable<MainRoute> {
            MainScreen(
                onNavigateToAboutScreen = { navController.navigate(AboutRoute) },
                onNavigateToBillingScreen = { navController.navigate(BillingRoute) },
                onNavigateToFaqScreen = { itemId -> navController.navigate(FaqRoute(itemId)) },
                onNavigateToInputsScreen = { navController.navigate(InputsRoute()) },
                onNavigateToLinkScreen = { navController.navigate(LinkRoute) },
                onNavigateToUserPreferencesScreen = { groupId -> navController.navigate(UserPreferencesRoute(groupId)) },
                billingViewModel = billingViewModel,
                mainViewModel = mainViewModel,
            )
            MainOutputLauncher(
                onFinish = onFinish,
                mainViewModel = mainViewModel
            )
        }
        composable<InputsRoute> { backStackEntry ->
            val route: InputsRoute = backStackEntry.toRoute()
            InputsScreen(
                initialGroupId = route.groupId,
                onBack = { if (!navController.popBackStack()) navController.navigate(MainRoute) },
            )
        }
        composable<LicensesRoute> {
            LicensesScreen(
                onBack = { if (!navController.popBackStack()) navController.navigate(MainRoute) },
            )
        }
        composable<LinkRoute> {
            LinkScreen(
                onBack = { if (!navController.popBackStack()) navController.navigate(MainRoute) },
                onNavigateToBillingScreen = { navController.navigate(BillingRoute) },
            )
        }
        composable<BillingRoute> {
            BillingScreen(
                onBack = { if (!navController.popBackStack()) navController.navigate(MainRoute) },
                billingViewModel = billingViewModel,
            )
        }
        composable<ServerRoute> { backStackEntry ->
            val route: ServerRoute = backStackEntry.toRoute()
            ServerScreen(
                initialUid = route.uid,
                onBack = { if (!navController.popBackStack()) navController.navigate(MainRoute) },
            )
        }
        composable<UserPreferencesRoute> { backStackEntry ->
            val route: UserPreferencesRoute = backStackEntry.toRoute()
            UserPreferenceScreen(
                initialGroupId = route.groupId,
                onBack = { if (!navController.popBackStack()) navController.navigate(MainRoute) },
                onNavigateToBillingScreen = { navController.navigate(BillingRoute) },
                onNavigateToLinkScreen = { navController.navigate(LinkRoute) },
                onNavigateToServerScreen = { uid -> navController.navigate(ServerRoute(uid)) },
                billingViewModel = billingViewModel,
            )
        }
    }
}
