#!/usr/bin/env bash
# Apply AxionOS 2.9 r9q2 patches and untracked additions on top of an
# AxionAOSP (lineage-23.2) + RaikaShinohara/lineage-r9qb2 workspace.
set -euo pipefail

if [[ $# -ne 1 ]]; then
  echo "Usage: $0 <path-to-axion-source-root>"
  exit 1
fi

ROOT="$(cd "$1" && pwd)"
HERE="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"

apply_repo() {
  local rel="$1"
  local key="${rel//\//_}"
  local patch="${HERE}/patches/${key}.patch"
  local extra="${HERE}/untracked/${key}"

  if [[ ! -d "${ROOT}/${rel}" ]]; then
    echo "ERROR: Missing repo directory: ${ROOT}/${rel}" >&2
    exit 1
  fi

  if [[ -f "${patch}" ]]; then
    echo "Applying ${key}.patch -> ${rel}"
    git -C "${ROOT}/${rel}" apply "${patch}"
  fi

  if [[ -d "${extra}" ]]; then
    echo "Copying untracked files -> ${rel}"
    cp -a "${extra}/." "${ROOT}/${rel}/"
  fi
}

apply_repo "device/samsung/r9q"
apply_repo "device/samsung/sm8350-common"
apply_repo "frameworks/base"
apply_repo "packages/apps/Settings"
apply_repo "build/make"
apply_repo "vendor/lineage"

echo "Done. You can now run: gk -s && source build/envsetup.sh && axion r9q userdebug core && m bacon"
