package com.example.blur_o_matic

import android.content.ContentResolver
import android.content.Context
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.blur_o_matic.ui.theme.BlurOMatic2Theme

@Composable
fun BluromaticScreen(
    blurViewModel: BlurViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by blurViewModel.blurUiState.collectAsStateWithLifecycle()
    val blurAmount by blurViewModel.blurAmount.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Surface(modifier = modifier.fillMaxSize()) {
        BluromaticScreenContent(
            blurUiState = uiState,
            blurAmountOptions = blurAmount,
            applyBlur = blurViewModel::applyBlur,
            cancelWork = blurViewModel::cancelWork,
            setBlurAmount = blurViewModel::setBlurAmount,
            context = context
        )
    }
}

@Composable
fun BluromaticScreenContent(
    blurUiState: BlurUiState,
    blurAmountOptions: Int,
    applyBlur: (Int) -> Unit,
    cancelWork: () -> Unit,
    setBlurAmount: (Int) -> Unit,
    context: Context,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Original image display
        Image(
            painter = painterResource(R.drawable.cupcake),
            contentDescription = stringResource(R.string.description_image),
            modifier = Modifier
                .fillMaxWidth()
                .height(240.dp),
            contentScale = ContentScale.Fit
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Blur amount selection
        BlurAmountContent(
            selectedValue = blurAmountOptions,
            blurAmounts = listOf(
                R.string.blur_lv_1 to 1,
                R.string.blur_lv_2 to 2,
                R.string.blur_lv_3 to 3
            ),
            onSelectedValueChange = setBlurAmount,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Action buttons and status
        when (blurUiState) {
            is BlurUiState.Default -> {
                BlurActions(
                    onStartClick = { applyBlur(blurAmountOptions) },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            is BlurUiState.Loading -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Processing image...",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    CircularProgressIndicator(modifier = Modifier.size(40.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(onClick = cancelWork) {
                        Text(text = stringResource(R.string.cancel_work))
                    }
                }
            }
            is BlurUiState.Complete -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Blurred Result",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    BlurredImagePreview(
                        uri = blurUiState.outputUri ?: "",
                        contentResolver = context.contentResolver
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    BlurActions(
                        onStartClick = { applyBlur(blurAmountOptions) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun BlurActions(
    onStartClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.Center
    ) {
        Button(onClick = onStartClick) {
            Text(text = stringResource(R.string.start))
        }
    }
}

@Composable
private fun BlurAmountContent(
    selectedValue: Int,
    blurAmounts: List<Pair<Int, Int>>,
    onSelectedValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.selectableGroup()) {
        Text(
            text = stringResource(R.string.blur_title),
            style = MaterialTheme.typography.titleMedium
        )
        blurAmounts.forEach { (stringResourceId, amount) ->
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .selectable(
                        selected = (selectedValue == amount),
                        onClick = { onSelectedValueChange(amount) },
                        role = Role.RadioButton
                    )
                    .padding(8.dp)
            ) {
                RadioButton(
                    selected = (selectedValue == amount),
                    onClick = null
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(stringResourceId))
            }
        }
    }
}

@Composable
private fun BlurredImagePreview(
    uri: String,
    contentResolver: ContentResolver,
    modifier: Modifier = Modifier
) {
    if (uri.isNotEmpty()) {
        AsyncImage(
            model = uri,
            contentDescription = stringResource(R.string.description_blurred_image),
            modifier = modifier
                .fillMaxWidth()
                .height(300.dp),
            contentScale = ContentScale.Fit
        )
    }
}

@Preview(showBackground = true)
@Composable
fun BluromaticScreenPreview() {
    BlurOMatic2Theme {
        BluromaticScreenContent(
            blurUiState = BlurUiState.Default,
            blurAmountOptions = 1,
            applyBlur = {},
            cancelWork = {},
            setBlurAmount = {},
            context = LocalContext.current
        )
    }
}
