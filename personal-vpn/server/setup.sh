#!/bin/bash
set -e

RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

echo -e "${GREEN}=== Personal VPN Server Setup ===${NC}"
echo ""

# Check Docker
if ! command -v docker &>/dev/null; then
    echo -e "${YELLOW}Installing Docker...${NC}"
    curl -fsSL https://get.docker.com | sh
    systemctl enable docker
    systemctl start docker
fi

if ! command -v docker-compose &>/dev/null && ! docker compose version &>/dev/null 2>&1; then
    echo -e "${YELLOW}Installing Docker Compose...${NC}"
    curl -SL "https://github.com/docker/compose/releases/latest/download/docker-compose-$(uname -s)-$(uname -m)" \
        -o /usr/local/bin/docker-compose
    chmod +x /usr/local/bin/docker-compose
fi

# Get server IP
SERVER_IP=$(curl -s ifconfig.me)
echo -e "Detected server IP: ${GREEN}${SERVER_IP}${NC}"
read -p "Is this correct? [Y/n]: " confirm
if [[ "$confirm" =~ ^[Nn] ]]; then
    read -p "Enter your server IP: " SERVER_IP
fi

# Get admin password
echo ""
read -s -p "Set admin password for web UI: " ADMIN_PASS
echo ""
read -s -p "Confirm password: " ADMIN_PASS2
echo ""
if [ "$ADMIN_PASS" != "$ADMIN_PASS2" ]; then
    echo -e "${RED}Passwords do not match!${NC}"
    exit 1
fi

# Generate bcrypt hash
echo -e "${YELLOW}Generating password hash...${NC}"
HASH=$(docker run --rm ghcr.io/wg-easy/wg-easy wgpw "$ADMIN_PASS" 2>/dev/null | grep -oP '\$2[ab]\$[^\s]+')
if [ -z "$HASH" ]; then
    echo -e "${RED}Failed to generate hash. Using fallback method...${NC}"
    HASH=$(python3 -c "import bcrypt; print(bcrypt.hashpw(b'$ADMIN_PASS', bcrypt.gensalt()).decode())" 2>/dev/null || echo "MANUAL_HASH_NEEDED")
fi

# Write .env
cat > .env <<EOF
SERVER_IP=${SERVER_IP}
ADMIN_PASSWORD_HASH=${HASH}
EOF

# Open firewall ports
if command -v ufw &>/dev/null; then
    ufw allow 51820/udp
    ufw allow 51821/tcp
    echo -e "${GREEN}Firewall rules added (ufw)${NC}"
elif command -v firewall-cmd &>/dev/null; then
    firewall-cmd --permanent --add-port=51820/udp
    firewall-cmd --permanent --add-port=51821/tcp
    firewall-cmd --reload
    echo -e "${GREEN}Firewall rules added (firewalld)${NC}"
fi

# Start the VPN server
echo ""
echo -e "${YELLOW}Starting VPN server...${NC}"
docker compose up -d

echo ""
echo -e "${GREEN}=== Setup Complete! ===${NC}"
echo ""
echo -e "  Web UI:    ${GREEN}http://${SERVER_IP}:51821${NC}"
echo -e "  Password:  ${GREEN}(the password you just set)${NC}"
echo ""
echo -e "${YELLOW}Next steps:${NC}"
echo "  1. Open the Web UI in your browser"
echo "  2. Log in and click '+ New Client'"
echo "  3. Name it 'my-phone' and click Create"
echo "  4. Click the QR code icon — keep this page open"
echo "  5. Run: ./get-android-config.sh"
echo ""
