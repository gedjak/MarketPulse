
package com.example.marketpulse
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.material3.ButtonDefaults
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.room.Room
import com.example.marketpulse.data.MarketPulseDatabase
import com.example.marketpulse.data.WatchlistDao
import com.example.marketpulse.data.WatchlistStock
import com.example.marketpulse.network.TwelveDataClient
import com.example.marketpulse.ui.theme.MarketPulseTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.CancellationException
import com.example.marketpulse.data.MIGRATION_1_2
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import com.example.marketpulse.data.StockCatalog
import com.example.marketpulse.data.StockCatalogDao
import android.media.MediaPlayer
import androidx.compose.ui.platform.LocalContext


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = Room.databaseBuilder(
            applicationContext,
            MarketPulseDatabase::class.java,
            "marketpulse_database"
        ).addMigrations(MIGRATION_1_2).build()
        lifecycleScope.launch {
            try {
                val existingStock = withContext(Dispatchers.IO){
                    database.stockCatalogDao().getStockCount()
                }
                if (existingStock > 0){
                    Log.d(
                        "MarketPulseCatalog",
                        "Using local catalog: $existingStock stocks"
                    )
                    return@launch
                }
                val response = withContext(Dispatchers.IO) {
                    TwelveDataClient.api.getStocks(
                        //page = 1,
                       // outputSize = 1000,
                        apiKey = BuildConfig.TWELVE_DATA_API_KEY
                    )
                }

                Log.d(
                    "MarketPulseCatalog",
                    "Downloaded ${response.data.size} stocks"
                )

                if (response.data.isNotEmpty()) {

                    val catalog = response.data.map { stock ->
                        StockCatalog(
                            id = "${stock.exchange}:${stock.symbol}",
                            symbol = stock.symbol,
                            name = stock.name,
                            exchange = stock.exchange,
                            country = stock.country,
                            currency = stock.currency
                        )
                    }

                    val savedCount = withContext(Dispatchers.IO) {
                        database.stockCatalogDao().insertStocks(catalog)
                        database.stockCatalogDao().getStockCount()
                    }

                    Log.d(
                        "MarketPulseCatalog",
                        "Stocks saved in Room: $savedCount"
                    )

                } else {
                    Log.e(
                        "MarketPulseCatalog",
                        "API returned an empty stock catalog"
                    )
                }

            } catch (e: Exception) {
                Log.e(
                    "MarketPulseCatalog",
                    "Failed to download stock catalog",
                    e
                )
            }
        }
        val watchlistDao = database.watchlistDao()
        val stockCatalogDao = database.stockCatalogDao()

        setContent {
            MarketPulseTheme {
                MarketPulseScreen(watchlistDao = watchlistDao,
                    stockCatalogDao = stockCatalogDao)
            }
        }
    }
}

@Composable
fun MarketPulseScreen(
    watchlistDao: WatchlistDao,
    stockCatalogDao: StockCatalogDao
) {
    val livePrices = remember {mutableStateMapOf<String, Double>()}
    val liveChanges = remember {mutableStateMapOf<String, Double>()}
    val priceErrors = remember {mutableStateMapOf<String, String>()}
    var refreshCounter by remember {mutableIntStateOf(0)}
    var isRefreshing by remember { mutableStateOf(false)}
    val scope = rememberCoroutineScope()
    val savedStocksFlow = remember(watchlistDao) {watchlistDao.getAllStocks()}
    val savedStocks by savedStocksFlow.collectAsState(initial = emptyList())
    val context = LocalContext.current

    fun playAddedStockSound() {
        val player = MediaPlayer.create(context, R.raw.click)
        player?.setOnCompletionListener {
            it.release()
        }
        player?.start()
    }

    LaunchedEffect(savedStocks.map { it.symbol }, refreshCounter) {
        isRefreshing = true
        try {
            savedStocks.forEachIndexed { index, stock ->
                if (!livePrices.containsKey(stock.symbol)) {
                    try {
                        val response = TwelveDataClient.api.getQuote(
                            symbol = stock.symbol,
                            apiKey = BuildConfig.TWELVE_DATA_API_KEY
                        )
                        val price = response.close?.toDoubleOrNull()
                        val change = response.percentChange?.toDoubleOrNull()

                        if (price != null && price > 0.0 && price.isFinite()) {
                            livePrices[stock.symbol] = price
                            priceErrors.remove(stock.symbol)
                        } else {priceErrors[stock.symbol] = "Invalid price response"}

                        if (change != null && change.isFinite()) {
                            liveChanges[stock.symbol] = change
                        }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        priceErrors[stock.symbol] = "Price unavailable"
                        Log.e("MarketPulse", "Failed to fetch ${stock.symbol}", e)
                    }
                    if (index < savedStocks.lastIndex) {
                        if (stock != savedStocks.last()) {
                            delay(2000)
                        }
                    }
                }
            }

        } finally {
            isRefreshing = false
        }
    }


    // Match saved symbols with our stock catalog
    var watchlist by remember {
        mutableStateOf<List<Stock>>(emptyList())
    }
    LaunchedEffect(savedStocks, stockCatalogDao) {
        watchlist = withContext(Dispatchers.IO){
            savedStocks.mapNotNull { saved ->
                stockCatalogDao.getStockBySymbol(saved.symbol)?.let {catalog -> Stock(
                    symbol = catalog.symbol,
                    companyName = catalog.name,
                    price = 0.0,
                    changePercent = 0.0
                )
                }
            }
        }
    }

    // Dialog and search state
    var showAddDialog by remember {
        mutableStateOf(false)
    }

    var searchQuery by remember {
        mutableStateOf("")
    }
    var matchingStocks by remember {
        mutableStateOf<List<StockCatalog>>(emptyList())
    }

    LaunchedEffect(searchQuery) {
        val query = searchQuery.trim()
        matchingStocks = if (query.isBlank()) {
            emptyList()
        } else {
            withContext(Dispatchers.IO){
                stockCatalogDao.searchStocks(query)
            }
        }


    }

    // Main dashboard
    Scaffold(
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(20.dp)
        ) {
            Text(
                text = "MarketPulse",
                style = MaterialTheme.typography.headlineLarge
            )

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_large))
            ) {
                Button( //Add Stock
                    onClick = {
                        searchQuery = ""
                        showAddDialog = true
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+ Add Stock")
                }

                Button( // Refresh
                    onClick = {
                        livePrices.clear()
                        liveChanges.clear()
                        priceErrors.clear()
                        refreshCounter++
                    },
                    enabled = !isRefreshing,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(colorResource(R.color.my_blue))
                ) {
                    if (isRefreshing) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("↻ Refresh")
                    }
                }
            }

            Text(stringResource(R.string.watchlist_title))

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_medium)))
            watchlist.forEach { stock ->

                StockRow(
                    stock = stock,
                    livePrice = livePrices[stock.symbol],
                    liveChange = liveChanges[stock.symbol],
                    onRemove = {
                        scope.launch {
                            watchlistDao.delete(
                                WatchlistStock(
                                    symbol = stock.symbol
                                )
                            )
                        }
                    }
                )

                HorizontalDivider()
            }
        }
    }
    if (showAddDialog) {

        AlertDialog(
            onDismissRequest = {
                showAddDialog = false
            },
            title = {
                Text("Add To Watchlist")
            },
            text = {
                Column {

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = {
                            searchQuery = it
                        },
                        label = {
                            Text("e.g. Apple or AAPL")
                        },
                        singleLine = true
                    )

                    matchingStocks.forEach { stock ->

                        Text(
                            text = "${stock.symbol} - ${stock.name}",
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {

                                    if (watchlist.none {
                                            it.symbol == stock.symbol
                                        }) {

                                        scope.launch {
                                            watchlistDao.insert(
                                                WatchlistStock(
                                                    symbol = stock.symbol
                                                )
                                            )
                                            playAddedStockSound()
                                        }
                                    }

                                    showAddDialog = false
                                }
                                .padding(vertical = 20.dp)
                        )
                    }
                }
            },

            confirmButton = {
                TextButton(
                    onClick = {
                        showAddDialog = false
                    }
                ) {
                    Text("Ok")
                }
            }
        )
    }
}
