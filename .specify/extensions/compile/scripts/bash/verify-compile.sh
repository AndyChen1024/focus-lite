#!/usr/bin/env bash

set -uo pipefail

SCRIPT_DIR="$(CDPATH="" cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

find_repo_root() {
  local dir="$SCRIPT_DIR"
  while [ "$dir" != "/" ]; do
    if [ -d "$dir/.specify" ] || [ -f "$dir/gradlew" ]; then
      echo "$dir"
      return 0
    fi
    dir="$(dirname "$dir")"
  done
  return 1
}

REPO_ROOT="$(find_repo_root)" || {
  echo "Hook Result: Fail"
  echo "Command: ./gradlew :app:compileDebugKotlin"
  echo "Failed files: N/A"
  echo "Error summary: Could not determine repository root for compile verification."
  echo "拟修复范围: Hook script path resolution only"
  exit 1
}

cd "$REPO_ROOT" || exit 1

if [ ! -x "./gradlew" ]; then
  echo "Hook Result: Fail"
  echo "Command: ./gradlew :app:compileDebugKotlin"
  echo "Failed files: ./gradlew"
  echo "Error summary: gradlew is missing or not executable."
  echo "拟修复范围: Gradle wrapper availability only"
  exit 1
fi

run_and_report() {
  local command_display="$1"
  shift
  local log_file
  log_file="$(mktemp)"

  if "$@" >"$log_file" 2>&1; then
    cat "$log_file"
    echo "Hook Result: Pass"
    echo "Command: $command_display"
    if [ "$command_display" = "./gradlew :app:compileDebugKotlin" ]; then
      echo "compileDebugKotlin 已通过"
    else
      echo "assembleDebug 已通过"
    fi
    rm -f "$log_file"
    return 0
  fi

  cat "$log_file" >&2

  local files
  files="$(
    rg -o 'file:///[^ :]+\.kt|[A-Za-z0-9_./-]+\.kt' "$log_file" 2>/dev/null \
      | sed 's#file://##' \
      | sed 's#^\./##' \
      | sort -u \
      | paste -sd ', ' -
  )"
  if [ -z "$files" ]; then
    files="Unknown from compiler output"
  fi

  local summary
  summary="$(
    rg -n '(^e: | error: |Unresolved reference|Type mismatch|No value passed|Too many arguments|Cannot find|FAILURE: Build failed)' "$log_file" 2>/dev/null \
      | head -n 8 \
      | sed 's/^[0-9]\+://'
  )"
  if [ -z "$summary" ]; then
    summary="$(tail -n 12 "$log_file")"
  fi

  echo "Hook Result: Fail"
  echo "Command: $command_display"
  echo "Failed files: $files"
  echo "Error summary:"
  echo "$summary"
  echo "拟修复范围: Only files directly referenced by the compile errors above"
  rm -f "$log_file"
  return 1
}

run_and_report "./gradlew :app:compileDebugKotlin" ./gradlew :app:compileDebugKotlin || exit 1

if [ "${1:-}" = "--full" ]; then
  run_and_report "./gradlew :app:assembleDebug" ./gradlew :app:assembleDebug || exit 1
fi
