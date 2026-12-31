#!/usr/bin/env bash
# Builds LibretroDroid with RetroAchievements support and installs it in the local Maven repository,
# where Lemuroid picks it up as com.swordfish:libretrodroid:ra-1.
set -euo pipefail

LIBRETRODROID_COMMIT=ff29deb257cf835d20a44676f1c84c374778e855
RCHEEVOS_COMMIT=b40040b43effce01d8f5f17cf42d7ee869b711f4

here="$(cd "$(dirname "$0")" && pwd)"
work="$here/.build"

fetch() { # url commit directory
    git init -q "$3"
    git -C "$3" fetch -q --depth 1 "$1" "$2"
    git -C "$3" checkout -q FETCH_HEAD
}

rm -rf "$work"
mkdir -p "$work"
fetch https://github.com/Swordfish90/LibretroDroid "$LIBRETRODROID_COMMIT" "$work/LibretroDroid"
git -C "$work/LibretroDroid" submodule update -q --init --recursive --depth 1
git -C "$work/LibretroDroid" apply "$here/libretrodroid.patch"
fetch https://github.com/RetroAchievements/rcheevos "$RCHEEVOS_COMMIT" \
    "$work/LibretroDroid/libretrodroid/src/main/cpp/rcheevos"

if [ "${1:-}" = "--sources-only" ]; then
    exit 0
fi

cd "$work/LibretroDroid"
chmod +x gradlew
./gradlew :libretrodroid:publishReleasePublicationToMavenLocal
