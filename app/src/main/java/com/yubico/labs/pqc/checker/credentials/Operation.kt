package com.yubico.labs.pqc.checker.credentials


import com.yubico.yubikit.core.YubiKeyDevice

interface Pinless

sealed class Operation(
    open val failure: (Throwable) -> Unit,
) {
    abstract operator fun invoke(
        device: YubiKeyDevice,
        pin: String?,
    )
}
