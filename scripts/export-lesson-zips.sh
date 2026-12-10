#!/usr/bin/env bash
set -euo pipefail

OUT_DIR="${1:-dist-zips}"
mkdir -p "$OUT_DIR"

echo "Exporting clean Udemy lecture ZIP archives into $OUT_DIR..."

for ref in $(git tag -l 'lesson-*' 'challenge-*') $(git for-each-ref --format='%(refname:short)' 'refs/heads/challenge-*'); do
  safe_name="${ref//\//-}"
  archive_path="${OUT_DIR}/${safe_name}.zip"
  git archive --format=zip --prefix="${safe_name}/" -o "$archive_path" "$ref"
  echo "  -> Created $archive_path"
done

echo "Done! Total archives exported: $(ls -1 "$OUT_DIR"/*.zip 2>/dev/null | wc -l)"
