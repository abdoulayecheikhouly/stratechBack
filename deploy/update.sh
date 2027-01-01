#!/usr/bin/env bash
set -euo pipefail
cd /opt/stratech
umask 077
exec 9>deploy.lock
flock -n 9 || exit 0
owner=abdoulayecheikhouly
tmp=$(mktemp -d)
trap 'rm -rf -- "$tmp"' EXIT
BACK_SHA= FRONT_SHA=
if [[ -f current ]]; then read -r BACK_SHA FRONT_SHA < current; fi
old_back=$BACK_SHA
old_front=$FRONT_SHA
update() {
  local repo=$1 service=$2 var=$3 url sha
  url="https://github.com/$owner/$repo.git"
  sha=$(git ls-remote --exit-code "$url" refs/heads/main | cut -f1)
  [[ $sha =~ ^[a-f0-9]{40}$ ]] || exit 1
  if [[ $sha == "${!var}" ]] && docker image inspect "stratech-$service:$sha" >/dev/null 2>&1; then return; fi
  curl -fsS --max-time 30 "https://api.github.com/repos/$owner/$repo/actions/workflows/verify.yml/runs?branch=main&event=push&head_sha=$sha&per_page=1" > "$tmp/run"
  if ! jq -e --arg sha "$sha" --arg repo "$owner/$repo" '.workflow_runs[0] | .head_sha == $sha and .head_repository.full_name == $repo and .conclusion == "success"' "$tmp/run" >/dev/null; then
    echo "$repo $sha pending or failed"
    return
  fi
  git clone --depth 1 --branch main "$url" "$tmp/$service"
  [[ $(git -C "$tmp/$service" rev-parse HEAD) == "$sha" ]] || exit 1
  docker build -t "stratech-$service:$sha" "$tmp/$service"
  printf -v "$var" '%s' "$sha"
}
update stratechBack backend BACK_SHA
update stratechFront frontend FRONT_SHA
[[ -n $BACK_SHA && -n $FRONT_SHA ]] || exit 0
[[ $BACK_SHA != "$old_back" || $FRONT_SHA != "$old_front" ]] || exit 0
export BACK_SHA FRONT_SHA
apply_release() {
  docker compose up -d --wait --wait-timeout 150 &&
  docker compose restart frontend &&
  curl -fsS --max-time 5 --retry 24 --retry-delay 5 --retry-all-errors http://127.0.0.1:18080/api/v1/site -o /dev/null
}
if apply_release; then
  echo "$BACK_SHA $FRONT_SHA" > current.new
  mv current.new current
else
  if [[ -n $old_back && -n $old_front ]]; then
    BACK_SHA=$old_back FRONT_SHA=$old_front
    apply_release
  fi
  exit 1
fi
