#!/usr/bin/env python3
"""
update_endpoints.py

Dynamically update all IP addresses and endpoints across:
1. Android Java files (ApiConstants.java)
2. Android network security config XML
3. PHP API files

This script detects the local machine's IPv4 address and updates:
- Android BASE_URL and AI_BACKEND_URL
- Network security config for cleartext traffic
- PHP files that may have hardcoded server URLs or IPs

Usage:
    python update_endpoints.py [--ip <IP_ADDRESS>] [--old-ip <OLD_IP>] [--android-root <PATH>] [--php-root <PATH>]

Examples:
    python update_endpoints.py
    python update_endpoints.py --ip 192.168.1.100
    python update_endpoints.py --ip 10.0.0.5 --android-root "d:/project/app/src/main"
    python update_endpoints.py --old-ip 192.168.1.6 --ip 192.168.1.100
"""
import argparse
import os
import re
import subprocess
import sys


def get_ip_from_ipconfig():
    """Get IPv4 address from Windows ipconfig command."""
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
    """Fallback method to get IP using socket."""
    import socket
    s = socket.socket(socket.AF_INET, socket.SOCK_DGRAM)
    try:
        s.connect(("8.8.8.8", 80))
        return s.getsockname()[0]
    except Exception:
        return None
    finally:
        s.close()


def update_android_api_constants(java_path, new_ip):
    """Update ApiConstants.java with new IP address."""
    if not os.path.exists(java_path):
        print(f"Warning: {java_path} not found")
        return False

    with open(java_path, "r", encoding="utf-8") as f:
        text = f.read()

    # Replace BASE_URL assignment
    new_base = f'private static final String BASE_URL = "http://{new_ip}";'
    text, n1 = re.subn(
        r'private\s+static\s+final\s+String\s+BASE_URL\s*=\s*"[^"]*";\s*',
        new_base + "\n    ",
        text
    )

    # Replace AI_BACKEND_URL if present (keep :8000)
    new_ai = f'private static final String AI_BACKEND_URL = "http://{new_ip}:8000";'
    text, n2 = re.subn(
        r'private\s+static\s+final\s+String\s+AI_BACKEND_URL\s*=\s*"[^"]*";\s*',
        new_ai + "\n    ",
        text
    )

    if n1 == 0 and n2 == 0:
        # Try alternate patterns
        text = re.sub(r'BASE_URL\s*=\s*"[^"]*"', f'BASE_URL = "http://{new_ip}"', text)
        text = re.sub(
            r'AI_BACKEND_URL\s*=\s*"[^"]*"',
            f'AI_BACKEND_URL = "http://{new_ip}:8000"',
            text
        )

    with open(java_path, "w", encoding="utf-8") as f:
        f.write(text)

    print(f"✓ Updated {java_path} with IP {new_ip}")
    return True


def update_android_network_security(xml_path, new_ip):
    """Update network_security_config.xml to allow cleartext for new IP."""
    if not os.path.exists(xml_path):
        print(f"Warning: {xml_path} not found")
        return False

    with open(xml_path, "r", encoding="utf-8") as f:
        text = f.read()

    # If IP already present, nothing to do
    if new_ip in text:
        print(f"✓ IP {new_ip} already present in {xml_path}")
        return True

    # Find first domain-config with cleartextTrafficPermitted="true"
    m = re.search(
        r'(<domain-config[^>]*cleartextTrafficPermitted\s*=\s*"true"[^>]*>)(.*?)(</domain-config>)',
        text,
        re.DOTALL
    )
    if not m:
        # Append a new domain-config at top-level
        insert = f'\n    <domain-config cleartextTrafficPermitted="true">\n        <domain includeSubdomains="true">{new_ip}</domain>\n    </domain-config>\n'
        # Insert before closing </network-security-config>
        text = re.sub(r'(</network-security-config>)', insert + r'\1', text, flags=re.DOTALL)
    else:
        start, inner, end = m.group(1), m.group(2), m.group(3)
        new_inner = inner + f'\n        <domain includeSubdomains="true">{new_ip}</domain>\n'
        text = text.replace(m.group(0), start + new_inner + end)

    with open(xml_path, "w", encoding="utf-8") as f:
        f.write(text)

    print(f"✓ Updated {xml_path} to allow cleartext for {new_ip}")
    return True


def find_php_files(php_root):
    """Find all PHP files in the PHP root directory."""
    php_files = []
    for root, dirs, files in os.walk(php_root):
        for file in files:
            if file.endswith('.php'):
                php_files.append(os.path.join(root, file))
    return php_files


def update_php_files(php_root, old_ip, new_ip):
    """Update all PHP files with new IP address."""
    if not os.path.exists(php_root):
        print(f"Warning: PHP root {php_root} not found")
        return

    php_files = find_php_files(php_root)
    if not php_files:
        print(f"No PHP files found in {php_root}")
        return

    updated_count = 0

    # Regex to match IPv4 addresses (with optional :port)
    url_ip_re = re.compile(r'(https?://)(\d{1,3}(?:\.\d{1,3}){3})(:\d+)?', re.IGNORECASE)
    bare_ip_re = re.compile(r'(?<![\d.])(\d{1,3}(?:\.\d{1,3}){3})(?![\d.])')

    for php_file in php_files:
        try:
            with open(php_file, "r", encoding="utf-8", errors="ignore") as f:
                original_text = f.read()

            text = original_text
            file_updated = False

            # Replace IPs inside URLs while preserving port and path
            def _replace_url_ip(m):
                scheme = m.group(1) or ''
                port = m.group(3) or ''
                return f"{scheme}{new_ip}{port}"

            new_text = url_ip_re.sub(_replace_url_ip, text)
            if new_text != text:
                text = new_text
                file_updated = True

            # Replace bare IP addresses (skip loopback)
            def _replace_bare_ip(m):
                ip = m.group(1)
                if ip.startswith('127.') or ip == '0.0.0.0':
                    return ip
                return new_ip

            new_text = bare_ip_re.sub(_replace_bare_ip, text)
            if new_text != text:
                text = new_text
                file_updated = True

            if file_updated:
                with open(php_file, "w", encoding="utf-8") as f:
                    f.write(text)
                updated_count += 1
                print(f"  ✓ {os.path.basename(php_file)}")

        except Exception as e:
            print(f"  ✗ Error processing {php_file}: {e}")

    print(f"✓ Updated {updated_count} PHP file(s)")


def update_android_java_files(android_root, old_ip, new_ip):
    """Update all Java files in Android project."""
    if not os.path.exists(android_root):
        print(f"Warning: Android root {android_root} not found")
        return

    java_files = []
    for root, dirs, files in os.walk(android_root):
        # Skip build and generated directories
        if 'build' in root or 'generated' in root:
            continue
        for file in files:
            if file.endswith('.java'):
                java_files.append(os.path.join(root, file))

    if not java_files:
        print(f"No Java files found in {android_root}")
        return

    updated_count = 0

    # Match http(s)://IP[:port] and bare IPv4 addresses
    url_ip_re = re.compile(r'(https?://)(\d{1,3}(?:\.\d{1,3}){3})(:\d+)?', re.IGNORECASE)
    bare_ip_re = re.compile(r'(?<![\d.])(\d{1,3}(?:\.\d{1,3}){3})(?![\d.])')

    print("\nUpdating Android Java files...")
    for java_file in java_files:
        try:
            with open(java_file, "r", encoding="utf-8", errors="ignore") as f:
                original_text = f.read()

            text = original_text
            file_updated = False

            # Replace IPs inside URLs, preserving port
            def _replace_url_ip(m):
                scheme = m.group(1) or ''
                port = m.group(3) or ''
                return f"{scheme}{new_ip}{port}"

            new_text = url_ip_re.sub(_replace_url_ip, text)
            if new_text != text:
                text = new_text
                file_updated = True

            # Replace bare IPs (skip loopback)
            def _replace_bare_ip(m):
                ip = m.group(1)
                if ip.startswith('127.') or ip == '0.0.0.0':
                    return ip
                return new_ip

            new_text = bare_ip_re.sub(_replace_bare_ip, text)
            if new_text != text:
                text = new_text
                file_updated = True

            if file_updated:
                with open(java_file, "w", encoding="utf-8") as f:
                    f.write(text)
                updated_count += 1
                relative_path = os.path.relpath(java_file, android_root)
                print(f"  ✓ {relative_path}")

        except Exception as e:
            print(f"  ✗ Error processing {java_file}: {e}")

    print(f"✓ Updated {updated_count} Java file(s)")


def main():
    parser = argparse.ArgumentParser(
        description="Update IP addresses across Android and PHP files"
    )
    parser.add_argument(
        "--ip",
        help="New IP address to use (auto-detected if not provided)"
    )
    parser.add_argument(
        "--old-ip",
        default="192.168.1.6",
        help="Old IP address to replace (default: 192.168.1.6)"
    )
    parser.add_argument(
        "--android-root",
        default=r"D:\P\Mobile_App\Projects\Dotrybe\app\src\main",
        help="Path to Android app src/main directory"
    )
    parser.add_argument(
        "--php-root",
        default=r"C:\xampp\htdocs\dotrybe\api",
        help="Path to PHP API directory"
    )
    parser.add_argument(
        "--all-java",
        action="store_true",
        help="Update all Java files (not just ApiConstants)"
    )

    args = parser.parse_args()

    # Determine IP address
    new_ip = args.ip
    if not new_ip:
        new_ip = get_ip_from_ipconfig()
    if not new_ip:
        new_ip = get_ip_socket()
    if not new_ip:
        print("❌ Could not determine local IP. Please provide --ip argument.")
        sys.exit(1)

    old_ip = args.old_ip
    android_root = os.path.abspath(args.android_root)
    php_root = os.path.abspath(args.php_root)

    print(f"{'='*60}")
    print(f"IP Address Update Tool")
    print(f"{'='*60}")
    print(f"Old IP:          {old_ip}")
    print(f"New IP:          {new_ip}")
    print(f"Android Root:    {android_root}")
    print(f"PHP Root:        {php_root}")
    print(f"{'='*60}\n")

    # Update Android files
    print("Updating Android files...")
    java_file = os.path.join(android_root, "java/com/example/dotrybe/ApiConstants.java")
    xml_file = os.path.join(android_root, "res/xml/network_security_config.xml")

    try:
        update_android_api_constants(java_file, new_ip)
    except Exception as e:
        print(f"❌ Failed to update ApiConstants.java: {e}")

    try:
        update_android_network_security(xml_file, new_ip)
    except Exception as e:
        print(f"❌ Failed to update network_security_config.xml: {e}")

    # Update all Java files (including ApiConfig.java and AiToolsActivity.java)
    update_android_java_files(android_root, old_ip, new_ip)

    # Update PHP files
    print("\nUpdating PHP files...")
    try:
        update_php_files(php_root, old_ip, new_ip)
    except Exception as e:
        print(f"❌ Failed to update PHP files: {e}")

    print(f"\n{'='*60}")
    print("✓ Update complete!")
    print(f"{'='*60}")
    print("\nNext steps:")
    print("1. Rebuild your Android app (./gradlew build)")
    print("2. Test API endpoints with new IP")
    print("3. Restart XAMPP if PHP files changed")
    print("4. Verify database connectivity")


if __name__ == '__main__':
    main()
