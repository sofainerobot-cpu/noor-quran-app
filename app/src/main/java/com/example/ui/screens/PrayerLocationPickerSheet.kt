package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.prayer.CityOption
import com.example.prayer.CountryOption
import com.example.prayer.GlobalCityGeocoder
import com.example.prayer.PrayerLocationsCatalog
import com.example.ui.state.AppStrings
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerLocationPickerSheet(
    isArabicUi: Boolean,
    strings: AppStrings,
    onSelectCity: (CityOption) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedCountry by remember { mutableStateOf<CountryOption?>(null) }
    var countryQuery by remember { mutableStateOf("") }
    var cityQuery by remember { mutableStateOf("") }
    var remoteCities by remember { mutableStateOf<List<CityOption>>(emptyList()) }
    var isSearchingOnline by remember { mutableStateOf(false) }

    val filteredCountries = remember(countryQuery) {
        val q = countryQuery.trim()
        if (q.isEmpty()) {
            PrayerLocationsCatalog.countries
        } else {
            PrayerLocationsCatalog.countries.filter {
                it.nameAr.contains(q) ||
                    it.nameEn.contains(q, ignoreCase = true) ||
                    it.code.equals(q, ignoreCase = true)
            }
        }
    }

    // When typing a city directly on Country step (>= 2 chars), also show quick matching cities
    val quickMatchedCities = remember(countryQuery, selectedCountry) {
        val q = countryQuery.trim()
        if (selectedCountry != null || q.length < 2) emptyList()
        else PrayerLocationsCatalog.cities.filter {
            it.cityAr.contains(q) || it.cityEn.contains(q, ignoreCase = true)
        }.take(20)
    }

    val bundledCountryCities = remember(selectedCountry, cityQuery) {
        val country = selectedCountry ?: return@remember emptyList()
        val list = PrayerLocationsCatalog.citiesForCountry(country.code)
        val q = cityQuery.trim()
        if (q.isEmpty()) list
        else list.filter {
            it.cityAr.contains(q) || it.cityEn.contains(q, ignoreCase = true)
        }
    }

    // Debounced Open-Meteo geocoding lookup for any town/city in selected country
    LaunchedEffect(selectedCountry, cityQuery, isArabicUi) {
        val country = selectedCountry
        val q = cityQuery.trim()
        if (country == null || q.length < 2) {
            remoteCities = emptyList()
            isSearchingOnline = false
            return@LaunchedEffect
        }
        isSearchingOnline = true
        delay(320L)
        val results = GlobalCityGeocoder.searchCities(
            query = q,
            countryCode = country.code,
            languageCode = if (isArabicUi) "ar" else "en"
        )
        remoteCities = results
        isSearchingOnline = false
    }

    val combinedCities = remember(bundledCountryCities, remoteCities) {
        if (remoteCities.isEmpty()) {
            bundledCountryCities
        } else {
            val seen = bundledCountryCities.map { it.cityEn.lowercase() }.toMutableSet()
            val extra = remoteCities.filter { seen.add(it.cityEn.lowercase()) }
            bundledCountryCities + extra
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val activeCountry = selectedCountry
            if (activeCountry == null) {
                // STEP 1: Pick Country
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = if (isArabicUi) "اختر الدولة" else strings.chooseCityBtn,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = if (isArabicUi) "${PrayerLocationsCatalog.countries.size} دولة" else "${PrayerLocationsCatalog.countries.size} countries",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                OutlinedTextField(
                    value = countryQuery,
                    onValueChange = { countryQuery = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (countryQuery.isNotEmpty()) {
                            IconButton(onClick = { countryQuery = "" }) {
                                Icon(Icons.Filled.Clear, contentDescription = "Clear")
                            }
                        }
                    },
                    placeholder = {
                        Text(
                            text = if (isArabicUi) "ابحث عن أي دولة أو مدينة (بالعربية أو الإنجليزية)..." else "Search any country or city...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prayer_country_search")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (quickMatchedCities.isNotEmpty()) {
                        item(key = "quick_cities_hdr") {
                            Text(
                                text = if (isArabicUi) "مدن مطابقة:" else "Matching cities:",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.padding(vertical = 2.dp)
                            )
                        }
                        items(
                            items = quickMatchedCities,
                            key = { "qc_${it.countryCode}_${it.cityEn}_${it.latitude}" }
                        ) { city ->
                            CityPickerRow(
                                city = city,
                                isArabicUi = isArabicUi,
                                showCountry = true,
                                onClick = {
                                    onSelectCity(city)
                                    onDismiss()
                                }
                            )
                        }
                    }

                    if (filteredCountries.isNotEmpty()) {
                        if (quickMatchedCities.isNotEmpty()) {
                            item(key = "countries_hdr") {
                                Text(
                                    text = if (isArabicUi) "الدول:" else "Countries:",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.padding(top = 4.dp, bottom = 2.dp)
                                )
                            }
                        }
                        items(
                            items = filteredCountries,
                            key = { it.code }
                        ) { country ->
                            val cityCount = remember(country.code) {
                                PrayerLocationsCatalog.citiesForCountry(country.code).size
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
                                border = BorderStroke(0.7.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.25f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedCountry = country
                                        cityQuery = ""
                                    }
                                    .testTag("country_item_${country.code}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = country.flagEmoji,
                                            style = MaterialTheme.typography.titleMedium
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isArabicUi) country.nameAr else country.nameEn,
                                                style = MaterialTheme.typography.bodyMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (isArabicUi) country.nameEn else country.nameAr,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (cityCount > 0) {
                                        Text(
                                            text = if (isArabicUi) "$cityCount مدينة" else "$cityCount cities",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // STEP 2: Pick City inside selectedCountry
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            selectedCountry = null
                            cityQuery = ""
                            remoteCities = emptyList()
                        },
                        modifier = Modifier.testTag("prayer_back_to_countries")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isArabicUi) "رجوع للدول" else "Back to countries"
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = activeCountry.flagEmoji, style = MaterialTheme.typography.titleLarge)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isArabicUi) "مدن ${activeCountry.nameAr}" else "Cities in ${activeCountry.nameEn}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isArabicUi) "اختر مدينة أو اكتب للبحث عن أي بلدة" else "Pick a city or type any town name",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                OutlinedTextField(
                    value = cityQuery,
                    onValueChange = { cityQuery = it },
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (isSearchingOnline) {
                                CircularProgressIndicator(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .padding(end = 4.dp),
                                    strokeWidth = 2.dp
                                )
                            }
                            if (cityQuery.isNotEmpty()) {
                                IconButton(onClick = { cityQuery = "" }) {
                                    Icon(Icons.Filled.Clear, contentDescription = "Clear")
                                }
                            }
                        }
                    },
                    placeholder = {
                        Text(
                            text = if (isArabicUi) "ابحث عن أي مدينة..." else "Search city name...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("prayer_city_search")
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (combinedCities.isEmpty() && !isSearchingOnline) {
                        item(key = "no_cities") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isArabicUi) {
                                        "لم يتم العثور على مدن مطابقة — اكتب اسم المدينة بالإنجليزية أو العربية للبحث عبر الإنترنت"
                                    } else {
                                        "No matching city — type any town name to search online"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        items(
                            items = combinedCities,
                            key = { "${it.countryCode}_${it.cityEn}_${it.latitude}_${it.longitude}" }
                        ) { city ->
                            CityPickerRow(
                                city = city,
                                isArabicUi = isArabicUi,
                                showCountry = false,
                                onClick = {
                                    onSelectCity(city)
                                    onDismiss()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CityPickerRow(
    city: CityOption,
    isArabicUi: Boolean,
    showCountry: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
        border = BorderStroke(0.6.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.LocationCity,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                val primary = if (isArabicUi) {
                    if (showCountry) "${city.cityAr} — ${city.countryAr}" else city.cityAr
                } else {
                    if (showCountry) "${city.cityEn}, ${city.countryEn}" else city.cityEn
                }
                val secondary = if (isArabicUi) city.cityEn else city.cityAr
                Text(
                    text = primary,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (secondary.isNotBlank() && secondary != primary) {
                    Text(
                        text = secondary,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
