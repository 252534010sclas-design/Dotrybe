#!/usr/bin/env python3
"""
startup.py

Detect the host machine IPv4 address (Windows ipconfig or socket fallback)
and update the Android project's ApiConstants.java and
res/xml/network_security_config.xml to permit and use that IP for
local development.

Usage:
    python startup.py --android-root "d:/P/Mobile_App/Projects/Dotrybe/app/src/main"

If android-root is not provided, defaults to the path used in this repo.
"""
import argparse
import os
import re
import subprocess
import sys


def get_ip_from_ipconfig():
    try:
        out = subprocess.check_output(["ipconfig"], universal_newlines=True, errors="ignore")
    except Exception:
        return None
    # Search for IPv4 addresses in ipconfig output
    for line in out.splitlines():
        m = re.search(r"IPv4[^:]*:\s*([0-9]+\.[0-9]+\.[0-9]+\.[0-9]+)", line)
        if m:
            ip = m.group(1)
            if not ip.startswith("127."):
                return ip
    return None


def get_ip_socket():
    import socket
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    try:
        s.connect(("8.8.8.8", 80))
        return s.getsockname()[0]
    except Exception:
        return None
    finally:
        s.close()


def update_api_constants(java_path, ip):
    if not os.path.exists(java_path):
        raise FileNotFoundError(java_path)
    with open(java_path, "r", encoding="utf-8") as f:
        text = f.read()

    # Replace BASE_URL assignment
    new_base = f'private static final String BASE_URL = "http://{ip}";'
    text, n1 = re.subn(r'private\s+static\s+final\s+String\s+BASE_URL\s*=\s*"[^"]*";\s*', new_base + "\n    ", text)

    # Replace AI_BACKEND_URL if present (keep :8000)
    new_ai = f'private static final String AI_BACKEND_URL = "http://{ip}:8000";'
    text, n2 = re.subn(r'private\s+static\s+final\s+String\s+AI_BACKEND_URL\s*=\s*"[^"]*";\s*', new_ai + "\n    ", text)

    if n1 == 0 and n2 == 0:
        # Try an alternate pattern (non-final or different spacing)
        text = re.sub(r'BASE_URL\s*=\s*"[^"]*"', f'BASE_URL = "http://{ip}"', text)
        text = re.sub(r'AI_BACKEND_URL\s*=\s*"[^"]*"', f'AI_BACKEND_URL = "http://{ip}:8000"', text)

    with open(java_path, "w", encoding="utf-8") as f:
        f.write(text)

    print(f"Updated {java_path} with IP {ip} (BASE_URL and AI_BACKEND_URL)")


def update_network_security(xml_path, ip):
    if not os.path.exists(xml_path):
        raise FileNotFoundError(xml_path)
    with open(xml_path, "r", encoding="utf-8") as f:
        text = f.read()

    # If IP already present, nothing to do
    if ip in text:
        print(f"IP {ip} already present in {xml_path}")
        return

    # Find first domain-config with cleartextTrafficPermitted="true"
    m = re.search(r'(<domain-config[^>]*cleartextTrafficPermitted\s*=\s*"true"[^>]*>)(.*?)(</domain-config>)', text, re.DOTALL)
    if not m:
        # Append a new domain-config at top-level
        insert = f"\n    <domain-config cleartextTrafficPermitted=\"true\">\n        <domain includeSubdomains=\"true\">{ip}</domain>\n    </domain-config>\n"
        # Insert before closing </network-security-config>
        text = re.sub(r'(</network-security-config>)', insert + r'\1', text, flags=re.DOTALL)
    else:
        start, inner, end = m.group(1), m.group(2), m.group(3)
        new_inner = inner + f"\n        <domain includeSubdomains=\"true\">{ip}</domain>\n"
        text = text.replace(m.group(0), start + new_inner + end)

    with open(xml_path, "w", encoding="utf-8") as f:
        f.write(text)
    print(f"Updated {xml_path} to allow cleartext for {ip}")


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--android-root", default=r"d:/P/Mobile_App/Projects/Dotrybe/app/src/main",
                        help="Path to Android app src/main directory")
    args = parser.parse_args()

    android_root = os.path.abspath(args.android_root)
    java_file = os.path.join(android_root, "java/com/example/dotrybe/ApiConstants.java")
    xml_file = os.path.join(android_root, "res/xml/network_security_config.xml")

    ip = get_ip_from_ipconfig()
    if not ip:
        ip = get_ip_socket()
    if not ip:
        print("Could not determine local IP. Exiting.")
        sys.exit(1)

    try:
        update_api_constants(java_file, ip)
    except Exception as e:
        print(f"Failed to update ApiConstants.java: {e}")

    try:
        update_network_security(xml_file, ip)
    except Exception as e:
        print(f"Failed to update network_security_config.xml: {e}")

    print("Done. Rebuild your Android app to apply changes.")


if __name__ == '__main__':
    main()
