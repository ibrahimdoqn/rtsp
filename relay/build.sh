#!/bin/sh
# Aktarıcıyı APK'ya konacak biçimde derler (Go 1.26+). Çıktılar depoya eklidir; yalnızca main.go değişince gerekir.
set -e
cd "$(dirname "$0")"
for target in "arm armeabi-v7a" "amd64 x86_64"; do
  set -- $target
  CGO_ENABLED=0 GOOS=linux GOARCH=$1 GOARM=7 go build -trimpath -ldflags="-s -w -buildid=" \
    -o ../app/src/main/jniLibs/$2/libnobetrelay.so .
done
