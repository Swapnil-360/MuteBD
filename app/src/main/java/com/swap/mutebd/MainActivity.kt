package com.swap.mutebd
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.Switch
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.viewinterop.AndroidView
import org.maplibre.android.MapLibre
import org.maplibre.android.geometry.LatLng
import org.maplibre.android.maps.CameraUpdateFactory
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapboxMap
import org.maplibre.android.maps.OnMapReadyCallback
import org.maplibre.android.maps.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import kotlinx.coroutines.launch
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import com.swap.mutebd.data.SilentZone
import com.swap.mutebd.data.ZoneRepository
import com.swap.mutebd.geofence.GeofenceManager
import com.swap.mutebd.data.AppPreferences

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MuteBDApp() }
    }
}

@Composable
fun MuteBDApp() {
	val navController: NavHostController = rememberNavController()
	val auth = remember { FirebaseAuth.getInstance() }
	val isSignedIn = auth.currentUser != null
	Surface(color = MaterialTheme.colorScheme.background) {
		Column {
			NavHost(navController = navController, startDestination = if (isSignedIn) "zones" else "auth") {
				composable(route = "auth") { AuthScreen(onSignedIn = {
					navController.navigate("zones") { popUpTo("auth") { inclusive = true } }
				}) }
				composable(route = "zones") { ZonesScreen() }
				composable(route = "map") { MapScreen() }
				composable(route = "settings") { SettingsScreen() }
			}
			if (isSignedIn) {
				NavigationBar {
					NavigationBarItem(
						selected = navController.currentDestination?.route == "zones",
						onClick = { navController.navigate("zones") },
						icon = { Icon(Icons.Default.List, contentDescription = "Zones") },
						label = { Text("Zones") }
					)
					NavigationBarItem(
						selected = navController.currentDestination?.route == "map",
						onClick = { navController.navigate("map") },
						icon = { Icon(Icons.Default.Map, contentDescription = "Map") },
						label = { Text("Map") }
					)
					NavigationBarItem(
						selected = navController.currentDestination?.route == "settings",
						onClick = { navController.navigate("settings") },
						icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
						label = { Text("Settings") }
					)
				}
			}
		}
	}
}

@Composable
fun MapScreen() {
	val repo = remember { ZoneRepository() }
	val zonesState = remember { mutableStateOf<List<SilentZone>>(emptyList()) }
	
	LaunchedEffect(Unit) {
		repo.observeZones().collect { zones ->
			zonesState.value = zones
		}
	}
	
			AndroidView(
			factory = { context ->
				MapLibre.getInstance(context, BuildConfig.MAPLIBRE_ACCESS_TOKEN)
				MapView(context).apply {
					onCreate(null)
					getMapAsync(object : OnMapReadyCallback {
						override fun onMapReady(mapboxMap: MapboxMap) {
							mapboxMap.setStyle(Style.MAPBOX_STREETS) {
								// Center on Bangladesh
								val dhaka = LatLng(23.8103, 90.4125)
								mapboxMap.animateCamera(
									CameraUpdateFactory.newLatLngZoom(dhaka, 10.0)
								)
							}
						}
					})
				}
			},
		update = { mapView ->
			// Update map when zones change
			zonesState.value.forEach { zone ->
				// TODO: Add zone markers/circles to map
			}
		}
	)
}

@Composable
fun SettingsScreen() {
	val ctx = androidx.compose.ui.platform.LocalContext.current
	val prefs = remember { AppPreferences(ctx) }
	var autoMuteEnabled by remember { mutableStateOf(true) }
	val scope = rememberCoroutineScope()

	LaunchedEffect(Unit) {
		prefs.autoMuteEnabled.collect { enabled ->
			autoMuteEnabled = enabled
		}
	}

	Surface(color = MaterialTheme.colorScheme.background) {
		Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
			Text(text = "Settings", style = MaterialTheme.typography.headlineMedium)
			
			Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
				Text(text = "Auto-mute enabled")
				Switch(
					checked = autoMuteEnabled,
					onCheckedChange = { enabled ->
						scope.launch { prefs.setAutoMuteEnabled(enabled) }
					}
				)
			}
			
			Text(text = "When enabled, your phone will automatically mute when entering silent zones and unmute when leaving them.", style = MaterialTheme.typography.bodySmall)
		}
	}
}

@Composable
fun AuthScreen(onSignedIn: () -> Unit) {
    val auth = remember { FirebaseAuth.getInstance() }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val context = androidx.compose.ui.platform.LocalContext.current

    val gso = remember {
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(context.getString(com.swap.mutebd.R.string.default_web_client_id))
            .requestEmail()
            .build()
    }
    val googleClient = remember { GoogleSignIn.getClient(context, gso) }
    val googleLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(com.google.android.gms.common.api.ApiException::class.java)
            val credential = GoogleAuthProvider.getCredential(account.idToken, null)
            auth.signInWithCredential(credential).addOnCompleteListener { signInTask ->
                if (signInTask.isSuccessful) onSignedIn() else scope.launch {
                    snackbarHostState.showSnackbar(signInTask.exception?.localizedMessage ?: "Google sign-in failed")
                }
            }
        } catch (e: Exception) {
            scope.launch { snackbarHostState.showSnackbar(e.localizedMessage ?: "Google sign-in failed") }
        }
    }

    Surface(color = MaterialTheme.colorScheme.background) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Sign in to MuteBD")
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true
            )
            Button(enabled = !isLoading, onClick = {
                if (email.isBlank() || password.length < 6) {
                    scope.launch { snackbarHostState.showSnackbar("Enter valid email and 6+ char password") }
                    return@Button
                }
                isLoading = true
                auth.signInWithEmailAndPassword(email.trim(), password)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            onSignedIn()
                        } else {
                            // Try to create account if not existing
                            auth.createUserWithEmailAndPassword(email.trim(), password)
                                .addOnCompleteListener { createTask ->
                                    isLoading = false
                                    if (createTask.isSuccessful) {
                                        onSignedIn()
                                    } else {
                                        scope.launch { snackbarHostState.showSnackbar(createTask.exception?.localizedMessage ?: "Auth failed") }
                                    }
                                }
                        }
                    }
            }) { Text(text = if (isLoading) "Please wait…" else "Sign in / Sign up") }

            OutlinedButton(enabled = !isLoading, onClick = {
                googleLauncher.launch(googleClient.signInIntent)
            }) { Text(text = "Sign in with Google") }

            SnackbarHost(hostState = snackbarHostState)
        }
    }
}

@Composable
fun ZonesScreen() {
    val repo = remember { ZoneRepository() }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val geo = remember { GeofenceManager(ctx) }
    var name by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf("") }
    var lng by remember { mutableStateOf("") }
    var radius by remember { mutableStateOf("150") }
    val scope = rememberCoroutineScope()
    val snackbarHostState: SnackbarHostState = remember { SnackbarHostState() }
    val zonesState = remember { mutableStateOf<List<SilentZone>>(emptyList()) }

    LaunchedEffect(Unit) {
        repo.observeZones().collect { zones ->
            zonesState.value = zones
            // re-register all zones locally for reliability
            zones.forEach { z -> geo.addOrUpdate(z) }
        }
    }

    Surface(color = MaterialTheme.colorScheme.background) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(text = "Your Silent Zones")
            LazyColumn {
                items(zonesState.value, key = { it.id }) { zone ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = "${'$'}{zone.name} (${ '$' }{zone.radiusMeters.toInt()}m)")
                        Row {
                            Button(onClick = { geo.addOrUpdate(zone) }) { Text("Register") }
                            Spacer(Modifier.width(8.dp))
                            Button(onClick = {
                                scope.launch { repo.deleteZone(zone.id) }
                            }) { Text("Delete") }
                        }
                    }
                }
            }
            Text(text = "Add a Zone")
            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = lat, onValueChange = { lat = it }, label = { Text("Lat") }, modifier = Modifier.weight(1f))
                OutlinedTextField(value = lng, onValueChange = { lng = it }, label = { Text("Lng") }, modifier = Modifier.weight(1f))
            }
            OutlinedTextField(value = radius, onValueChange = { radius = it }, label = { Text("Radius m") })
            Button(onClick = {
                val la = lat.toDoubleOrNull()
                val lo = lng.toDoubleOrNull()
                val r = radius.toFloatOrNull()
                if (name.isBlank() || la == null || lo == null || r == null) {
                    scope.launch { snackbarHostState.showSnackbar("Enter valid name, lat, lng, radius") }
                    return@Button
                }
                val zone = SilentZone(name = name.trim(), latitude = la, longitude = lo, radiusMeters = r, enabled = true)
                scope.launch { repo.upsertZone(zone) }
                name = ""; lat = ""; lng = ""; radius = "150"
            }) { Text("Save Zone") }

            SnackbarHost(hostState = snackbarHostState)
        }
    }
}

@Preview
@Composable
fun PreviewApp() {
    MuteBDApp()
}
