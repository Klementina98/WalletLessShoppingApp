package com.walletless.walletlessApp.presentation.loyaltyCard.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.material.TextField
import androidx.compose.material.TextFieldDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.border
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import com.walletless.walletlessApp.R


@Composable
fun SearchComponent(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(8.dp),
    backgroundColor: Color = Color.Transparent,
    borderColor: Color = Color.DarkGray,
    borderWidth: Int = 1,
    onSearchClicked: () -> Unit,
    onTextChanged: (String) -> Unit,
    value: String,
    textStyle: TextStyle = MaterialTheme.typography.body1.copy(color = Color.Black)
) {
    Row(
        modifier = modifier
            .padding(all = 4.dp)
            .background(backgroundColor, shape)
            .border(borderWidth.dp, borderColor, shape),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TextField(
            modifier = Modifier.weight(1f),
            value = value,
            onValueChange = onTextChanged,
            label = { Text(stringResource(id = R.string.search)) },
            textStyle = textStyle,
            colors = TextFieldDefaults.textFieldColors(
                backgroundColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent
            )
        )
        IconButton(
            onClick = onSearchClicked,
            content = { Icon(Icons.Filled.Search, contentDescription = "Search") }
        )
    }
}

@Preview
@Composable
fun SearchComponentPreview() {
    SearchComponent(
        modifier = Modifier.fillMaxWidth(),
        backgroundColor = Color.White.copy(alpha = 0.1f),
        borderColor = Color.Black,
        borderWidth = 1,
        onSearchClicked = {},
        onTextChanged = {},
        value = ""
    )
}
