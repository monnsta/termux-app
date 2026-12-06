# Embedded Termux:API implementation

The Android-side Termux:API source is pinned as a Git submodule:

- Repository: https://github.com/termux/termux-api
- Upstream commit: 7f2b91e8af23035138cb4fdf00de305259601824
- Version: 0.53.0
- License: GPL-3.0-only

The source is built as a library inside the Termux application for the
apt-android-7 variant. Only the integration-specific source patches are kept
in this repository. The command-line clients remain provided by the
`termux-api` APT package; a separate Termux:API Android APK is not required.

The embedded receiver runs under the main Termux application UID and retains
the upstream local socket address, `com.termux.api://listen`, used by the
existing command-line package on Android versions that use local sockets. The
listener also parses the scalar `--el` argument sent by the current 0.60.1
client.

The 0.60.1 client uses the local socket on Android versions below 14. On
Android 14 and later, it bypasses the socket and broadcasts explicitly to
`com.termux.api/.TermuxApiReceiver`, so the unmodified client package does not
target this embedded receiver on those versions yet.
