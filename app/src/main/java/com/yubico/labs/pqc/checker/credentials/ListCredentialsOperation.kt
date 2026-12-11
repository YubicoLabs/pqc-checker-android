package com.yubico.labs.pqc.checker.credentials

import android.util.Log
import com.yubico.yubikit.core.YubiKeyDevice
import com.yubico.yubikit.core.smartcard.SmartCardConnection
import com.yubico.yubikit.fido.ctap.ClientPin
import com.yubico.yubikit.fido.ctap.CredentialManagement
import com.yubico.yubikit.fido.ctap.Ctap2Session
import com.yubico.yubikit.fido.ctap.PinUvAuthProtocolV2

data class ListCredentialsOperation(
    val success: (List<Credential>) -> Unit,
    override val failure: (Throwable) -> Unit,
) : Operation(failure) {

    data class Credential(
        val user: String,
        val rp: String,
        val id: String,
        val algorithm: String
    )

    override operator fun invoke(device: YubiKeyDevice, pin: String?) = try {
        val connection = device.openConnection(SmartCardConnection::class.java)

        val credentials = try {
            val session = Ctap2Session(connection)
            val clientPin = ClientPin(session, PinUvAuthProtocolV2())
            val token = clientPin.getPinToken(
                (pin ?: "").toCharArray(),
                ClientPin.PIN_PERMISSION_PCMR,
                null
            )

            val management = CredentialManagement(
                session,
                PinUvAuthProtocolV2(),
                token
            )

            val creds: MutableList<Credential> = mutableListOf()
            for (rp in management.enumerateRps()) {
                val receivedCredentials = management.enumerateCredentials(rp.rpIdHash)
                for (credential in receivedCredentials) {
                    val sanitizedKey = credential.publicKey.mapKeys { "${it.key}" }
                    creds.add(
                        Credential(
                            user = credential.user.getOrElse("displayName") { "{NOOUSER}" } as? String ?: "{NULL}",
                            rp = "${rp.rp["id"]}",
                            id = credential.credentialId["id"].toMaybeHex(),
                            algorithm = sanitizedKey.getOrElse("3") {
                                Int.MIN_VALUE
                            }.findMatchingCoseAlgorithm()
                        )
                    )
                }
            }

            creds
        } catch (th: Throwable) {
            Log.e(tagForLog, "Unexpected error.", th)
            emptyList()
        } finally {
            connection.close()
        }

        if (credentials.isNotEmpty()) {
            success(credentials)
        } else {
            failure(
                IllegalStateException("No credentials found.")
            )
        }
    } catch (th: Throwable) {
        Log.e(tagForLog, "Error while listing.", th)
        failure(th)
    }
}

private fun Any?.toMaybeHex(): String = when (this) {
    null -> "{NULL}"
    is ByteArray -> this.toHexString()
    is String -> this
    else -> "${javaClass.simpleName} is unknown type."
}

private fun Any?.findMatchingCoseAlgorithm(): String = when (this) {
    null -> "{NULL}"
    is Int -> findMatchingCoseAlgorithm()
    is String -> (toInt()).findMatchingCoseAlgorithm()
    else -> "{UNKNOWN CBOR}"
}

private fun Int.findMatchingCoseAlgorithm(): String = findAlgorithm(this)?.name ?: "{UNKNOWN ID: $this}"
