package com.personalvpn.app

/**
 * Fill in these values using the output of:
 *   server/get-android-config.sh
 *
 * Steps:
 *  1. SSH into your VPS and run setup.sh
 *  2. Open the web UI, create a client named "my-phone"
 *  3. Run get-android-config.sh and copy the values below
 *  4. Build the APK with: ./gradlew assembleRelease
 */
object VpnConfig {

    // ── FILL THESE IN ─────────────────────────────────────────────────────────

    const val PRIVATE_KEY   = "REPLACE_WITH_YOUR_PRIVATE_KEY"
    const val CLIENT_IP     = "10.0.0.2/32"
    const val DNS           = "1.1.1.1, 1.0.0.1"
    const val SERVER_PUB    = "REPLACE_WITH_SERVER_PUBLIC_KEY"
    const val ENDPOINT      = "REPLACE_WITH_SERVER_IP:51820"

    // ──────────────────────────────────────────────────────────────────────────

    fun toWireGuardConf(): String = """
        [Interface]
        PrivateKey = $PRIVATE_KEY
        Address = $CLIENT_IP
        DNS = $DNS

        [Peer]
        PublicKey = $SERVER_PUB
        Endpoint = $ENDPOINT
        AllowedIPs = 0.0.0.0/0, ::/0
        PersistentKeepalive = 25
    """.trimIndent()

    fun isConfigured(): Boolean =
        !PRIVATE_KEY.startsWith("REPLACE") &&
        !SERVER_PUB.startsWith("REPLACE") &&
        !ENDPOINT.startsWith("REPLACE")
}
