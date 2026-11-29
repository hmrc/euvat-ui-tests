#!/usr/bin/env bash
set -euo pipefail
shopt -s nullglob

LOCAL_APP_DIR="$HOME/workspace/euvat-refunds"
LOCAL_FILE="$LOCAL_APP_DIR/conf/application.conf"
LOCAL_PORT="18502"
SM2_MATCHES=( "$HOME"/.sm2/install/euvat-refunds/euvat-refunds-*/conf/application.conf )
STATE_FILE="${TMPDIR:-/tmp}/euvat_refunds_switch_state"

LOCAL_START_CMD="cd '$LOCAL_APP_DIR' && sbt run"

usage() {
  echo "Usage: $0 stub|db|set-db|restore"
  exit 1
}

[ $# -eq 1 ] || usage

case "$1" in
  stub) ACTION="set-stub" ;;
  db) ACTION="set-db" ;;
  set-db|restore) ACTION="$1" ;;
  *) usage ;;
esac

require_file() {
  local file="$1"
  [ -f "$file" ] || { echo "Config file not found: $file"; exit 1; }
}

set_switches() {
  local file="$1"
  local rds_cande="$2"
  local rds_datacache="$3"

  require_file "$file"

  sed -i -E "s/^([[:space:]]*rds-cande-stubbed[[:space:]]*=[[:space:]]*).*/\1$rds_cande/" "$file"
  sed -i -E "s/^([[:space:]]*rds-datacache-stubbed[[:space:]]*=[[:space:]]*).*/\1$rds_datacache/" "$file"
}

get_current_value() {
  local file="$1"
  local key="$2"
  require_file "$file"
  grep -E "^[[:space:]]*$key[[:space:]]*=" "$file" | sed -E 's/.*=[[:space:]]*//' | tail -1
}

find_tmux_euvat_pane() {
  tmux list-panes -a -F '#{session_name}|#{window_name}|#{pane_id}|#{pane_current_path}|#{pane_current_command}' 2>/dev/null \
    | awk -F'|' -v app="$LOCAL_APP_DIR" '$2=="EUVAT_REFUNDS" && index($4, app)==1 {print; exit}'
}

is_tmux_euvat_running() {
  local pane_info current_cmd
  pane_info="$(find_tmux_euvat_pane || true)"
  [ -n "$pane_info" ] || return 1

  IFS='|' read -r _ _ _ _ current_cmd <<< "$pane_info"

  case "$current_cmd" in
    java|sbt)
      return 0
      ;;
    *)
      return 1
      ;;
  esac
}

is_sm2_service_running() {
  sm2 -s 2>/dev/null | awk '$1=="EUVAT_REFUNDS" && $2=="Started" { found=1 } END { exit(found ? 0 : 1) }'
}

is_local_running() {
  ss -ltn | grep -q ":$LOCAL_PORT "
}

resolve_sm2_file() {
  if (( ${#SM2_MATCHES[@]} == 0 )); then
    echo "EUVAT_REFUNDS appears to be running in sm2, but no sm2 config was found"
    exit 1
  fi

  if (( ${#SM2_MATCHES[@]} > 1 )); then
    echo "Multiple sm2 application.conf files found:"
    printf '%s\n' "${SM2_MATCHES[@]}"
    exit 1
  fi

  FILE="${SM2_MATCHES[0]}"
}

wait_for_port() {
  local port="$1"
  local attempts="${2:-90}"
  local sleep_secs="${3:-2}"

  for _ in $(seq 1 "$attempts"); do
    if ss -ltn | grep -q ":$port "; then
      return 0
    fi
    sleep "$sleep_secs"
  done

  return 1
}

wait_for_port_close() {
  local port="$1"
  local attempts="${2:-30}"
  local sleep_secs="${3:-1}"

  for _ in $(seq 1 "$attempts"); do
    if ! ss -ltn | grep -q ":$port "; then
      return 0
    fi
    sleep "$sleep_secs"
  done

  return 1
}

free_local_port() {
  echo "Ensuring port $LOCAL_PORT is free..."
  fuser -k "${LOCAL_PORT}"/tcp >/dev/null 2>&1 || true
  sleep 2
  wait_for_port_close "$LOCAL_PORT" 10 1 || {
    echo "Failed to free port $LOCAL_PORT"
    return 1
  }
  echo "Port $LOCAL_PORT is free"
}

# Mode priority:
# 1. tmux
# 2. sm2
# 3. workspace config
resolve_mode() {
  if is_tmux_euvat_running; then
    MODE="tmux"
    FILE="$LOCAL_FILE"
    local pane_info
    pane_info="$(find_tmux_euvat_pane)"
    IFS='|' read -r TMUX_SESSION TMUX_WINDOW TMUX_PANE _ _ <<< "$pane_info"
  elif is_local_running; then
    MODE="local"
    FILE="$LOCAL_FILE"
  elif is_sm2_service_running; then
    MODE="sm2"
    resolve_sm2_file
  else
    echo "Could not determine whether EUVAT_REFUNDS is running from tmux, workspace or sm2"
    exit 1
  fi
}

stop_tmux() {
  local session="$1"
  local window="$2"
  local pane="$3"

  echo "Stopping EUVAT_REFUNDS in tmux session '$session', window '$window', pane '$pane'..."
  tmux send-keys -t "$pane" C-c

  if wait_for_port_close "$LOCAL_PORT" 30 1; then
    echo "tmux EUVAT_REFUNDS stopped"
    return 0
  fi

  echo "Process still running, sending second interrupt..."
  tmux send-keys -t "$pane" C-c

  if wait_for_port_close "$LOCAL_PORT" 15 1; then
    echo "tmux EUVAT_REFUNDS stopped"
    return 0
  fi

  echo "Failed to stop tmux EUVAT_REFUNDS cleanly"
  return 1
}

start_tmux() {
  local session="$1"
  local window="$2"
  local pane="$3"

  echo "Starting EUVAT_REFUNDS in tmux session '$session', window '$window', pane '$pane'..."
  tmux send-keys -t "$pane" "$LOCAL_START_CMD" C-m

  if wait_for_port "$LOCAL_PORT" 45 2; then
    echo "tmux EUVAT_REFUNDS started"
    return 0
  fi

  echo "First tmux start attempt failed, freeing port and retrying..."
  free_local_port || true
  tmux send-keys -t "$pane" C-c
  sleep 2
  tmux send-keys -t "$pane" "$LOCAL_START_CMD" C-m

  if wait_for_port "$LOCAL_PORT" 45 2; then
    echo "tmux EUVAT_REFUNDS started"
    return 0
  fi

  echo "Failed to detect EUVAT_REFUNDS after tmux start"
  return 1
}

stop_sm2() {
  echo "Stopping EUVAT_REFUNDS in sm2..."
  sm2 --stop EUVAT_REFUNDS || true
}

start_sm2() {
  echo "Starting EUVAT_REFUNDS in sm2..."
  sm2 --start EUVAT_REFUNDS
}

write_state() {
  cat > "$STATE_FILE" <<EOF
MODE=$MODE
FILE=$FILE
RDS_CANDE=$RDS_CANDE
RDS_DATACACHE=$RDS_DATACACHE
TMUX_SESSION=${TMUX_SESSION:-}
TMUX_WINDOW=${TMUX_WINDOW:-}
TMUX_PANE=${TMUX_PANE:-}
EOF
}

load_state() {
  [ -f "$STATE_FILE" ] || { echo "No state file found: nothing to restore"; exit 1; }
  # shellcheck disable=SC1090
  source "$STATE_FILE"
}

restart_current_mode() {
  case "$MODE" in
    tmux)
      if ! stop_tmux "$TMUX_SESSION" "$TMUX_WINDOW" "$TMUX_PANE"; then
        free_local_port
      fi
      start_tmux "$TMUX_SESSION" "$TMUX_WINDOW" "$TMUX_PANE"
      ;;
    sm2)
      stop_sm2 || true
      free_local_port || true
      start_sm2
      ;;
    local)
      echo "Workspace config updated. No restart performed."
      ;;
    *)
      echo "Unknown mode: $MODE"
      exit 1
      ;;
  esac
}

do_set_db() {
  resolve_mode

  RDS_CANDE="$(get_current_value "$FILE" "rds-cande-stubbed")"
  RDS_DATACACHE="$(get_current_value "$FILE" "rds-datacache-stubbed")"

  write_state

  echo "Resolved mode: $MODE"
  echo "Resolved file: $FILE"
  [ "${MODE:-}" = "tmux" ] && echo "Resolved tmux target: $TMUX_SESSION / $TMUX_WINDOW / $TMUX_PANE"
  echo "Switching to database mode..."

  set_switches "$FILE" "false" "false"
  restart_current_mode

  echo "Updated: $FILE"
  echo "Database mode enabled"
}

do_set_stub() {
  rm -f "$STATE_FILE"

  resolve_mode

  echo "Resolved mode: $MODE"
  echo "Resolved file: $FILE"
  [ "${MODE:-}" = "tmux" ] && echo "Resolved tmux target: $TMUX_SESSION / $TMUX_WINDOW / $TMUX_PANE"
  echo "Switching to stub mode..."

  set_switches "$FILE" "true" "true"
  restart_current_mode

  echo "Updated: $FILE"
  echo "Stub mode enabled"
}

do_restore() {
  load_state

  echo "Restoring original config..."
  echo "Resolved mode from state: $MODE"
  echo "Resolved file from state: $FILE"
  [ "${MODE:-}" = "tmux" ] && echo "Resolved tmux target from state: $TMUX_SESSION / $TMUX_WINDOW / $TMUX_PANE"

  set_switches "$FILE" "$RDS_CANDE" "$RDS_DATACACHE"
  restart_current_mode

  rm -f "$STATE_FILE"
  echo "Updated: $FILE"
  echo "Original config restored"
}

case "$ACTION" in
  set-db) do_set_db ;;
  set-stub) do_set_stub ;;
  restore) do_restore ;;
  *) usage ;;
esac