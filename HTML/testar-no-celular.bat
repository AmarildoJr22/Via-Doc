@echo off
cd /d "%~dp0"
echo ============================================
echo  Via Documentos - testes no celular
echo ============================================
echo.
echo IP deste PC na rede (use o que comecar com 192.168):
ipconfig | findstr /i "IPv4"
echo.
echo No celular, na MESMA rede Wi-Fi, abra:
echo   http://SEU-IP:8080/teste-A-zxing-offline.html
echo   http://SEU-IP:8080/teste-B-jsqr-boletodesc-offline.html
echo.
echo Deixe esta janela aberta. Ctrl+C encerra o servidor.
echo ============================================
echo.
python -m http.server 8080 --bind 0.0.0.0
echo.
echo Servidor encerrado.
pause