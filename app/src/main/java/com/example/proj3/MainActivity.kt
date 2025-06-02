package com.example.proj3

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.example.proj3.ui.theme.Proj3Theme
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel


class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Proj3Theme {
                AdaptiveNavigationHost(
                    items = listOf("Lista", "Dodaj", "O autorze", "Koniec"),
                    icons = listOf(Icons.Default.Home, Icons.Default.Settings, Icons.Default.Person, Icons.Default.Check),
                    viewModel = viewModel
                ) { selectedIndex, setSelected ->
                    when (selectedIndex) {
                        0 -> MainScreen(viewModel)
                        1 -> DodajProduktScreen(onAddComplete = { setSelected(0) }, viewModel = viewModel)
                        2 -> AuthorScreen()
                        3 -> ExitDialog(onCancel = { setSelected(0) }) // Wraca do ekranu głównego po anulowaniu
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdaptiveNavigationHost(
    items: List<String>,
    icons: List<ImageVector>,
    viewModel: MainViewModel,
    content: @Composable (selectedIndex: Int, setSelected: (Int) -> Unit) -> Unit
) {
    // Aktualnie wybrana zakładka w bottom navigation
    var selectedItem by rememberSaveable { mutableIntStateOf(0) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Ogłoszenia", fontSize = 16.sp) },
                actions = {
                    IconButton(onClick = { viewModel.fetchSales() }) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Załaduj ponownie"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                items.forEachIndexed { index, item ->
                    NavigationBarItem(
                        icon = { Icon(icons[index], contentDescription = item) },
                        label = { Text(item) },
                        selected = selectedItem == index,
                        onClick = { selectedItem = index }
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            content(selectedItem) { selectedItem = it }
        }
    }
}

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val sales by viewModel.sales.collectAsState()
    val context = LocalContext.current
    var expandedItemId by remember { mutableStateOf<Int?>(null) }
    var showDialog by remember { mutableStateOf(false) }
    val landscape = isLandscape()

    LazyColumn(
        modifier = Modifier
            .padding(horizontal = if (landscape) 60.dp else 16.dp, vertical = 16.dp)
            .safeDrawingPadding()
    ) {
        items(sales) { sale ->
            SaleCard(
                sale,
                expandedItemId,
                context,
                viewModel,
                { expandedItemId = it },
                { showDialog = it }
            )
        }
    }
}


@Composable
fun SaleCard(
    sale: Sale,
    expandedItemId: Int?,
    context: android.content.Context,
    viewModel: MainViewModel,
    // Rozwija lub zwija szczegóły ogłoszenia po kliknięciu w kartę
    onExpand: (Int?) -> Unit,
    // Funkcja przekazywana do SaleCard, służy do wyświetlania dialogu potwierdzenia usunięcia ogłoszenia
    onDialogToggle: (Boolean) -> Unit
) {
    var showDeleteDialog by rememberSaveable { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
            .clickable {
                onExpand(if (expandedItemId == sale.id) null else sale.id)
            },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically)
            ) {
                Text("Produkt: ${sale.produkt}", fontSize = 18.sp)
                Text("Cena: ${sale.cena} zł", fontSize = 16.sp)
                Text(
                    text = getStatusText(sale),
                    color = getStatusColor(sale),
                    fontSize = 14.sp
                )

                if (expandedItemId == sale.id) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Opis: ${sale.opis}", fontSize = 14.sp)
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.align(Alignment.CenterVertically)
            ) {
                IconButton(
                    onClick = {
                        if (!sale.kupuje.isNullOrBlank()) {
                            viewModel.updateSale(
                                sale.id,
                                sale.copy(aktywne = false)
                            ) { success ->
                                showToast(
                                    context,
                                    if (success) "Dezaktywowano ofertę!" else "Błąd dezaktywacji!"
                                )
                            }
                        } else {
                            showToast(context, "Brak oferty kupna. Nie można dezaktywować.")
                        }
                    },
                    enabled = !sale.kupuje.isNullOrBlank()
                ) {
                    Icon(Icons.Default.Check, contentDescription = "Dezaktywuj")
                }

                IconButton(
                    onClick = {
                        if (!sale.aktywne) {
                            showDeleteDialog = true
                        } else {
                            showToast(context, "Oferta musi być nieaktywna, by ją usunąć!")
                        }
                    },
                    enabled = !sale.aktywne
                ) {
                    Icon(Icons.Default.Delete, contentDescription = "Usuń")
                }
            }
        }
    }
    if (showDeleteDialog) {
        ConfirmDeleteDialog(
            onConfirm = {
                viewModel.deleteSale(sale.id)
                showDeleteDialog = false
                showToast(context, "Oferta usunięta!")
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
    }

@Composable
fun ConfirmDeleteDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Czy na pewno chcesz usunąć ofertę?") },
        confirmButton = {
            Button(onClick = onConfirm) { Text("Tak") }
        },
        dismissButton = {
            Button(onClick = onDismiss) { Text("Nie") }
        }
    )
}


// Zwraca tekstowy opis statusu ogłoszenia (aktywne, nieaktywne, oferta)
@Composable
fun getStatusText(sale: Sale): String = when {
    !sale.aktywne -> "Nieaktywne!"
    sale.kupuje.isNullOrBlank() -> "Aktywne"
    else -> "Oferta od ${sale.kupuje} za ${sale.oferta} zł"
}

// Zwraca kolor odpowiadający statusowi ogłoszenia
@Composable
fun getStatusColor(sale: Sale): Color = when {
    !sale.aktywne -> MaterialTheme.colorScheme.error
    sale.kupuje.isNullOrBlank() -> MaterialTheme.colorScheme.primary
    else -> MaterialTheme.colorScheme.tertiary
}

@Composable
fun DodajProduktScreen(
    viewModel: MainViewModel = viewModel(),
    onAddComplete: () -> Unit // Callback wywoływany po poprawnym dodaniu ogłoszenia, przekierowuje użytkownika do ekranu głównego
){
    var produkt by rememberSaveable { mutableStateOf("") }
    var cena by rememberSaveable { mutableStateOf("") }
    var sprzedaje by rememberSaveable { mutableStateOf("") }
    var opis by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    var landscape = isLandscape()


    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = if (landscape) 60.dp else 16.dp, vertical = 16.dp)
            .verticalScroll(rememberScrollState())
            .imePadding(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        OutlinedTextField(
            value = produkt,
            onValueChange = { produkt = it },
            label = { Text("Produkt") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = cena,
            onValueChange = { cena = it },
            label = { Text("Cena") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number
            )
        )
        OutlinedTextField(
            value = sprzedaje,
            onValueChange = { sprzedaje = it },
            label = { Text("Sprzedaje") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = opis,
            onValueChange = { opis = it },
            label = { Text("Opis") },
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        )

        Button(
            onClick = {
                when {
                    produkt.isBlank() -> showToast(context, "Podaj nazwę produktu!")
                    cena.isBlank() || cena.toIntOrNull() == null -> showToast(context, "Podaj poprawną cenę!")
                    sprzedaje.isBlank() -> showToast(context, "Podaj sprzedającego!")
                    opis.isBlank() -> showToast(context, "Podaj opis!")
                    else -> {
                        val newSale = Sale(
                            produkt = produkt,
                            cena = cena.toInt(),
                            sprzedaje = sprzedaje,
                            opis = opis,
                            aktywne = true
                        )
                        viewModel.addSale(newSale) { success ->
                            if (success) {
                                showToast(context, "Dodano ogłoszenie!")
                                onAddComplete() // Wracamy do listy!
                            } else {
                                showToast(context, "Błąd dodawania ogłoszenia!")
                            }
                        }
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Dodaj")
        }
    }
}

fun showToast(context: android.content.Context, message: String) {
    Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
}

@Composable
fun isLandscape(): Boolean {
    val configuration = LocalConfiguration.current
    return configuration.orientation == android.content.res.Configuration.ORIENTATION_LANDSCAPE
}

@Composable
fun AuthorScreen() {
    val landscape = isLandscape()

    if (landscape) {
        Row(modifier = Modifier.fillMaxSize().safeDrawingPadding().padding(16.dp)) {
            Image(
                painter = painterResource(id = R.drawable.icon_woman),
                contentDescription = "Autor",
                modifier = Modifier.weight(1f).size(200.dp)
            )
            Column(
                modifier = Modifier.weight(1f).padding(start = 16.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Projekt 3", fontSize = 24.sp)
                Text("Marlena Mąkosza", fontSize = 20.sp)
                Text("Grupa 21E-B-SP/B", fontSize = 20.sp)
            }
        }
    } else {
        Column(
            modifier = Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.icon_woman),
                contentDescription = "Autor",
                modifier = Modifier.padding(top = 16.dp).size(200.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Text("Projekt 3", fontSize = 24.sp)
                Text("Marlena Mąkosza", fontSize = 20.sp)
                Text("Grupa 21E-B-SP/B", fontSize = 20.sp)
            }
        }
    }
}


@Composable
fun ExitDialog(onCancel: () -> Unit) {
    var showDialog by remember { mutableStateOf(true) }
    val context = LocalContext.current

    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                onCancel()
            },
            title = { Text("Zakończyć działanie aplikacji?") },
            confirmButton = {
                Button(onClick = {
                    showDialog = false
                    (context as? ComponentActivity)?.finish()
                }) {
                    Text("Tak")
                }
            },
            dismissButton = {
                Button(onClick = {
                    showDialog = false
                    onCancel()
                }) {
                    Text("Nie")
                }
            }
        )
    }
}

