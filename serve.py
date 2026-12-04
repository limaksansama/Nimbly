#!/usr/bin/env python3
"""Tiny static server for Nimbly.

    python3 serve.py            # http://127.0.0.1:8123
    python3 serve.py 9000       # another port

Sends no-store headers so edits to css/js show up on refresh, which plain
`python3 -m http.server` does not guarantee.
"""
import http.server
import os
import socketserver
import sys

PORT = int(sys.argv[1]) if len(sys.argv) > 1 else 8123
ROOT = os.path.dirname(os.path.abspath(__file__))


class Handler(http.server.SimpleHTTPRequestHandler):
    def __init__(self, *args, **kwargs):
        super().__init__(*args, directory=ROOT, **kwargs)

    def end_headers(self):
        self.send_header("Cache-Control", "no-store, must-revalidate")
        super().end_headers()

    def log_message(self, fmt, *args):
        sys.stderr.write("%s - %s\n" % (self.address_string(), fmt % args))


class Server(socketserver.ThreadingTCPServer):
    allow_reuse_address = True
    daemon_threads = True


if __name__ == "__main__":
    with Server(("127.0.0.1", PORT), Handler) as httpd:
        print("Nimbly on http://127.0.0.1:%d/" % PORT, flush=True)
        httpd.serve_forever()
