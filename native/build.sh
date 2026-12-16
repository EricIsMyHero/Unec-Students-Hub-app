#!/bin/sh
set -eu
cd "$(dirname "$0")"
bin="${ANDROID_NDK_HOME:?Set ANDROID_NDK_HOME to Android NDK r28c}/toolchains/llvm/prebuilt/linux-x86_64/bin"
build() {
  target=$1
  abi=$2
  linker="$bin/${3:-$target}26-clang"
  cargo rustc --locked --release --target "$target" -- -C linker="$linker" -C link-arg=-Wl,-z,max-page-size=16384
  out=../app/src/main/jniLibs/$abi
  mkdir -p "$out"
  install -m 644 "target/$target/release/libunec_search.so" "$out/libunec_search.so"
}
build aarch64-linux-android arm64-v8a
build armv7-linux-androideabi armeabi-v7a armv7a-linux-androideabi
build x86_64-linux-android x86_64
build i686-linux-android x86
