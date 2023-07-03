package com.walletless.walletlessApp.presentation.settings.components

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.walletless.walletlessApp.R
import com.walletless.walletlessApp.presentation.DefaultAppBar
import com.walletless.walletlessApp.presentation.loyaltyCard.components.AppBackground
import com.walletless.walletlessApp.presentation.settings.Language
import com.walletless.walletlessApp.presentation.settings.LanguageManager
import com.walletless.walletlessApp.BuildConfig

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun SettingsContainer(context: Context, onLanguageChanged: (Language) -> Unit) {

    val languageManager = remember { LanguageManager }


    Box {
        AppBackground()

        Scaffold(
            topBar = { DefaultAppBar(title = stringResource(id = R.string.settings)) },
            backgroundColor = Color.Transparent,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                LanguageGroup(context,languageManager, onLanguageChanged)
                Divider(modifier = Modifier.padding(vertical = 16.dp))
                PrivatePolicyGroup()
                Divider(modifier = Modifier.padding(vertical = 16.dp))
                UserSupportGroup()
                Divider(modifier = Modifier.padding(vertical = 16.dp))
                AppInfoGroup()
            }
        }

    }
}

@Composable
fun LanguageGroup(
    context: Context,
    languageManager: LanguageManager,
    onLanguageChanged: (Language) -> Unit
) {
    val languageOptions = Language.getLanguageOptions()
    var selectedLanguage by remember { mutableStateOf<Language>(languageManager.getCurrentLanguage()) }
    var expanded by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(id = R.string.language),
            style = MaterialTheme.typography.h5
        )
        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(color = Color.White.copy(alpha = 0.3f))
        ) {
            Row(
                modifier = Modifier
                    .padding(16.dp)
                    .clickable(onClick = { expanded = !expanded })
            ) {
                Text(
                    text = selectedLanguage.displayName,
                    style = MaterialTheme.typography.body1,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Icon(
                    imageVector = Icons.Default.SwapVert,
                    contentDescription = "Expand language menu",
                    tint = Color.Black
                )
            }
        }
        if (expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.8f))
            ) {
                languageOptions.forEach { language ->
                    Text(
                        text = language.displayName,
                        modifier = Modifier
                            .padding(16.dp)
                            .clickable(onClick = {
                                languageManager.setLanguage(context, language.code, true)
                                expanded = false
                                onLanguageChanged(language)
                            })
                    )
                }
            }
        }
    }
}

@Composable
fun PrivatePolicyGroup() {
    Text(
        text = stringResource(id = R.string.privacyPolicyTitle), style = MaterialTheme.typography.h5
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp)) // Apply rounded corners
            .background(color = Color.White.copy(alpha = 0.3f)) // Apply white transparent background color
    ) {
        SettingsSection(
            icon = Icons.Filled.Info,
            eventName = R.string.termsAndConditions,
            action = "https://walletlessapp.com/"
        )
    }

}

@Composable
fun SettingsSection(icon: ImageVector, eventName: Int, action: String) {
    val uriHandler = LocalUriHandler.current

    Spacer(modifier = Modifier.height(8.dp))

    IconTextButton(
        text = stringResource(id = eventName),
        icon = icon,
        onClick = { uriHandler.openUri(action) })
}


@Composable
fun UserSupportGroup() {

    Text(
        text = stringResource(id = R.string.support), style = MaterialTheme.typography.h5
    )
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp)) // Apply rounded corners
            .background(color = Color.White.copy(alpha = 0.3f)) // Apply white transparent background color
    ) {

        Column(
            modifier = Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start
        ) {
            SettingsSection(
                icon = Icons.Filled.WebAsset,
                eventName = R.string.visitUs,
                action = "https://walletlessapp.com/"
            )
            SettingsSection(
                icon = Icons.Filled.Email,
                eventName = R.string.emailUs,
                action = "mailto:walletlessapp@gmail.com"
            )
        }
    }
}

@Composable
fun IconTextButton(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
) {
    TextButton(onClick = onClick) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon, contentDescription = null, modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = text, style = MaterialTheme.typography.subtitle1)
        }
    }
}

@Composable
fun AppInfoGroup() {

    Text(text = stringResource(id = R.string.aboutTheApp), style = MaterialTheme.typography.h5)
    Spacer(modifier = Modifier.height(8.dp))
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp)) // Apply rounded corners
            .background(color = Color.White.copy(alpha = 0.3f)) // Apply white transparent background color
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            SubGroup(
                title = stringResource(id = R.string.app_name_title),
                value = stringResource(id = R.string.appName),
                icon = Icons.Filled.Home
            )
            SubGroup(
                title = stringResource(id = R.string.systemVersion),
                value = Build.VERSION.RELEASE,
                icon = Icons.Filled.Info
            )
            SubGroup(
                title = stringResource(id = R.string.version),
                value = BuildConfig.VERSION_NAME,
                icon = Icons.Filled.DateRange
            )
        }
    }
}


@Composable
fun SubGroup(title: String, value: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon, contentDescription = null, modifier = Modifier.padding(end = 8.dp)
        )
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title, style = MaterialTheme.typography.subtitle1
            )
            Text(
                text = value, style = MaterialTheme.typography.body1
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}


