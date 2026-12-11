package com.yubico.labs.pqc.checker

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.core.net.toUri
import com.yubico.labs.pqc.checker.ui.ApkCheckerView
import com.yubico.labs.pqc.checker.ui.ApkCheckerViewModel
import com.yubico.labs.pqc.checker.ui.KeyStoreCheckerView
import com.yubico.labs.pqc.checker.ui.KeyStoreCheckerViewModel
import com.yubico.labs.pqc.checker.ui.SecurityKeyCheckerView
import com.yubico.labs.pqc.checker.ui.SecurityKeyCheckerViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val keystoreVm: KeyStoreCheckerViewModel by viewModels()
    private val apkVm: ApkCheckerViewModel by viewModels()
    private val keyVm: SecurityKeyCheckerViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val keystoreStatus by keystoreVm.status.collectAsState()

            val apkIsScanning by apkVm.isScanning.collectAsState()
            val apkStatus by apkVm.status.collectAsState()

            val credentials by keyVm.status.collectAsState()
            val notice by keyVm.notice.collectAsState()
            val scanningForKeys by keyVm.isScanning.collectAsState()

            val pagerState = rememberPagerState(initialPage = 0) { 3 }

            PostQuantumCryptographyCheckerTheme {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        PqcTopBar(
                            pagerState
                        )
                    },
                ) { innerPadding ->
                    HorizontalPager(
                        modifier = Modifier.fillMaxSize(),
                        state = pagerState,
                    ) { page ->
                        when (page) {
                            0 -> SecurityKeyCheckerView(
                                innerPadding = innerPadding,
                                isScanning = scanningForKeys,
                                credentials = credentials,
                                notice = notice,
                                onCheckKeyCredentials = {
                                    keyVm.checkSecurityKeyCredentials(this@MainActivity)
                                },
                            )

                            1 -> KeyStoreCheckerView(
                                innerPadding = innerPadding,
                                status = keystoreStatus,
                                onCheck = { toSign ->
                                    keystoreVm.checkPqc(toSign)
                                },
                            )

                            2 -> ApkCheckerView(
                                innerPadding = innerPadding,
                                isScanning = apkIsScanning,
                                apks = apkStatus,
                                onCheckApks = apkVm::checkApks,
                                launchApp = apkVm::launchApp
                            )
                        }
                    }
                }
            }
        }
    }
}


@Preview
@Composable
private fun PqcTopBarPreview() {
    PqcTopBar(
        PagerState { 2 },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PqcTopBar(
    pagerState: PagerState,
) {
    val scope = rememberCoroutineScope()
    val currentPage = pagerState.currentPage

    val currentPageTint = MaterialTheme.colorScheme.primary
    val tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)

    TopAppBar(
        title = { Text(stringResource(R.string.app_name)) },
        actions = {
            IconButton(
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(0)
                    }
                },
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_security_key),
                    contentDescription = null,
                    tint = if (currentPage == 0) {
                        currentPageTint
                    } else {
                        tint
                    }
                )
            }
            IconButton(
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(1)
                    }
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_key_store),
                    contentDescription = null,
                    tint = if (currentPage == 1) {
                        currentPageTint
                    } else {
                        tint
                    }
                )
            }
            IconButton(
                onClick = {
                    scope.launch {
                        pagerState.animateScrollToPage(2)
                    }
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_apk),
                    contentDescription = null,
                    tint = if (currentPage == 2) {
                        currentPageTint
                    } else {
                        tint
                    }
                )
            }

            val context = LocalContext.current
            IconButton(
                onClick = {
                    context.startActivity(
                        Intent(
                            Intent.ACTION_VIEW,
                            "https://radar.cloudflare.com/post-quantum?host=google.com%3A443#browser-support".toUri()
                        )
                    )
                }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_tls),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    )
}
