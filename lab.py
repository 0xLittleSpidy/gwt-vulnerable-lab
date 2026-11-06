#!/usr/bin/env python3
"""
Apex Global Management - Vulnerable GWT Lab Controller
Provides single-command lifecycle management (start, stop, status, logs)
for the containerized GWT-RPC test application.
"""

import argparse
import shutil
import subprocess
import sys
import time
import urllib.error
import urllib.request

APP_URL = "http://localhost:8080/"
COMPOSE_FILE = "docker-compose.yml"
CONTAINER_NAME = "apex-intranet-lab"


def check_docker():
    """Verify that Docker and Docker Compose are accessible on the system."""
    if not shutil.which("docker"):
        print("[ERROR] Docker is not installed or not in system PATH.")
        sys.exit(1)

    result = subprocess.run(
        ["docker", "compose", "version"],
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
    )
    if result.returncode != 0:
        print("[ERROR] 'docker compose' is not available. Please install Docker Compose.")
        sys.exit(1)


def is_server_ready(url=APP_URL, timeout=1):
    """Check if the application HTTP endpoint is reachable and returning 200 OK."""
    try:
        req = urllib.request.Request(
            url,
            headers={"User-Agent": "Apex-Lab-HealthCheck"},
        )
        with urllib.request.urlopen(req, timeout=timeout) as response:
            return response.status == 200
    except (urllib.error.URLError, ConnectionError, OSError):
        return False


def is_container_running(name=CONTAINER_NAME):
    """Check if the Docker container is currently in a running state."""
    result = subprocess.run(
        ["docker", "ps", "--filter", f"name={name}", "--filter", "status=running", "--format", "{{.Names}}"],
        stdout=subprocess.PIPE,
        stderr=subprocess.PIPE,
        text=True,
    )
    return name in result.stdout.strip().splitlines()


def start_server(rebuild=False):
    """Start the lab server and poll until it is healthy and ready."""
    check_docker()

    print("[INFO] Starting Apex Intranet GWT Lab server...")

    cmd = ["docker", "compose", "up", "-d"]
    if rebuild:
        cmd.append("--build")

    result = subprocess.run(cmd)
    if result.returncode != 0:
        print("[ERROR] Failed to execute docker compose up.")
        sys.exit(result.returncode)

    print("[INFO] Waiting for Tomcat and GWT application to initialize...")
    max_wait_seconds = 60
    poll_interval = 2
    elapsed = 0

    while elapsed < max_wait_seconds:
        if is_server_ready():
            print("\n[SUCCESS] Apex Intranet GWT Lab is active and ready.")
            print(f"[URL] Application Address: {APP_URL}")
            print("\nPre-seeded Accounts:")
            print("  - Employee 1: jdoe     / welcome123      (Senior Engineer, ID: 100000000001)")
            print("  - Employee 2: asmith   / welcome123      (Marketing, ID: 100000000002)")
            print("  - Manager:    mmanager / manage2026!     (Finance Director, ID: 100000000003)")
            print("  - Admin:      admin    / ApexSuperSec99! (Chief Security Officer, ID: 100000000004)")
            print("\nTo turn off the server at any time, run:")
            print("  python3 lab.py --off")
            return
        time.sleep(poll_interval)
        elapsed += poll_interval
        sys.stdout.write(".")
        sys.stdout.flush()

    print("\n[WARNING] Server startup timed out waiting for HTTP 200.")
    print("Check container logs for details: python3 lab.py --logs")


def stop_server():
    """Stop and remove the lab containers cleanly."""
    check_docker()
    print("[INFO] Stopping and shutting down Apex Intranet GWT Lab server...")

    result = subprocess.run(["docker", "compose", "down"])
    if result.returncode != 0:
        print("[ERROR] Failed to execute docker compose down.")
        sys.exit(result.returncode)

    if not is_container_running():
        print("[SUCCESS] Server has been completely turned off. Port 8080 released.")
    else:
        print("[WARNING] Container may still be in the process of terminating.")


def print_status():
    """Print the current runtime status of the server."""
    check_docker()
    running = is_container_running()
    ready = is_server_ready()

    print("Apex Intranet Lab Status:")
    print(f"  Container Status: {'RUNNING' if running else 'STOPPED'}")
    print(f"  HTTP Health (8080): {'READY (200 OK)' if ready else 'NOT RESPONDING'}")
    if ready:
        print(f"  URL: {APP_URL}")


def show_logs(tail=50):
    """Display recent logs from the container."""
    check_docker()
    subprocess.run(["docker", "compose", "logs", "--tail", str(tail), "-f"])


def main():
    parser = argparse.ArgumentParser(
        description="Apex Global Management - Vulnerable GWT Lab Controller",
        epilog="Examples:\n  python3 lab.py --on\n  python3 lab.py --off\n  python3 lab.py --status\n  python3 lab.py --logs",
        formatter_class=argparse.RawDescriptionHelpFormatter,
    )

    # Flags
    parser.add_argument("--on", action="store_true", help="Turn ON the server and wait for readiness")
    parser.add_argument("--off", action="store_true", help="Turn OFF the server and tear down containers")
    parser.add_argument("--status", action="store_true", help="Display the current server status")
    parser.add_argument("--logs", action="store_true", help="View live container logs")
    parser.add_argument("--rebuild", action="store_true", help="Force image rebuild when starting (--on)")

    # Positional command fallback (e.g. 'lab.py on', 'lab.py off')
    parser.add_argument(
        "action",
        nargs="?",
        choices=["on", "off", "status", "logs", "restart"],
        help="Optional positional command alternative (on, off, status, logs, restart)",
    )

    args = parser.parse_args()

    # Determine requested action
    action = None
    if args.on:
        action = "on"
    elif args.off:
        action = "off"
    elif args.status:
        action = "status"
    elif args.logs:
        action = "logs"
    elif args.action:
        action = args.action

    if not action:
        parser.print_help()
        sys.exit(0)

    if action == "on":
        start_server(rebuild=args.rebuild)
    elif action == "off":
        stop_server()
    elif action == "restart":
        stop_server()
        start_server(rebuild=args.rebuild)
    elif action == "status":
        print_status()
    elif action == "logs":
        show_logs()


if __name__ == "__main__":
    main()
