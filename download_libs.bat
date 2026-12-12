@echo off
set D=%~dp0app\src\main\assets\libs
if not exist "%D%" mkdir "%D%"
curl -L -f -o "%D%\pdf.min.js"        https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.min.js
curl -L -f -o "%D%\pdf.worker.min.js" https://cdnjs.cloudflare.com/ajax/libs/pdf.js/3.11.174/pdf.worker.min.js
curl -L -f -o "%D%\jspdf.umd.min.js"  https://cdnjs.cloudflare.com/ajax/libs/jspdf/2.5.1/jspdf.umd.min.js
dir "%D%"
