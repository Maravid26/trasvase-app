#!/usr/bin/env bash
# Falla si queda marca o enlaces de PlainApp a la vista del usuario.
set -euo pipefail
cd "$(dirname "$0")/.."
found=0
check() { if grep -rInE "$@"; then found=1; fi; }
# Textos: el contenido, no los nombres de los recursos. La atribución sí nombra a PlainApp.
texts=$(grep -rInE '>[^<]*(PlainApp|plainapp\.app|@gmail\.com)' shared/src/*/composeResources shared/src/*/res app/src/*/res --include='*.xml' | grep -v 'name="based_on_plainapp"' || true)
if [ -n "$texts" ]; then echo "$texts"; found=1; fi
check 'https?://[^"]*(plainapp\.app|plainhub|ko-fi\.com|discord\.gg|ismartcoding)' shared/src app/src plain-common/src --include='*.kt' --include='*.xml'
[ "$found" -eq 0 ] || { echo "Quedan referencias visibles a PlainApp" >&2; exit 1; }
