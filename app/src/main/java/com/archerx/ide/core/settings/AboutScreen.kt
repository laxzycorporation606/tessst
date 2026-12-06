package com.archerx.ide.core.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.toBitmap
import com.archerx.ide.BuildConfig
import com.archerx.ide.R

private const val FOUNDATION_URL = "https://github.com/fora2323/Sketchware-DayGreen"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onBack: () -> Unit) {
    MaterialTheme(colorScheme = archerxColorScheme()) {
        val colors = MaterialTheme.colorScheme
        val context = LocalContext.current
        val logo = remember {
            ContextCompat.getDrawable(context, R.mipmap.ic_launcher)
                ?.toBitmap(256, 256)
                ?.asImageBitmap()
        }
        val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

        fun openUrl(url: String) {
            context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }

        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = colors.background,
            topBar = {
                LargeTopAppBar(
                    title = { Text("About ArcherX") },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    scrollBehavior = scrollBehavior,
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = colors.background,
                        scrolledContainerColor = colors.surfaceVariant,
                        titleContentColor = colors.onBackground,
                        navigationIconContentColor = colors.onBackground,
                    ),
                )
            },
        ) { padding ->
            LazyColumn(contentPadding = padding) {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        logo?.let {
                            Image(bitmap = it, contentDescription = "ArcherX mark", modifier = Modifier.size(88.dp))
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("ArcherX Ide", style = MaterialTheme.typography.headlineMedium, color = colors.onBackground)
                        Text("Android development workspace", style = MaterialTheme.typography.bodyMedium, color = colors.onSurfaceVariant)
                        Text(BuildConfig.VERSION_NAME, style = MaterialTheme.typography.labelLarge, color = colors.primary)
                    }
                }

                item { SectionTitle("Build information") }
                item {
                    InfoCard {
                        InfoRow("Version", BuildConfig.VERSION_NAME)
                        HorizontalDivider(color = colors.outlineVariant)
                        InfoRow("Version code", BuildConfig.VERSION_CODE.toString())
                        HorizontalDivider(color = colors.outlineVariant)
                        InfoRow("Build revision", BuildConfig.GIT_HASH)
                    }
                }

                item { SectionTitle("ArcherX team") }
                item {
                    InfoCard {
                        InfoRow("Developer", "ArchX")
                        HorizontalDivider(color = colors.outlineVariant)
                        InfoRow("UI Designer", "CazielX")
                        HorizontalDivider(color = colors.outlineVariant)
                        InfoRow("Support", "KayserX")
                    }
                }

                item { SectionTitle("Credits and licensing") }
                item {
                    InfoCard {
                        InfoRow("Product identity", "ArcherX Ide")
                        HorizontalDivider(color = colors.outlineVariant)
                        InfoRow(
                            "Open-source foundation",
                            "ArcherX builds on an existing open-source Android visual development project. Original notices and license terms remain applicable.",
                        )
                        HorizontalDivider(color = colors.outlineVariant)
                        LinkRow(
                            title = "View original source project",
                            subtitle = "Upstream source and license history",
                            onClick = { openUrl(FOUNDATION_URL) },
                        )
                    }
                }
                item { Spacer(Modifier.height(28.dp)) }
            }
        }
    }
}

@Composable
private fun InfoCard(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(content = content)
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.labelLarge,
        modifier = Modifier.padding(start = 24.dp, top = 18.dp, bottom = 9.dp),
    )
}

@Composable
private fun InfoRow(title: String, value: String) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 13.dp)) {
        Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun LinkRow(title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
