# Directories
run_dir := absolute_path("./run")
target_dir := absolute_path("./backend/target")
js_build_dir := absolute_path("./backend/src/main/resources/static/js/bundle")
socket_file := absolute_path("./run/socket.sock")

# App
app_port := "8080"

# Frontend build
esbuild_script := absolute_path("./frontend/build/build.mjs")

default:
    #!/usr/bin/env bash
    set -euo pipefail
    just --list

# --- Server lifecycle ---

run: stop (frontend-build "production")
    #!/usr/bin/env bash
    set -euo pipefail
    echo "Starting local server"
    overmind start -D -s '{{socket_file}}' -l spring_boot
    just ready
    echo "Local server started"

run-dev: stop (frontend-build "development")
    #!/usr/bin/env bash
    set -euo pipefail
    echo "Starting local server and file watchers for development"
    overmind start -D -s '{{socket_file}}' --any-can-die -x spring_boot_debug
    just ready
    echo "Local server started"

# Suspends until a debugger attaches on :5005
debug: stop (frontend-build "production")
    #!/usr/bin/env bash
    set -euo pipefail
    echo "Starting local server, listening for debugger on port 5005"
    overmind start -D -s '{{socket_file}}' -l spring_boot_debug
    echo "Local server started"

connect:
    #!/usr/bin/env bash
    set -euo pipefail
    overmind c -s '{{socket_file}}'

stop: _ensure-run-dir
    #!/usr/bin/env bash
    set -euo pipefail
    if [ ! -S '{{socket_file}}' ]; then
        echo "No socket file found. Nothing to stop."
        exit 0
    fi
    echo "Stopping local server"
    if overmind quit -s '{{socket_file}}' 2>/dev/null; then
        for _ in $(seq 1 50); do
            [ -S '{{socket_file}}' ] || break
            sleep 0.1
        done
        if [ -S '{{socket_file}}' ]; then
            echo "Server did not shut down in time; removing stale socket."
            rm -f '{{socket_file}}'
        else
            echo "Processes stopped."
        fi
    else
        echo "Socket was stale (left over from an unclean shutdown); removing it."
        rm -f '{{socket_file}}'
    fi

# --- Frontend ---

frontend-build mode="production": _ensure-run-dir
    #!/usr/bin/env bash
    set -euo pipefail
    echo "Compiling frontend ({{mode}})"
    cd frontend/build && node '{{esbuild_script}}' '{{mode}}'
    echo "Compiled frontend"

# --- Quality ---

# Run backend tests; optional filter is passed to -Dtest
# e.g. `just test ClueParserTest` or `just test 'ClueParserTest#basicClueIntegrationTests'`
test filter="":
    #!/usr/bin/env bash
    set -euo pipefail
    cd backend
    if [ -n '{{filter}}' ]; then
        ./mvnw clean test -Dtest='{{filter}}'
    else
        ./mvnw clean test
    fi

# Rewrite all code into its canonical format: Kotlin via Spotless/ktlint, frontend via Prettier.
format:
    #!/usr/bin/env bash
    set -euo pipefail
    echo "Formatting backend"
    (cd backend && ./mvnw -q spotless:apply)
    echo "Formatting frontend"
    (cd frontend && npm run -s format)
    echo "Formatted"

# Run every check without changing files, reporting all failures rather than stopping at the first.
lint:
    #!/usr/bin/env bash
    set -uo pipefail
    failed=()
    check() {
        local name="$1"; shift
        echo "--- $name"
        "$@" || failed+=("$name")
    }
    check "backend lint (detekt)"        bash -c 'cd backend && ./mvnw -q detekt:check'
    check "backend format (spotless)"    bash -c 'cd backend && ./mvnw -q spotless:check'
    check "frontend format (prettier)"   bash -c 'cd frontend && npm run -s format:check'
    check "frontend types (tsc)"         bash -c 'cd frontend && npm run -s typecheck'
    if [ ${#failed[@]} -gt 0 ]; then
        printf 'Failed: %s\n' "${failed[@]}" >&2
        exit 1
    fi
    echo "All checks passed"

typecheck:
    #!/usr/bin/env bash
    set -euo pipefail
    echo "Type-checking frontend"
    cd frontend && npm run -s typecheck
    echo "Frontend type-checked"

# --- Housekeeping ---

_ensure-run-dir:
    #!/usr/bin/env bash
    set -euo pipefail
    mkdir -p '{{run_dir}}'

clean:
    #!/usr/bin/env bash
    set -euo pipefail
    echo "Cleaning target and run directories"
    rm -rf '{{target_dir}}'
    rm -rf '{{run_dir}}'
    rm -rf '{{js_build_dir}}'
    echo "Directories cleaned"

# ---- Agent utilities ----

# Non-interactive process list (no tty needed, unlike `connect`).
ps:
    #!/usr/bin/env bash
    set -euo pipefail
    if [ -S '{{socket_file}}' ]; then
        overmind status -s '{{socket_file}}'
    else
        echo "No socket file found. Server isn't running."
    fi

# Non-interactive log stream (no tty needed, unlike `connect`);
logs:
    #!/usr/bin/env bash
    set -euo pipefail
    if [ -S '{{socket_file}}' ]; then
        overmind echo -s '{{socket_file}}'
    else
        echo "No socket file found. Server isn't running."
    fi

# Blocks until the app is actually serving HTTP - `overmind start -D` returns as soon as it forks, not once Spring Boot finishes booting.
ready:
    #!/usr/bin/env bash
    set -euo pipefail
    echo "Waiting for server on :{{app_port}}"
    for _ in $(seq 1 60); do
        if curl -sf -o /dev/null "http://localhost:{{app_port}}/"; then
            exit 0
        fi
        sleep 1
    done
    echo "Server did not become ready within 60s - check 'just logs'." >&2
    exit 1
