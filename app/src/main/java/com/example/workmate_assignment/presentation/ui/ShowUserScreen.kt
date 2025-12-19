package com.example.workmate_assignment.presentation.ui

import android.content.res.Resources
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.workmate_assignment.domain.model.User
import com.example.workmate_assignment.domain.model.UserDetails
import com.example.workmate_assignment.presentation.navigation.Navigator
import com.example.workmate_assignment.presentation.viewmodels.ShowUserViewModel
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.getKoin

@Composable
fun ShowUserScreen(
    viewModel: ShowUserViewModel = koinViewModel(),
    navigator: Navigator = getKoin().get(),
    user: User,
    paddingValues: PaddingValues
) {
    val uiState by viewModel.uiState.collectAsState()
    viewModel.selectUser(user)
    val context = LocalContext.current

    LaunchedEffect(uiState.errorNoUser) {
        if (uiState.errorNoUser) {
            Toast.makeText(
                context,
                "Error. Selected user not found.",
                Toast.LENGTH_LONG
            ).show()
            viewModel.onErrorHandled()
        }
    }

    BackHandler {
        viewModel.selectUser(null)
        navigator.pop()
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var imageHeightPx by remember { mutableIntStateOf(0) }

    val primary = MaterialTheme.colorScheme.primary
    val primaryGradient = MaterialTheme.colorScheme.primary.copy(alpha = 0.75f)
    val surface = MaterialTheme.colorScheme.surface

    val tabs = listOf(
        "Basic" to Icons.Default.Person,
        "Address" to Icons.Default.Home,
        "Contact" to Icons.Default.Phone,
        "Security" to Icons.Default.Lock
    )

    Box(
        modifier = Modifier
            .padding(paddingValues)
            .fillMaxSize()
            .drawBehind {
                drawRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            primary,
                            primaryGradient
                        ),
                        startX = 0f,
                        endX = size.width
                    ),
                    size = androidx.compose.ui.geometry.Size(
                        width = size.width,
                        height = imageHeightPx.toFloat()
                    )
                )
            }
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
        ) {
            AsyncImage(
                model = user.largeUri,
                contentDescription = "${user.fullName}'s photo",
                modifier = Modifier
                    .height(100.dp)
                    .clip(CircleShape)
                    .onGloballyPositioned { coords ->
                        imageHeightPx = coords.size.height -
                                (50 * Resources.getSystem().displayMetrics.density + 0.5f).toInt()
                    },
                contentScale = ContentScale.Fit
            )

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                primary,
                                primaryGradient
                            )
                        )
                    )
            ) {
                TabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                        .drawWithContent {
                            drawContent()
                            drawRect(surface, blendMode = BlendMode.SrcOut)
                        },
                    containerColor = Color.Transparent,
                    contentColor = Color.White
                ) {
                    tabs.forEachIndexed { index, (label, icon) ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(label) },
                            icon = { Icon(icon, contentDescription = label) }
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            ) {
                when (selectedTab) {
                    0 -> BasicInfoTab(
                        name = "${user.title} ${user.fullName}",
                        gender = user.gender,
                        nat = user.nat,
                        age = user.dobAge,
                        date = user.dobDate
                    )
                    1 -> AddressTab(uiState.user)
                    2 -> ContactTab(uiState.user)
                    3 -> SecurityTab(uiState.user)
                }
            }
        }
    }
}

@Composable
fun BasicInfoTab(
    name: String?,
    gender: String?,
    nat: String?,
    age: Long?,
    date: String?
) {
    /*
    Данное уродство необходимо, чтобы визуально ускорить показ информации о пользователе. Так как
    для демонстрации полной информации нам нужно обращаться к базе данных, а это долго, то чтобы UI не
    висел белым экраном/не показывал старую информацию мы берём значения для первой вкладки из
    класса User.
     */
    if ((name != null) && (gender != null) && (nat != null) && (age != null) && (date != null)) {
        InfoCard(title = "Basic Information") {
            InfoRow("Name", name)
            InfoRow("Gender", gender)
            InfoRow("Nationality", nat)
            InfoRow("Age", "$age")
            InfoRow("Birthday", date)
        }
    }
}

@Composable
fun AddressTab(user: UserDetails?) {
    if (user != null) {
        InfoCard(title = "Address") {
            InfoRow("Street", "${user.streetNumber} ${user.streetName}")
            InfoRow("City", user.city)
            InfoRow("State", user.state)
            InfoRow("Country", user.country)
            InfoRow("Postcode", user.postcode)
            Spacer(Modifier.height(8.dp))
            InfoRow("Latitude", user.latitude)
            InfoRow("Longitude", user.longitude)
            InfoRow("Timezone", "${user.timezoneOffset} (${user.timezoneDescription})")
        }
    }
}

@Composable
fun ContactTab(user: UserDetails?) {
    if (user != null) {
        InfoCard(title = "Contact Info") {
            InfoRow("Email", user.email)
            InfoRow("Phone", user.phone)
            InfoRow("Cell", user.cell)
            InfoRow("Username", user.username)
        }
    }
}

@Composable
fun SecurityTab(user: UserDetails?) {
    if (user != null) {
        InfoCard(title = "Security & Hashes") {
            InfoRow("Password", user.password)
            InfoRow("Salt", user.salt)
            InfoRow("MD5", user.md5)
            InfoRow("SHA1", user.sha1)
            InfoRow("SHA256", user.sha256)

            if (user.idName != null && user.idValue != null) {
                InfoRow("ID (${user.idName})", user.idValue)
            }
        }
    }
}

@Composable
fun InfoCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
                //.verticalScroll(rememberScrollState())
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(bottom = 12.dp)
            )
            content()
        }
    }
}

@Composable
fun InfoRow(label: String, value: String) {
    Column(modifier = Modifier.padding(vertical = 4.dp)) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
