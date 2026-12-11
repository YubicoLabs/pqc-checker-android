package com.yubico.labs.pqc.checker.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.yubico.labs.pqc.checker.R
import com.yubico.labs.pqc.checker.credentials.ListCredentialsOperation

@Composable
@Preview(showBackground = true)
private fun SecurityCheckerViewPreview() {
    SecurityKeyCheckerView(
        innerPadding = PaddingValues(4.dp),
        isScanning = false,
        notice = "YOU GOT IT!",
        credentials = emptyList(),
        {}
    )
}

@Composable
fun SecurityKeyCheckerView(
    innerPadding: PaddingValues,
    isScanning: Boolean,
    notice: String,
    credentials: List<ListCredentialsOperation.Credential>,
    onCheckKeyCredentials: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier
            .padding(innerPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Box {
                    if (isScanning) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                .size(130.dp)
                                .padding(16.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 16.dp,
                        )
                    }

                    Image(
                        modifier = Modifier
                            .size(130.dp)
                            .clickable {
                                onCheckKeyCredentials()
                            },
                        painter = painterResource(R.drawable.ic_security_key),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(
                            MaterialTheme.colorScheme.primary
                        )
                    )
                }
            }
        }

        item {
            Button(
                enabled = !isScanning,
                modifier = Modifier
                    .padding(4.dp),
                onClick = onCheckKeyCredentials
            ) {
                Text(
                    stringResource(
                        if (isScanning) {
                            R.string.nav_check_keys_scanning_title
                        } else {
                            R.string.nav_check_keys_title
                        }
                    )
                )
            }
        }

        if (notice.isNotEmpty()) {
            item {
                Text(
                    modifier = Modifier.padding(16.dp),
                    fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Bold,
                    text = notice,
                )
            }
        }

        items(credentials) { credential ->
            val usesPqcAlgorithm = "ml" in credential.algorithm.lowercase()

            val background = if (usesPqcAlgorithm) {
                Modifier.background(MaterialTheme.colorScheme.primary.copy(alpha = .5f))
            } else {
                Modifier.background(MaterialTheme.colorScheme.errorContainer.copy(alpha = .5f))
            }

            Row(
                modifier = background.padding(horizontal = 4.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Bold,
                        text = "${credential.user} @ ${credential.rp}",
                    )

                    Text(
                        fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        minLines = 1,
                        text = credential.id,
                    )

                    Row {
                        Text(
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            minLines = 1,
                            text = stringResource(R.string.nav_check_keys_algorithm, credential.algorithm),
                        )
                        Text(
                            fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.bodySmall,
                            text = if (usesPqcAlgorithm) {
                                "👍"
                            } else {
                                "😱"
                            },
                        )

                    }
                }
            }
        }
    }
}
