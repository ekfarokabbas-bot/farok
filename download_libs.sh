#!/usr/bin/env bash
# ينزّل مكتبات PDF.js وjsPDF إلى app/src/main/assets/libs (مرة واحدة فقط، يحتاج إنترنت)
set -e
D="$(cd "$(dirname "$0")" && pwd)/app/src/main/assets/libs"
mkdir -p "$D"
curl -L -f -o "$D/pdf.min.js"        https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js
curl -L -f -o "$D/pdf.worker.min.js" https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js
curl -L -f -o "$D/jspdf.umd.min.js"  https://cdnjs.cloudflare.com/ajax/libs/jspdf/2.5.1/jspdf.umd.min.js
# اختياري: الخطوط القياسية وخرائط الحروف (لملفات PDF ذات الخطوط غير المضمّنة)
if command -v npm >/dev/null 2>&1; then
  T="$(mktemp -d)"; (cd "$T" && npm pack pdfjs-dist@3.11.174 >/dev/null && tar xzf pdfjs-dist-*.tgz)
  cp -r "$T/package/cmaps" "$T/package/standard_fonts" "$D/" && echo "تم نسخ cmaps و standard_fonts"
fi
ls -l "$D"
