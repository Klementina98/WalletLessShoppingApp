package com.example.walletless.presentation.settings.components

import android.annotation.SuppressLint
import android.content.Context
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
import androidx.compose.material.Divider
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Phone
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.walletless.R

@SuppressLint("UnusedMaterialScaffoldPaddingParameter")
@Composable
fun SettingsTestNav(context: Context, setLocale : (language: String, context: Context) -> Unit) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.settings)) },
                backgroundColor = MaterialTheme.colors.primary
            )
        },
        content = {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                LanguageGroup(context, setLocale)
                Divider(modifier = Modifier.padding(vertical = 16.dp))
                PrivatePolicyGroup()
                Divider(modifier = Modifier.padding(vertical = 16.dp))
                UserSupportGroup()
                Divider(modifier = Modifier.padding(vertical = 16.dp))
                AppInfoGroup()
            }
        }
    )
}

@Composable
fun LanguageGroup(context: Context, setLocale : (language: String, context: Context) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf("English") }

    Column(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(id = R.string.language),
            style = MaterialTheme.typography.h5
        )
        Spacer(modifier = Modifier.height(8.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = { expanded = true })
        ) {
            Text(
                text = selectedLanguage,
                style = MaterialTheme.typography.body1,
                modifier = Modifier
                    .padding(16.dp)
            )
            Icon(
                imageVector = Icons.Default.ArrowDropDown,
                contentDescription = "Expand language menu",
                tint = Color.Gray,
                modifier = Modifier.padding(16.dp)
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.fillMaxWidth()
        ) {
            DropdownMenuItem(onClick = {
                selectedLanguage = "English"
                setLocale("en", context) // call setLocale() with language code "en"
                expanded = false
            }) {
                Text(text = stringResource(id = R.string.english))
            }
            DropdownMenuItem(onClick = {
                selectedLanguage = "Macedonian"
                setLocale("mk", context) // call setLocale() with language code "mk"
                expanded = false
            }) {
                Text(text = stringResource(id = R.string.macedonian))
            }
        }
    }
}

@Composable
fun PrivatePolicyGroup() {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = stringResource(id = R.string.privacyPolicyTitle), style = MaterialTheme.typography.h5)
        Spacer(modifier = Modifier.height(8.dp))
        TextButton(
            onClick = { uriHandler.openUri("https://example.com/privacy-policy") }
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Info, contentDescription = "Info Icon")
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = stringResource(id = R.string.termsAndConditions))
            }
        }
    }
}

@Composable
fun UserSupportGroup() {
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = stringResource(id = R.string.support), style = MaterialTheme.typography.h5)
        Spacer(modifier = Modifier.height(8.dp))
        IconTextButton(
            text = stringResource(id = R.string.callUs),
            icon = Icons.Default.Phone,
            onClick = { uriHandler.openUri("tel:+123456789") }
        )
        Spacer(modifier = Modifier.height(8.dp))
        IconTextButton(
            text = stringResource(id = R.string.emailUs),
            icon = Icons.Default.Email,
            onClick = { uriHandler.openUri("mailto:support@example.com") }
        )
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
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = text)
        }
    }
}

@Composable
fun AppInfoGroup() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = stringResource(id = R.string.aboutTheApp), style = MaterialTheme.typography.h5)
        Spacer(modifier = Modifier.height(8.dp))
        Column {
            SubGroup(title = stringResource(id = R.string.app_name_title), value = stringResource(id = R.string.appName), icon = Icons.Filled.Home)
            SubGroup(title = stringResource(id = R.string.version), value = "1.0.0", icon = Icons.Filled.Info)
            SubGroup(title = stringResource(id = R.string.lastUpdate), value = "01.01.2023", icon = Icons.Filled.DateRange)
        }
    }
}

@Composable
fun SubGroup(title: String, value: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.padding(end = 8.dp)
        )
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.subtitle1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.body1
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

