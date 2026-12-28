#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
PIN=39021c5372df3d311c9968583c60331e03ab097b
TMP="$(mktemp -d)"
trap 'rm -rf "$TMP"' EXIT
git init -q "$TMP/source"
git -C "$TMP/source" remote add origin https://github.com/dkaraush/tinyasr.git
git -C "$TMP/source" sparse-checkout init --no-cone
git -C "$TMP/source" sparse-checkout set --no-cone '/src/' '/include/' '/Cargo.toml' '/Cargo.lock' '/LICENSE' '/README.md'
git -C "$TMP/source" fetch --depth 1 --filter=blob:none origin "$PIN"
git -C "$TMP/source" checkout --detach FETCH_HEAD
test "$(git -C "$TMP/source" rev-parse HEAD)" = "$PIN"
# Build a C ABI shared library for JNA, rather than the upstream static archive.
sed -i 's/crate-type = \["rlib", "staticlib"\]/crate-type = ["cdylib"]/' "$TMP/source/Cargo.toml"
rustup target add aarch64-linux-android x86_64-linux-android
command -v cargo-ndk >/dev/null || cargo install cargo-ndk --locked
cd "$TMP/source"
cargo ndk -t arm64-v8a -t x86_64 -p 33 -o "$ROOT/app/src/main/jniLibs" build --release --features c-api
for abi in arm64-v8a x86_64; do
  test -s "$ROOT/app/src/main/jniLibs/$abi/libtinyasr.so"
done
