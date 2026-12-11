package com.yubico.labs.pqc.checker.ui

import android.app.Activity
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yubico.labs.pqc.checker.credentials.CredentialContainer
import com.yubico.labs.pqc.checker.credentials.ListCredentialsOperation
import com.yubico.labs.pqc.checker.credentials.tagForLog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SecurityKeyCheckerViewModel : ViewModel() {
    private val _status = MutableStateFlow<List<ListCredentialsOperation.Credential>>(emptyList())
    val status: StateFlow<List<ListCredentialsOperation.Credential>> = _status.asStateFlow()
    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning.asStateFlow()
    private val _notice = MutableStateFlow("")
    val notice: StateFlow<String> = _notice.asStateFlow()

    fun checkSecurityKeyCredentials(activity: ComponentActivity) {
        _status.value = emptyList()
        _isScanning.value = true
        _notice.value = ""

        viewModelScope.launch(Dispatchers.IO) {
            val container = CredentialContainer(activity)

            container.findYubiKeyAndDo(
                ListCredentialsOperation(
                    success = {
                        _status.value = it
                        _isScanning.value = false
                    },
                    failure = {
                        Log.e(tagForLog, "Couldn't list credentials.", it)
                        _status.value = emptyList()
                        _isScanning.value = false
                        _notice.value = "No Credential Found.\n$it"
                    },
                )
            )
        }
    }
}
