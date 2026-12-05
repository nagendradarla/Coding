#!/usr/bin/env bash
# Commit all changes and push them to main on GitHub.
# Conflicts are resolved automatically in favour of the LOCAL version.
#
# Usage: ./push.sh ["commit message"]
set -euo pipefail

BRANCH="main"
REMOTE="origin"
MSG="${1:-Update $(date '+%Y-%m-%d %H:%M')}"

cd "$(git rev-parse --show-toplevel)"

# Abort any half-finished merge/rebase left over from an earlier run.
git merge --abort 2>/dev/null || true
git rebase --abort 2>/dev/null || true

# Make sure we are on main.
current="$(git rev-parse --abbrev-ref HEAD)"
if [[ "$current" != "$BRANCH" ]]; then
  echo "Switching from '$current' to '$BRANCH'..."
  git checkout "$BRANCH"
fi

# 1. Commit everything (new, modified, deleted files).
git add -A
if git diff --cached --quiet; then
  echo "No local changes to commit."
else
  git commit -m "$MSG"
  echo "Committed: $MSG"
fi

# 2. Bring in GitHub's changes; on conflicting lines keep the local version.
git fetch "$REMOTE" "$BRANCH"
if ! git merge --no-edit -X ours "$REMOTE/$BRANCH"; then
  echo "Resolving remaining conflicts in favour of local files..."
  # Conflicts -X ours can't settle (e.g. deleted on one side, changed on the other).
  while IFS= read -r file; do
    if git cat-file -e ":2:$file" 2>/dev/null; then
      git checkout --ours -- "$file"   # file exists locally: keep it
      git add -- "$file"
    else
      git rm -q -- "$file"             # deleted locally: keep it deleted
    fi
  done < <(git diff --name-only --diff-filter=U)
  git commit --no-edit
fi

# 3. Push.
git push "$REMOTE" "$BRANCH"
echo "Pushed to $REMOTE/$BRANCH."
