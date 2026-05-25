#!/bin/bash
set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${GREEN}=== Get Your Android WireGuard Config ===${NC}"
echo ""
echo "This script extracts your client config from the server."
echo ""

# Find the client config file
WG_DATA_DIR="./wg-data"
if [ ! -d "$WG_DATA_DIR" ]; then
    echo "Error: wg-data directory not found. Run setup.sh first."
    exit 1
fi

# List available clients
echo "Available clients:"
ls "$WG_DATA_DIR/clients/" 2>/dev/null | grep -v "^$" || {
    echo "No clients found. Create one in the web UI first."
    echo "  Web UI: http://$(cat .env | grep SERVER_IP | cut -d= -f2):51821"
    exit 1
}

echo ""
read -p "Enter client name (e.g. my-phone): " CLIENT_NAME

CONFIG_FILE="$WG_DATA_DIR/clients/$CLIENT_NAME/$CLIENT_NAME.conf"
if [ ! -f "$CONFIG_FILE" ]; then
    # Try to find it
    CONFIG_FILE=$(find "$WG_DATA_DIR" -name "*.conf" | grep -i "$CLIENT_NAME" | head -1)
fi

if [ ! -f "$CONFIG_FILE" ]; then
    echo "Config file not found for client: $CLIENT_NAME"
    echo "Check the web UI and make sure the client name matches exactly."
    exit 1
fi

echo ""
echo -e "${GREEN}=== Your WireGuard Config ===${NC}"
echo ""
cat "$CONFIG_FILE"
echo ""

# Extract values for the Android app
PRIVATE_KEY=$(grep "PrivateKey" "$CONFIG_FILE" | awk '{print $3}')
CLIENT_IP=$(grep "Address" "$CONFIG_FILE" | awk '{print $3}')
DNS=$(grep "DNS" "$CONFIG_FILE" | awk '{print $3}')
SERVER_PUBLIC_KEY=$(grep "PublicKey" "$CONFIG_FILE" | awk '{print $3}')
SERVER_ENDPOINT=$(grep "Endpoint" "$CONFIG_FILE" | awk '{print $3}')

echo -e "${YELLOW}=== Values for Android App (VpnConfig.kt) ===${NC}"
echo ""
echo "Paste these into android/app/src/main/java/com/personalvpn/app/VpnConfig.kt:"
echo ""
echo "    const val PRIVATE_KEY = \"$PRIVATE_KEY\""
echo "    const val CLIENT_IP   = \"$CLIENT_IP\""
echo "    const val DNS         = \"$DNS\""
echo "    const val SERVER_PUB  = \"$SERVER_PUBLIC_KEY\""
echo "    const val ENDPOINT    = \"$SERVER_ENDPOINT\""
echo ""
echo -e "${GREEN}Save these values, then build the Android APK.${NC}"
